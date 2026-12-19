package wiki.ecohub.reforges.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.itemAmountCompletions
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.runOwned

private const val AMOUNT_ARGS = 3

private const val MAX_STACKS = 36

/**
 * Gives on the receiver's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.giveCommand(services: CommandServices) = subcommand(
    name = "give",
    permission = "reforges.command.give"
) {
    executes {
        val receiver = player(0, "needs-player")
        val key = argument(1, "needs-stone")

        val reforge = services.reforges.find(key) ?: fail("invalid-stone")

        val stone = reforge.stone.itemStack
        val amount = intOrDefault(index = 2, default = 1)
            .coerceIn(minimumValue = 1, maximumValue = stone.maxStackSize * MAX_STACKS)

        receiver.runOwned(plugin) {
            reply("give-success", "reforge" to reforge.name, "recipient" to receiver.name)

            receiver.giveOrDrop(stone, amount)
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.reforges.all().filter { it.requiresStone }.map { it.id }
            AMOUNT_ARGS -> itemAmountCompletions
            else -> emptyList()
        }
    }
}
