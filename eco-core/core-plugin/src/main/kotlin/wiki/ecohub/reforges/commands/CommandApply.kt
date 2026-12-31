package wiki.ecohub.reforges.commands

import wiki.ecohub.reforges.reforges.service.Reforge
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.runOwned

/**
 * A player applies to their own held item; the console names a player, and applies on their
 * region.
 */
internal fun CommandBuilder<CommandSender>.applyCommand(services: CommandServices) = subcommand(
    name = "apply",
    permission = "reforges.command.apply"
) {
    executes {
        val reforge = argument(
            index = 0,
            missingKey = "needs-reforge",
            invalidKey = "invalid-reforge"
        ) { services.reforges.find(it.lowercase()) }
        val self = sender as? Player

        if (self != null) {
            apply(services, self, reforge)
        } else {
            val player = argument(
                index = 1,
                missingKey = "needs-player",
                invalidKey = "invalid-player"
            ) { Bukkit.getPlayer(it) }
            player.runOwned(plugin) { apply(services, player, reforge) }
        }
    }

    completes {
        when (args.size) {
            1 -> services.reforges.all().map { it.id }
            2 -> playerNames()
            else -> emptyList()
        }
    }
}

private fun CommandContext<CommandSender>.apply(services: CommandServices, player: Player, reforge: Reforge) {
    val item = player.inventory.itemInMainHand

    when {
        item.type.isAir -> reply("no-item-in-hand")
        !reforge.canBeAppliedTo(item) -> reply("reforge-cannot-be-applied", "reforge" to reforge.name)
        !services.reforging.apply(player, item, reforge) -> reply("reforge-application-cancelled")
        else -> reply("applied-reforge", "reforge" to reforge.name)
    }
}
