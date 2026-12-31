package wiki.ecohub.reforges.api.menu

import org.bukkit.entity.Player

/** Opens Reforges menus. */
interface ReforgeMenusManager {
    /** The reforge menu, as `/reforge` opens. */
    fun openReforgeMenu(player: Player)
}
