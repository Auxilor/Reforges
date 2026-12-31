package wiki.ecohub.reforges.api

import wiki.ecohub.reforges.api.item.ReforgeItemsManager
import wiki.ecohub.reforges.api.menu.ReforgeMenusManager
import wiki.ecohub.reforges.api.reforge.ReforgesManager
import wiki.ecohub.reforges.api.reforging.ReforgingManager
import org.bukkit.Bukkit

/** Reforges' public API, registered with Bukkit's services manager while Reforges is enabled. */
interface ReforgesApi {
    /** Every loaded reforge and target. */
    val reforges: ReforgesManager

    /** Items' reforges and times reforged, and reforge stones: `/reforges give`. */
    val items: ReforgeItemsManager

    /** Reforging items: the reforge menu, `/reforges apply` and the reforge effects. */
    val reforging: ReforgingManager

    /** Opening the reforge menu: `/reforge` and `/reforges open`. */
    val menus: ReforgeMenusManager

    /** Lookup of the registered API. */
    companion object {
        /**
         * Gets the API registered by Reforges.
         *
         * @return The API.
         * @throws IllegalStateException If Reforges is not enabled.
         */
        @JvmStatic
        fun get(): ReforgesApi =
            Bukkit.getServicesManager().load(ReforgesApi::class.java) ?: error("Reforges is not enabled")
    }
}
