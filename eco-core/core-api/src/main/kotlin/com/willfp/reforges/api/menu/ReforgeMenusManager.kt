package com.willfp.reforges.api.menu

import org.bukkit.entity.Player

interface ReforgeMenusManager {
    /** The reforge menu, as `/reforge` opens. */
    fun openReforgeMenu(player: Player)
}
