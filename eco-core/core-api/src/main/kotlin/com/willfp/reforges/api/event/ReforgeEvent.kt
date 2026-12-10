package com.willfp.reforges.api.event

import com.willfp.reforges.api.reforge.Reforge

/** An event about one reforge. */
interface ReforgeEvent {
    /** The reforge the event is about. */
    val reforge: Reforge
}
