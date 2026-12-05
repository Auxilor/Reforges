package com.willfp.reforges.commands

import com.willfp.reforges.reforges.service.ReforgeService
import com.willfp.reforges.reforging.service.ReforgingService
import com.willfp.reforges.reforging.ui.ReforgeMenu

/** What the commands call. */
class CommandServices(
    val reforges: ReforgeService,
    val reforging: ReforgingService,
    val menu: ReforgeMenu
)
