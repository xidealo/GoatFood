package com.bunbeauty.shared.data.network.model.login

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class FlashCallSessionServer(
    @SerialName("uuid")
    val uuid: String,
    @SerialName("callPhone")
    val callPhone: String,
    @SerialName("callPhonePretty")
    val callPhonePretty: String,
    @SerialName("callPhone2")
    val callPhone2: String? = null,
    @SerialName("callPhone2Pretty")
    val callPhone2Pretty: String? = null,
)
