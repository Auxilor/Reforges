package wiki.ecohub.reforges

import wiki.ecohub.reforges.core.error.LoadReport
import wiki.ecohub.reforges.targets.integration.TargetLoader
import wiki.ecohub.reforges.targets.integration.TargetYml
import wiki.ecohub.reforges.targets.service.AllTarget
import wiki.ecohub.reforges.targets.service.TargetService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.holder.slot.SlotTypeAny

class TargetsTest {
    private val report = LoadReport().apply { quiet = true }
    private val plugin = mockk<EcoPlugin>(relaxed = true)

    private fun targetYml(slot: String?) = mockk<TargetYml> {
        every { getKeys(false) } returns listOf("sword")
        every { getStringOrNull("sword.slot") } returns slot
        every { getStrings("sword.items") } returns listOf("#items_swords")
    }

    @Test
    fun `bad slot falls back to any`() {
        val targets = TargetService()

        TargetLoader(plugin, targetYml("nope"), targets, report).reload()

        assertSame(SlotTypeAny, targets.find("sword")?.slot)
        assertEquals("Loaded 1 targets (1 violation - see above)", report.summary())
    }

    @Test
    fun `missing slot is any`() {
        val targets = TargetService()

        TargetLoader(plugin, targetYml(null), targets, report).reload()

        assertSame(SlotTypeAny, targets.find("sword")?.slot)
        assertEquals(0, report.violationCount)
    }

    @Test
    fun `all target is always there`() {
        val targets = TargetService()
        targets.reload(listOf(FakeTarget("sword")))

        assertEquals(setOf("all", "sword"), targets.all().map { it.id }.toSet())
        assertTrue(targets.find(AllTarget.ALL) is AllTarget)
    }

    @Test
    fun `item targets skip all`() {
        val sword = mockk<ItemStack>()
        val targets = TargetService()
        targets.reload(listOf(FakeTarget("sword", sword), FakeTarget("axe")))

        assertEquals(listOf("sword"), targets.targetsOf(sword).map { it.id })
        assertTrue(targets.targetsOf(null).isEmpty())
    }

    @Test
    fun `all has every item`() {
        val sword = mockk<ItemStack>()
        val axe = mockk<ItemStack>()
        val targets = TargetService()
        targets.reload(listOf(FakeTarget("sword", sword), FakeTarget("axe", axe)))

        val all = targets.find(AllTarget.ALL)!!
        assertTrue(all.matches(sword))
        assertTrue(all.matches(axe))
    }
}
