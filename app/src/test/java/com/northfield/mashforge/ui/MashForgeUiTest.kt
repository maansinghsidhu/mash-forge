package com.northfield.mashforge.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.northfield.mashforge.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MashForgeUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartDisplaysWaterLabAndInteractiveCanvasWithoutLoginWall() {
        composeRule.onNodeWithTag("top_instrument_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("signature_water_srm_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("card_salt_additions").assertIsDisplayed()

        // Tap crisp balance chip and confirm ratio updates without crash
        composeRule.onNodeWithTag("balance_crisp").performClick()
        composeRule.onNodeWithTag("text_so4_cl_ratio").assertIsDisplayed()
    }

    @Test
    fun stepperNavigatesThroughMashBoilAndAbvAndLogsBatch() {
        composeRule.onNodeWithTag("step_tab_mash").performClick()
        composeRule.onNodeWithTag("card_strike_infusion").assertIsDisplayed()
        composeRule.onNodeWithTag("text_strike_temp").assertIsDisplayed()

        composeRule.onNodeWithTag("step_tab_boil").performClick()
        composeRule.onNodeWithTag("metric_tinseth_ibu").assertIsDisplayed()

        composeRule.onNodeWithTag("step_tab_abv").performClick()
        composeRule.onNodeWithTag("card_refractometer_lab").assertIsDisplayed()
        composeRule.onNodeWithTag("input_og_brix").performTextReplacement("14.0")
        composeRule.onNodeWithTag("input_fg_brix").performTextReplacement("6.4")
        composeRule.onNodeWithTag("text_calculated_abv").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_log_session").performClick()
        composeRule.onNodeWithTag("btn_export_csv_gravity").performClick()
        composeRule.onNodeWithTag("text_export_preview_body").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_close_export_preview").performClick()
    }

    @Test
    fun debugProPreviewUnlocksAiWaterReportScanner() {
        composeRule.onNodeWithTag("btn_open_pro").performClick()
        composeRule.onNodeWithTag("toggle_debug_pro_preview").performClick()
        composeRule.onNodeWithTag("btn_paywall_back").performClick()

        composeRule.onNodeWithTag("btn_open_ai_scanner").performClick()
        composeRule.onNodeWithTag("btn_run_sample_ai").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_extraction_result").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_apply_ai_result").performClick()
    }
}
