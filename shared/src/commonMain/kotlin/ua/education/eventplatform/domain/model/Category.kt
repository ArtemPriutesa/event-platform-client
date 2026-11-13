package ua.education.eventplatform.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: String,
    val iconUrl: String? = null
)
