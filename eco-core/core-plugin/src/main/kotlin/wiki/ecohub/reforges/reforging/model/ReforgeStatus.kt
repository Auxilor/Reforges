package wiki.ecohub.reforges.reforging.model

/** What the reforge menu would do with the items in it; [configKey] is its `gui` section. */
enum class ReforgeStatus(
    val configKey: String
) {
    ALLOW("allow"),
    ALLOW_STONE("allow-stone"),
    INVALID_ITEM("invalid-item"),
    NO_ITEM("no-item");

    val allowed: Boolean
        get() = this == ALLOW || this == ALLOW_STONE
}

/**
 * The menu status for an item slot that [hasItem], whose item [hasTargets], and a stone slot whose
 * stone [stoneFits] the item, or null when it holds no stone.
 */
fun reforgeStatus(hasItem: Boolean, hasTargets: Boolean, stoneFits: Boolean?): ReforgeStatus = when {
    !hasItem -> ReforgeStatus.NO_ITEM
    !hasTargets -> ReforgeStatus.INVALID_ITEM
    stoneFits == null -> ReforgeStatus.ALLOW
    stoneFits -> ReforgeStatus.ALLOW_STONE
    else -> ReforgeStatus.INVALID_ITEM
}
