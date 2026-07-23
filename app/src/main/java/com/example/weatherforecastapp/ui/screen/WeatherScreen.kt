package com.example.weatherforecastapp.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherforecastapp.data.model.DayForecast
import com.example.weatherforecastapp.ui.state.WeatherUiState
import com.example.weatherforecastapp.ui.viewmodel.WeatherViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Screen utama untuk menampilkan prakiraan cuaca.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            WeatherHeader(
                cityName = if (uiState is WeatherUiState.Success) (uiState as WeatherUiState.Success).cityName else "Memuat...",
                onSearch = { viewModel.searchCity(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is WeatherUiState.Loading -> {
                    ShimmerList()
                }
                is WeatherUiState.Success -> {
                    PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { viewModel.refresh() },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        WeatherList(forecasts = state.forecast)
                    }
                }
                is WeatherUiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = { viewModel.fetchWeather() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

/**
 * Header UI dengan input pencarian kota.
 */
@Composable
fun WeatherHeader(cityName: String, onSearch: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2196F3), Color(0xFF64B5F6))
                )
            )
            .padding(16.dp)
            .statusBarsPadding()
    ) {
        Column {
            Text(
                text = "Prakiraan Cuaca",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari kota...", color = Color.White.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    if (text.isNotBlank()) {
                        onSearch(text)
                        text = ""
                        focusManager.clearFocus()
                    }
                })
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Lokasi",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = cityName,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * List prakiraan cuaca menggunakan LazyColumn.
 */
@Composable
fun WeatherList(forecasts: List<DayForecast>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(forecasts) { forecast ->
            WeatherCard(forecast)
        }
    }
}

/**
 * Kartu individual untuk menampilkan data cuaca per hari dengan animasi.
 */
@Composable
fun WeatherCard(forecast: DayForecast) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Kartu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = getIndonesianDay(forecast.date),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = formatIndonesianDate(forecast.date),
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
                WeatherIcon(precipitation = forecast.precipitationSum)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // Baris Suhu
            Row(modifier = Modifier.fillMaxWidth()) {
                WeatherInfoItem(
                    icon = Icons.Default.Thermostat,
                    label = "Suhu Max",
                    value = "${forecast.temperatureMax}°C",
                    modifier = Modifier.weight(1f),
                    iconTint = Color.Red
                )
                WeatherInfoItem(
                    icon = Icons.Default.Thermostat,
                    label = "Suhu Min",
                    value = "${forecast.temperatureMin}°C",
                    modifier = Modifier.weight(1f),
                    iconTint = Color(0xFF2196F3)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Baris Curah Hujan dan Probabilitas
            Row(modifier = Modifier.fillMaxWidth()) {
                WeatherInfoItem(
                    icon = Icons.Default.WaterDrop,
                    label = "Curah Hujan",
                    value = "${forecast.precipitationSum} mm",
                    modifier = Modifier.weight(1f),
                    iconTint = Color(0xFF2196F3)
                )
                WeatherInfoItem(
                    icon = Icons.Default.Umbrella,
                    label = "Probabilitas",
                    value = "${forecast.precipitationProbability}%",
                    modifier = Modifier.weight(1f),
                    iconTint = Color(0xFF673AB7)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { forecast.precipitationProbability / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF673AB7),
                trackColor = Color.LightGray.copy(alpha = 0.3f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )

            // Detail Tambahan dengan AnimatedVisibility
            AnimatedVisibility(visible = expanded) {
                // Kosong untuk saat ini
            }
        }
    }
}

@Composable
fun WeatherInfoItem(icon: ImageVector, label: String, value: String, modifier: Modifier, iconTint: Color) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun WeatherIcon(precipitation: Double) {
    val weatherData = when {
        precipitation < 1.0 -> Pair(Icons.Default.WbSunny, Color(0xFFFFB300))
        precipitation <= 5.0 -> Pair(Icons.Default.Cloud, Color.Gray)
        else -> Pair(Icons.Default.Thunderstorm, Color(0xFF455A64))
    }
    Icon(
        imageVector = weatherData.first,
        contentDescription = null,
        tint = weatherData.second,
        modifier = Modifier.size(48.dp)
    )
}

/**
 * Shimmer Effect untuk Loading State
 */
@Composable
fun ShimmerList() {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        repeat(5) {
            ShimmerItem()
        }
    }
}

@Composable
fun ShimmerItem() {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f),
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(brush)
    )
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Error, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message, fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Coba Lagi")
        }
    }
}

// Utility untuk format tanggal Bahasa Indonesia
fun formatIndonesianDate(dateStr: String): String {
    return try {
        val date = LocalDate.parse(dateStr)
        val locale = Locale.forLanguageTag("id-ID")
        val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", locale)
        date.format(formatter)
    } catch (e: Exception) {
        dateStr
    }
}

fun getIndonesianDay(dateStr: String): String {
    return try {
        val date = LocalDate.parse(dateStr)
        val locale = Locale.forLanguageTag("id-ID")
        val dayFormatter = DateTimeFormatter.ofPattern("EEEE", locale)
        date.format(dayFormatter)
    } catch (e: Exception) {
        ""
    }
}
