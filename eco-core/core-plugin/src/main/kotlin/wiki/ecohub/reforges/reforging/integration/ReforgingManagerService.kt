package wiki.ecohub.reforges.reforging.integration

import wiki.ecohub.reforges.api.reforge.Reforge as ApiReforge
import wiki.ecohub.reforges.api.reforging.ReforgingManager
import wiki.ecohub.reforges.reforges.service.Reforge
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.reforges.service.ReforgeService
import wiki.ecohub.reforges.reforging.service.ReforgingService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Reforging items, for the API. */
class ReforgingManagerService(
    private val reforges: ReforgeService,
    private val itemStore: ReforgeItemStore,
    private val reforging: ReforgingService,
    private val settings: ReforgingSettings
) : ReforgingManager {
    override fun canApply(itemStack: ItemStack, reforge: ApiReforge): Boolean =
        reforges.loaded(reforge)?.canBeAppliedTo(itemStack) == true

    override fun getRandomReforge(itemStack: ItemStack): Reforge? = reforging.randomReforgeFor(itemStack)

    override fun applyReforge(player: Player, itemStack: ItemStack, reforge: ApiReforge): Boolean =
        reforges.loaded(reforge)?.let { reforging.apply(player, itemStack, it) } == true

    override fun applyRandomReforge(player: Player, itemStack: ItemStack): Reforge? =
        reforging.randomReforgeFor(itemStack, player)?.takeIf { reforging.apply(player, itemStack, it) }

    override fun removeReforge(player: Player, itemStack: ItemStack): Boolean = reforging.remove(player, itemStack)

    override fun getPriceMultiplier(player: Player, itemStack: ItemStack): Double =
        settings.priceMultiplier(player, settings.costExponent, itemStore.timesReforged(itemStack))
}
