package wiki.ecohub.reforges.api.reforge

/** A reforge's `stone` section: the item that applies the reforge in the reforge menu. */
interface ReforgeStone {
    /** `stone.enabled`: the reforge has a stone, and is only applied with it. */
    val enabled: Boolean

    /** `stone.name`, with `%reforge%` filled in, formatted. */
    val displayName: String

    /** `stone.lore`, unformatted. */
    val lore: List<String>

    /** `stone.cost-exponent`: how the stone's price grows each time an item was reforged, 1 when unset. */
    val costExponent: Double
}
