package com.marchcode.evaluateuitest.utils

import android.view.View
import com.google.android.material.textfield.TextInputLayout
import org.hamcrest.Description
import org.hamcrest.TypeSafeMatcher

object CustomMatchers {

    fun hasTextInputLayoutError(expectedError: String) =
        object : TypeSafeMatcher<View>() {
            override fun describeTo(description: Description) {
                description.appendText("TextInputLayout con error: '$expectedError'")
            }

            override fun matchesSafely(item: View): Boolean {
                if (item !is TextInputLayout) return false
                val actual = item.error?.toString() ?: return false
                return actual == expectedError
            }
        }

    fun hasNoTextInputLayoutError() =
        object : TypeSafeMatcher<View>() {
            override fun describeTo(description: Description) {
                description.appendText("TextInputLayout sin error")
            }

            override fun matchesSafely(item: View): Boolean {
                if (item !is TextInputLayout) return false
                return item.error.isNullOrEmpty()
            }
        }
}
