package wiki.ecohub.reforges.api.reforging

import wiki.ecohub.reforges.api.reforge.Reforge
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Reforging items, as the reforge menu, `/reforges apply` and the reforge effects do. */
interface ReforgingManager {
    /** If one of the targets of [reforge] has [itemStack]. */
    fun canApply(itemStack: ItemStack, reforge: Reforge): Boolean

    /**
     * A random reforge the menu could give [itemStack]: one of its targets, with no stone, and not
     * the reforge already on it. Null when there is none.
     */
    fun getRandomReforge(itemStack: ItemStack): Reforge?

    /**
     * [player] reforges [itemStack] with [reforge] for free, as `/reforges apply` and the
     * `apply_reforge` effect do: fires `ReforgeApplyEvent`, puts the reforge on, counts the reforge
     * and runs its `on-reforge-effects`. Does not check the targets.
     *
     * @return False when the event was cancelled or the reforge is not loaded.
     */
    fun applyReforge(player: Player, itemStack: ItemStack, reforge: Reforge): Boolean

    /**
     * [player] reforges [itemStack] with a random reforge for free, as the `apply_random_reforge`
     * effect does.
     *
     * @return The reforge applied, or null when there was none or the event was cancelled.
     */
    fun applyRandomReforge(player: Player, itemStack: ItemStack): Reforge?

    /**
     * Takes the reforge off [itemStack] for [player], as the `remove_reforge` effect does: fires
     * `ReforgeRemoveEvent` first.
     *
     * @return False when the item had no loaded reforge or the event was cancelled.
     */
    fun removeReforge(player: Player, itemStack: ItemStack): Boolean

    /**
     * What the menu multiplies the price of reforging [itemStack] without a stone by for [player]:
     * `reforge.cost-exponent` to the power of the times reforged, times the player's `price-multipliers`.
     */
    fun getPriceMultiplier(player: Player, itemStack: ItemStack): Double
}
