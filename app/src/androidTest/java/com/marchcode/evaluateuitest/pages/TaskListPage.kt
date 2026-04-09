package com.marchcode.evaluateuitest.pages

import android.view.KeyEvent
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.pressKey
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import com.marchcode.evaluateuitest.R
import com.marchcode.evaluateuitest.utils.EspressoTestUtils.waitUntilDisplayed
import com.marchcode.evaluateuitest.utils.EspressoTestUtils.waitUntilTextDisplayed
import org.hamcrest.Matcher
import org.hamcrest.Matchers.any

class TaskListPage : BasePage<TaskListPage>() {

    fun waitUntilReady() = apply {
        waitUntilDisplayed(R.id.fab_add_task)
    }

    fun assertRecyclerDisplayed() = apply {
        view(R.id.recycler_view_tasks).check(matches(isDisplayed()))
    }

    fun assertTaskVisible(title: String) = apply {
        onView(withText(title)).check(matches(isDisplayed()))
    }

    fun waitUntilTaskVisible(title: String) = apply {
        waitUntilTextDisplayed(title)
    }

    fun waitUntilTaskGone(title: String, timeoutMs: Long = 5_000L) = apply {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            try {
                onView(withText(title)).check(doesNotExist())
                return@apply
            } catch (e: Throwable) {
                Thread.sleep(50)
            }
        }
        onView(withText(title)).check(doesNotExist())
    }

    fun assertTaskNotPresent(title: String) = apply {
        onView(withText(title)).check(doesNotExist())
    }

    fun assertEmptyState(message: String = "No Tasks Found") = apply {
        waitUntilDisplayed(R.id.layout_empty)
        onView(withText(message)).check(matches(isDisplayed()))
    }

    fun search(query: String) = apply {
        onView(withId(androidx.appcompat.R.id.search_src_text)).perform(replaceText(""))
        onView(withId(androidx.appcompat.R.id.search_src_text))
            .perform(typeText(query), pressKey(KeyEvent.KEYCODE_ENTER), closeSoftKeyboard())
    }

    fun clearSearch() = apply {
        view(R.id.button_clear_search).perform(click())
    }

    fun clickAddTaskFab() = apply {
        waitUntilDisplayed(R.id.fab_add_task)
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        view(R.id.fab_add_task).perform(click())
    }

    fun openTaskAt(position: Int) = apply {
        view(R.id.recycler_view_tasks).perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(position, click())
        )
    }

    fun toggleCompleteAt(position: Int) = apply {
        view(R.id.recycler_view_tasks).perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                position,
                clickChildViewWithId(R.id.checkbox_task_complete)
            )
        )
        waitUntilDisplayed(R.id.recycler_view_tasks)
    }

    fun openDetailsByTitle(title: String) = apply {
        view(R.id.recycler_view_tasks).perform(
            RecyclerViewActions.actionOnItem<RecyclerView.ViewHolder>(
                hasDescendant(withText(title)),
                clickChildViewWithId(R.id.button_task_details)
            )
        )
    }

    /**
     * El cambio proviene de debounce(300) + DiffUtil async, por lo que
     * Espresso no sincroniza nada: reintentamos hasta ver el item.
     */
    fun scrollUntilTaskVisible(title: String, timeoutMs: Long = 5_000L) = apply {
        // Solo reintentamos scrollTo: no usamos onView(withText(title)) porque
        // el SearchView puede contener el mismo texto y dispara Ambiguous.
        val deadline = System.currentTimeMillis() + timeoutMs
        var lastError: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                view(R.id.recycler_view_tasks).perform(
                    RecyclerViewActions.scrollTo<RecyclerView.ViewHolder>(
                        hasDescendant(withText(title))
                    )
                )
                return@apply
            } catch (e: Throwable) {
                lastError = e
                Thread.sleep(50)
            }
        }
        throw AssertionError("Task '$title' no apareció en la lista tras ${timeoutMs}ms", lastError)
    }

    private fun clickChildViewWithId(id: Int): ViewAction = object : ViewAction {
        override fun getConstraints(): Matcher<View> = any(View::class.java)
        override fun getDescription(): String = "click child $id"
        override fun perform(uiController: UiController, view: View) {
            view.findViewById<View>(id)?.performClick()
        }
    }
}
