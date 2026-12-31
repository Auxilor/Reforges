package wiki.ecohub.reforges.api.item

import wiki.ecohub.reforges.api.reforge.Reforge
import org.bukkit.inventory.ItemStack

/** What Reforges stores on items: their reforge, how often they were reforged, and reforge stones. */
interface ReforgeItemsManager {
    /** The reforge on [itemStack], or null when it has none or its reforge is not loaded. */
    fun getReforge(itemStack: ItemStack): Reforge?

    /**
     * Puts [reforge] on [itemStack] with no checks, events or price, or takes the reforge off when null.
     * Does not count as a reforge.
     *
     * @return False, with nothing changed, when the reforge is not loaded.
     */
    fun setReforge(itemStack: ItemStack, reforge: Reforge?): Boolean

    /** How many times [itemStack] was reforged, which scales the price of the next reforge. */
    fun getTimesReforged(itemStack: ItemStack): Int

    /**
     * Sets how many times [itemStack] was reforged.
     *
     * @param itemStack The item.
     * @param times The new count.
     */
    fun setTimesReforged(itemStack: ItemStack, times: Int)

    /** The reforge [itemStack] is the stone of, or null when it is not the stone of a loaded reforge. */
    fun getStoneReforge(itemStack: ItemStack): Reforge?

    /** A new stack of [amount] stones of [reforge], as `/reforges give` makes; null when it is not loaded. */
    fun createStone(reforge: Reforge, amount: Int): ItemStack?
}
