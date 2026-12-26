package wiki.ecohub.reforges.targets.service

import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

/**
 * A target defined in `target.yml`. Its item lookups resolve on first use, so items from
 * plugins that register later still match.
 */
class ConfiguredTarget(
    override val id: String,
    override val slot: SlotType,
    private val lookups: List<String>
) : Target {
    override val items: List<TestableItem> by lazy {
        lookups.map { Items.lookup(it) }.filterNot { it is EmptyTestableItem }
    }

    override fun equals(other: Any?): Boolean = other is Target && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
