package com.bunbeauty.analytic.event.auth

import com.bunbeauty.analytic.event.EventParameter
import com.bunbeauty.analytic.event.FoodDeliveryEvent

class FlashCallErrorEvent(error: String) :
    FoodDeliveryEvent(
        category = "auth",
        action = "flash_call_err",
        params =
            listOf(
                EventParameter(
                    key = "error",
                    value = error,
                ),
            ),
    )
