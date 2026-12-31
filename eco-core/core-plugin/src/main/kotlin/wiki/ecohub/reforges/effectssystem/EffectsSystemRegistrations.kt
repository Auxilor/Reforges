package wiki.ecohub.reforges.effectssystem

import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforges.service.ReforgeService
import wiki.ecohub.reforges.reforging.service.ReforgingService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every effects system node Reforges adds. */
class EffectsSystemRegistrations(
    private val reforges: ReforgeService,
    private val itemStore: ReforgeItemStore,
    private val reforging: ReforgingService
) {
    fun register() {
        Conditions.register(ConditionHasReforge)
        Effects.register(EffectApplyReforge(reforges, reforging))
        Effects.register(EffectApplyRandomReforge(reforging))
        Effects.register(EffectRemoveReforge(itemStore, reforging))
        Triggers.register(TriggerReforgeItem)
        Filters.register(FilterReforge)
    }
}
