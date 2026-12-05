package com.willfp.reforges.libreforge

import com.willfp.reforges.reforges.service.ReforgeItemStore
import com.willfp.reforges.reforges.service.ReforgeService
import com.willfp.reforges.reforging.service.ReforgingService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node Reforges adds. */
class LibreforgeRegistrations(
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
