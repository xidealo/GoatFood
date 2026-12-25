package com.bunbeauty.auth.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunbeauty.auth.presentation.flashcall.FlashCallState
import com.bunbeauty.auth.presentation.flashcall.FlashCallViewModel
import com.bunbeauty.core.Constants.PHONE_LINK
import com.bunbeauty.core.OpenExternalSource
import com.bunbeauty.core.model.FlashCall
import com.bunbeauty.core.model.SuccessLoginDirection
import com.bunbeauty.designsystem.theme.FoodDeliveryTheme
import com.bunbeauty.designsystem.ui.LocalBottomBarPadding
import com.bunbeauty.designsystem.ui.element.FoodDeliveryScaffold
import com.bunbeauty.designsystem.ui.element.button.MainButton
import com.bunbeauty.designsystem.ui.element.button.TextButton
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import papakarlo.designsystem.generated.resources.Res
import papakarlo.designsystem.generated.resources.action_flash_call
import papakarlo.designsystem.generated.resources.action_flash_call_backup
import papakarlo.designsystem.generated.resources.action_flash_call_sms
import papakarlo.designsystem.generated.resources.error_flash_call_timeout
import papakarlo.designsystem.generated.resources.error_login_too_many_requests
import papakarlo.designsystem.generated.resources.error_something_went_wrong
import papakarlo.designsystem.generated.resources.msg_flash_call_info
import papakarlo.designsystem.generated.resources.msg_flash_call_phone
import papakarlo.designsystem.generated.resources.msg_flash_call_sms_loading
import papakarlo.designsystem.generated.resources.msg_flash_call_sms_timer
import papakarlo.designsystem.generated.resources.title_flash_call

@Composable
fun FlashCallRoute(
    phoneNumber: String,
    flashCall: FlashCall,
    successLoginDirection: SuccessLoginDirection,
    back: () -> Unit,
    goToConfirm: (phoneNumber: String, successLoginDirection: SuccessLoginDirection) -> Unit,
    goBackToProfileFragment: () -> Unit,
    goToCreateOrderFragment: () -> Unit,
    showErrorMessage: (String) -> Unit,
    viewModel: FlashCallViewModel = koinViewModel(),
    openExternalSource: OpenExternalSource = koinInject(),
) {
    LaunchedEffect(Unit) {
        viewModel.onAction(
            FlashCallState.Action.Init(
                phoneNumber = phoneNumber,
                flashCall = flashCall,
                direction = successLoginDirection,
            ),
        )
    }

    val viewState by viewModel.dataState.collectAsStateWithLifecycle()
    val onAction =
        remember {
            { action: FlashCallState.Action ->
                viewModel.onAction(action)
            }
        }
    val effects by viewModel.events.collectAsStateWithLifecycle()
    val consumeEffects =
        remember {
            {
                viewModel.consumeEvents(effects)
            }
        }

    FlashCallEffect(
        effects = effects,
        successLoginDirection = successLoginDirection,
        back = back,
        goToConfirm = goToConfirm,
        goBackToProfileFragment = goBackToProfileFragment,
        goToCreateOrderFragment = goToCreateOrderFragment,
        showErrorMessage = showErrorMessage,
        consumeEffects = consumeEffects,
        openExternalSource = openExternalSource,
    )
    FlashCallScreen(
        viewState = viewState,
        onAction = onAction,
    )
}

@Composable
private fun FlashCallScreen(
    viewState: FlashCallState.ViewDataState,
    onAction: (FlashCallState.Action) -> Unit,
) {
    FoodDeliveryScaffold(
        title = stringResource(Res.string.title_flash_call),
        backActionClick = { onAction(FlashCallState.Action.BackClick) },
        backgroundColor = FoodDeliveryTheme.colors.mainColors.surface,
        actionButton = {
            FlashCallActions(
                viewState = viewState,
                onAction = onAction,
            )
        },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(FoodDeliveryTheme.dimensions.mediumSpace),
        ) {
            val phoneNumberPrefix = stringResource(Res.string.msg_flash_call_phone)
            Text(
                text =
                    buildAnnotatedString {
                        append(phoneNumberPrefix)
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(viewState.phoneNumber)
                        }
                    },
                style = FoodDeliveryTheme.typography.bodyLarge,
                color = FoodDeliveryTheme.colors.mainColors.onSurface,
            )
            Text(
                modifier = Modifier.padding(top = FoodDeliveryTheme.dimensions.mediumSpace),
                text = stringResource(Res.string.msg_flash_call_info),
                style = FoodDeliveryTheme.typography.bodyLarge,
                color = FoodDeliveryTheme.colors.mainColors.onSurface,
            )
        }
    }
}

@Composable
private fun FlashCallActions(
    viewState: FlashCallState.ViewDataState,
    onAction: (FlashCallState.Action) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .padding(horizontal = FoodDeliveryTheme.dimensions.mediumSpace)
                .padding(bottom = LocalBottomBarPadding.current),
    ) {
        if (viewState.isTimeout) {
            Text(
                modifier = Modifier.padding(bottom = FoodDeliveryTheme.dimensions.smallSpace),
                text = stringResource(Res.string.error_flash_call_timeout),
                style = FoodDeliveryTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = FoodDeliveryTheme.colors.mainColors.error,
            )
        }
        MainButton(
            text = stringResource(Res.string.action_flash_call, viewState.callPhonePretty),
            enabled = !viewState.isTimeout,
            onClick = { onAction(FlashCallState.Action.CallClick) },
        )
        viewState.callPhone2Pretty?.let { backupPhoneNumber ->
            TextButton(
                text = stringResource(Res.string.action_flash_call_backup, backupPhoneNumber),
                enabled = !viewState.isTimeout,
                elevated = false,
                onClick = { onAction(FlashCallState.Action.BackupCallClick) },
            )
        }
        val smsButtonText =
            when {
                viewState.isSmsLoading -> stringResource(Res.string.msg_flash_call_sms_loading)
                viewState.smsSeconds > 0 -> {
                    stringResource(
                        Res.string.msg_flash_call_sms_timer,
                        formatSmsTimer(viewState.smsSeconds),
                    )
                }

                else -> stringResource(Res.string.action_flash_call_sms)
            }
        TextButton(
            text = smsButtonText,
            enabled = viewState.isSmsEnabled,
            elevated = false,
            onClick = { onAction(FlashCallState.Action.SmsClick) },
        )
    }
}

@Composable
private fun FlashCallEffect(
    effects: List<FlashCallState.Event>,
    successLoginDirection: SuccessLoginDirection,
    back: () -> Unit,
    goToConfirm: (phoneNumber: String, successLoginDirection: SuccessLoginDirection) -> Unit,
    goBackToProfileFragment: () -> Unit,
    goToCreateOrderFragment: () -> Unit,
    showErrorMessage: (String) -> Unit,
    consumeEffects: () -> Unit,
    openExternalSource: OpenExternalSource,
) {
    LaunchedEffect(effects) {
        effects.forEach { effect ->
            when (effect) {
                is FlashCallState.Event.OpenDialer -> {
                    openExternalSource.openPhone(PHONE_LINK + effect.phoneNumber)
                }

                is FlashCallState.Event.NavigateToConfirm -> {
                    goToConfirm(effect.phoneNumber, successLoginDirection)
                }

                FlashCallState.Event.NavigateBackToProfile -> goBackToProfileFragment()
                FlashCallState.Event.NavigateToCreateOrder -> goToCreateOrderFragment()
                FlashCallState.Event.NavigateBack -> back()
                FlashCallState.Event.ShowTooManyRequestsError -> {
                    showErrorMessage(getString(Res.string.error_login_too_many_requests))
                }

                FlashCallState.Event.ShowSomethingWentWrongError -> {
                    showErrorMessage(getString(Res.string.error_something_went_wrong))
                }
            }
        }
        consumeEffects()
    }
}

private fun formatSmsTimer(seconds: Int): String {
    val minutes = (seconds / 60).toString().padStart(2, '0')
    val remainingSeconds = (seconds % 60).toString().padStart(2, '0')

    return "$minutes:$remainingSeconds"
}

@Preview(showBackground = true)
@Composable
private fun FlashCallWaitingPreview() {
    FoodDeliveryTheme {
        FlashCallScreen(
            viewState = previewState(),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FlashCallSmsAvailablePreview() {
    FoodDeliveryTheme {
        FlashCallScreen(
            viewState = previewState(smsSeconds = 0),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FlashCallTimeoutPreview() {
    FoodDeliveryTheme {
        FlashCallScreen(
            viewState = previewState(smsSeconds = 0, isTimeout = true),
            onAction = {},
        )
    }
}

private fun previewState(
    smsSeconds: Int = 20,
    isTimeout: Boolean = false,
) = FlashCallState.ViewDataState(
    phoneNumber = "+7 (901) 058-99-62",
    callPhone = "+78005008275",
    callPhonePretty = "+7 (800) 500-8275",
    smsSeconds = smsSeconds,
    isTimeout = isTimeout,
)
