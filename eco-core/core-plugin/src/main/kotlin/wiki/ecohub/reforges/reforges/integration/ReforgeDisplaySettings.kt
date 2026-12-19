package wiki.ecohub.reforges.reforges.integration

import wiki.ecohub.core.plugin.EcoPlugin

/** The config.yml `reforge` values that change how reforged items and stones look. */
class ReforgeDisplaySettings(private val plugin: EcoPlugin) {
    /** `reforge.show-reforgable`: tell players an item can be reforged. */
    val showReforgable: Boolean
        get() = plugin.configYml.getBool("reforge.show-reforgable")

    /** `reforge.reforgable-suffix`, unformatted. */
    val reforgableSuffix: List<String>
        get() = plugin.configYml.getStrings("reforge.reforgable-suffix")

    /** `reforge.display-in-lore`. */
    val displayInLore: Boolean
        get() = plugin.configYml.getBool("reforge.display-in-lore")

    /** `reforge.reforged-prefix`, unformatted. */
    val reforgedPrefix: List<String>
        get() = plugin.configYml.getStrings("reforge.reforged-prefix")

    /** `reforge.display-in-name`. */
    val displayInName: Boolean
        get() = plugin.configYml.getBool("reforge.display-in-name")
}
