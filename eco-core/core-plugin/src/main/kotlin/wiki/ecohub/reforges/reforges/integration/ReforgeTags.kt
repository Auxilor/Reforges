package wiki.ecohub.reforges.reforges.integration

import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforges.service.ReforgeService
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.lookup.CustomItemTag

/** The `reforges:reforged` item tag: any item with a reforge. */
@LookupKey("#reforges:reforged")
class ReforgedTag(
    plugin: EcoPlugin,
    private val itemStore: ReforgeItemStore
) : CustomItemTag(plugin.createNamespacedKey("reforged")) {
    override fun matches(p0: ItemStack): Boolean = itemStore.reforgeOf(p0) != null
}

/** The `reforges:stone` item tag: any reforge stone. */
@LookupKey("#reforges:stone")
class ReforgeStoneTag(
    plugin: EcoPlugin,
    private val reforges: ReforgeService,
    private val itemStore: ReforgeItemStore
) : CustomItemTag(plugin.createNamespacedKey("stone")) {
    override fun matches(p0: ItemStack): Boolean = itemStore.stoneOf(p0) != null

    override fun getExampleItem(): ItemStack? = reforges.all().randomOrNull()?.run { stone.itemStack }
}
