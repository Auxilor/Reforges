package wiki.ecohub.reforges.commands

import wiki.ecohub.reforges.reforging.ui.ReforgeMenu
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.reforgeCommand(menu: ReforgeMenu) = playerCommand(
    name = "reforge",
    permission = "reforges.command.reforge"
) {
    executes {
        menu.openReforgeMenu(sender)
    }
}
