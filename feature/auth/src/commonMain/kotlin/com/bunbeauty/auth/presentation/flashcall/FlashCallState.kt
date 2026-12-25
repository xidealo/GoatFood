package com.bunbeauty.auth.presentation.flashcall

import com.bunbeauty.core.base.BaseAction
import com.bunbeauty.core.base.BaseEvent
import com.bunbeauty.core.base.BaseViewDataState
import com.bunbeauty.core.model.FlashCall
import com.bunbeauty.core.model.SuccessLoginDirection

interface FlashCallState {
    data class ViewDataState(
        val phoneNumber: String = "",
        val callPhone: String = "",
        val callPhonePretty: String = "",
        val callPhone2: String? = null,
        val callPhone2Pretty: String? = null,
        val smsSeconds: Int = 20,
        val isSmsLoading: Boolean = false,
        val isTimeout: Boolean = false,
    ) : BaseViewDataState {
        val isSmsEnabled: Boolean
            get() = smsSeconds == 0 && !isSmsLoading
    }

    sealed interface Event : BaseEvent {
        data class OpenDialer(
            val phoneNumber: String,
        ) : Event

        data class NavigateToConfirm(
            val phoneNumber: String,
        ) : Event

        data object NavigateBackToProfile : Event

        data object NavigateToCreateOrder : Event

        data object NavigateBack : Event

        data object ShowTooManyRequestsError : Event

        data object ShowSomethingWentWrongError : Event
    }

    sealed interface Action : BaseAction {
        data class Init(
            val phoneNumber: String,
            val flashCall: FlashCall,
            val direction: SuccessLoginDirection,
        ) : Action

        data object CallClick : Action

        data object BackupCallClick : Action

        data object SmsClick : Action

        data object BackClick : Action
    }
}
