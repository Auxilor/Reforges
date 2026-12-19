package wiki.ecohub.reforges.reforges.service

import wiki.ecohub.reforges.core.persistence.ReforgeKeys
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.fast

/** The reforge on an item, the reforge a stone applies, and how often an item was reforged. */
class ReforgeItemStore(
    private val reforges: ReforgeService
) {
    fun reforgeOf(container: PersistentDataContainer): Reforge? = reforges.find(idAt(container, ReforgeKeys.reforge))

    fun reforgeOf(item: ItemStack?): Reforge? = item?.let { reforgeOf(it.fast().persistentDataContainer) }

    /** Puts [reforge] on [container], or takes the reforge off when null. */
    fun setReforge(container: PersistentDataContainer, reforge: Reforge?) {
        setId(container, ReforgeKeys.reforge, reforge?.id)
    }

    fun setReforge(item: ItemStack, reforge: Reforge?) {
        setReforge(item.fast().persistentDataContainer, reforge)
    }

    fun stoneOf(container: PersistentDataContainer): Reforge? = reforges.find(idAt(container, ReforgeKeys.stone))

    fun stoneOf(item: ItemStack?): Reforge? = item?.let { stoneOf(it.fast().persistentDataContainer) }

    /** Makes [item] the stone of the reforge with [id], or a plain item when null. */
    fun setStone(item: ItemStack, id: String?) {
        setId(item.fast().persistentDataContainer, ReforgeKeys.stone, id)
    }

    fun timesReforged(item: ItemStack): Int =
        item.fast().persistentDataContainer.get(ReforgeKeys.timesReforged, PersistentDataType.INTEGER) ?: 0

    fun setTimesReforged(item: ItemStack, times: Int) {
        item.fast().persistentDataContainer.set(ReforgeKeys.timesReforged, PersistentDataType.INTEGER, times)
    }

    private fun idAt(container: PersistentDataContainer, key: NamespacedKey): String? =
        if (container.has(key, PersistentDataType.STRING)) container.get(key, PersistentDataType.STRING) else null

    private fun setId(container: PersistentDataContainer, key: NamespacedKey, id: String?) {
        if (id == null) {
            container.remove(key)
        } else {
            container.set(key, PersistentDataType.STRING, id)
        }
    }
}
