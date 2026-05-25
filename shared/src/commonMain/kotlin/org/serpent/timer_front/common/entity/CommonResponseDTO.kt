package org.serpent.timer_front.common.entity

import kotlinx.serialization.Serializable

@Serializable
open class CommonResponseDTO<T> {
    val code : String = ""
    val message : String? = null
    val data : T? = null
}