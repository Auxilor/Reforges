package wiki.ecohub.reforges.core.persistence

import org.bukkit.NamespacedKey
import wiki.ecohub.core.platform.namespacedKeyOf

/** Every key Reforges writes or registers, in one place. */
object ReforgeKeys {
    /** The id of the reforge on a reforged item. */
    val reforge: NamespacedKey = namespacedKeyOf(namespace = "reforges", key = "reforge")

    /** How many times an item has been reforged. */
    val timesReforged: NamespacedKey = namespacedKeyOf(namespace = "reforges", key = "reforge_amount")

    /** The id of the reforge a reforge stone applies. */
    val stone: NamespacedKey = namespacedKeyOf(namespace = "reforges", key = "reforge_stone")

    /** An item's own display name, kept while the reforge name is shown in front of it. */
    val originalName: NamespacedKey = namespacedKeyOf(namespace = "reforges", key = "temp")

    /** The holder id of a reforge. */
    fun holder(reforge: String): NamespacedKey = namespacedKeyOf(namespace = "reforges", key = reforge)

    /** The custom item and recipe id of a reforge's stone. */
    fun stoneItem(reforge: String): NamespacedKey = namespacedKeyOf(namespace = "reforges", key = "stone_$reforge")
}
