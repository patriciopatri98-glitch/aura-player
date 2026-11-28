package com.auraplayer.presentation.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.auraplayer.presentation.ui.main.MainActivity
import com.auraplayer.presentation.ui.theme.AuraPlayerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : ComponentActivity() {

    private val viewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen
        val splashScreen = SplashScreen.installSplashScreen(this)
        splashScreen.setKeepOnScreenCondition { viewModel.isReady.value.not() }

        super.onCreate(savedInstanceState)

        // Initialize theme, permissions check, etc.
        lifecycleScope.launch {
            // Simulate initialization work
            delay(800)
            viewModel.markReady()
        }

        // Navigate to main when ready
        viewModel.isReady.observe(this) { ready ->
            if (ready) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }
}

// =============================================================================
// Splash ViewModel
// =============================================================================
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.mutableStateOf

class SplashViewModel : ViewModel() {
    val isReady = mutableStateOf(false)

    fun markReady() {
        isReady.value = true
    }
}