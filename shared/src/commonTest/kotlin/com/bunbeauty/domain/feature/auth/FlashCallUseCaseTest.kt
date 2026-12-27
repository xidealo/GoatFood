package com.bunbeauty.domain.feature.auth

import com.bunbeauty.core.domain.auth.CheckFlashCallUseCaseImpl
import com.bunbeauty.core.domain.auth.RequestFlashCallUseCaseImpl
import com.bunbeauty.core.domain.exeptions.SomethingWentWrongException
import com.bunbeauty.core.domain.repo.AuthRepo
import com.bunbeauty.core.model.AuthResponse
import com.bunbeauty.core.model.FlashCall
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FlashCallUseCaseTest {
    private val authRepo = mock<AuthRepo>()

    @Test
    fun `request flash call returns provider phone numbers`() =
        runTest {
            val flashCall = flashCall()
            everySuspend { authRepo.requestFlashCall(PHONE_NUMBER) } returns flashCall
            val useCase = RequestFlashCallUseCaseImpl(authRepo = authRepo)

            val result = useCase(PHONE_NUMBER)

            assertEquals(flashCall, result)
        }

    @Test
    fun `request flash call fails when session was not created`() =
        runTest {
            everySuspend { authRepo.requestFlashCall(PHONE_NUMBER) } returns null
            val useCase = RequestFlashCallUseCaseImpl(authRepo = authRepo)

            assertFailsWith<SomethingWentWrongException> {
                useCase(PHONE_NUMBER)
            }
        }

    @Test
    fun `pending flash call does not save auth data`() =
        runTest {
            everySuspend { authRepo.checkFlashCall() } returns null
            val useCase = CheckFlashCallUseCaseImpl(authRepo = authRepo)

            assertFalse(useCase())
            verifySuspend(mode = VerifyMode.exactly(0)) { authRepo.saveToken(any()) }
            verifySuspend(mode = VerifyMode.exactly(0)) { authRepo.saveUserUuid(any()) }
        }

    @Test
    fun `confirmed flash call saves auth data`() =
        runTest {
            everySuspend { authRepo.checkFlashCall() } returns
                AuthResponse(
                    token = TOKEN,
                    userUuid = USER_UUID,
                )
            everySuspend { authRepo.saveToken(TOKEN) } returns Unit
            everySuspend { authRepo.saveUserUuid(USER_UUID) } returns Unit
            val useCase = CheckFlashCallUseCaseImpl(authRepo = authRepo)

            assertTrue(useCase())
            verifySuspend { authRepo.saveToken(TOKEN) }
            verifySuspend { authRepo.saveUserUuid(USER_UUID) }
        }

    private fun flashCall() =
        FlashCall(
            callPhone = "+78005008275",
            callPhonePretty = "+7 (800) 500-8275",
            callPhone2 = "+74955008275",
            callPhone2Pretty = "+7 (495) 500-8275",
        )

    private companion object {
        const val PHONE_NUMBER = "+79009001234"
        const val TOKEN = "token"
        const val USER_UUID = "userUuid"
    }
}
