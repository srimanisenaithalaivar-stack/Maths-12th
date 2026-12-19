package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.navigation.WarRoomAppShell
import com.example.ui.theme.MathsWarRoomTheme
import com.example.ui.viewmodel.WarRoomViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WarRoomViewModel by viewModels {
        val app = application as MathsWarRoomApplication
        WarRoomViewModel.Factory(app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MathsWarRoomTheme {
                WarRoomAppShell(viewModel = viewModel)
            }
        }
    }
}
