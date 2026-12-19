package wiki.ecohub.reforges

import wiki.ecohub.reforges.core.event.EventDispatcher
import wiki.ecohub.reforges.core.registry.ConfigDrivenRegistry
import wiki.ecohub.reforges.reforges.service.Reforge
import wiki.ecohub.reforges.reforges.service.ReforgeEffects
import wiki.ecohub.reforges.reforges.service.ReforgeService
import wiki.ecohub.reforges.reforges.service.ReforgeStone
import wiki.ecohub.reforges.reforges.service.ReforgeText
import wiki.ecohub.reforges.reforges.service.StonePricing
import wiki.ecohub.reforges.targets.service.Target
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.NamespacedKey
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType
import java.util.concurrent.CopyOnWriteArrayList

/** Lets `ReforgeKeys` build keys without a running eco. */
fun offlineKeys() {
    mockkStatic("wiki.ecohub.core.platform.NamespacedKeyUtilsExtensions")
    every { namespacedKeyOf(any<String>(), any<String>()) } answers {
        NamespacedKey(firstArg<String>(), secondArg<String>())
    }
}

/** A reforge for [targets], needing its stone when [requiresStone]. */
fun reforge(
    id: String = "sharp",
    targets: List<Target> = emptyList(),
    requiresStone: Boolean = false,
    stoneItem: ItemStack = mockk(relaxed = true)
): Reforge {
    offlineKeys()

    return Reforge(
        id = id,
        text = ReforgeText(name = id.uppercase(), description = listOf("&a+5% Damage")),
        targets = targets,
        stone = ReforgeStone(
            enabled = requiresStone,
            displayName = "$id stone",
            lore = emptyList(),
            item = stoneItem,
            pricing = StonePricing(price = null, costExponent = 1.0)
        ),
        effects = ReforgeEffects(mockk(), mockk(), null)
    )
}

/** A target whose items are exactly [matching]. */
class FakeTarget(override val id: String, vararg matching: ItemStack) : Target {
    override val slot: SlotType = mockk()

    override val items: List<TestableItem> = listOf(
        mockk { every { matches(any()) } answers { matching.any { stack -> stack === firstArg<Any?>() } } }
    )

    override fun equals(other: Any?): Boolean = other is Target && other.id == id

    override fun hashCode(): Int = id.hashCode()
}

fun reforgeServiceOf(vararg reforges: Reforge): ReforgeService = ReforgeService(
    mockk<ConfigDrivenRegistry<Reforge>> {
        every { all() } returns reforges.toList()
        every { find(any()) } answers { reforges.firstOrNull { reforge -> reforge.id == firstArg<String?>() } }
    }
)

/** Records every event and cancels those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}
