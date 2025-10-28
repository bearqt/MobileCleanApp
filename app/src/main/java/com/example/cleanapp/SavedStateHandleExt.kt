package com.example.cleanapp

import androidx.lifecycle.SavedStateHandle
import kotlinx.serialization.json.Json

inline fun <reified T : Any> SavedStateHandle.toRoute(): T {
    val value = get<String>("navArgs") ?: throw IllegalStateException("Nav arguments not found")
    return Json.decodeFromString<T>(value)
}