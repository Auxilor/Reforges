package wiki.ecohub.reforges.api.event

import wiki.ecohub.reforges.api.reforge.Reforge
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/**
 * Fired before [reforge] is taken off [item] for [player], by the `remove_reforge` effect or the API.
 * Cancelling it leaves the reforge on the item.
 */
class ReforgeRemoveEvent(
    player: Player,
    /** The item the reforge is taken off. */
    val item: ItemStack,
    override val reforge: Reforge
) : PlayerEvent(player), Cancellable, ReforgeEvent {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Bukkit handler list holder. */
    companion object {
        /** The handlers for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
