package wiki.ecohub.reforges.reforges.integration

import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.reforges.core.error.LoadContext
import wiki.ecohub.reforges.core.persistence.ReforgeKeys
import wiki.ecohub.reforges.core.registry.ConfigLoader
import wiki.ecohub.reforges.reforges.service.Reforge
import wiki.ecohub.reforges.reforges.service.ReforgeEffects
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforges.service.ReforgeStone
import wiki.ecohub.reforges.reforges.service.ReforgeText
import wiki.ecohub.reforges.reforges.service.StonePricing
import wiki.ecohub.reforges.targets.service.Target
import wiki.ecohub.reforges.targets.service.TargetService
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.display.Display

/** Reads a reforge from `reforges/`, and registers its stone's custom item and recipe. */
class ReforgeLoader(
    private val plugin: EcoPlugin,
    private val targets: TargetService,
    private val itemStore: () -> ReforgeItemStore
) : ConfigLoader<Reforge> {
    override fun load(id: String, config: Config, context: LoadContext): Reforge {
        val name = config.getFormattedString("name")

        return Reforge(
            id = id,
            text = ReforgeText(name = name, description = config.getStrings("description")),
            targets = config.getStrings("targets").mapNotNull { target(it, context) },
            stone = stone(id, name, config),
            effects = ReforgeEffects(
                effects = Effects.compile(config.getSubsections("effects"), context.violationContext),
                conditions = Conditions.compile(config.getSubsections("conditions"), context.violationContext),
                onReforge = Effects.compileChain(
                    config.getSubsections("on-reforge-effects"),
                    context.violationContext.with("on-reforge-effects")
                )
            ),
            weight = { player ->
                if (config.has("weight.value")) config.getDoubleFromExpression("weight.value", player) else 1.0
            }
        )
    }

    private fun target(id: String, context: LoadContext): Target? =
        targets.find(id) ?: context.unknown(param = "targets", value = id, known = targets.all().map { it.id })

    private fun stone(id: String, name: String, config: Config): ReforgeStone {
        val enabled = config.getBool("stone.enabled")
        val displayName = config.getFormattedString("stone.name").replace(oldValue = "%reforge%", newValue = name)
        val item = stoneItem(id, name, config, displayName.takeIf { enabled })

        if (enabled) {
            @LookupKey("reforges:stone_<id>")
            CustomItem(ReforgeKeys.stoneItem(id), { itemStore().stoneOf(it)?.id == id }, item).register()

            if (config.getBool("stone.craftable")) {
                registerRecipeAfterLoad(id, config, item)
            }
        }

        return ReforgeStone(
            enabled = enabled,
            displayName = displayName,
            lore = config.getStrings("stone.lore"),
            item = item,
            pricing = StonePricing(
                price = stonePrice(config),
                costExponent = config.getDoubleOrNull("stone.cost-exponent") ?: 1.0
            )
        )
    }

    private fun registerRecipeAfterLoad(id: String, config: Config, item: ItemStack) {
        plugin.scheduler.global().run {
            Recipes.createAndRegisterRecipe(
                plugin,
                "stone_$id",
                item,
                config.getStrings("stone.recipe"),
                config.getStringOrNull("stone.recipe-permission"),
                config.getBool("stone.shapeless")
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun stoneItem(id: String, name: String, config: Config, displayName: String?): ItemStack {
        val item = ItemStackBuilder(Items.lookup(config.getString("stone.item")).getItem()).apply {
            if (displayName != null) {
                setDisplayName(displayName)
                addLoreLines(
                    config.getFormattedStrings("stone.lore").map {
                        Display.PREFIX + it.replace(oldValue = "%reforge%", newValue = name)
                    }
                )
            }
        }.build()

        itemStore().setStone(item, id)
        return item
    }

    private fun stonePrice(config: Config): ConfiguredPrice? = when {
        !config.has("stone.price") -> null
        config.getDouble("stone.price") > 0 -> ConfiguredPrice.createOrFree(
            config {
                "value" setTo config.getDouble("stone.price")
                "type" setTo "coins"
                "display" setTo "%value%"
            }
        )
        else -> ConfiguredPrice.createOrFree(config.getSubsection("stone.price"))
    }
}
