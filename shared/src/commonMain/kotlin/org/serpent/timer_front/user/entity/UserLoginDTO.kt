package org.serpent.timer_front.user.entity

import kotlinx.serialization.Serializable

@Serializable
class UserLoginDTO(
    val userName: String = "",
    val password: String = "",
    val phone: String = "",
    val verifyCode: String = "",
    val loginType: Int = 0
)