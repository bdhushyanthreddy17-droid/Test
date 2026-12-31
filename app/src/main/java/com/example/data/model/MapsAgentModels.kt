package com.example.data.model

data class MapsPlaceResult(
    val name: String,
    val address: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val rating: Double? = null,
    val openNow: Boolean? = null,
    val sourceLabel: String
)

data class RouteStep(
    val instruction: String,
    val distanceText: String,
    val durationText: String
)

data class MapsRouteResult(
    val originLabel: String,
    val destinationLabel: String,
    val originLat: Double,
    val originLon: Double,
    val destLat: Double,
    val destLon: Double,
    val distanceKm: Double,
    val durationMinutes: Int,
    val summary: String,
    val steps: List<RouteStep>,
    val sourceLabel: String
)

sealed class MapsAgentQueryIntent {
    data class PlacesSearch(val query: String, val nearLabel: String) : MapsAgentQueryIntent()
    data class Directions(val originText: String?, val destinationText: String) : MapsAgentQueryIntent()
}

sealed class MapsAgentMessage(val id: String) {
    data class UserQuery(
        val msgId: String,
        val text: String
    ) : MapsAgentMessage(msgId)

    data class AgentReply(
        val msgId: String,
        val title: String,
        val bodyEn: String,
        val bodyTe: String,
        val places: List<MapsPlaceResult> = emptyList(),
        val route: MapsRouteResult? = null,
        val sourceLabel: String = "",
        val isError: Boolean = false
    ) : MapsAgentMessage(msgId)
}
