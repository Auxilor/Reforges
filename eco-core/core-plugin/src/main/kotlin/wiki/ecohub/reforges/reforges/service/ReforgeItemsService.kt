package wiki.ecohub.reforges.reforges.service

import wiki.ecohub.reforges.api.item.ReforgeItemsManager
import wiki.ecohub.reforges.api.reforge.Reforge as ApiReforge
import org.bukkit.inventory.ItemStack

/** Items' reforges and reforge stones, for the API. */
class ReforgeItemsService(
    private val reforges: ReforgeService,
    private val itemStore: ReforgeItemStore
) : ReforgeItemsManager {
    override fun getReforge(itemStack: ItemStack): Reforge? = itemStore.reforgeOf(itemStack)

    override fun setReforge(itemStack: ItemStack, reforge: ApiReforge?): Boolean {
        val loaded = reforge?.let { reforges.loaded(it) }
        val settable = reforge == null || loaded != null

        if (settable) {
            itemStore.setReforge(itemStack, loaded)
        }

        return settable
    }

    override fun getTimesReforged(itemStack: ItemStack): Int = itemStore.timesReforged(itemStack)

    override fun setTimesReforged(itemStack: ItemStack, times: Int) {
        itemStore.setTimesReforged(itemStack, times)
    }

    override fun getStoneReforge(itemStack: ItemStack): Reforge? = itemStore.stoneOf(itemStack)

    override fun createStone(reforge: ApiReforge, amount: Int): ItemStack? {
        val stone = reforges.loaded(reforge)?.run { stone.itemStack }
        stone?.amount = amount
        return stone
    }
}
