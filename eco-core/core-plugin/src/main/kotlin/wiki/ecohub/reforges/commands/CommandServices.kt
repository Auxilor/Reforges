package wiki.ecohub.reforges.commands

import wiki.ecohub.reforges.reforges.service.ReforgeService
import wiki.ecohub.reforges.reforging.service.ReforgingService
import wiki.ecohub.reforges.reforging.ui.ReforgeMenu

/** What the commands call. */
class CommandServices(
    val reforges: ReforgeService,
    val reforging: ReforgingService,
    val menu: ReforgeMenu
)
