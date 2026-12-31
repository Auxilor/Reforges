package wiki.ecohub.reforges.targets.service

import wiki.ecohub.reforges.api.reforge.ReforgeTarget
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

/** A group of items reforges can be applied to, from `target.yml`. */
interface Target : ReforgeTarget {
    val slot: SlotType
    val items: List<TestableItem>

    override fun matches(itemStack: ItemStack): Boolean = items.any { it.matches(itemStack) }
}
