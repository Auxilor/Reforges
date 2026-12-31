package wiki.ecohub.reforges

import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.LegacyLocation
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.guard.preventPlacing
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.reforges.api.ReforgesApi
import wiki.ecohub.reforges.commands.CommandServices
import wiki.ecohub.reforges.commands.reforgeCommand
import wiki.ecohub.reforges.commands.reforgesCommand
import wiki.ecohub.reforges.core.api.ReforgesServices
import wiki.ecohub.reforges.core.error.LoadReport
import wiki.ecohub.reforges.core.event.BukkitEventDispatcher
import wiki.ecohub.reforges.core.persistence.ReforgeKeys
import wiki.ecohub.reforges.core.registry.CategoryOptions
import wiki.ecohub.reforges.core.registry.ConfigDrivenRegistry
import wiki.ecohub.reforges.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.reforges.reforges.integration.ReforgeArgParser
import wiki.ecohub.reforges.reforges.integration.ReforgeDisplaySettings
import wiki.ecohub.reforges.reforges.integration.ReforgeFinder
import wiki.ecohub.reforges.reforges.integration.ReforgeLoader
import wiki.ecohub.reforges.reforges.integration.ReforgeStoneTag
import wiki.ecohub.reforges.reforges.integration.ReforgedTag
import wiki.ecohub.reforges.reforges.service.Reforge
import wiki.ecohub.reforges.reforges.service.ReforgeCatalogueService
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforges.service.ReforgeItemsService
import wiki.ecohub.reforges.reforges.service.ReforgeService
import wiki.ecohub.reforges.reforges.ui.ReforgesDisplay
import wiki.ecohub.reforges.reforging.integration.ReforgingManagerService
import wiki.ecohub.reforges.reforging.integration.ReforgingSettings
import wiki.ecohub.reforges.reforging.service.ReforgingService
import wiki.ecohub.reforges.reforging.ui.ReforgeMenu
import wiki.ecohub.reforges.targets.integration.TargetLoader
import wiki.ecohub.reforges.targets.integration.TargetYml
import wiki.ecohub.reforges.targets.service.TargetService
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
        EffectsSystemRegistrations(reforges, itemStore, reforging).register()

        Items.registerArgParser(ReforgeArgParser(reforges, itemStore))
        Items.registerTag(ReforgedTag(this, itemStore))
        Items.registerTag(ReforgeStoneTag(this, reforges, itemStore))

        registerHolderProvider(
            ReforgeFinder(itemStore, ignoresOffhand = configYml.getBool("no-offhand")).toHolderProvider()
        )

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
