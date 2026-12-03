package com.willfp.reforges.reforges

import com.willfp.reforges.plugin
import wiki.ecohub.core.platform.PermissionMultipliers

/**
 * The reforge price multipliers players get from permissions, set in `price-multipliers` in
 * config.yml.
 */
val reforgePriceMultipliers by lazy {
    PermissionMultipliers({ plugin.configYml.getSubsections("price-multipliers") }) { multiplier ->
        "Gives a ${multiplier}x price multiplier when reforging"
    }
}
