package com.example.cleanapp.details

import com.example.cleanapp.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
data class DetailsScreenRoute(
    val id: String,
    val title: String,
    val image: String,
    val like: Boolean
) : Route