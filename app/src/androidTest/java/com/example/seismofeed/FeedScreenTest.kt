package com.example.seismofeed

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.seismofeed.domain.RefreshResult
import com.example.seismofeed.ui.FeedEvent
import com.example.seismofeed.ui.FeedScreen
import com.example.seismofeed.ui.FeedUiState
import com.example.seismofeed.ui.theme.SeismoFeedTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun displaysLoadingEmptyAndErrorStatesAndDispatchesRefreshEvents() {
        var state by mutableStateOf(FeedUiState())
        val events = mutableListOf<FeedEvent>()

        compose.setContent {
            SeismoFeedTheme {
                FeedScreen(state = state, onEvent = { events.add(it) }, onOpen = {})
            }
        }

        compose.onNodeWithContentDescription(text(R.string.loading)).assertIsDisplayed()
        compose.runOnIdle { state = FeedUiState(loading = false) }
        compose.onNodeWithText(text(R.string.empty_feed)).assertIsDisplayed()
        compose.onRoot().performTouchInput {
            swipeDown(startY = height * 0.42f, endY = height * 0.84f)
        }
        compose.runOnIdle { state = FeedUiState(loading = false, strongOnly = true) }
        compose.onNodeWithText(text(R.string.empty_filter)).assertIsDisplayed()
        compose.runOnIdle { state = FeedUiState(loading = false, error = RefreshResult.Failure.Network) }
        compose.onNodeWithText(text(R.string.error_network)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.retry)).performClick()
        compose.runOnIdle {
            assertEquals(listOf(FeedEvent.Refresh, FeedEvent.Refresh), events)
        }
    }

    private fun text(id: Int) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
