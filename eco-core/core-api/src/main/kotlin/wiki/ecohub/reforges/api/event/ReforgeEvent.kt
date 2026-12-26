package wiki.ecohub.reforges.api.event

import wiki.ecohub.reforges.api.reforge.Reforge

/** An event about one reforge. */
interface ReforgeEvent {
    /** The reforge the event is about. */
    val reforge: Reforge
}
