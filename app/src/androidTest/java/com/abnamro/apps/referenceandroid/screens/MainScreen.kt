package com.abnamro.apps.referenceandroid.screens

import android.view.View
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isClickable
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.platform.app.InstrumentationRegistry
import com.abnamro.apps.referenceandroid.R
import com.abnamro.apps.referenceandroid.data.TestStrings
import com.abnamro.apps.referenceandroid.utils.WaitActions
import org.hamcrest.Matcher

object MainScreen {


    private val toolbar get() = onView(withId(R.id.toolbar))
    private val appTitle get() = onView(withText(R.string.app_name))
    private val helloWorldText get() = onView(withText(TestStrings.HELLO_WORLD_TEXT))
    private val fab get() = onView(withId(R.id.fab))
    private val snackbarContainer get() = onView(withId(com.google.android.material.R.id.snackbar_text))
    private val settingsMenuItem get() = onView(withText(R.string.action_settings))

    // ── Actions ───────────────────────────────────────────────────────────────

    fun clickFab(): MainScreen {
        fab.perform(click())
        return this
    }

    fun openOptionsMenu(): MainScreen {
        openActionBarOverflowOrOptionsMenu(
            InstrumentationRegistry.getInstrumentation().targetContext
        )
        return this
    }

    fun clickSettings(): MainScreen {
        settingsMenuItem.perform(click())
        return this
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    fun assertToolbarIsDisplayed(): MainScreen {
        toolbar.check(matches(isDisplayed()))
        return this
    }

    fun assertAppTitleIsDisplayed(): MainScreen {
        appTitle.check(matches(isDisplayed()))
        return this
    }

    fun assertHelloWorldIsDisplayed(): MainScreen {
        helloWorldText.check(matches(isDisplayed()))
        return this
    }

    fun assertFabIsDisplayed(): MainScreen {
        fab.check(matches(isDisplayed()))
        return this
    }

    fun assertFabIsClickable(): MainScreen {
        fab.check(matches(isClickable()))
        return this
    }

    fun assertSnackbarMessage(expected: String): MainScreen {
        waitFor(withId(com.google.android.material.R.id.snackbar_text))
        snackbarContainer.check(matches(withText(expected)))
        return this
    }

    fun assertSettingsMenuItemIsDisplayed(): MainScreen {
        settingsMenuItem.check(matches(isDisplayed()))
        return this
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun waitFor(matcher: Matcher<View>) {
        onView(isRoot()).perform(WaitActions.waitForView(matcher))
    }
}
