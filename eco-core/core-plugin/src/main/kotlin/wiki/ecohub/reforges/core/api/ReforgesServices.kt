package wiki.ecohub.reforges.core.api

import wiki.ecohub.reforges.api.ReforgesApi
import wiki.ecohub.reforges.api.item.ReforgeItemsManager
import wiki.ecohub.reforges.api.menu.ReforgeMenusManager
import wiki.ecohub.reforges.api.reforge.ReforgesManager
import wiki.ecohub.reforges.api.reforging.ReforgingManager

/** The API, as registered with the services manager. */
class ReforgesServices(
    override val reforges: ReforgesManager,
    override val items: ReforgeItemsManager,
    override val reforging: ReforgingManager,
    override val menus: ReforgeMenusManager
) : ReforgesApi
