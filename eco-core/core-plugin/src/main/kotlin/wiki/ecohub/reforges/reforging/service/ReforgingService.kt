package wiki.ecohub.reforges.reforging.service

import wiki.ecohub.reforges.api.event.ReforgeApplyEvent
import wiki.ecohub.reforges.api.event.ReforgeRemoveEvent
import wiki.ecohub.reforges.core.event.EventDispatcher
import wiki.ecohub.reforges.reforges.service.Reforge
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforges.service.ReforgeService
import wiki.ecohub.reforges.targets.service.Target
import wiki.ecohub.reforges.targets.service.TargetService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.TriggerData
import java.util.concurrent.ThreadLocalRandom

/** Applying reforges to items, and picking random ones. */
class ReforgingService(
    private val reforges: ReforgeService,
    private val targets: TargetService,
    private val itemStore: ReforgeItemStore,
    private val events: EventDispatcher
) {
    /**
     * Applies [reforge] to [item] for [price], firing [ReforgeApplyEvent].
     *
     * @return False if the event was cancelled.
     */
    fun apply(
        player: Player,
        item: ItemStack,
        reforge: Reforge,
        price: ConfiguredPrice = ConfiguredPrice.FREE,
        usedStone: Boolean = false
    ): Boolean {
        val event = ReforgeApplyEvent(player, item, reforge, price.getValue(player), usedStone)
        val applied = (if (events.dispatch(event)) reforges.loaded(event.reforge) else null) ?: return false

        price.pay(player)
        itemStore.setReforge(item, applied)
        itemStore.setTimesReforged(item, itemStore.timesReforged(item) + 1)
        applied.onReforgeEffects?.trigger(player.toDispatcher(), TriggerData(player = player, item = item))
        return true
    }

    /**
     * Takes the reforge off [item], firing [ReforgeRemoveEvent].
     *
     * @return False if the item had no reforge or the event was cancelled.
     */
    fun remove(player: Player, item: ItemStack): Boolean {
        val removed = itemStore.reforgeOf(item)
            ?.takeIf { reforge -> events.dispatch(ReforgeRemoveEvent(player, item, reforge)) }

        if (removed != null) {
            itemStore.setReforge(item, null)
        }
        return removed != null
    }

    /**
     * A random reforge for [item] that needs no stone and is not already on it, picked by weight for
     * [player], or null for none.
     */
    fun randomReforgeFor(item: ItemStack, player: Player? = null): Reforge? =
        randomReforge(targets.targetsOf(item), listOfNotNull(itemStore.reforgeOf(item)), player)

    /**
     * A random reforge for one of [itemTargets] that needs no stone and is not [disallowed],
     * picked by weight for [player]. Weights are taken relative to the largest, as the sum of huge
     * ones would be infinite.
     */
    fun randomReforge(
        itemTargets: Collection<Target>,
        disallowed: Collection<Reforge>,
        player: Player? = null
    ): Reforge? {
        val weights = reforges.all()
            .filter { reforge -> !reforge.requiresStone && reforge.targets.any { it in itemTargets } }
            .filterNot { it in disallowed }
            .associateWith { it.weightFor(player) }
            .filterValues { it > 0 && it.isFinite() }

        if (weights.isEmpty()) {
            return null
        }

        val largest = weights.values.max()
        var roll = ThreadLocalRandom.current().nextDouble(weights.values.sumOf { it / largest })

        return weights.entries.firstOrNull { (_, weight) ->
            roll -= weight / largest
            roll < 0
        }?.key ?: weights.keys.last()
    }
}
