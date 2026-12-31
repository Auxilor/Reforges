package wiki.ecohub.reforges.reforges.service

import wiki.ecohub.reforges.api.reforge.Reforge as ApiReforge
import wiki.ecohub.reforges.core.registry.ConfigDrivenRegistry

/** The loaded reforges. */
class ReforgeService(
    private val registry: ConfigDrivenRegistry<Reforge>
) {
    fun all(): Collection<Reforge> = registry.all()

    fun find(id: String?): Reforge? = registry.find(id)

    /** The loaded reforge with the id of [reforge], which may be one from before a reload. */
    fun loaded(reforge: ApiReforge): Reforge? = find(reforge.id)
}
