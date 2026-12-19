package wiki.ecohub.reforges.reforges.integration

import wiki.ecohub.reforges.reforges.service.ReforgeHolder
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.holder.slot.ItemHolderFinder
import wiki.ecohub.rules.holder.slot.SlotType

/** Gives the reforge on an item as a holder, in the slots of its targets. */
class ReforgeFinder(
    private val itemStore: ReforgeItemStore
) : ItemHolderFinder<ReforgeHolder>() {
    override fun find(item: ItemStack): List<ReforgeHolder> = listOfNotNull(itemStore.reforgeOf(item)?.holder)

    override fun isValidInSlot(holder: ReforgeHolder, slot: SlotType): Boolean =
        holder.reforge.targets.any { it.slot.isOrContains(slot) }
}
