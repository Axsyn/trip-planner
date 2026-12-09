package com.example.trip_planner.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trip_planner.data.Category
import com.example.trip_planner.data.TravelMode
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    modifier: Modifier = Modifier,
    viewModel: SetupViewModel = viewModel(),
) {
    // Dane formularza – z ViewModelu (przeżyją obrót ekranu)
    val form by viewModel.form.collectAsStateWithLifecycle()

    // Czy okienka są otwarte – to sprawa samego ekranu, więc zostaje tutaj
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "Zaplanuj swój dzień",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = form.city,
            onValueChange = viewModel::onCityChange,
            label = { Text("Miasto lub region") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = form.startLocation,
            onValueChange = viewModel::onStartLocationChange,
            label = { Text("Punkt startowy (np. hotel)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Kiedy?", style = MaterialTheme.typography.titleMedium)

        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(form.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { showStartPicker = true },
                modifier = Modifier.weight(1f),
            ) {
                Text("Od ${form.startTime.format(DateTimeFormatter.ofPattern("HH:mm"))}")
            }
            OutlinedButton(
                onClick = { showEndPicker = true },
                modifier = Modifier.weight(1f),
            ) {
                Text("Do ${form.endTime.format(DateTimeFormatter.ofPattern("HH:mm"))}")
            }
        }

        Text("Jak się poruszasz?", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TravelMode.entries.forEach { m ->
                FilterChip(
                    selected = form.mode == m,
                    onClick = { viewModel.onModeSelect(m) },
                    label = { Text(m.label) },
                )
            }
        }

        Text("Jakie miejsca planujesz odwiedzić?", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Category.entries.forEach { c ->
                FilterChip(
                    selected = c in form.categories,
                    onClick = { viewModel.onCategoryToggle(c) },
                    label = { Text(c.label) },
                )
            }
        }

        Button(
            onClick = viewModel::onPlanClick,
            enabled = form.isValid,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Zaplanuj swoją podróż")
        }
    }

    if (showDatePicker) {
        DateDialog(
            initial = form.date,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                viewModel.onDateChange(picked)
                showDatePicker = false
            },
        )
    }

    if (showStartPicker) {
        TimeDialog(
            title = "Godzina rozpoczęcia",
            initial = form.startTime,
            onDismiss = { showStartPicker = false },
            onConfirm = { picked ->
                viewModel.onStartTimeChange(picked)
                showStartPicker = false
            },
        )
    }

    if (showEndPicker) {
        TimeDialog(
            title = "Godzina zakończenia",
            initial = form.endTime,
            onDismiss = { showEndPicker = false },
            onConfirm = { picked ->
                viewModel.onEndTimeChange(picked)
                showEndPicker = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(
    initial: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
) {
    val todayMillis = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayMillis
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = state.selectedDateMillis
                if (millis != null) {
                    onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                } else {
                    onDismiss()
                }
            }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj") }
        },
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(
    title: String,
    initial: LocalTime,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj") }
        },
    )
}
