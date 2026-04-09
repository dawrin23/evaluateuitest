package com.marchcode.evaluateuitest.ui.list

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.marchcode.evaluateuitest.pages.TaskListPage
import com.marchcode.evaluateuitest.ui.detail.TaskDetailActivity
import com.marchcode.evaluateuitest.ui.form.TaskFormActivity
import com.marchcode.evaluateuitest.utils.resetFakeData
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TaskListActivityTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    private lateinit var scenario: ActivityScenario<TaskListActivity>
    private lateinit var page: TaskListPage

    @Before
    fun setUp() {
        hiltRule.inject()
        Intents.init()
        resetFakeData()
        scenario = ActivityScenario.launch(TaskListActivity::class.java)
        page = TaskListPage().waitUntilReady()
    }

    @After
    fun tearDown() {
        Intents.release()
        scenario.close()
    }

    @Test
    fun taskList_displaysRecyclerView() {
        page.assertRecyclerDisplayed()
    }

    @Test
    fun taskList_displaysSampleTasks() {
        page.assertTaskVisible("Complete Project Proposal")
            .assertTaskVisible("Buy Groceries")
    }

    @Test
    fun search_whenQueryMatches_filtersTasks() {
        page.search("Groceries")
            .assertTaskVisible("Buy Groceries")
            .assertTaskNotPresent("Fix Production Bug")
    }

    @Test
    fun search_isCaseInsensitive() {
        page.search("groceries")
            .assertTaskVisible("Buy Groceries")
    }

    @Test
    fun search_whenNoMatch_showsEmptyState() {
        page.search("zzzzzz-not-a-real-task")
            .assertEmptyState()
    }

    @Test
    fun clearSearchButton_restoresFullList() {
        page.search("Groceries")
            .clearSearch()
            .scrollUntilTaskVisible("Complete Project Proposal")
            .scrollUntilTaskVisible("Fix Production Bug")
    }

    @Test
    fun fab_whenClicked_navigatesToAddTaskScreen() {
        page.clickAddTaskFab()
        retryIntended { intended(hasComponent(TaskFormActivity::class.java.name)) }
    }

    @Test
    fun clickingTaskItem_navigatesToDetailScreen() {
        page.openTaskAt(0)
        retryIntended { intended(hasComponent(TaskDetailActivity::class.java.name)) }
        intended(hasExtra(TaskDetailActivity.EXTRA_TASK_ID, "1"))
    }

    private fun retryIntended(timeoutMs: Long = 3_000L, block: () -> Unit) {
        val deadline = System.currentTimeMillis() + timeoutMs
        var last: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                androidx.test.espresso.Espresso.onIdle()
                block()
                return
            } catch (e: Throwable) {
                last = e
                Thread.sleep(50)
            }
        }
        throw AssertionError("Intent esperado no llego tras ${timeoutMs}ms", last)
    }

    @Test
    fun togglingCheckbox_marksTaskComplete() {
        page.toggleCompleteAt(0)
            .assertTaskVisible("Complete Project Proposal")
    }
}
