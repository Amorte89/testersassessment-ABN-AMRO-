package com.abnamro.apps.referenceandroid.rules

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

/**
 * JUnit rule that disables window, transition, and animator duration scales
 * before each test and restores them after. Runs via UiAutomation shell so no
 * extra manifest permission is needed.
 * Without this rule Espresso cannot synchronize with animated views (e.g.
 * Snackbar) when the device has animations enabled in Developer Options.
 */
class AnimationsDisabledRule : TestRule {

    override fun apply(base: Statement, description: Description): Statement {
        return object : Statement() {
            override fun evaluate() {
                setAnimationScale(0f)
                try {
                    base.evaluate()
                } finally {
                    setAnimationScale(1f)
                }
            }
        }
    }

    private fun setAnimationScale(scale: Float) {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        listOf(
            "settings put global window_animation_scale $scale",
            "settings put global transition_animation_scale $scale",
            "settings put global animator_duration_scale $scale"
        ).forEach { command ->
            automation.executeShellCommand(command).close()
        }
    }
}
