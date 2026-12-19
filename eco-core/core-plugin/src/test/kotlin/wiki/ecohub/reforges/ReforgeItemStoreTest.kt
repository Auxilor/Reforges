package wiki.ecohub.reforges

import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ReforgeItemStoreTest {
    private val sharp = reforge("sharp")
    private val store = ReforgeItemStore(reforgeServiceOf(sharp))

    @Test
    fun `reforge is stored`() {
        val item = fakeItem()

        store.setReforge(item, sharp)

        assertSame(sharp, store.reforgeOf(item))
    }

    @Test
    fun `null takes reforge off`() {
        val item = fakeItem()
        store.setReforge(item, sharp)

        store.setReforge(item, null)

        assertNull(store.reforgeOf(item))
    }

    @Test
    fun `unloaded reforge reads none`() {
        val item = fakeItem()
        store.setReforge(item, reforge("gone"))

        assertNull(store.reforgeOf(item))
        assertNull(store.reforgeOf(null))
    }

    @Test
    fun `stone is stored by id`() {
        val item = fakeItem()

        store.setStone(item, "sharp")

        assertSame(sharp, store.stoneOf(item))
        assertNull(store.reforgeOf(item))
    }

    @Test
    fun `times reforged count`() {
        val item = fakeItem()

        assertEquals(0, store.timesReforged(item))
        store.setTimesReforged(item, 3)
        assertEquals(3, store.timesReforged(item))
    }
}
