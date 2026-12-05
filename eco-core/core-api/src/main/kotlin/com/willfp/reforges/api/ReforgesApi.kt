package com.willfp.reforges.api

import com.willfp.reforges.api.reforge.ReforgesManager
import org.bukkit.Bukkit

/** Reforges' public API, registered with Bukkit's services manager while Reforges is enabled. */
interface ReforgesApi {
    /** Every loaded reforge and target. */
    val reforges: ReforgesManager

    companion object {
        @JvmStatic
        fun get(): ReforgesApi =
            Bukkit.getServicesManager().load(ReforgesApi::class.java) ?: error("Reforges is not enabled")
    }
}
