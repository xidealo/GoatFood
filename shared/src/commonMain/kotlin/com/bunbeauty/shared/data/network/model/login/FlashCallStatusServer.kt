package com.bunbeauty.shared.data.network.model.login

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class FlashCallStatusServer(
    @SerialName("status")
    val status: String,
    @SerialName("token")
    val token: String? = null,
    @SerialName("userUuid")
    val userUuid: String? = null,
)
