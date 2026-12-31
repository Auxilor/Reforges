package wiki.ecohub.reforges.effectssystem

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.reforges.reforges.service.ReforgeService
import wiki.ecohub.reforges.reforging.service.ReforgingService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectApplyReforge(
    private val reforges: ReforgeService,
    private val reforging: ReforgingService
) : Effect<NoCompileData>("apply_reforge") {
    override val description = "Applies the specified reforge to the item, if the reforge can be applied to it."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Does nothing if the specified reforge cannot be applied to the item."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "reforge",
            message = "You must specify the reforge to apply!",
            description = "The id of the reforge to apply to the item.",
            type = ArgType.STRING,
            example = "sharp"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val item = data.item ?: player.inventory.itemInMainHand
        val reforge = reforges.find(config.getString("reforge"))?.takeIf { it.canBeAppliedTo(item) }

        reforge?.let { reforging.apply(player, item, it) }
        return reforge != null
    }
}
