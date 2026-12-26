package wiki.ecohub.reforges.commands

import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.reforgesCommand(services: CommandServices) = command(
    name = "reforges",
    permission = "reforges.command.reforges"
) {
    reloadSubcommand(
        "reforges.command.reload",
        "count" to { services.reforges.all().size }
    )
    giveCommand(services)
    openCommand(services)
    applyCommand(services)
}
