package com.willfp.reforges.core.api

import com.willfp.reforges.api.ReforgesApi
import com.willfp.reforges.api.item.ReforgeItemsManager
import com.willfp.reforges.api.menu.ReforgeMenusManager
import com.willfp.reforges.api.reforge.ReforgesManager
import com.willfp.reforges.api.reforging.ReforgingManager

/** The API, as registered with the services manager. */
class ReforgesServices(
    override val reforges: ReforgesManager,
    override val items: ReforgeItemsManager,
    override val reforging: ReforgingManager,
    override val menus: ReforgeMenusManager
) : ReforgesApi
