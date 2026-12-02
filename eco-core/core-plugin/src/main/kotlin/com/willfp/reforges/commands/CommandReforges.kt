package com.willfp.reforges.commands

import com.willfp.reforges.ReforgesPlugin
import com.willfp.reforges.reforges.Reforges
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun ReforgesPlugin.reforgesCommand() = command(name = "reforges", permission = "reforges.command.reforges") {
    reloadSubcommand(
        "reforges.command.reload",
        "count" to { Reforges.values().size }
    )
    giveCommand()
    openCommand()
    applyCommand()
}
