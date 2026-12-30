package com.bunbeauty.auth.presentation.flashcall

import com.bunbeauty.analytic.AnalyticService
import com.bunbeauty.analytic.event.auth.AuthConfirmErrorEvent
import com.bunbeauty.analytic.event.auth.FlashCallClickEvent
import com.bunbeauty.analytic.event.auth.FlashCallErrorEvent
import com.bunbeauty.analytic.event.auth.FlashCallShowEvent
import com.bunbeauty.analytic.event.auth.FlashCallSmsClickEvent
import com.bunbeauty.analytic.event.auth.FlashCallSuccessEvent
import com.bunbeauty.analytic.event.auth.FlashCallTimeoutEvent
import com.bunbeauty.analytic.event.auth.LoginSuccessEvent
import com.bunbeauty.core.base.SharedStateViewModel
import com.bunbeauty.core.domain.auth.CheckFlashCallUseCase
import com.bunbeauty.core.domain.auth.FormatPhoneNumberUseCase
import com.bunbeauty.core.domain.auth.ResendCodeUseCase
import com.bunbeauty.core.domain.exeptions.AuthSessionTimeoutException
import com.bunbeauty.core.domain.exeptions.TooManyRequestsException
import com.bunbeauty.core.extension.launchSafe
import com.bunbeauty.core.model.SuccessLoginDirection
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

private const val DEFAULT_POLLING_INTERVAL_MILLIS = 2_000L
private const val TIMER_INTERVAL_MILLIS = 1_000L
private const val FLASH_CALL_TIMEOUT_MILLIS = 300_000L

class FlashCallViewModel(
    private val checkFlashCall: CheckFlashCallUseCase,
    private val resendCode: ResendCodeUseCase,
    private val updateNotificationUseCase: suspend () -> Unit,
    private val formatPhoneNumber: FormatPhoneNumberUseCase,
    private val analyticService: AnalyticService,
    private val pollingIntervalMillis: Long = DEFAULT_POLLING_INTERVAL_MILLIS,
) : SharedStateViewModel<FlashCallState.ViewDataState, FlashCallState.Action, FlashCallState.Event>(
        initDataState = FlashCallState.ViewDataState(),
    ) {
    private var pollingJob: Job? = null
    private var smsTimerJob: Job? = null
    private var timeoutJob: Job? = null
    private var userPhoneNumber = ""
    private var direction: SuccessLoginDirection? = null
    private var isCompleted = false

    override fun reduce(
        action: FlashCallState.Action,
        dataState: FlashCallState.ViewDataState,
    ) {
        when (action) {
            is FlashCallState.Action.Init -> init(action)
            FlashCallState.Action.CallClick -> {
                if (!dataState.isTimeout && !dataState.isCallLoading && !isCompleted) {
                    setState { copy(isCallLoading = true) }
                    analyticService.sendEvent(event = FlashCallClickEvent())
                    addEvent { FlashCallState.Event.OpenDialer(dataState.callPhone) }
                }
            }

            FlashCallState.Action.SmsClick -> {
                if (dataState.isSmsEnabled && !isCompleted) {
                    analyticService.sendEvent(event = FlashCallSmsClickEvent())
                    startSmsFallback()
                }
            }

            FlashCallState.Action.BackClick -> {
                stopJobs()
                addEvent { FlashCallState.Event.NavigateBack }
            }
        }
    }

    private fun init(action: FlashCallState.Action.Init) {
        stopJobs()
        isCompleted = false
        userPhoneNumber = action.phoneNumber
        direction = action.direction
        setState {
            FlashCallState.ViewDataState(
                phoneNumber = formatPhoneNumber(action.phoneNumber),
                callPhone = action.flashCall.callPhone,
                callPhonePretty = action.flashCall.callPhonePretty,
            )
        }
        analyticService.sendEvent(event = FlashCallShowEvent())
        startSmsTimer()
        startTimeout()
        startPolling()
    }

    private fun startPolling() {
        pollingJob =
            sharedScope.launchSafe(
                block = {
                    while (!checkFlashCall()) {
                        delay(pollingIntervalMillis)
                    }
                    updateNotificationUseCase()
                    isCompleted = true
                    stopJobs()
                    setState { copy(isCallLoading = false) }
                    finishAuthorization()
                },
                onError = ::handleException,
            )
    }

    private fun startSmsTimer() {
        smsTimerJob =
            sharedScope.launchSafe(
                block = {
                    while (dataState.value.smsSeconds > 0) {
                        delay(TIMER_INTERVAL_MILLIS)
                        setState { copy(smsSeconds = smsSeconds - 1) }
                    }
                },
                onError = ::handleException,
            )
    }

    private fun startTimeout() {
        timeoutJob =
            sharedScope.launchSafe(
                block = {
                    delay(FLASH_CALL_TIMEOUT_MILLIS)
                    setTimeout()
                },
                onError = ::handleException,
            )
    }

    private fun startSmsFallback() {
        setState { copy(isCallLoading = false, isSmsLoading = true) }
        sharedScope.launchSafe(
            block = {
                resendCode()
                if (!isCompleted) {
                    isCompleted = true
                    stopJobs()
                    addEvent {
                        FlashCallState.Event.NavigateToConfirm(userPhoneNumber)
                    }
                }
            },
            onError = { throwable ->
                setState { copy(isSmsLoading = false) }
                handleException(throwable)
            },
        )
    }

    private fun finishAuthorization() {
        direction?.let { loginDirection ->
            val directionName =
                when (loginDirection) {
                    SuccessLoginDirection.BACK_TO_PROFILE -> "profile"
                    SuccessLoginDirection.TO_CREATE_ORDER -> "checkout"
                }
            analyticService.sendEvent(event = LoginSuccessEvent(direction = directionName))
            analyticService.sendEvent(event = FlashCallSuccessEvent(direction = directionName))
            addEvent {
                when (loginDirection) {
                    SuccessLoginDirection.BACK_TO_PROFILE -> FlashCallState.Event.NavigateBackToProfile
                    SuccessLoginDirection.TO_CREATE_ORDER -> FlashCallState.Event.NavigateToCreateOrder
                }
            }
        }
    }

    private fun handleException(throwable: Throwable) {
        setState { copy(isCallLoading = false) }
        val error =
            when (throwable) {
                is TooManyRequestsException -> "TooManyRequests"
                is AuthSessionTimeoutException -> "AuthSessionTimeout"
                else -> "SomethingWentWrong"
            }
        analyticService.sendEvent(event = AuthConfirmErrorEvent(error = error))
        analyticService.sendEvent(event = FlashCallErrorEvent(error = error))
        when (throwable) {
            is AuthSessionTimeoutException -> setTimeout()
            is TooManyRequestsException -> addEvent { FlashCallState.Event.ShowTooManyRequestsError }
            else -> addEvent { FlashCallState.Event.ShowSomethingWentWrongError }
        }
    }

    private fun setTimeout() {
        if (dataState.value.isTimeout) return

        analyticService.sendEvent(event = FlashCallTimeoutEvent())
        pollingJob?.cancel()
        timeoutJob?.cancel()
        setState {
            copy(
                isCallLoading = false,
                isTimeout = true,
                isSmsLoading = false,
            )
        }
    }

    private fun stopJobs() {
        pollingJob?.cancel()
        smsTimerJob?.cancel()
        timeoutJob?.cancel()
    }
}
