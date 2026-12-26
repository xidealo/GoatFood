package com.bunbeauty.auth.di

import com.bunbeauty.auth.domain.UpdateNotificationUseCase
import com.bunbeauty.auth.presentation.confirm.ConfirmViewModel
import com.bunbeauty.auth.presentation.flashcall.FlashCallViewModel
import com.bunbeauty.auth.presentation.login.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun authFeatureModule() =
    module {
        viewModel {
            LoginViewModel(
                requestFlashCall = get(),
                formatPhoneNumber = get(),
                getPhoneNumberCursorPosition = get(),
                checkPhoneNumber = get(),
                analyticService = get(),
            )
        }
        viewModel {
            ConfirmViewModel(
                formatPhoneNumber = get(),
                checkCode = get(),
                resendCode = get(),
                analyticService = get(),
                updateNotificationUseCase = get(),
            )
        }
        viewModel {
            val updateNotificationUseCase = get<UpdateNotificationUseCase>()
            FlashCallViewModel(
                checkFlashCall = get(),
                resendCode = get(),
                updateNotificationUseCase = updateNotificationUseCase::invoke,
                formatPhoneNumber = get(),
                analyticService = get(),
            )
        }
    }
