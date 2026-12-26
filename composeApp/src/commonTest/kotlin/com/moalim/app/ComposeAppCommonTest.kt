package com.moalim.app

import com.moalim.app.data.repository.GreetingRepository
import com.moalim.app.ui.screens.HomeViewModel
import kotlin.test.Test
import kotlin.test.assertEquals

class ComposeAppCommonTest {

    private class FakeGreetingRepository : GreetingRepository {
        override fun getPlatformName(): String = "TestPlatform"
        override fun getWelcomeMessage(): String = "Welcome from TestPlatform"
    }

    @Test
    fun homeViewModelInitializesAndIncrementsCounter() {
        val viewModel = HomeViewModel(FakeGreetingRepository())

        assertEquals("TestPlatform", viewModel.uiState.value.platformName)
        assertEquals("Welcome from TestPlatform", viewModel.uiState.value.greeting)
        assertEquals(0, viewModel.uiState.value.counter)

        viewModel.incrementCounter()
        assertEquals(1, viewModel.uiState.value.counter)
    }
}
