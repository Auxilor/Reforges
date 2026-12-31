package wiki.ecohub.reforges.api.reforge

/** A reforge loaded from `reforges/<id>.yml`. */
interface Reforge {
    /** The id, from the file name. */
    val id: String

    /** The `name`, with colour codes. */
    val name: String

    /** The `description`: the lore added to reforged items, unformatted. */
    val description: List<String>

    /** The `targets`: the items the reforge can be applied to. */
    val targets: List<ReforgeTarget>

    /** `stone.enabled`: the reforge is only applied with its reforge stone, never at random. */
    val requiresStone: Boolean

    /** The `stone` section. */
    val stone: ReforgeStone
}
