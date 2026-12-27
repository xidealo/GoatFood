package com.bunbeauty.core.domain.auth

import com.bunbeauty.core.domain.repo.AuthRepo

interface CheckFlashCallUseCase {
    suspend operator fun invoke(): Boolean
}

class CheckFlashCallUseCaseImpl(
    private val authRepo: AuthRepo,
) : CheckFlashCallUseCase {
    override suspend operator fun invoke(): Boolean {
        val authResponse = authRepo.checkFlashCall() ?: return false
        authRepo.saveToken(authResponse.token)
        authRepo.saveUserUuid(authResponse.userUuid)

        return true
    }
}
