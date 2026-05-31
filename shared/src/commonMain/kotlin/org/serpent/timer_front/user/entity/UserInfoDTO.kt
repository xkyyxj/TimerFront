package org.serpent.timer_front.user.entity

import kotlinx.serialization.Serializable

@Serializable
data class UserInfoDTO(
    val userId: Long? = null,
    val username: String = "",
    val phone: String? = null,
    val hasAvatar: Boolean = false
)
