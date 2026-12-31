package wiki.ecohub.reforges.reforges.integration

import wiki.ecohub.game.lookup.LookupArg
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforges.service.ReforgeService
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import wiki.ecohub.game.item.editItemMeta
import wiki.ecohub.game.item.lookup.LookupArgParser
import java.util.function.Predicate

/** The `reforge:<id>` item lookup argument. */
@LookupArg(
    usage = "reforge:<id>",
    description = "Adds a reforge.",
    example = "diamond_sword reforge:sharp"
)
class ReforgeArgParser(
    private val reforges: ReforgeService,
    private val itemStore: ReforgeItemStore
) : LookupArgParser {
    /**
     * Also reads `reforge:<namespace>:<key>`, the format saved by older versions.
     */
    override fun parseArguments(
        args: Array<out String>,
        item: ItemStack
    ): Predicate<ItemStack>? {
        val reforge = args
            .filter { arg -> arg.contains(':') && arg.substringBefore(':').equals("reforge", ignoreCase = true) }
            .firstNotNullOfOrNull { arg ->
                val key = arg.substringAfter(':').lowercase()
                reforges.find(key) ?: reforges.find(key.substringAfterLast(':'))
            }
            ?: return null

        item.editItemMeta<ItemMeta> { itemStore.setReforge(it.persistentDataContainer, reforge) }

        return Predicate { test -> test.itemMeta?.let { itemStore.reforgeOf(it.persistentDataContainer) } == reforge }
    }

    override fun serializeBack(item: ItemStack): String? =
        item.itemMeta?.let { itemStore.reforgeOf(it.persistentDataContainer) }?.let { "reforge:${it.id}" }
}
