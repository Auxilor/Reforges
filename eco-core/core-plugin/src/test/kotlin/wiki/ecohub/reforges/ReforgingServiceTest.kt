package wiki.ecohub.reforges

import wiki.ecohub.reforges.api.event.ReforgeApplyEvent
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforging.service.ReforgingService
import wiki.ecohub.reforges.targets.service.TargetService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.core.price.ConfiguredPrice

class ReforgingServiceTest {
    private val item = fakeItem()
    private val sword = FakeTarget("sword", item)
    private val sharp = reforge("sharp", targets = listOf(sword))
    private val keen = reforge("keen", targets = listOf(sword))
    private val gem = reforge("gem", targets = listOf(sword), requiresStone = true)
    private val bow = reforge("bow", targets = listOf(FakeTarget("bow")))
    private val reforges = reforgeServiceOf(sharp, keen, gem, bow)
    private val store = ReforgeItemStore(reforges)
    private val targets = TargetService().apply { reload(listOf(sword)) }
    private val player = mockk<Player>()
    private val price = mockk<ConfiguredPrice>(relaxed = true) {
        every { getValue(player) } returns 7500.0
    }

    private fun service(events: RecordingEvents = RecordingEvents()) =
        ReforgingService(reforges, targets, store, events)

    @Test
    fun `apply reforges and pays`() {
        val events = RecordingEvents()

        assertTrue(service(events).apply(player, item, sharp, price))

        assertSame(sharp, store.reforgeOf(item))
        assertEquals(1, store.timesReforged(item))
        verify { price.pay(player) }
        assertEquals(7500.0, (events.fired.single() as ReforgeApplyEvent).price)
    }

    @Test
    fun `cancelled apply does nothing`() {
        val events = RecordingEvents { true }

        assertFalse(service(events).apply(player, item, sharp, price))

        assertNull(store.reforgeOf(item))
        assertEquals(0, store.timesReforged(item))
        verify(exactly = 0) { price.pay(any()) }
    }

    @Test
    fun `listener can swap reforge`() {
        val events = RecordingEvents { event ->
            (event as ReforgeApplyEvent).reforge = keen
            false
        }

        service(events).apply(player, item, sharp, price)

        assertSame(keen, store.reforgeOf(item))
    }

    @Test
    fun `unloaded swap applies nothing`() {
        val events = RecordingEvents { event ->
            (event as ReforgeApplyEvent).reforge = reforge("gone")
            false
        }

        assertFalse(service(events).apply(player, item, sharp, price))
        assertNull(store.reforgeOf(item))
    }

    @Test
    fun `stone event is marked`() {
        val events = RecordingEvents()

        service(events).apply(player, item, gem, price, usedStone = true)

        assertTrue((events.fired.single() as ReforgeApplyEvent).usedStone)
    }

    @Test
    fun `random skips stone and current`() {
        store.setReforge(item, sharp)

        repeat(RANDOM_TRIES) {
            assertSame(keen, service().randomReforgeFor(item))
        }
    }

    @Test
    fun `random needs a target`() {
        assertNull(service().randomReforge(emptyList(), emptyList()))
        assertNull(service().randomReforge(listOf(sword), listOf(sharp, keen)))
    }

    @Test
    fun `can apply to target items`() {
        assertTrue(sharp.canBeAppliedTo(item))
        assertFalse(bow.canBeAppliedTo(item))
    }
}

private const val RANDOM_TRIES = 20
