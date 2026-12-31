package wiki.ecohub.reforges.effectssystem

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforging.service.ReforgingService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectRemoveReforge(
    private val itemStore: ReforgeItemStore,
    private val reforging: ReforgingService
) : Effect<NoCompileData>("remove_reforge") {
    override val description = "Removes any reforge from the triggering item, or the held item."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Uses the main hand when the trigger has no item. Does nothing on air.",
        "Fires ReforgeRemoveEvent; cancelling it keeps the reforge."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val item = data.item ?: player.inventory.itemInMainHand

        return when {
            item.type.isAir -> {
                false
            }
            itemStore.reforgeOf(item) == null -> {
                itemStore.setReforge(item, null)
                true
            }
            else -> {
                reforging.remove(player, item)
            }
        }
    }
}
