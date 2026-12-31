package wiki.ecohub.reforges.reforges.service

import wiki.ecohub.reforges.api.reforge.ReforgeStone as ApiReforgeStone
import wiki.ecohub.reforges.core.persistence.ReforgeKeys
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList
import wiki.ecohub.rules.holder.Holder

/** A reforge's `stone` section: the item that applies the reforge in the menu. */
class ReforgeStone(
    override val enabled: Boolean,
    override val displayName: String,
    override val lore: List<String>,
    private val item: ItemStack,
    val pricing: StonePricing
) : ApiReforgeStone {
    override val costExponent: Double
        get() = pricing.costExponent

    /** A fresh copy of the stone item. */
    val itemStack: ItemStack
        get() = item.clone()
}

/** What reforging with a stone costs, in place of the menu's default price. */
class StonePricing(
    /** `stone.price`, or null to use `reforge.price`. */
    val price: ConfiguredPrice?,
    /** `stone.cost-exponent`, 1 when unset. */
    val costExponent: Double
)

/** The effects a reforge gives and runs. */
class ReforgeEffects(
    val effects: EffectList,
    val conditions: ConditionList,
    val onReforge: Chain?
)

/** One reforge as a libreforge holder. */
class ReforgeHolder(
    val reforge: Reforge,
    effects: ReforgeEffects
) : Holder {
    override val id = ReforgeKeys.holder(reforge.id)

    override val effects = effects.effects

    override val conditions = effects.conditions

    override fun equals(other: Any?): Boolean = other is ReforgeHolder && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
