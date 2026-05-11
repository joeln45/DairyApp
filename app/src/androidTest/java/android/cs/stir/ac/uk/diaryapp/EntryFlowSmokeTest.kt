package android.cs.stir.ac.uk.diaryapp

import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end smoke test: launch → type → save → switch to Browse → see entry.
 *
 * NOTE: device animations must be off (Settings → Developer options).
 */
@RunWith(AndroidJUnit4::class)
class EntryFlowSmokeTest {

    @Test
    fun user_writes_entry_and_sees_it_in_the_list() {
        ActivityScenario.launch(MainActivity::class.java).use {

            // App opens on the Write tab. Type entry, save.
            val unique = "Espresso entry ${System.currentTimeMillis()}"
            onView(withId(R.id.etEntryContent))
                .perform(replaceText(unique), closeSoftKeyboard())

            onView(withId(R.id.btnSave)).perform(forgivingClick())

            // After save the activity auto-switches to Browse. Entry should appear.
            onView(withText(unique)).check(matches(isDisplayed()))
        }
    }

    private fun forgivingClick(): ViewAction = object : ViewAction {
        override fun getConstraints(): Matcher<View> = allOf(isDisplayed(), isEnabled())
        override fun getDescription(): String = "click without 90% visibility constraint"
        override fun perform(uiController: UiController, view: View) {
            view.performClick()
            uiController.loopMainThreadUntilIdle()
        }
    }
}
