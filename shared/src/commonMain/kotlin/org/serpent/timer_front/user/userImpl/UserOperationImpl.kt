package org.serpent.timer_front.user.userImpl

import org.serpent.timer_front.common.constant.ConstantValue
import org.serpent.timer_front.common.entity.CommonResponseDTO
import org.serpent.timer_front.net.NetService
import org.serpent.timer_front.user.UserOperation
import org.serpent.timer_front.user.entity.LoginTokenResponseDTO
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

}