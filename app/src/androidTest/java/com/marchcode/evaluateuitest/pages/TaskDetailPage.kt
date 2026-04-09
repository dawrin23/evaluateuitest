package com.marchcode.evaluateuitest.pages

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import com.marchcode.evaluateuitest.R
import com.marchcode.evaluateuitest.ui.detail.TaskDetailActivity
import com.marchcode.evaluateuitest.utils.EspressoTestUtils.waitUntilDisplayed

class TaskDetailPage : BasePage<TaskDetailPage>() {

    companion object {
        fun launch(taskId: String): ActivityScenario<TaskDetailActivity> {
            val intent = Intent(
                ApplicationProvider.getApplicationContext(),
                TaskDetailActivity::class.java
            ).putExtra(TaskDetailActivity.EXTRA_TASK_ID, taskId)
            return ActivityScenario.launch(intent)
        }
    }

    fun waitUntilReady() = apply {
        waitUntilDisplayed(R.id.text_detail_title)
    }

    fun assertTitle(title: String) = apply {
        view(R.id.text_detail_title).check(matches(withText(title)))
    }

    fun assertDescription(description: String) = apply {
        view(R.id.text_detail_description).check(matches(withText(description)))
    }

    fun assertCategory(label: String) = apply {
        view(R.id.text_detail_category).check(matches(withText("Category: $label")))
    }

    fun assertPriority(label: String) = apply {
        view(R.id.text_detail_priority).check(matches(withText("Priority: $label")))
    }

    fun assertStatus(status: String) = apply {
        view(R.id.text_detail_status).check(matches(withText("Status: $status")))
    }

    fun assertDueDate(raw: String) = apply {
        view(R.id.text_detail_due_date).check(matches(withText("Due: $raw")))
    }

    fun assertFavoriteButtonDisplayed() = apply {
        view(R.id.button_toggle_favorite).check(matches(isDisplayed()))
    }

    fun clickFavorite() = apply {
        view(R.id.button_toggle_favorite).perform(click())
    }

    fun clickEdit() = apply {
        view(R.id.button_edit_task).perform(click())
    }

    fun openDeleteDialog() = apply {
        view(R.id.button_delete_task).perform(click())
    }

    fun assertDeleteDialogShown(
        title: String = "Delete Task",
        message: String = "Are you sure you want to delete this task?"
    ) = apply {
        onView(withText(title)).inRoot(isDialog()).check(matches(isDisplayed()))
        onView(withText(message)).inRoot(isDialog()).check(matches(isDisplayed()))
    }

    fun confirmDelete() = apply {
        onView(withText("Delete")).inRoot(isDialog()).perform(click())
    }

    fun cancelDelete() = apply {
        onView(withText("Cancel")).inRoot(isDialog()).perform(click())
    }

    fun assertDialogClosed(title: String = "Delete Task") = apply {
        onView(withText(title)).check(doesNotExist())
    }

    fun assertStillOnDetail() = apply {
        view(R.id.text_detail_title).check(matches(isDisplayed()))
    }
}
