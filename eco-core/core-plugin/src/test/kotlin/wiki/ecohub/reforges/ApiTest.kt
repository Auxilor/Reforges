package wiki.ecohub.reforges

import wiki.ecohub.reforges.api.event.ReforgeApplyEvent
import wiki.ecohub.reforges.api.event.ReforgeRemoveEvent
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforges.service.ReforgeItemsService
import wiki.ecohub.reforges.reforging.integration.ReforgingManagerService
import wiki.ecohub.reforges.reforging.integration.ReforgingSettings
import wiki.ecohub.reforges.reforging.service.ReforgingService
import wiki.ecohub.reforges.targets.service.TargetService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ApiTest {
    private val item = fakeItem()
    private val sword = FakeTarget("sword", item)
    private val stoneItem = mockk<ItemStack>(relaxed = true)
    private val sharp = reforge("sharp", targets = listOf(sword), stoneItem = stoneItem)
    private val reforges = reforgeServiceOf(sharp)
    private val store = ReforgeItemStore(reforges)
    private val targets = TargetService().apply { reload(listOf(sword)) }
    private val player = mockk<Player>()
    private val settings = mockk<ReforgingSettings> {
        every { costExponent } returns 2.0
        every { priceMultiplier(player, 2.0, any()) } answers { 2.0 * thirdArg<Int>() }
    }
    private val items = ReforgeItemsService(reforges, store)

    private fun manager(events: RecordingEvents = RecordingEvents()) =
        ReforgingManagerService(reforges, store, ReforgingService(reforges, targets, store, events), settings)

    @Test
    fun `items set loaded reforges`() {
        assertTrue(items.setReforge(item, sharp))
        assertSame(sharp, items.getReforge(item))
        assertFalse(items.setReforge(item, reforge("gone")))
        assertSame(sharp, items.getReforge(item))
        assertTrue(items.setReforge(item, null))
        assertNull(items.getReforge(item))
    }

    @Test
    fun `stone copies the stone item`() {
        every { stoneItem.clone() } returns stoneItem

        assertSame(stoneItem, items.createStone(sharp, 3))
        assertNull(items.createStone(reforge("gone"), 1))
    }

    @Test
    fun `apply fires the event`() {
        val events = RecordingEvents()

        assertTrue(manager(events).applyReforge(player, item, sharp))
        assertSame(sharp, items.getReforge(item))
        assertEquals(1, items.getTimesReforged(item))
        assertEquals(0.0, (events.fired.single() as ReforgeApplyEvent).price)
    }

    @Test
    fun `stone reforge is read`() {
        store.setStone(item, "sharp")

        assertSame(sharp, items.getStoneReforge(item))
        assertEquals(1.0, sharp.stone.costExponent)
    }

    @Test
    fun `random apply picks a reforge`() {
        assertSame(sharp, manager().getRandomReforge(item))
        assertSame(sharp, manager().applyRandomReforge(player, item))
        assertNull(manager().applyRandomReforge(player, item))
    }

    @Test
    fun `remove fires the event`() {
        val events = RecordingEvents()
        store.setReforge(item, sharp)

        assertTrue(manager(events).removeReforge(player, item))
        assertNull(items.getReforge(item))
        assertSame(sharp, (events.fired.single() as ReforgeRemoveEvent).reforge)
        assertFalse(manager(events).removeReforge(player, item))
    }

    @Test
    fun `cancelled remove keeps reforge`() {
        store.setReforge(item, sharp)

        assertFalse(manager(RecordingEvents { true }).removeReforge(player, item))
        assertSame(sharp, items.getReforge(item))
    }

    @Test
    fun `price scales with reforges`() {
        items.setTimesReforged(item, 3)

        assertEquals(6.0, manager().getPriceMultiplier(player, item))
        assertTrue(manager().canApply(item, sharp))
        assertFalse(manager().canApply(mockk(), sharp))
    }
}
