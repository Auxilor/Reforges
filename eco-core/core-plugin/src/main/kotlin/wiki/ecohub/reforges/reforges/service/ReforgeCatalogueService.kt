package wiki.ecohub.reforges.reforges.service

import wiki.ecohub.reforges.api.reforge.ReforgesManager
import wiki.ecohub.reforges.targets.service.Target
import wiki.ecohub.reforges.targets.service.TargetService
import org.bukkit.inventory.ItemStack

/** The loaded reforges and targets, for the API. */
class ReforgeCatalogueService(
    private val reforges: ReforgeService,
    private val targets: TargetService
) : ReforgesManager {
    override fun getReforges(): Collection<Reforge> = reforges.all()

    override fun getReforge(id: String): Reforge? = reforges.find(id)

    override fun getTargets(): Collection<Target> = targets.all()

    override fun getTarget(id: String): Target? = targets.find(id)

    override fun getTargetsOf(itemStack: ItemStack): List<Target> = targets.targetsOf(itemStack)
}
