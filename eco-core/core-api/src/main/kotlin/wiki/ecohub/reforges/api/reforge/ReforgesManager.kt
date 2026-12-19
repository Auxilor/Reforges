package wiki.ecohub.reforges.api.reforge

import org.bukkit.inventory.ItemStack

/** Every loaded reforge and target. */
interface ReforgesManager {
    /** Every loaded reforge, sorted by id. */
    fun getReforges(): Collection<Reforge>

    /**
     * Gets a loaded reforge.
     *
     * @param id The reforge id.
     * @return The reforge, or null if none has that id.
     */
    fun getReforge(id: String): Reforge?

    /** Every target in `target.yml`, and the built-in `all` target. */
    fun getTargets(): Collection<ReforgeTarget>

    /**
     * Gets a target.
     *
     * @param id The target id, or `all`.
     * @return The target, or null if none has that id.
     */
    fun getTarget(id: String): ReforgeTarget?

    /** The targets in `target.yml` that [itemStack] is one of, never `all`. */
    fun getTargetsOf(itemStack: ItemStack): List<ReforgeTarget>
}
