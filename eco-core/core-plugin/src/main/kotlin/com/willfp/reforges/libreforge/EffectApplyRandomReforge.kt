package com.willfp.reforges.libreforge

import com.willfp.reforges.reforging.service.ReforgingService
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectApplyRandomReforge(
    private val reforging: ReforgingService
) : Effect<NoCompileData>("apply_random_reforge") {
    override val description =
        "Applies a random reforge to the item, avoiding the item's current reforge if it has one."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Does nothing if the item has no valid reforge targets."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val item = data.item ?: player.inventory.itemInMainHand
        val reforge = reforging.randomReforgeFor(item)

        reforge?.let { reforging.apply(player, item, it) }
        return reforge != null
    }
}
