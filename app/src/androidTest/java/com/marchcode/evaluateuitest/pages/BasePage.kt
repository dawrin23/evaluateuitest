package com.marchcode.evaluateuitest.pages

import androidx.annotation.IdRes
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.ViewInteraction
import androidx.test.espresso.matcher.ViewMatchers.withId

 //esto se usa como base, los page objects heredan de este
abstract class BasePage<T : BasePage<T>> {

    @Suppress("UNCHECKED_CAST")
    protected fun self(): T = this as T

    protected fun view(@IdRes id: Int): ViewInteraction = onView(withId(id))
}
