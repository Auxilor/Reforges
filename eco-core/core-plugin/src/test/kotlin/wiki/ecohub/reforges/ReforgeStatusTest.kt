package wiki.ecohub.reforges

import wiki.ecohub.reforges.reforging.model.ReforgeStatus
import wiki.ecohub.reforges.reforging.model.reforgeStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReforgeStatusTest {
    @Test
    fun `no item wins`() {
        assertEquals(ReforgeStatus.NO_ITEM, reforgeStatus(hasItem = false, hasTargets = false, stoneFits = true))
    }

    @Test
    fun `item without targets`() {
        assertEquals(ReforgeStatus.INVALID_ITEM, reforgeStatus(hasItem = true, hasTargets = false, stoneFits = null))
    }

    @Test
    fun `no stone allows`() {
        assertEquals(ReforgeStatus.ALLOW, reforgeStatus(hasItem = true, hasTargets = true, stoneFits = null))
    }

    @Test
    fun `fitting stone allows stone`() {
        assertEquals(ReforgeStatus.ALLOW_STONE, reforgeStatus(hasItem = true, hasTargets = true, stoneFits = true))
    }

    @Test
    fun `wrong stone is invalid`() {
        assertEquals(ReforgeStatus.INVALID_ITEM, reforgeStatus(hasItem = true, hasTargets = true, stoneFits = false))
    }

    @Test
    fun `only allows are allowed`() {
        assertTrue(ReforgeStatus.ALLOW.allowed)
        assertTrue(ReforgeStatus.ALLOW_STONE.allowed)
        assertFalse(ReforgeStatus.INVALID_ITEM.allowed)
        assertFalse(ReforgeStatus.NO_ITEM.allowed)
    }

    @Test
    fun `config keys match gui`() {
        assertEquals(
            listOf("allow", "allow-stone", "invalid-item", "no-item"),
            ReforgeStatus.entries.map { it.configKey }
        )
    }
}
