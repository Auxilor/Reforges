package com.willfp.reforges.api.event

import com.willfp.reforges.api.reforge.Reforge
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/**
 * Fired before [player] reforges [item], in the reforge menu, with `/reforges apply` or by an effect.
 * Cancelling it applies nothing and takes no payment. Setting [reforge] applies that reforge instead.
 */
class ReforgeApplyEvent(
    player: Player,
    val item: ItemStack,
    override var reforge: Reforge,
    /** The value of the price the player pays, with every multiplier; 0 when free. */
    val price: Double,
    /** If the reforge comes from a reforge stone in the menu. */
    val usedStone: Boolean
) : PlayerEvent(player), Cancellable, ReforgeEvent {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
