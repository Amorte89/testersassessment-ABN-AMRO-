package com.abnamro.apps.referenceandroid

import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.abnamro.apps.referenceandroid.data.TestStrings
import com.abnamro.apps.referenceandroid.rules.AnimationsDisabledRule
import com.abnamro.apps.referenceandroid.screens.MainScreen
import com.abnamro.apps.referenceandroid.utils.DeviceActions
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    // Named so rotation tests can call activityRule.scenario.onActivity { }.
    private val activityRule = ActivityScenarioRule(MainActivity::class.java)

    // AnimationsDisabledRule must be the outer rule so animations are
    // off before the activity is created.
    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(AnimationsDisabledRule())
        .around(activityRule)

    // Resets device orientation to portrait after every test so a rotation
    // in one test does not affect the starting state of the next test.
    @After
    fun resetOrientation() {
        DeviceActions.rotateToPortrait(activityRule.scenario)
    }

    // ── App Launch ────────────────────────────────────────────────────────────

    /**
     * Verifies that the toolbar is rendered on screen when the app starts.
     * Fails if the toolbar is missing from the layout or has visibility GONE/INVISIBLE.
     */
    @Test
    fun appLaunch_toolbarIsVisible() {
        MainScreen.assertToolbarIsDisplayed()
    }

    /**
     * Verifies that the toolbar displays the correct application title "ReferenceAndroid".
     * Fails if the title string resource was changed or the wrong resource was used.
     */
    @Test
    fun appLaunch_toolbarShowsCorrectTitle() {
        MainScreen.assertAppTitleIsDisplayed()
    }

    /**
     * Verifies that the "Hello World!" text from MainActivityFragment is visible
     * after the activity and its embedded fragment have fully loaded.
     * Fails if the fragment is not attached or the text view is not displayed.
     */
    @Test
    fun appLaunch_helloWorldTextIsDisplayed() {
        MainScreen.assertHelloWorldIsDisplayed()
    }

    /**
     * Verifies that the floating action button (FAB) is visible on screen at launch.
     * Fails if the FAB is missing from the layout or its visibility is not VISIBLE.
     */
    @Test
    fun appLaunch_fabIsVisible() {
        MainScreen.assertFabIsDisplayed()
    }

    // ── Options Menu ──────────────────────────────────────────────────────────

    /**
     * Verifies that tapping the overflow menu (⋮) reveals a "Settings" menu item
     * with the correct label text.
     * Fails if the menu does not open, the item is absent, or the label text differs.
     */
    @Test
    fun optionsMenu_settingsItemIsDisplayedWithCorrectText() {
        MainScreen
            .openOptionsMenu()
            .assertSettingsMenuItemIsDisplayed()
    }

    // ── FAB Interaction ───────────────────────────────────────────────────────

    /**
     * Verifies that tapping the FAB triggers a Snackbar displaying the expected message.
     * Fails if the Snackbar does not appear or its text does not match TestStrings.FAB_SNACKBAR_MESSAGE.
     */
    @Test
    fun fabClick_snackbarHasCorrectMessage() {
        MainScreen
            .clickFab()
            .assertSnackbarMessage(TestStrings.FAB_SNACKBAR_MESSAGE)
    }

    // ── Screen Rotation ───────────────────────────────────────────────────────

    /**
     * Verifies that the "Hello World!" text is still visible after the device
     * is rotated to landscape. The rotation causes the Activity to be recreated;
     * this test catches any state loss or layout issue during that lifecycle event.
     */
    @Test
    fun screenRotation_helloWorldTextRemainsVisible() {
        DeviceActions.rotateToLandscape(activityRule.scenario)

        MainScreen.assertHelloWorldIsDisplayed()
    }

    /**
     * Verifies that the FAB is still rendered after rotating to landscape.
     * Fails if the FAB is hidden or removed by the landscape layout configuration.
     */
    @Test
    fun screenRotation_fabRemainsVisible() {
        DeviceActions.rotateToLandscape(activityRule.scenario)

        MainScreen.assertFabIsDisplayed()
    }

    /**
     * Verifies that the FAB is both enabled and fully functional in landscape orientation.
     * First checks the clickable flag, then performs an actual tap and confirms
     * the Snackbar appears with the correct message.
     * Fails if the FAB is disabled, not clickable, or the Snackbar message is wrong.
     */
    @Test
    fun screenRotation_fabIsClickable() {
        DeviceActions.rotateToLandscape(activityRule.scenario)

        MainScreen
            .assertFabIsClickable()
            .clickFab()
            .assertSnackbarMessage(TestStrings.FAB_SNACKBAR_MESSAGE)
    }
}
