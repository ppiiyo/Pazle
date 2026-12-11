package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `main activity launches and navigates across zen blitz levels daily and collection`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("puzzle_board").assertExists()
    composeTestRule.onNodeWithTag("hold_pocket_slot").assertExists()
    composeTestRule.onNodeWithTag("tray_slot_0").assertExists()

    // Switch to Blitz Time Rush
    composeTestRule.onNodeWithTag("mode_pill_blitz").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("blitz_timer_text").assertExists()

    // Switch back to Zen
    composeTestRule.onNodeWithTag("mode_pill_zen").performClick()
    composeTestRule.waitForIdle()

    // Navigate to Campaign Levels & open Level 1
    composeTestRule.onNodeWithTag("nav_levels").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("level_card_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("level_back_button").assertExists()
    composeTestRule.onNodeWithTag("puzzle_board").assertExists()
    composeTestRule.onNodeWithTag("level_back_button").performClick()
    composeTestRule.waitForIdle()

    // Navigate to Daily
    composeTestRule.onNodeWithTag("nav_daily").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("puzzle_board").assertExists()

    // Navigate to Collection
    composeTestRule.onNodeWithTag("nav_collection").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("theme_card_classic_ivory").assertExists()

    // Open Settings sheet
    composeTestRule.onNodeWithTag("nav_play").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("game_settings_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_sound_switch").assertExists()
    composeTestRule.onNodeWithTag("settings_close_button").performClick()
    composeTestRule.waitForIdle()
  }
}
