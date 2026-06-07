package com.abnamro.apps.referenceandroid.utils

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.test.core.app.ActivityScenario

/**
 * Device-level actions (orientation, etc.) that are not tied to any
 * specific screen and can be reused across test classes.
 */
object DeviceActions {

    fun <A : Activity> rotateToLandscape(scenario: ActivityScenario<A>) {
        scenario.onActivity { activity ->
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
    }

    fun <A : Activity> rotateToPortrait(scenario: ActivityScenario<A>) {
        scenario.onActivity { activity ->
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
}
