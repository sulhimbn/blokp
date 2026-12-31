import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.example.iurankomplek.MainActivity
import com.example.iurankomplek.R
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end smoke test against the local mock API (see mock-api/ and the
 * `api-mock` host entry in the emulator's /etc/hosts).
 *
 * The app's debug build points at http://api-mock:5000, which the test
 * environment maps to the host running the mock API.
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class MainActivityEspressoTest {

    private fun launchAndWaitForUsers(): ActivityScenario<MainActivity> {
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        // The user list is loaded asynchronously from the mock API; allow the
        // request/parse/adapt cycle to complete before asserting on UI.
        Thread.sleep(4_000)
        onView(withId(R.id.rv_users)).check(matches(isDisplayed()))
        onView(withText("John")).check(matches(isDisplayed()))
        onView(withText("Doe")).check(matches(isDisplayed()))
        return scenario
    }

    @Test
    fun mainActivity_shouldDisplayLoadedUsers() {
        launchAndWaitForUsers().close()
    }

    @Test
    fun mainActivity_recyclerView_canScrollThroughLoadedUsers() {
        val scenario = launchAndWaitForUsers()
        onView(withId(R.id.rv_users))
            .perform(RecyclerViewActions.scrollToPosition<androidx.recyclerview.widget.RecyclerView.ViewHolder>(1))
        scenario.close()
    }
}