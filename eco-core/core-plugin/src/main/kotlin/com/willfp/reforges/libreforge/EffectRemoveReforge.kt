package com.willfp.reforges.libreforge

import com.willfp.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectRemoveReforge(
    private val itemStore: ReforgeItemStore
) : Effect<NoCompileData>("remove_reforge") {
    override val description = "Removes any reforge from the triggering item, or the held item."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Uses the main hand when the trigger has no item. Does nothing on air."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val item = data.item ?: player.inventory.itemInMainHand

        val removable = !item.type.isAir

        if (removable) {
            itemStore.setReforge(item, null)
        }

        return removable
    }
}
