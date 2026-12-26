package wiki.ecohub.reforges

import wiki.ecohub.reforges.reforging.model.priceMultiplier
import wiki.ecohub.reforges.reforging.model.roundTo
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PriceScalingTest {
    @Test
    fun `first reforge is base price`() {
        assertEquals(1.0, priceMultiplier(costExponent = 1.15, timesReforged = 0, permissionMultiplier = 1.0))
    }

    @Test
    fun `exponent grows per reforge`() {
        assertEquals(
            1.15 * 1.15,
            priceMultiplier(costExponent = 1.15, timesReforged = 2, permissionMultiplier = 1.0),
            DELTA
        )
    }

    @Test
    fun `permission scales the price`() {
        assertEquals(
            1.5 * 0.8,
            priceMultiplier(costExponent = 1.5, timesReforged = 1, permissionMultiplier = 0.8),
            DELTA
        )
    }

    @Test
    fun `round to two places`() {
        assertEquals(1.24, roundTo(1.2351, decimals = 2))
        assertEquals(7500.0, roundTo(7500.0, decimals = 2))
    }
}

private const val DELTA = 1e-9
