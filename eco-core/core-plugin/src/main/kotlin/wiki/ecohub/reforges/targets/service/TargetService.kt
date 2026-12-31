package wiki.ecohub.reforges.targets.service

import org.bukkit.inventory.ItemStack

/** The loaded targets, and which targets an item belongs to. */
class TargetService {
    @Volatile
    private var targets: Map<String, Target> = emptyMap()

    /** Swaps in [configured] and a fresh `all` target. */
    fun reload(configured: List<Target>) {
        val loaded = configured.associateBy { it.id }
        targets = mapOf(AllTarget.ALL to AllTarget { loaded.values }) + loaded
    }

    fun all(): Collection<Target> = targets.values

    fun find(id: String?): Target? = targets[id]

    /** The configured targets [item] matches, never `all`; none for no item. */
    fun targetsOf(item: ItemStack?): List<Target> {
        item ?: return emptyList()
        return targets.values.filter { target ->
            !target.id.equals(AllTarget.ALL, ignoreCase = true) && target.matches(item)
        }
    }
}
