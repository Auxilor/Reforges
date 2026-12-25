package wiki.ecohub.reforges.reforging.ui

import wiki.ecohub.reforges.reforges.service.Reforge
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforging.integration.ReforgingSettings
import wiki.ecohub.reforges.reforging.service.ReforgingService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.isEmptyStack
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.CustomSlot

/** The indicator and reforge button slots of one build of the reforge menu. */
internal class ReforgeMenuSlots(
    private val plugin: EcoPlugin,
    private val itemStore: ReforgeItemStore,
    private val reforging: ReforgingService,
    private val settings: ReforgingSettings,
    private val captured: CapturedItems
) {
    fun indicator(): IndicatorSlot = IndicatorSlot(
        allowed = Items.lookup(plugin.configYml.getString("gui.show-allowed.allow-material")).getItem(),
        denied = Items.lookup(plugin.configYml.getString("gui.show-allowed.deny-material")).getItem()
    )

    fun activator(): CustomSlot = ActivatorSlot()

    private fun buttonFor(player: Player, menu: Menu): ItemStack {
        val (status, price) = menu.reforgeStatus[player]
        val config = plugin.configYml.getSubsection("gui.${status.configKey}")
        val priceDisplay = price.getDisplay(player)
        val stoneName = itemStore.stoneOf(captured.stone[player])?.name.orEmpty()

        return config.getConfigItem(
            lore = config.getStrings("lore").map { line ->
                line.replace(oldValue = "%price%", newValue = priceDisplay)
                    .replace(oldValue = "%stone%", newValue = stoneName)
                    .replace(oldValue = "%cost%", newValue = priceDisplay)
                    .replace(oldValue = "%xpcost%", newValue = priceDisplay)
            }
        )
    }

    private fun reforge(player: Player, menu: Menu) {
        val item = captured.item[player] ?: return
        val stoneInMenu = itemStore.stoneOf(captured.stone[player])
        val usedStone = stoneInMenu != null
        val reforge = if (usedStone) {
            stoneInMenu.takeIf { it.canBeAppliedTo(item) }
        } else {
            reforging.randomReforgeFor(item, player)
        }
        val price = menu.reforgeStatus[player].price

        when {
            reforge == null -> {
                player.sendMessage(settings.message("no-reforge-available"))
            }
            !price.canAfford(player) -> {
                player.sendMessage(settings.cannotAffordMessage(price.getDisplay(player)))
                settings.cannotAffordSound?.playTo(player)
            }
            else -> {
                applyReforge(player, menu, item, reforge, usedStone)
            }
        }
    }

    private fun applyReforge(player: Player, menu: Menu, item: ItemStack, reforge: Reforge, usedStone: Boolean) {
        val stone = captured.stone[player]?.takeIf { !it.isEmptyStack && itemStore.stoneOf(it) == reforge }
        val price = menu.reforgeStatus[player].price

        if (usedStone && stone == null || !reforging.apply(player, item, reforge, price, usedStone)) {
            return
        }

        player.sendMessage(settings.message("applied-reforge").replace(oldValue = "%reforge%", newValue = reforge.name))

        if (usedStone && stone != null) {
            stone.amount -= 1
            settings.stoneSound?.playTo(player)
        }

        settings.reforgeSound?.playTo(player)
        menu.callEvent(player, ReforgePriceChangeEvent())
    }

    private inner class ActivatorSlot : CustomSlot() {
        init {
            init(slot(::buttonFor) { onLeftClick { event, _, menu -> reforge(event.whoClicked as Player, menu) } })
        }
    }
}

/** Shows the allow item when the menu would reforge, else the deny item. */
internal class IndicatorSlot(
    private val allowed: ItemStack,
    private val denied: ItemStack
) : CustomSlot() {
    init {
        init(slot(provider = { player, menu -> if (menu.reforgeStatus[player].status.allowed) allowed else denied }))
    }
}
