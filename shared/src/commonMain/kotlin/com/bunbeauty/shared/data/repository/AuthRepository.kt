package com.bunbeauty.shared.data.repository

import com.bunbeauty.core.domain.repo.AuthRepo
import com.bunbeauty.core.extension.dataOrNull
import com.bunbeauty.core.extension.isSuccess
import com.bunbeauty.core.model.AuthResponse
import com.bunbeauty.core.model.FlashCall
import com.bunbeauty.shared.DataStoreRepo
import com.bunbeauty.shared.data.network.api.NetworkConnector
import com.bunbeauty.shared.data.network.model.login.CodeRequestServer
import com.bunbeauty.shared.data.network.model.login.CodeServer

private const val FLASH_CALL_CONFIRMED = "CONFIRMED"

class AuthRepository(
    private val networkConnector: NetworkConnector,
    private val dataStoreRepo: DataStoreRepo,
) : AuthRepo {
    private var authSessionUuid: String? = null

    override suspend fun requestCode(phoneNumber: String): Boolean {
        val response =
            networkConnector.postCodeRequest(CodeRequestServer(phoneNumber = phoneNumber))
        authSessionUuid = response.dataOrNull()?.uuid

        return response.isSuccess
    }

    override suspend fun requestFlashCall(phoneNumber: String): FlashCall? {
        val response =
            networkConnector.postFlashCallRequest(CodeRequestServer(phoneNumber = phoneNumber))

        return response.dataOrNull()?.let { flashCall ->
            authSessionUuid = flashCall.uuid
            FlashCall(
                callPhone = flashCall.callPhone,
                callPhonePretty = flashCall.callPhonePretty,
                callPhone2 = flashCall.callPhone2,
                callPhone2Pretty = flashCall.callPhone2Pretty,
            )
        }
    }

    override suspend fun checkFlashCall(): AuthResponse? {
        val uuid = authSessionUuid ?: return null
        val response = networkConnector.getFlashCallStatus(uuid = uuid).dataOrNull()
        if (response?.status != FLASH_CALL_CONFIRMED) return null
        val token = response.token ?: return null
        val userUuid = response.userUuid ?: return null

        return AuthResponse(
            token = token,
            userUuid = userUuid,
        )
    }

    override suspend fun resendCode(): Boolean =
        authSessionUuid?.let { uuid ->
            networkConnector.putCodeResend(uuid = uuid).isSuccess
        } ?: false

    override suspend fun saveToken(token: String) {
        dataStoreRepo.saveToken(token)
    }

    override suspend fun saveUserUuid(userUuid: String) {
        dataStoreRepo.saveUserUuid(userUuid)
    }

    override suspend fun checkCode(code: String): AuthResponse? =
        authSessionUuid?.let { uuid ->
            networkConnector
                .putCodeCheck(
                    code = CodeServer(code = code),
                    uuid = uuid,
                ).dataOrNull()
                ?.let { authResponse ->
                    AuthResponse(
                        token = authResponse.token,
                        userUuid = authResponse.userUuid,
                    )
                }
        }
}
