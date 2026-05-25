package org.serpent.timer_front.user.entity

import kotlinx.serialization.Serializable
import org.serpent.timer_front.common.entity.CommonResponseDTO

@Serializable
class LoginTokenResponseDTO(
    val token: String = ""
)