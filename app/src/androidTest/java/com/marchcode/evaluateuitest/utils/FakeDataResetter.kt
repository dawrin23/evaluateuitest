package com.marchcode.evaluateuitest.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.IdlingRegistry
import com.marchcode.evaluateuitest.data.source.FakeTaskDataSource
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface FakeDataEntryPoint {
    fun fakeTaskDataSource(): FakeTaskDataSource
}

fun resetFakeData() {
    fakeDataSource().reset()
}

fun registerFakeIdlingResource() {
    IdlingRegistry.getInstance().register(fakeDataSource().idlingResource)
}

fun unregisterFakeIdlingResource() {
    IdlingRegistry.getInstance().unregister(fakeDataSource().idlingResource)
}

private fun fakeDataSource(): FakeTaskDataSource {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    return EntryPointAccessors
        .fromApplication(ctx, FakeDataEntryPoint::class.java)
        .fakeTaskDataSource()
}
