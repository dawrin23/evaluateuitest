package com.marchcode.evaluateuitest

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.marchcode.evaluateuitest.pages.TaskDetailPage
import com.marchcode.evaluateuitest.pages.TaskFormPage
import com.marchcode.evaluateuitest.pages.TaskListPage
import com.marchcode.evaluateuitest.ui.list.TaskListActivity
import com.marchcode.evaluateuitest.utils.registerFakeIdlingResource
import com.marchcode.evaluateuitest.utils.resetFakeData
import com.marchcode.evaluateuitest.utils.unregisterFakeIdlingResource
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class EndToEndTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    private lateinit var scenario: ActivityScenario<TaskListActivity>
    private lateinit var listPage: TaskListPage

    private val uniqueTitle = "E2E Task ${System.currentTimeMillis()}"
    private val uniqueDescription = "Created by automated end-to-end test"

    @Before
    fun setUp() {
        hiltRule.inject()
        resetFakeData()
        registerFakeIdlingResource()
        scenario = ActivityScenario.launch(TaskListActivity::class.java)
        listPage = TaskListPage().waitUntilReady()
    }

    @After
    fun tearDown() {
        unregisterFakeIdlingResource()
        scenario.close()
    }

    @Test
    fun createTask_appearsInList() {
        goCreateTask(uniqueTitle, uniqueDescription)

        listPage.scrollUntilTaskVisible(uniqueTitle)
            .assertTaskVisible(uniqueTitle)
    }

    @Test
    fun createTask_thenDelete_removesFromList() {
        goCreateTask(uniqueTitle, uniqueDescription)


        listPage.search(uniqueTitle)
            .scrollUntilTaskVisible(uniqueTitle)
            .openDetailsByTitle(uniqueTitle)

        TaskDetailPage()
            .openDeleteDialog()
            .confirmDelete()

        listPage.waitUntilReady()
            .search(uniqueTitle)
            .assertEmptyState()
    }

    @Test
    fun searchTasks_showsOnlyMatchingResults() {
        
        listPage.search("Weekend")
            .waitUntilTaskVisible("Plan Weekend Trip")
            .waitUntilTaskGone("Buy Groceries")
            .waitUntilTaskGone("Fix Production Bug")
    }

    private fun goCreateTask(title: String, description: String) {
        listPage.clickAddTaskFab()
        TaskFormPage().waitUntilReady()
            .setTitle(title)
            .setDescription(description)
            .clickSave()
    }
}
