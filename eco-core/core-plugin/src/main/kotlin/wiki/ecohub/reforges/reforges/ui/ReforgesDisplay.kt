package wiki.ecohub.reforges.reforges.ui

import wiki.ecohub.reforges.core.persistence.ReforgeKeys
import wiki.ecohub.reforges.reforges.integration.ReforgeDisplaySettings
import wiki.ecohub.reforges.reforges.service.Reforge
import wiki.ecohub.reforges.reforges.service.ReforgeItemStore
import wiki.ecohub.reforges.targets.service.TargetService
import net.kyori.adventure.text.Component
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.SkullMeta
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.builder.SkullUtils
import wiki.ecohub.game.item.fast
import wiki.ecohub.rules.holder.ItemProvidedHolder
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayPriority
import wiki.ecohub.ui.text.StringUtils

/** Shows reforge stones, the reforge on reforged items, and that an item can be reforged. */
@Suppress("DEPRECATION")
class ReforgesDisplay(
    plugin: EcoPlugin,
    private val itemStore: ReforgeItemStore,
    private val targets: TargetService,
    private val settings: ReforgeDisplaySettings
) : DisplayModule(plugin, DisplayPriority.HIGH) {
    override fun display(context: DisplayContext) {
        val itemStack = context.getItemStack()
        val container = itemStack.fast().persistentDataContainer
        val stone = itemStore.stoneOf(container)

        if (stone == null && targets.targetsOf(itemStack).isEmpty()) {
            return
        }

        val reforge = itemStore.reforgeOf(container)

        if (reforge == null && stone == null && showsReforgable(context)) {
            context.getLore().append(settings.reforgableSuffix.map { StringUtils.formatToRichComponent(it) })
        }

        if (stone != null) {
            displayStone(context, stone)
        }

        if (reforge != null) {
            displayReforge(context, reforge)
        }
    }

    private fun showsReforgable(context: DisplayContext): Boolean =
        settings.showReforgable && !context.getProperties().inGui

    private fun displayStone(context: DisplayContext, stone: Reforge) {
        val itemStack = context.getItemStack()
        val player = context.getPlayer()
        val meta = itemStack.itemMeta
        meta.setDisplayName(stone.stone.displayName)

        val stoneMeta = stone.stone.itemStack.itemMeta
        val texture = (stoneMeta as? SkullMeta)?.let { SkullUtils.getSkullTexture(it) }
        if (texture != null && meta is SkullMeta) {
            SkullUtils.setSkullTexture(meta, texture)
        }
        itemStack.itemMeta = meta

        val price = player?.let { stone.stone.pricing.price?.getDisplay(it) }.orEmpty()
        context.getLore().prepend(
            stone.stone.lore.map { line ->
                StringUtils.formatToRichComponent(line.replace(oldValue = "%price%", newValue = price))
            }
        )
    }

    private fun displayReforge(context: DisplayContext, reforge: Reforge) {
        val itemStack = context.getItemStack()

        if (settings.displayInLore) {
            context.getLore().append(
                settings.reforgedPrefix.map {
                    StringUtils.formatToRichComponent(it.replace(oldValue = "%reforge%", newValue = reforge.name))
                } + reforge.description.map { StringUtils.formatToRichComponent(it, context.getPlaceholderContext()) }
            )
        }

        if (settings.displayInName) {
            showNamePrefix(itemStack.fast(), reforge)
        }

        val player = context.getPlayer() ?: return
        val lines = ItemProvidedHolder(reforge.holder, itemStack).getNotMetLineComponents(player)

        if (lines.isNotEmpty()) {
            context.getLore().append(listOf(Component.empty()) + lines)
        }
    }

    private fun showNamePrefix(fastItem: FastItemStack, reforge: Reforge) {
        if (fastItem.getDisplayName().contains(reforge.name)) {
            return
        }

        val displayName = fastItem.getDisplayNameComponent()
        fastItem.persistentDataContainer.set(
            ReforgeKeys.originalName,
            PersistentDataType.STRING,
            StringUtils.componentToJson(displayName)
        )
        fastItem.setDisplayName(reforge.namePrefix.append(displayName))
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun revert(itemStack: ItemStack) {
        if (itemStore.reforgeOf(itemStack) == null || !settings.displayInName) {
            return
        }

        val originalName = itemStack.fast().persistentDataContainer
            .get(ReforgeKeys.originalName, PersistentDataType.STRING)
            ?: return

        val meta = itemStack.itemMeta
        meta.setDisplayName(null)
        itemStack.itemMeta = meta

        val fastItem = FastItemStack.wrap(itemStack)
        if (StringUtils.componentToJson(fastItem.getDisplayNameComponent()) != originalName) {
            fastItem.setDisplayName(StringUtils.jsonToComponent(originalName))
        }
        fastItem.persistentDataContainer.remove(ReforgeKeys.originalName)
    }
}
