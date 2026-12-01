@file:JvmName("GlobalBadges")

package org.wolfies.globalbadges

import app.valenced.bridge.asDelegate
import app.valenced.plugins.plugin
import app.valenced.xposed.api.registerNativeMethod

/** Makes stills of animated badges, so profiles can show them without playing every frame. */
@Suppress("UNUSED")
val globalBadges = plugin {
    var stills: Stills? = null

    start {
        stills = Stills()

        registerNativeMethod("wolfie.global-badges.cached") { args ->
            val url by args.asDelegate().string()
            stills?.cached(url)
        }

        registerNativeMethod("wolfie.global-badges.still") { args ->
            val url by args.asDelegate().string()
            stills?.still(url)
        }
    }

    stop {
        stills = null
    }
}
