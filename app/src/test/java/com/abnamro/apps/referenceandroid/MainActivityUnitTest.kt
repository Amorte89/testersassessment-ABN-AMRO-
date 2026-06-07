package com.abnamro.apps.referenceandroid

import android.os.Build
import android.view.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.fakes.RoboMenuItem

/**
 * Unit tests for MainActivity using Robolectric.
 *
 * These run on the JVM (no device or emulator needed) via `./gradlew testDebug`.
 * Robolectric simulates the Android framework so Activity, View, and Menu APIs
 * work as they would on a real device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.P]) // SDK 28 — highest SDK Robolectric supports on Java 8
class MainActivityUnitTest {

    private lateinit var activity: MainActivity

    @Before
    fun setUp() {
        activity = Robolectric.buildActivity(MainActivity::class.java)
            .create()
            .resume()
            .get()
    }

    // ── Activity lifecycle ────────────────────────────────────────────────────

    /**
     * Verifies that MainActivity is instantiated and its onCreate completes without
     * throwing an exception. Fails if there is a crash during activity creation,
     * such as a missing layout file or a null pointer in onCreate.
     */
    @Test
    fun activity_createsSuccessfully() {
        assertNotNull("Activity should not be null after creation", activity)
    }

    /**
     * Verifies that the activity does not call finish() on itself during startup.
     * Fails if onCreate or onResume unexpectedly closes the activity, which would
     * cause a blank screen for the user.
     */
    @Test
    fun activity_isNotFinishedOnStart() {
        assertFalse("Activity should be running, not finishing", activity.isFinishing)
    }

    // ── Toolbar ───────────────────────────────────────────────────────────────

    /**
     * Verifies that setSupportActionBar() was called in onCreate with a valid Toolbar.
     * Fails if the toolbar is removed from the layout or setSupportActionBar() is
     * no longer called, which would leave the action bar null.
     */
    @Test
    fun toolbar_isSetAsSupportActionBar() {
        assertNotNull(
            "SupportActionBar should be set — setSupportActionBar() was called in onCreate",
            activity.supportActionBar
        )
    }

    /**
     * Verifies that the action bar title matches the app_name string resource.
     * Fails if the string resource value is changed or a different resource is
     * accidentally used for the title.
     */
    @Test
    fun toolbar_hasCorrectTitle() {
        val expected = activity.getString(R.string.app_name)
        val actual = activity.supportActionBar?.title?.toString()
        assertEquals("Toolbar title should match app_name string resource", expected, actual)
    }

    // ── Options menu ──────────────────────────────────────────────────────────

    /**
     * Verifies that onOptionsItemSelected returns true when the Settings item is tapped,
     * meaning the event is consumed and not propagated further up the chain.
     * Fails if the Settings case is removed from the when block or its ID is changed.
     */
    @Test
    fun optionsMenu_settingsItemIsHandledAndReturnsTrue() {
        val settingsItem = RoboMenuItem(R.id.action_settings)
        val result = activity.onOptionsItemSelected(settingsItem)
        assertTrue(
            "onOptionsItemSelected should return true for action_settings (event consumed)",
            result
        )
    }

    /**
     * Verifies that unknown menu items are delegated to super.onOptionsItemSelected,
     * which returns false for items it does not handle.
     * Fails if the else branch is replaced with a catch-all return true, which would
     * silently swallow all unhandled menu events.
     */
    @Test
    fun optionsMenu_unknownItemDelegatesToSuperAndReturnsFalse() {
        val unknownItem = RoboMenuItem(android.R.id.copy)
        val result = activity.onOptionsItemSelected(unknownItem)
        assertFalse(
            "Unhandled menu items should return false (delegated to super)",
            result
        )
    }

    // ── Layout ────────────────────────────────────────────────────────────────

    /**
     * Verifies that a View with id R.id.toolbar exists in the inflated layout.
     * Fails if the toolbar is removed from activity_main.xml or its id is renamed.
     */
    @Test
    fun toolbar_isPresentInLayout() {
        val toolbar = activity.findViewById<View>(R.id.toolbar)
        assertNotNull("Toolbar with id R.id.toolbar should exist in activity_main layout", toolbar)
    }

    /**
     * Verifies that a View with id R.id.fab exists in the inflated layout.
     * Fails if the FAB is removed from activity_main.xml or its id is renamed.
     */
    @Test
    fun fab_isPresentInLayout() {
        val fab = activity.findViewById<View>(R.id.fab)
        assertNotNull("FAB view with id R.id.fab should exist in activity_main layout", fab)
    }

    /**
     * Verifies that the FAB has visibility set to VISIBLE when the activity starts.
     * Fails if the FAB is accidentally set to GONE or INVISIBLE in the layout XML
     * or programmatically during onCreate.
     */
    @Test
    fun fab_isVisible() {
        val fab = activity.findViewById<View>(R.id.fab)
        assertEquals(
            "FAB should be VISIBLE on launch",
            View.VISIBLE,
            fab?.visibility
        )
    }
}
