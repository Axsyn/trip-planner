package com.example.trip_planner.ui.setup

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.trip_planner.data.Category
import com.example.trip_planner.data.PlanRequest
import com.example.trip_planner.data.TravelMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalTime


data class SetupForm(
    val city: String ="",
    val startLocation: String ="",
    val date: LocalDate = LocalDate.now().plusDays(1),
    val startTime: LocalTime = LocalTime.of(9,0),
    val endTime: LocalTime = LocalTime.of(18,0),
    val mode: TravelMode = TravelMode.PIESZO,
    val categories: Set<Category> = emptySet()
) {
    val isValid: Boolean
        get()= city.isNotBlank() &&
                startLocation.isNotBlank() &&
                startTime < endTime &&
                categories.isNotEmpty()

    fun toPlanRequest() = PlanRequest(
        city = city.trim(),
        date = date,
        startTime = startTime,
        endTime = endTime,
        startLocation = startLocation.trim(),
        endLocation = null, //na razie tylko powrót do startu
        mode = mode,
        categories = categories
    )
}

class SetupViewModel : ViewModel(){
    private val _form = MutableStateFlow(SetupForm())

    val form: StateFlow<SetupForm> = _form.asStateFlow()

    fun onCityChange(value: String) = _form.update {it.copy(city = value)}
    fun onStartLocationChange(value: String) = _form.update {it.copy(startLocation = value)}
    fun onDateChange (value: LocalDate) = _form.update {it.copy(date = value)}
    fun onStartTimeChange (value: LocalTime) = _form.update {it.copy(startTime = value)}
    fun onEndTimeChange(value: LocalTime) = _form.update {it.copy(endTime = value)}
    fun onModeSelect(value: TravelMode) = _form.update {it.copy(mode = value)}

    fun onCategoryToggle(category: Category) = _form.update {
        val newCategories =
            if (category in it.categories) it.categories - category
        else it.categories + category
        it.copy(categories = newCategories)
    }

    fun onPlanClick () {
        val request: PlanRequest = _form.value.toPlanRequest()
        Log.d("SetupViewModel", "Zapytanie: $request")

    }
}