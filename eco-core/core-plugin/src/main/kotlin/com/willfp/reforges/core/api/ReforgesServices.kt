package com.willfp.reforges.core.api

import com.willfp.reforges.api.ReforgesApi
import com.willfp.reforges.api.reforge.ReforgesManager

/** The API, as registered with the services manager. */
class ReforgesServices(
    override val reforges: ReforgesManager
) : ReforgesApi
