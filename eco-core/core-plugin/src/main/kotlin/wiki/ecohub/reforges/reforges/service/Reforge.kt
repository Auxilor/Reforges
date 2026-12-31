package wiki.ecohub.reforges.reforges.service

import wiki.ecohub.reforges.api.reforge.Reforge as ApiReforge
import wiki.ecohub.reforges.targets.service.Target
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.ui.text.StringUtils

/** A reforge loaded from `reforges/<id>.yml`. */
class Reforge(
    override val id: String,
    text: ReforgeText,
    override val targets: List<Target>,
    override val stone: ReforgeStone,
    effects: ReforgeEffects,
    private val weight: (Player?) -> Double = { 1.0 }
) : ApiReforge {
    override val name: String = text.name

    override val description: List<String> = text.description

    /** The libreforge holder giving this reforge's effects to reforged items. */
    val holder = ReforgeHolder(this, effects)

    /** The `on-reforge-effects`, run on the player each time the reforge is applied. */
    val onReforgeEffects = effects.onReforge

    /** The name and a space, shown in front of a reforged item's name. */
    val namePrefix: Component by lazy {
        StringUtils.toComponent("$name ").decoration(TextDecoration.ITALIC, false)
    }

    override val requiresStone: Boolean
        get() = stone.enabled

    /** How likely this reforge is to be rolled for [player], relative to the others; 0 or less never rolls it. */
    fun weightFor(player: Player?): Double = weight(player)

    /** If one of the reforge's targets has [item]. */
    fun canBeAppliedTo(item: ItemStack?): Boolean = targets.any { target -> target.items.any { it.matches(item) } }

    override fun equals(other: Any?): Boolean = other is Reforge && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "Reforge{$id}"
}

/** A reforge's [name] and [description], as configured. */
class ReforgeText(
    val name: String,
    val description: List<String>
)
