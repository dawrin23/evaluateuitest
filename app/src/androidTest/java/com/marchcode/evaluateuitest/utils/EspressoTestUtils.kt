package com.marchcode.evaluateuitest.utils

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText

object EspressoTestUtils {

    private const val DEFAULT_TIMEOUT_MS = 5_000L
    private const val POLL_INTERVAL_MS = 50L

    fun waitUntilDisplayed(viewId: Int, timeoutMs: Long = DEFAULT_TIMEOUT_MS) {
        waitFor(timeoutMs) { onView(withId(viewId)).check(matches(isDisplayed())) }
    }

    fun waitUntilTextDisplayed(text: String, timeoutMs: Long = DEFAULT_TIMEOUT_MS) {
        waitFor(timeoutMs) { onView(withText(text)).check(matches(isDisplayed())) }
    }

    private fun waitFor(timeoutMs: Long, condition: () -> Unit) {
        val endTime = System.currentTimeMillis() + timeoutMs
        var lastError: Throwable? = null
        while (System.currentTimeMillis() < endTime) {
            try {
                condition()
                return
            } catch (e: NoMatchingViewException) {
                lastError = e
            } catch (e: AssertionError) {
                lastError = e
            }
            Thread.sleep(POLL_INTERVAL_MS)
        }
        throw AssertionError("Condición no cumplida tras ${timeoutMs}ms", lastError)
    }
}
