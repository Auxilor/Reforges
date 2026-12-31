package wiki.ecohub.reforges.commands

import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

/**
 * Opens on the target's region, as the sender runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.openCommand(services: CommandServices) = subcommand(
    name = "open",
    permission = "reforges.command.open"
) {
    executes {
        val player = argument(
            index = 0,
            missingKey = "needs-player",
            invalidKey = "invalid-player"
        ) { Bukkit.getPlayer(it) }

        player.runOwned(plugin) {
            services.menu.openReforgeMenu(player)
        }
    }

    completes {
        if (args.size == 1) playerNames() else emptyList()
    }
}
