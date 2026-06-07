package com.abnamro.apps.referenceandroid.utils

import android.os.SystemClock
import android.view.View
import androidx.test.espresso.PerformException
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.util.HumanReadables
import androidx.test.espresso.util.TreeIterables
import org.hamcrest.Matcher
import java.util.concurrent.TimeoutException

object WaitActions {

    /**
     * Polls the view hierarchy every 100 ms until [viewMatcher] is found or
     * [timeout] ms elapse. Uses [UiController.loopMainThreadForAtLeast] so
     * Espresso's idle drain does not fire transient-view dismiss timers
     * (e.g. Snackbar) before the assertion runs.
     *
     * Usage: onView(isRoot()).perform(WaitActions.waitForView(withText("...")))
     */
    fun waitForView(viewMatcher: Matcher<View>, timeout: Long = 3000L): ViewAction {
        return object : ViewAction {
            override fun getConstraints(): Matcher<View> = isRoot()
            override fun getDescription(): String = "Wait for view: $viewMatcher"

            override fun perform(uiController: UiController, root: View) {
                val deadline = SystemClock.uptimeMillis() + timeout
                do {
                    for (child in TreeIterables.breadthFirstViewTraversal(root)) {
                        if (viewMatcher.matches(child)) return
                    }
                    uiController.loopMainThreadForAtLeast(100)
                } while (SystemClock.uptimeMillis() < deadline)

                throw PerformException.Builder()
                    .withActionDescription(description)
                    .withViewDescription(HumanReadables.describe(root))
                    .withCause(TimeoutException("Timed out waiting for: $viewMatcher"))
                    .build()
            }
        }
    }
}
