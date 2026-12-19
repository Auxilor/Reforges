package wiki.ecohub.reforges.targets.integration

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.StaticBaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

class TargetYml(plugin: EcoPlugin) : StaticBaseConfig("target", plugin, ConfigType.YAML)
