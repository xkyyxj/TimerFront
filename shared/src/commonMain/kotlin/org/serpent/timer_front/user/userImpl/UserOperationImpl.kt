package org.serpent.timer_front.user.userImpl

import org.serpent.timer_front.common.constant.ConstantValue
import org.serpent.timer_front.common.entity.CommonResponseDTO
import org.serpent.timer_front.net.NetService
import org.serpent.timer_front.user.UserOperation
import org.serpent.timer_front.user.entity.LoginTokenResponseDTO
import org.serpent.timer_front.user.entity.UserInfoDTO
import org.serpent.timer_front.user.entity.UserLoginDTO

class UserOperationImpl : UserOperation {

    override suspend fun login(userLoginDTO: UserLoginDTO): LoginTokenResponseDTO? {
        val originResponse = NetService.post<CommonResponseDTO<LoginTokenResponseDTO>, UserLoginDTO>(ConstantValue.LOGIN, userLoginDTO);
        if (originResponse.code == "0" && originResponse.data != null) {
            return originResponse.data
        }
        println("登录错误: ${originResponse.message}")
        return null
    }

    override suspend fun register(userLoginDTO: UserLoginDTO): LoginTokenResponseDTO {
        TODO("Not yet implemented")
    }

    override suspend fun uploadAvatar(imageBytes: ByteArray): Boolean {
        val response = NetService.postMultipart<CommonResponseDTO<String>>(
            ConstantValue.UPLOAD_AVATAR,
            imageBytes,
            "avatar.jpg"
        )
        return response.code == "0"
    }

    override suspend fun getUserInfo(): UserInfoDTO? {
        val response = NetService.get<CommonResponseDTO<UserInfoDTO>>(ConstantValue.GET_USER_INFO)
        return if (response.code == "0") response.data else null
    }
}