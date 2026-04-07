package com.asbcorp.breathpromax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.asbcorp.breathpromax.ui.BreathAppRoot
import com.asbcorp.breathpromax.ui.theme.BreathProMaxTheme
import com.asbcorp.breathpromax.ui.viewmodel.MainViewModel
import com.asbcorp.breathpromax.ui.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as BreathApp).repository

        setContent {
            BreathProMaxTheme {
                val factory = remember { MainViewModelFactory(repository) }
                val vm: MainViewModel = viewModel(factory = factory)
                BreathAppRoot(vm)
            }
        }
    }
}
