package org.serpent.timer_front.user

import org.serpent.timer_front.user.entity.LoginTokenResponseDTO
import org.serpent.timer_front.user.entity.UserInfoDTO
import org.serpent.timer_front.user.entity.UserLoginDTO

interface UserOperation {
    suspend fun login(userLoginDTO: UserLoginDTO): LoginTokenResponseDTO?
    suspend fun register(userLoginDTO: UserLoginDTO): LoginTokenResponseDTO
    suspend fun uploadAvatar(imageBytes: ByteArray): Boolean
    suspend fun getUserInfo(): UserInfoDTO?
}