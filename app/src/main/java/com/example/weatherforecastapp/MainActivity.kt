package com.example.weatherforecastapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.weatherforecastapp.ui.screen.WeatherScreen
import com.example.weatherforecastapp.ui.theme.WeatherForecastAppTheme
import com.example.weatherforecastapp.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    // Inisialisasi ViewModel menggunakan Factory
    private val viewModel: WeatherViewModel by viewModels { WeatherViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherForecastAppTheme {
                // Menampilkan layar prakiraan cuaca
                WeatherScreen(viewModel = viewModel)
            }
        }
    }
}
