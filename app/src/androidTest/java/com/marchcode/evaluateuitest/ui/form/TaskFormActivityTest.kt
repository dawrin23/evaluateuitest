package com.marchcode.evaluateuitest.ui.form

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.marchcode.evaluateuitest.pages.TaskFormPage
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
class TaskFormActivityTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    private lateinit var scenario: ActivityScenario<TaskFormActivity>
    private lateinit var page: TaskFormPage

    @Before
    fun setUp() {
        hiltRule.inject()
        resetFakeData()
        scenario = TaskFormPage.launchAddMode()
        page = TaskFormPage().waitUntilReady()
    }

    @After
    fun tearDown() {
        scenario.close()
    }

    @Test
    fun form_displaysAllInputFields() {
        page.assertAllFieldsDisplayed()
    }

    @Test
    fun titleField_whenEmpty_showsRequiredError() {
        // escribir y borrar para disparar onTitleChanged.
        page.typeTitle("a")
            .clearTitle()
            .assertTitleError("Title is required")
    }

    @Test
    fun titleField_whenTooShort_showsMinLengthError() {
        page.typeTitle("ab")
            .assertTitleError("Title must be at least 3 characters")
    }

    @Test
    fun titleField_whenValid_clearsError() {
        page.typeTitle("ab")
            .setTitle("Valid title")
            .assertNoTitleError()
    }

    @Test
    fun descriptionField_whenEmpty_showsRequiredError() {
        page.typeDescription("a")
            .clearDescription()
            .assertDescriptionError("Description is required")
    }

    @Test
    fun descriptionField_whenTooShort_showsMinLengthError() {
        page.typeDescription("too short")
            .assertDescriptionError("Description must be at least 10 characters")
    }

    @Test
    fun descriptionField_whenValid_clearsError() {
        page.typeDescription("short")
            .setDescription("This is a valid description")
            .assertNoDescriptionError()
    }

    @Test
    fun save_whenFormIsInvalid_showsMultipleErrors() {
        page.clickSave()
            .assertTitleError("Title is required")
            .assertDescriptionError("Description is required")
    }

    @Test
    fun categorySpinner_canSelectOption() {
        page.selectCategory("Work")
            .assertCategorySelected("Work")
    }

    @Test
    fun prioritySpinner_canSelectOption() {
        page.selectPriority("High")
            .assertPrioritySelected("High")
    }

    @Test
    fun clearDateButton_clearsDueDateField() {
        page.setDueDateText("2026-12-31")
            .clickClearDate()
            .assertDueDateEmpty()
    }

    @Test
    fun save_whenFormIsValid_finishesActivity() {
        page.setTitle("New Test Task")
            .setDescription("This is a valid description for testing")
            .clickSave()

        val deadline = System.currentTimeMillis() + 5_000L
        while (System.currentTimeMillis() < deadline &&
            scenario.state != Lifecycle.State.DESTROYED
        ) {
            Thread.sleep(50)
        }
        assert(scenario.state == Lifecycle.State.DESTROYED) {
            "scenario no llego a DESTROYED tras save; estado=${scenario.state}"
        }
    }

    @Test
    fun editMode_preloadsTaskData() {
        scenario.close()
        TaskFormPage.launchEditMode(taskId = "1").use {
            TaskFormPage().waitUntilReady()
                .assertPreloadedTitle("Complete Project Proposal")
                .assertSaveButtonText("Update")
        }
    }
}
