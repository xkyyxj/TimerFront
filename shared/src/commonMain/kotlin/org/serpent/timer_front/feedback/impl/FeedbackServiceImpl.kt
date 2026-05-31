package org.serpent.timer_front.feedback.impl

import org.serpent.timer_front.common.constant.ConstantValue
import org.serpent.timer_front.common.entity.CommonResponseDTO
import org.serpent.timer_front.feedback.FeedbackService
import org.serpent.timer_front.feedback.entity.FeedbackDTO
import org.serpent.timer_front.net.NetService

class FeedbackServiceImpl : FeedbackService {

    override suspend fun submitFeedback(feedback: FeedbackDTO): Boolean {
        val response = NetService.post<CommonResponseDTO<String>, FeedbackDTO>(
            ConstantValue.SUBMIT_FEEDBACK, feedback
        )
        return response.code == "0"
    }
}
