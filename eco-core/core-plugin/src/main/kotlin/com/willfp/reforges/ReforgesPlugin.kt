package com.willfp.reforges

import com.willfp.reforges.api.ReforgesApi
import com.willfp.reforges.commands.CommandServices
import com.willfp.reforges.commands.reforgeCommand
import com.willfp.reforges.commands.reforgesCommand
import com.willfp.reforges.core.api.ReforgesServices
import com.willfp.reforges.core.error.LoadReport
import com.willfp.reforges.core.event.BukkitEventDispatcher
import com.willfp.reforges.core.persistence.ReforgeKeys
import com.willfp.reforges.core.registry.CategoryOptions
import com.willfp.reforges.core.registry.ConfigDrivenRegistry
import com.willfp.reforges.libreforge.LibreforgeRegistrations
import com.willfp.reforges.reforges.integration.ReforgeArgParser
import com.willfp.reforges.reforges.integration.ReforgeDisplaySettings
import com.willfp.reforges.reforges.integration.ReforgeFinder
import com.willfp.reforges.reforges.integration.ReforgeLoader
import com.willfp.reforges.reforges.integration.ReforgeStoneTag
import com.willfp.reforges.reforges.integration.ReforgedTag
import com.willfp.reforges.reforges.service.Reforge
import com.willfp.reforges.reforges.service.ReforgeCatalogueService
import com.willfp.reforges.reforges.service.ReforgeItemStore
import com.willfp.reforges.reforges.service.ReforgeItemsService
import com.willfp.reforges.reforges.service.ReforgeService
import com.willfp.reforges.reforges.ui.ReforgesDisplay
import com.willfp.reforges.reforging.integration.ReforgingManagerService
import com.willfp.reforges.reforging.integration.ReforgingSettings
import com.willfp.reforges.reforging.service.ReforgingService
import com.willfp.reforges.reforging.ui.ReforgeMenu
import com.willfp.reforges.targets.integration.TargetLoader
import com.willfp.reforges.targets.integration.TargetYml
import com.willfp.reforges.targets.service.TargetService
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.LegacyLocation
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.guard.preventPlacing
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerHolderProvider
import wiki.ecohub.ui.display.DisplayModule

/** Composition root: wiring only. */
class ReforgesPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }

    private val targets = TargetService()
    private val targetLoader = TargetLoader(this, TargetYml(this), targets, report)

    private val reforgeRegistry: ConfigDrivenRegistry<Reforge> = ConfigDrivenRegistry(
        id = "reforge",
        directory = "reforges",
        displayName = "reforges",
        loader = ReforgeLoader(this, targets, ::reforgeItemStore),
        report = report,
        options = CategoryOptions(
            legacyLocation = LegacyLocation(filename = "reforges.yml", section = "reforges"),
            onBeforeReload = ::reloadTargetsFirst
        )
    )

    private val reforges = ReforgeService(reforgeRegistry)
    private val itemStore = ReforgeItemStore(reforges)
    private val reforging = ReforgingService(reforges, targets, itemStore, BukkitEventDispatcher)

    private val reforgingSettings = ReforgingSettings(this)
    private val menu = ReforgeMenu(this, itemStore, targets, reforging, reforgingSettings)

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(reforgeRegistry)

    override fun handleEnable() {
        LibreforgeRegistrations(reforges, itemStore, reforging).register()

        Items.registerArgParser(ReforgeArgParser(reforges, itemStore))
        Items.registerTag(ReforgedTag(this, itemStore))
        Items.registerTag(ReforgeStoneTag(this, reforges, itemStore))

        registerHolderProvider(ReforgeFinder(itemStore).toHolderProvider())

        preventPlacing { itemStore.stoneOf(it) != null }

        server.servicesManager.register(
            ReforgesApi::class.java,
            ReforgesServices(
                reforges = ReforgeCatalogueService(reforges, targets),
                items = ReforgeItemsService(reforges, itemStore),
                reforging = ReforgingManagerService(reforges, itemStore, reforging, reforgingSettings),
                menus = menu
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        reforgingSettings.reload()
        menu.rebuild()

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        reforgeCommand(menu),
        reforgesCommand(CommandServices(reforges, reforging, menu))
    )

    override fun loadDisplayModules(): List<DisplayModule> = listOf(
        ReforgesDisplay(this, itemStore, targets, ReforgeDisplaySettings(this))
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_reforges") { reforges.all().size },
        EcoMetricsChart.SingleLine("total_reforge_targets") { targets.all().size },
        EcoMetricsChart.SingleLine("total_price_multipliers") { reforgingSettings.priceMultipliers.values().size },
        EcoMetricsChart.SimplePie("discover_recipes") {
            if (configYml.getBool("discover-recipes")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("no_offhand") {
            if (configYml.getBool("no-offhand")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("display_in_lore") {
            if (configYml.getBool("reforge.display-in-lore")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("display_in_name") {
            if (configYml.getBool("reforge.display-in-name")) "enabled" else "disabled"
        }
    )

    private fun reforgeItemStore(): ReforgeItemStore = itemStore

    private fun reloadTargetsFirst() {
        for (reforge in reforges.all()) {
            Recipes.unregister(ReforgeKeys.stoneItem(reforge.id))
        }

        targetLoader.reload()
    }
}
