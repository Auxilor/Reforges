package wiki.ecohub.reforges.reforging.ui

import wiki.ecohub.reforges.api.menu.ReforgeMenusManager
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforging.integration.ReforgingSettings
import wiki.ecohub.reforges.reforging.model.ReforgeStatus
import wiki.ecohub.reforges.reforging.model.reforgeStatus
import wiki.ecohub.reforges.reforging.service.ReforgingService
import wiki.ecohub.reforges.targets.service.TargetService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.isEmpty
import wiki.ecohub.modules.menus.helper.captiveSlot
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.menu.MenuEvent
import wiki.ecohub.modules.menus.menu.menuStateVar
import wiki.ecohub.modules.menus.helper.onEvent
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.slot.captive.CaptiveItem
import wiki.ecohub.modules.menus.slot.captive.CaptiveItemChangeEvent
import wiki.ecohub.modules.menus.slot.captive.setSlot

/** What the menu would do for one player, and what it costs. */
internal data class ReforgeMenuStatus(
    val status: ReforgeStatus,
    val price: ConfiguredPrice,
    val costExponent: Double
)

/** Sent to the menu when the price must be worked out again. */
internal class ReforgePriceChangeEvent : MenuEvent

internal val Menu.reforgeStatus by menuStateVar(
    ReforgeMenuStatus(ReforgeStatus.NO_ITEM, ConfiguredPrice.FREE, 1.0)
)

/** The two captive slots of one build of the menu. */
internal class CapturedItems(
    val item: CaptiveItem,
    val stone: CaptiveItem
)

/** The `/reforge` menu: an item slot, a stone slot and a button that reforges the item. */
class ReforgeMenu(
    private val plugin: EcoPlugin,
    private val itemStore: ReforgeItemStore,
    private val targets: TargetService,
    private val reforging: ReforgingService,
    private val settings: ReforgingSettings
) : ReforgeMenusManager {
    @Volatile
    private var menu: Menu? = null

    /** Opens the menu with its open sound, as `/reforge` does. */
    override fun openReforgeMenu(player: Player) {
        val built = menu ?: return
        settings.openSound?.playTo(player)
        built.open(player)
    }

    /** Builds the menu again from config.yml `gui`. */
    fun rebuild() {
        val captured = CapturedItems(CaptiveItem(), CaptiveItem())
        val slots = ReforgeMenuSlots(plugin, itemStore, reforging, settings, captured)

        menu = menu(plugin.configYml.getGUIRows("gui")) {
            setTitle(plugin.langYml.getFormattedString("menu.title"))
            setMask(plugin.configYml, "gui")

            allowChangingHeldItem()

            setIndicators(slots.indicator())

            addCaptive("gui.item-slot", captured.item)
            addCaptive("gui.stone-slot", captured.stone)

            val activator = slots.activator()
            for (location in plugin.configYml.getSlotLocations("gui.activator-slot")) {
                setSlot(row = location.row, column = location.column, slot = activator)
            }

            addComponent(
                closeButton(
                    plugin.configYml.getSubsection("gui.close"),
                    name = plugin.langYml.getFormattedString("menu.close")
                )
            )

            onEvent<ReforgePriceChangeEvent> { player, menu, _ -> updatePrice(player, menu, captured) }
            onEvent<CaptiveItemChangeEvent> { player, menu, _ -> updateStatus(player, menu, captured) }

            onClose { event, menu ->
                val player = event.player as Player

                DropQueue(player)
                    .addItems(menu.getCaptiveItems(player))
                    .setLocation(player.eyeLocation)
                    .giveDirectly()
                    .push()
            }
        }
    }

    private fun MenuBuilder.setIndicators(indicator: IndicatorSlot) {
        for ((rowIndex, row) in plugin.configYml.getStrings("gui.show-allowed.pattern").withIndex()) {
            for (column in 1..COLUMNS) {
                if (row[column - 1] != '0') {
                    setSlot(row = rowIndex + 1, column = column, slot = indicator)
                }
            }
        }
    }

    private fun MenuBuilder.addCaptive(path: String, captive: CaptiveItem) {
        setSlot(
            row = plugin.configYml.getInt("$path.row"),
            column = plugin.configYml.getInt("$path.column"),
            slot = captiveSlot(),
            bindCaptive = captive
        )
    }

    private fun updatePrice(player: Player, menu: Menu, captured: CapturedItems) {
        val status = menu.reforgeStatus[player]
        val timesReforged = captured.item[player]?.let { itemStore.timesReforged(it) } ?: 0

        status.price.setMultiplier(player, settings.priceMultiplier(player, status.costExponent, timesReforged))
    }

    private fun updateStatus(player: Player, menu: Menu, captured: CapturedItems) {
        val item = captured.item[player]
        val stoneReforge = itemStore.stoneOf(captured.stone[player])
        val hasItem = !item.isEmpty
        val stoneFits = stoneReforge?.canBeAppliedTo(item)

        val status = reforgeStatus(
            hasItem = hasItem,
            hasTargets = hasItem && targets.targetsOf(item).isNotEmpty(),
            stoneFits = stoneFits
        )

        val pricing = stoneReforge?.run { stone.pricing }
        menu.reforgeStatus[player] = if (status == ReforgeStatus.ALLOW_STONE && pricing != null) {
            ReforgeMenuStatus(status, pricing.price ?: settings.defaultPrice, pricing.costExponent)
        } else {
            ReforgeMenuStatus(status, settings.defaultPrice, settings.costExponent)
        }
        menu.callEvent(player, ReforgePriceChangeEvent())
    }
}

private const val COLUMNS = 9
