package com.marchcode.evaluateuitest.pages

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withSpinnerText
import androidx.test.espresso.matcher.ViewMatchers.withText
import com.marchcode.evaluateuitest.R
import com.marchcode.evaluateuitest.ui.form.TaskFormActivity
import com.marchcode.evaluateuitest.utils.CustomMatchers.hasNoTextInputLayoutError
import com.marchcode.evaluateuitest.utils.CustomMatchers.hasTextInputLayoutError
import com.marchcode.evaluateuitest.utils.EspressoTestUtils.waitUntilDisplayed
import com.marchcode.evaluateuitest.utils.EspressoTestUtils.waitUntilTextDisplayed

class TaskFormPage : BasePage<TaskFormPage>() {

    companion object {
        fun launchAddMode(): ActivityScenario<TaskFormActivity> =
            ActivityScenario.launch(TaskFormActivity::class.java)

        fun launchEditMode(taskId: String): ActivityScenario<TaskFormActivity> {
            val intent = Intent(
                ApplicationProvider.getApplicationContext(),
                TaskFormActivity::class.java
            ).putExtra(TaskFormActivity.EXTRA_TASK_ID, taskId)
            return ActivityScenario.launch(intent)
        }
    }

    fun waitUntilReady() = apply {
        waitUntilDisplayed(R.id.edit_text_title)
    }

    fun assertAllFieldsDisplayed() = apply {
        view(R.id.edit_text_title).check(matches(isDisplayed()))
        view(R.id.edit_text_description).check(matches(isDisplayed()))
        view(R.id.spinner_category).check(matches(isDisplayed()))
        view(R.id.spinner_priority).check(matches(isDisplayed()))
        view(R.id.edit_text_due_date).check(matches(isDisplayed()))
        view(R.id.button_save).check(matches(isDisplayed()))
    }

    fun typeTitle(text: String) = apply {
        view(R.id.edit_text_title).perform(typeText(text), closeSoftKeyboard())
    }

    fun setTitle(text: String) = apply {
        view(R.id.edit_text_title).perform(replaceText(text), closeSoftKeyboard())
    }

    fun clearTitle() = apply {
        view(R.id.edit_text_title).perform(replaceText(""), closeSoftKeyboard())
    }

    fun typeDescription(text: String) = apply {
        view(R.id.edit_text_description).perform(typeText(text), closeSoftKeyboard())
    }

    fun setDescription(text: String) = apply {
        view(R.id.edit_text_description).perform(replaceText(text), closeSoftKeyboard())
    }

    fun clearDescription() = apply {
        view(R.id.edit_text_description).perform(replaceText(""), closeSoftKeyboard())
    }

    fun selectCategory(option: String) = apply {
        view(R.id.spinner_category).perform(click())
        onView(withText(option)).inRoot(isPlatformPopup()).perform(click())
    }

    fun selectPriority(option: String) = apply {
        view(R.id.spinner_priority).perform(click())
        onView(withText(option)).inRoot(isPlatformPopup()).perform(click())
    }

    fun assertCategorySelected(option: String) = apply {
        view(R.id.spinner_category).check(matches(withSpinnerText(option)))
    }

    fun assertPrioritySelected(option: String) = apply {
        view(R.id.spinner_priority).check(matches(withSpinnerText(option)))
    }

    fun setDueDateText(raw: String) = apply {
        view(R.id.edit_text_due_date).perform(replaceText(raw), closeSoftKeyboard())
    }

    fun clickClearDate() = apply {
        view(R.id.button_clear_date).perform(click())
    }

    fun assertDueDateEmpty() = apply {
        view(R.id.edit_text_due_date).check(matches(withText("")))
    }

    fun clickSave() = apply {
        view(R.id.button_save).perform(click())
    }

    fun assertTitleError(message: String) = apply {
        view(R.id.text_input_layout_title).check(matches(hasTextInputLayoutError(message)))
    }

    fun assertNoTitleError() = apply {
        view(R.id.text_input_layout_title).check(matches(hasNoTextInputLayoutError()))
    }

    fun assertDescriptionError(message: String) = apply {
        view(R.id.text_input_layout_description).check(matches(hasTextInputLayoutError(message)))
    }

    fun assertNoDescriptionError() = apply {
        view(R.id.text_input_layout_description).check(matches(hasNoTextInputLayoutError()))
    }

    fun assertSaveButtonText(text: String) = apply {
        view(R.id.button_save).check(matches(withText(text)))
    }

    fun assertPreloadedTitle(title: String) = apply {
        waitUntilTextDisplayed(title)
        view(R.id.edit_text_title).check(matches(withText(title)))
    }
}
