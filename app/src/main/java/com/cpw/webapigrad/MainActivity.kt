package com.cpw.webapigrad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cpw.webapigrad.data.api.ApiConfig
import com.cpw.webapigrad.data.model.CampusConditionReport
import com.cpw.webapigrad.data.repository.CampusConditionRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CampusConditionsApp() }
    }
}

sealed interface UiState {
    data object Loading : UiState
    data class Ready(val report: CampusConditionReport) : UiState
    data class Error(val message: String) : UiState
}

class CampusConditionViewModel : ViewModel() {
    private val repository = CampusConditionRepository()
    var query by mutableStateOf(ApiConfig.DEFAULT_CITY)
        private set
    var uiState by mutableStateOf<UiState>(UiState.Loading)
        private set

    init { refresh() }

    fun updateQuery(value: String) { query = value }

    fun refresh() {
        viewModelScope.launch {
            uiState = UiState.Loading
            uiState = repository.loadReport(query.trim().ifBlank { ApiConfig.DEFAULT_CITY }).fold(
                onSuccess = { UiState.Ready(it) },
                onFailure = { UiState.Error(it.message ?: "Unknown network error") }
            )
        }
    }
}

@Composable
fun CampusConditionsApp(vm: CampusConditionViewModel = viewModel()) {
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF73000A), secondary = Color(0xFF1F4E5F))) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF73000A), Color(0xFFF7F2F2))))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Campus Conditions", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("A multi-API planner for deciding whether walking or studying outside makes sense.", color = Color.White.copy(alpha = .9f))

                SearchCard(vm.query, vm::updateQuery, vm::refresh)

                when (val state = vm.uiState) {
                    UiState.Loading -> LoadingCard()
                    is UiState.Error -> ErrorCard(state.message, vm::refresh)
                    is UiState.Ready -> ReportView(state.report)
                }
            }
        }
    }
}

@Composable
fun SearchCard(query: String, onChange: (String) -> Unit, onRefresh: () -> Unit) {
    ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Location Lookup", fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = query,
                onValueChange = onChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("City or campus area") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onRefresh() })
            )
            Button(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) { Text("Refresh live API report") }
        }
    }
}

@Composable
fun LoadingCard() {
    ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
            Text("Calling geocoding, weather, air quality, and sunrise APIs...")
        }
    }
}

@Composable
fun ErrorCard(message: String, retry: () -> Unit) {
    ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Could not load API data", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            Text(message)
            Button(onClick = retry) { Text("Try again") }
        }
    }
}

@Composable
fun ReportView(report: CampusConditionReport) {
    RecommendationCard(report)
    MetricGrid(report)
    ApiCard(report)
}

@Composable
fun RecommendationCard(report: CampusConditionReport) {
    ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(report.placeName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(report.recommendation, style = MaterialTheme.typography.bodyLarge)
            Text("Weather: ${report.weatherLabel} • Air: ${report.airLabel}", color = Color.DarkGray)
        }
    }
}

@Composable
fun MetricGrid(report: CampusConditionReport) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricTile("Now", report.temperature?.let { "${it.toInt()}°F" } ?: "--", Modifier.weight(1f))
            MetricTile("Rain", report.rainChance?.let { "$it%" } ?: "--", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricTile("AQI", report.aqi?.toString() ?: "--", Modifier.weight(1f))
            MetricTile("Wind", report.windSpeed?.let { "${it.toInt()} mph" } ?: "--", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricTile("High / Low", "${report.todayHigh?.toInt() ?: "--"} / ${report.todayLow?.toInt() ?: "--"}", Modifier.weight(1f))
            MetricTile("PM2.5", report.pm25?.let { "%.1f".format(it) } ?: "--", Modifier.weight(1f))
        }
    }
}

@Composable
fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Color.Gray, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ApiCard(report: CampusConditionReport) {
    ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Architecture / API Evidence", fontWeight = FontWeight.Bold)
            Text("Uses repository pattern + Retrofit + Moshi. API endpoints are centralized in ApiConfig instead of scattered through the UI.")
            Text("APIs combined: Open-Meteo Geocoding, Open-Meteo Forecast, Open-Meteo Air Quality, Sunrise-Sunset.")
            Text("Coordinates: %.4f, %.4f".format(report.latitude, report.longitude))
            Text("Sunrise: ${report.sunrise ?: "--"}")
            Text("Sunset: ${report.sunset ?: "--"}")
            report.confidenceNotes.forEach { Text("• $it") }
        }
    }
}
