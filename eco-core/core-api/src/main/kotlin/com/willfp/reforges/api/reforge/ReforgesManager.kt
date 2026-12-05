package com.willfp.reforges.api.reforge

import org.bukkit.inventory.ItemStack

/** Every loaded reforge and target. */
interface ReforgesManager {
    /** Every loaded reforge, sorted by id. */
    fun getReforges(): Collection<Reforge>

    fun getReforge(id: String): Reforge?

    /** Every target in `target.yml`, and the built-in `all` target. */
    fun getTargets(): Collection<ReforgeTarget>

    fun getTarget(id: String): ReforgeTarget?

    /** The targets in `target.yml` that [itemStack] is one of, never `all`. */
    fun getTargetsOf(itemStack: ItemStack): List<ReforgeTarget>
}
