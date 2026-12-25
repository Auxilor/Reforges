package wiki.ecohub.reforges.reforges.integration

import wiki.ecohub.reforges.reforges.service.ReforgeHolder
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.holder.slot.ItemHolderFinder
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypeOffhand

/** Gives the reforge on an item as a holder, in the slots of its targets, never the offhand if it [ignoresOffhand]. */
class ReforgeFinder(
    private val itemStore: ReforgeItemStore,
    private val ignoresOffhand: Boolean
) : ItemHolderFinder<ReforgeHolder>() {
    override fun find(item: ItemStack): List<ReforgeHolder> = listOfNotNull(itemStore.reforgeOf(item)?.holder)

    override fun isValidInSlot(holder: ReforgeHolder, slot: SlotType): Boolean =
        !(ignoresOffhand && slot == SlotTypeOffhand) && holder.reforge.targets.any { it.slot.isOrContains(slot) }
}
