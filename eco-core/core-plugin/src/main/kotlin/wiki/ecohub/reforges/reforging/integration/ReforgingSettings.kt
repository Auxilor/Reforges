package wiki.ecohub.reforges.reforging.integration

import wiki.ecohub.reforges.reforging.model.priceMultiplier
import org.bukkit.entity.Player
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.PermissionMultipliers
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.game.sound.PlayableSound

/** The config.yml and lang.yml values reforging reads. */
class ReforgingSettings(private val plugin: EcoPlugin) {
    /** `price-multipliers`: price multipliers players get from permissions. */
    val priceMultipliers = PermissionMultipliers(
        sections = { plugin.configYml.getSubsections("price-multipliers") },
        description = { multiplier -> "Gives a ${multiplier}x price multiplier when reforging" }
    )

    /** `reforge.price`, the price of a reforge without a stone. */
    @Volatile
    var defaultPrice: ConfiguredPrice = ConfiguredPrice.FREE
        private set

    /** `reforge.cost-exponent`. */
    val costExponent: Double
        get() = plugin.configYml.getDouble("reforge.cost-exponent")

    /** `gui.sound`, played after every reforge in the menu. */
    val reforgeSound: AbstractPlayableSound<*>?
        get() = sound("gui.sound")

    /** `gui.stone-sound`, played after a reforge with a stone. */
    val stoneSound: AbstractPlayableSound<*>?
        get() = sound("gui.stone-sound")

    /** `gui.open-sound`. */
    val openSound: AbstractPlayableSound<*>?
        get() = sound("gui.open-sound")

    /** `gui.cannot-afford-sound`. */
    val cannotAffordSound: AbstractPlayableSound<*>?
        get() = sound("gui.cannot-afford-sound")

    /** The price multiplier for [player] on an item reforged [timesReforged] times, at [costExponent]. */
    fun priceMultiplier(player: Player, costExponent: Double, timesReforged: Int): Double =
        priceMultiplier(costExponent, timesReforged, priceMultipliers.multiplierFor(player))

    fun reload() {
        priceMultipliers.reload()
        defaultPrice = ConfiguredPrice.createOrFree(plugin.configYml.getSubsection("reforge.price"))
    }

    /** The lang.yml message at [key], with the prefix. */
    fun message(key: String): String = plugin.langYml.getMessage(key)

    /** eco's `cannot-afford-price` message for [price]. */
    fun cannotAffordMessage(price: String): String = Eco.get().getEcoPlugin().langYml
        .getMessage("cannot-afford-price")
        .replace(oldValue = "%price%", newValue = price)

    private fun sound(path: String): AbstractPlayableSound<*>? =
        PlayableSound.create(plugin.configYml.getSubsection(path))
}
