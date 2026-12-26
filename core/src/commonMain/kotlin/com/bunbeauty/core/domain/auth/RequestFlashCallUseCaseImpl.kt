package com.bunbeauty.core.domain.auth

import com.bunbeauty.core.domain.exeptions.SomethingWentWrongException
import com.bunbeauty.core.domain.repo.AuthRepo
import com.bunbeauty.core.model.FlashCall

interface RequestFlashCallUseCase {
    suspend operator fun invoke(phoneNumber: String): FlashCall
}

class RequestFlashCallUseCaseImpl(
    private val authRepo: AuthRepo,
) : RequestFlashCallUseCase {
    override suspend operator fun invoke(phoneNumber: String): FlashCall {
        return authRepo.requestFlashCall(phoneNumber) ?: throw SomethingWentWrongException()
    }
}
