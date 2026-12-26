package wiki.ecohub.reforges.reforging.model

import java.util.Locale
import kotlin.math.pow

/** The price multiplier for an item reforged [timesReforged] times before: `costExponent ^ times * permission`. */
fun priceMultiplier(costExponent: Double, timesReforged: Int, permissionMultiplier: Double): Double =
    costExponent.pow(timesReforged.toDouble()) * permissionMultiplier

/** [value] rounded to [decimals] places. */
fun roundTo(value: Double, decimals: Int): Double = "%.${decimals}f".format(Locale.ROOT, value).toDouble()
