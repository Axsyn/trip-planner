package com.example.trip_planner.data

import java.time.LocalDate
import java.time.LocalTime

enum class TravelMode (val label:String){
    PIESZO("Pieszo"),
    ROWER("Rower"),
    SAMOCHOD("Samochód"),
    KOMUNIKACJA_MIEJSKA("Komunikacja Miejska")
}

enum class Category (val label: String, val defaultVisitMinutes: Int){
    MUZEA("Muzea", 90),
    PUNKT_ORIENTACYJNY("Punkty orientacyjne", 30),
    KOSCIOL("Kościoły",30),
    PARKI("Parki",45),
    PUNKT_WIDOKOWY("Punkty widokowe", 20),
    KAWIARNIA("Kawiarnie", 30),
    RESTAURACJA("Restauracje", 60),
}

data class GeoPoint(val lat: Double, val lng: Double)

data class PlanRequest(
    val city: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val startLocation: String,
    val endLocation: String?,
    val mode: TravelMode,
    val categories: Set<Category>
)

data class Stop(
    val placeId: String,
    val name: String,
    val category: Category,
    val location: GeoPoint,
    val rating: Double,
    val arrival: LocalTime,
    val departure: LocalTime
)

data class TripPlan(
    val id: String,
    val request: PlanRequest,
    val stops: List<Stop>,
    val totalTravelMinutes: Int
)