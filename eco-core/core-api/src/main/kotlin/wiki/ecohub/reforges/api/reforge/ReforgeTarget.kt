package wiki.ecohub.reforges.api.reforge

import org.bukkit.inventory.ItemStack

/** A group of items reforges can be applied to, from `target.yml`, or the built-in `all` target. */
interface ReforgeTarget {
    /** The id, from `target.yml`, or `all`. */
    val id: String

    /** If [itemStack] is one of the target's `items`. */
    fun matches(itemStack: ItemStack): Boolean
}
