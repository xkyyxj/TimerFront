package org.serpent.timer_front.feedback

import org.serpent.timer_front.feedback.entity.FeedbackDTO

interface FeedbackService {

    suspend fun submitFeedback(feedback: FeedbackDTO): Boolean
}
