package com.northfield.mashforge

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.mashforge.ui.MashForgeApp
import com.northfield.mashforge.ui.MashForgeViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MashForgeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            handleShortcutIntent(intent)
        }
        setContent {
            MashForgeApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshEntitlements()
    }

    private fun handleShortcutIntent(intent: Intent?) {
        val stepStr = intent?.getStringExtra("mashforge_step")
        val stepIdx = stepStr?.toIntOrNull()
        if (stepIdx != null) {
            viewModel.selectStepIndex(stepIdx)
        }
    }
}
