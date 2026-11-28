package com.auraplayer.presentation.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.setDecorFitsSystemWindows
import androidx.lifecycle.lifecycleScope
import com.auraplayer.presentation.navigation.AppNavHost
import com.auraplayer.presentation.ui.theme.AuraPlayerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            AuraPlayerTheme {
                AppNavHost()
            }
        }

        // Request permissions on first launch
        lifecycleScope.launch {
            viewModel.requestPermissionsIfNeeded()
        }
    }
}

// =============================================================================
// Main ViewModel
// =============================================================================
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auraplayer.domain.usecase.RequestPermissionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val requestPermissionsUseCase: RequestPermissionsUseCase
) : ViewModel() {

    fun requestPermissionsIfNeeded() {
        viewModelScope.launch {
            requestPermissionsUseCase()
        }
    }
}