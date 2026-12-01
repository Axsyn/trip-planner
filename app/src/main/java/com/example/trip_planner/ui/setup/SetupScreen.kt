package com.example.trip_planner.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.trip_planner.data.Category
import com.example.trip_planner.data.TravelMode

@OptIn(ExperimentalLayoutApi::class)

@Composable
fun SetupScreen(modifier: Modifier = Modifier) {
    var city by remember { mutableStateOf("") }
    var startLocation by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(TravelMode.PIESZO) }
    var categories  by remember { mutableStateOf(emptySet<Category>()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Zaplanuj swoją wycieczkę", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = city,
            onValueChange = { city = it},
            label = {Text("Miasto lub region")},
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = city,
            onValueChange ={ startLocation = it },
            label = {Text("Punkt startowy np: Twój hotel")},
            singleLine = true,
            modifier = Modifier.fillMaxWidth()

        )

        Text("Tryb transportu",style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TravelMode.entries.forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = { mode = m },
                    label = { Text(m.label) }
                )
            }
        }

        Text("Jakie miejsca planujesz odwiedzić?",style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Category.entries.forEach { c ->
                FilterChip(
                    selected = c in categories,
                    onClick = {
                        categories = if (c in categories) categories - c else categories + c
                    },
                    label = { Text(c.label) },
                )
            }
        }

        Button(
            onClick = { /*TODO*/ },
            enabled = city.isNotBlank() && startLocation.isNotBlank()&& categories.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Zaplanuj swoją podróż")
        }
    }

}
