package org.serpent.timer_front.feedback.entity

import kotlinx.serialization.Serializable

@Serializable
data class FeedbackDTO(
    val type: String,
    val content: String,
    val contactInfo: String? = null
)
