package wiki.ecohub.reforges

import wiki.ecohub.reforges.core.error.LoadReport
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LoadReportTest {
    @Test
    fun `report counts and resets`() {
        val report = LoadReport()
        report.recordLoaded("targets", 7)
        report.recordLoaded("reforges", 16)
        report.recordViolation()

        assertEquals("Loaded 7 targets, 16 reforges (1 violation - see above)", report.summary())
        report.reset()
        assertEquals("Loaded nothing", report.summary())
    }
}
