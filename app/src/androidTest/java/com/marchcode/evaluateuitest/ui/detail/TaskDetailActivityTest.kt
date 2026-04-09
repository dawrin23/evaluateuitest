package com.marchcode.evaluateuitest.ui.detail

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.marchcode.evaluateuitest.pages.TaskDetailPage
import com.marchcode.evaluateuitest.ui.form.TaskFormActivity
import com.marchcode.evaluateuitest.utils.resetFakeData
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.hamcrest.Matchers.allOf
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TaskDetailActivityTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    private lateinit var scenario: ActivityScenario<TaskDetailActivity>
    private lateinit var page: TaskDetailPage

    @Before
    fun setUp() {
        hiltRule.inject()
        Intents.init()
        resetFakeData()
        scenario = TaskDetailPage.launch(taskId = "1")
        page = TaskDetailPage().waitUntilReady()
    }

    @After
    fun tearDown() {
        Intents.release()
        scenario.close()
    }

    @Test
    fun detail_displaysTaskTitleAndDescription() {
        page.assertTitle("Complete Project Proposal")
            .assertDescription("Finish the Q2 project proposal document and submit to management for review")
    }

    @Test
    fun detail_displaysCategoryAndPriority() {
        page.assertCategory("Work")
            .assertPriority("High")
    }

    @Test
    fun detail_displaysPendingStatus_whenTaskNotCompleted() {
        page.assertStatus("Pending")
    }

    @Test
    fun detail_displaysCompletedStatus_whenTaskIsCompleted() {
        scenario.close()
        scenario = TaskDetailPage.launch(taskId = "3")
        TaskDetailPage().waitUntilReady()
            .assertStatus("Completed ✓")
    }

    @Test
    fun detail_displaysDueDate_whenPresent() {
        page.assertDueDate("2026-04-15")
    }

    @Test
    fun favoriteButton_whenClicked_togglesStatus() {
        page.assertFavoriteButtonDisplayed()
            .clickFavorite()
            .assertStillOnDetail()
    }

    @Test
    fun editButton_whenClicked_navigatesToFormWithTaskId() {
        page.clickEdit()
        // filtramos por componente y el extra porque el detalle tambien lleva el extra
        intended(
            allOf(
                hasComponent(TaskFormActivity::class.java.name),
                hasExtra(TaskFormActivity.EXTRA_TASK_ID, "1")
            )
        )
    }

    @Test
    fun deleteButton_whenClicked_showsConfirmationDialog() {
        page.openDeleteDialog()
            .assertDeleteDialogShown()
    }

    @Test
    fun deleteDialog_cancelButton_keepsTaskAndClosesDialog() {
        page.openDeleteDialog()
            .cancelDelete()
            .assertDialogClosed()
            .assertStillOnDetail()
    }

    @Test
    fun deleteDialog_confirmButton_finishesActivity() {
        page.openDeleteDialog()
            .confirmDelete()
        waitForScenarioDestroyed()
        assert(scenario.state == Lifecycle.State.DESTROYED) {
            "Detail no llego a DESTROYED tras confirmar delete; estado=${scenario.state}"
        }
    }

    private fun waitForScenarioDestroyed(timeoutMs: Long = 5_000L) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline &&
            scenario.state != Lifecycle.State.DESTROYED
        ) {
            Thread.sleep(50)
        }
    }
}
