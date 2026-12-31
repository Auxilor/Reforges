package wiki.ecohub.reforges

import wiki.ecohub.reforges.api.reforge.ReforgesManager
import wiki.ecohub.reforges.reforges.service.ReforgeCatalogueService
import wiki.ecohub.reforges.targets.service.TargetService
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class CatalogueTest {
    private val sword = mockk<ItemStack>()
    private val swords = FakeTarget("sword", sword)
    private val sharp = reforge("sharp", targets = listOf(swords))
    private val targets = TargetService().apply { reload(listOf(swords)) }
    private val catalogue: ReforgesManager = ReforgeCatalogueService(reforgeServiceOf(sharp), targets)

    @Test
    fun `reforges by id`() {
        assertEquals(listOf(sharp), catalogue.getReforges())
        assertSame(sharp, catalogue.getReforge("sharp"))
        assertNull(catalogue.getReforge("gone"))
    }

    @Test
    fun `targets by id`() {
        assertEquals(setOf("all", "sword"), catalogue.getTargets().map { it.id }.toSet())
        assertSame(swords, catalogue.getTarget("sword"))
        assertNull(catalogue.getTarget("bow"))
    }

    @Test
    fun `targets of an item`() {
        assertEquals(listOf(swords), catalogue.getTargetsOf(sword))
        assertEquals(emptyList<Any>(), catalogue.getTargetsOf(mockk()))
    }

    @Test
    fun `reforge reads its config`() {
        assertEquals("SHARP", sharp.name)
        assertEquals(listOf("&a+5% Damage"), sharp.description)
        assertEquals(listOf(swords), sharp.targets)
        assertEquals(false, sharp.requiresStone)
    }
}
