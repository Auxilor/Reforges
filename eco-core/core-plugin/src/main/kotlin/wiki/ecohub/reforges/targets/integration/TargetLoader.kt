package wiki.ecohub.reforges.targets.integration

import wiki.ecohub.reforges.core.error.LoadContext
import wiki.ecohub.reforges.core.error.LoadReport
import wiki.ecohub.reforges.targets.service.ConfiguredTarget
import wiki.ecohub.reforges.targets.service.TargetService
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.holder.slot.SlotTypeAny
import wiki.ecohub.rules.holder.slot.SlotTypes
import java.util.Locale

/** Reads `target.yml` into the [TargetService]. */
class TargetLoader(
    private val plugin: EcoPlugin,
    private val targetYml: TargetYml,
    private val targets: TargetService,
    private val report: LoadReport
) {
    fun reload() {
        val context = LoadContext(ViolationContext(plugin, "target.yml"), report)

        val loaded = targetYml.getKeys(false).map { id -> load(id, context) }
        targets.reload(loaded)
        report.recordLoaded("targets", loaded.size)
    }

    private fun load(id: String, context: LoadContext): ConfiguredTarget {
        val slotName = targetYml.getStringOrNull("$id.slot")
        val slot = slotName?.let { SlotTypes[it] }

        if (slotName != null && slot == null) {
            context.violation(
                param = "$id.slot",
                message = "Invalid slot type: $slotName, using any"
            )
        }

        return ConfiguredTarget(
            id = id,
            slot = slot ?: SlotTypeAny,
            lookups = targetYml.getStrings("$id.items").map { it.uppercase(Locale.getDefault()) }
        )
    }
}
