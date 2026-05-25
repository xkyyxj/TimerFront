package org.serpent.timer_front.user

import org.serpent.timer_front.user.entity.UserLoginDTO
import org.serpent.timer_front.user.entity.LoginTokenResponseDTO

interface UserOperation {
    suspend fun login(userLoginDTO: UserLoginDTO): LoginTokenResponseDTO?
    suspend fun register(userLoginDTO: UserLoginDTO): LoginTokenResponseDTO
}