package com.mapup.tracker.network.model

data class TollGuruResponse(
    val route: Route?
)

data class Route(
    val costs: Costs?
)

data class Costs(
    val tag: Double?
)
