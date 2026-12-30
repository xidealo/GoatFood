package com.bunbeauty.auth.presentation.flashcall

import com.bunbeauty.analytic.AnalyticService
import com.bunbeauty.analytic.event.FoodDeliveryEvent
import com.bunbeauty.analytic.event.auth.FlashCallClickEvent
import com.bunbeauty.analytic.event.auth.FlashCallErrorEvent
import com.bunbeauty.analytic.event.auth.FlashCallShowEvent
import com.bunbeauty.analytic.event.auth.FlashCallSmsClickEvent
import com.bunbeauty.analytic.event.auth.FlashCallSuccessEvent
import com.bunbeauty.analytic.event.auth.FlashCallTimeoutEvent
import com.bunbeauty.core.domain.auth.CheckFlashCallUseCase
import com.bunbeauty.core.domain.auth.FormatPhoneNumberUseCase
import com.bunbeauty.core.domain.auth.ResendCodeUseCase
import com.bunbeauty.core.domain.exeptions.TooManyRequestsException
import com.bunbeauty.core.domain.repo.AuthRepo
import com.bunbeauty.core.model.FlashCall
import com.bunbeauty.core.model.SuccessLoginDirection
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FlashCallViewModelTest {
    private val checkFlashCall = mock<CheckFlashCallUseCase>()
    private val authRepo = mock<AuthRepo>()
    private val formatPhoneNumber = mock<FormatPhoneNumberUseCase>()
    private val analyticEvents = mutableListOf<FoodDeliveryEvent>()
    private val analyticService =
        object : AnalyticService {
            override fun sendEvent(event: FoodDeliveryEvent) {
                analyticEvents.add(event)
            }
        }
    private var updateNotificationCount = 0

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(Dispatchers.Unconfined)
        updateNotificationCount = 0
        analyticEvents.clear()
        every { formatPhoneNumber(PHONE_NUMBER) } returns FORMATTED_PHONE_NUMBER
        everySuspend { authRepo.resendCode() } returns true
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init sends flash call show event`() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            everySuspend { checkFlashCall() } returns false
            val viewModel = createViewModel()

            viewModel.onAction(initAction())
            runCurrent()

            assertEquals(1, analyticEvents.filterIsInstance<FlashCallShowEvent>().size)
        }

    @Test
    fun `sms fallback becomes available after 20 seconds`() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            everySuspend { checkFlashCall() } returns false
            val viewModel = createViewModel()

            viewModel.onAction(initAction())
            runCurrent()
            advanceTimeBy(19_000)
            runCurrent()

            assertEquals(1, viewModel.dataState.value.smsSeconds)
            assertFalse(viewModel.dataState.value.isSmsEnabled)

            advanceTimeBy(1_000)
            runCurrent()

            assertEquals(0, viewModel.dataState.value.smsSeconds)
            assertTrue(viewModel.dataState.value.isSmsEnabled)
        }

    @Test
    fun `call action opens primary phone number and sends analytics`() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            everySuspend { checkFlashCall() } returns false
            val viewModel = createViewModel()
            viewModel.onAction(initAction())
            runCurrent()

            viewModel.onAction(FlashCallState.Action.CallClick)
            viewModel.onAction(FlashCallState.Action.CallClick)

            assertTrue(viewModel.dataState.value.isCallLoading)
            assertEquals(
                listOf(CALL_PHONE),
                viewModel.events.value
                    .filterIsInstance<FlashCallState.Event.OpenDialer>()
                    .map { it.phoneNumber },
            )
            assertEquals(1, analyticEvents.filterIsInstance<FlashCallClickEvent>().size)
        }

    @Test
    fun `confirmed flash call finishes authorization and sends analytics`() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            everySuspend { checkFlashCall() } returns true
            val viewModel = createViewModel()

            viewModel.onAction(initAction())
            viewModel.onAction(FlashCallState.Action.CallClick)
            runCurrent()

            assertFalse(viewModel.dataState.value.isCallLoading)
            assertEquals(1, updateNotificationCount)
            assertTrue(
                viewModel.events.value.contains(FlashCallState.Event.NavigateBackToProfile),
            )
            val event = analyticEvents.filterIsInstance<FlashCallSuccessEvent>().single()
            assertEquals("direction", event.params.single().key)
            assertEquals("profile", event.params.single().value)
        }

    @Test
    fun `sms click resends code opens confirmation and sends analytics`() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            everySuspend { checkFlashCall() } returns false
            val viewModel = createViewModel()
            viewModel.onAction(initAction())
            runCurrent()
            viewModel.onAction(FlashCallState.Action.CallClick)
            advanceTimeBy(20_000)
            runCurrent()

            viewModel.onAction(FlashCallState.Action.SmsClick)
            runCurrent()

            assertFalse(viewModel.dataState.value.isCallLoading)
            verifySuspend { authRepo.resendCode() }
            assertEquals(
                FlashCallState.Event.NavigateToConfirm(PHONE_NUMBER),
                viewModel.events.value
                    .filterIsInstance<FlashCallState.Event.NavigateToConfirm>()
                    .single(),
            )
            assertEquals(1, analyticEvents.filterIsInstance<FlashCallSmsClickEvent>().size)
        }

    @Test
    fun `five minute timeout disables call and sends analytics`() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            everySuspend { checkFlashCall() } returns false
            val viewModel = createViewModel()
            viewModel.onAction(initAction())
            runCurrent()
            viewModel.onAction(FlashCallState.Action.CallClick)

            advanceTimeBy(300_000)
            runCurrent()
            viewModel.onAction(FlashCallState.Action.CallClick)

            assertTrue(viewModel.dataState.value.isTimeout)
            assertFalse(viewModel.dataState.value.isCallLoading)
            assertEquals(
                listOf(CALL_PHONE),
                viewModel.events.value
                    .filterIsInstance<FlashCallState.Event.OpenDialer>()
                    .map { it.phoneNumber },
            )
            assertEquals(1, analyticEvents.filterIsInstance<FlashCallTimeoutEvent>().size)
        }

    @Test
    fun `polling error sends flash call error analytics`() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            everySuspend { checkFlashCall() } throws TooManyRequestsException()
            val viewModel = createViewModel()
            viewModel.onAction(initAction())
            viewModel.onAction(FlashCallState.Action.CallClick)

            runCurrent()

            assertFalse(viewModel.dataState.value.isCallLoading)
            val event = analyticEvents.filterIsInstance<FlashCallErrorEvent>().single()
            assertEquals("error", event.params.single().key)
            assertEquals("TooManyRequests", event.params.single().value)
        }

    private fun createViewModel() =
        FlashCallViewModel(
            checkFlashCall = checkFlashCall,
            resendCode = ResendCodeUseCase(authRepo = authRepo),
            updateNotificationUseCase = { updateNotificationCount++ },
            formatPhoneNumber = formatPhoneNumber,
            analyticService = analyticService,
            pollingIntervalMillis = 60_000L,
        )

    private fun initAction() =
        FlashCallState.Action.Init(
            phoneNumber = PHONE_NUMBER,
            flashCall =
                FlashCall(
                    callPhone = CALL_PHONE,
                    callPhonePretty = CALL_PHONE_PRETTY,
                    callPhone2 = CALL_PHONE_2,
                    callPhone2Pretty = CALL_PHONE_2_PRETTY,
                ),
            direction = SuccessLoginDirection.BACK_TO_PROFILE,
        )

    private companion object {
        const val PHONE_NUMBER = "+79009001234"
        const val FORMATTED_PHONE_NUMBER = "+7 (900) 900-12-34"
        const val CALL_PHONE = "+78005008275"
        const val CALL_PHONE_PRETTY = "+7 (800) 500-8275"
        const val CALL_PHONE_2 = "+74955008275"
        const val CALL_PHONE_2_PRETTY = "+7 (495) 500-8275"
    }
}
