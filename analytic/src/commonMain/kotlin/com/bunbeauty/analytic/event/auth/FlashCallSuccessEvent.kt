package com.bunbeauty.analytic.event.auth

import com.bunbeauty.analytic.event.EventParameter
import com.bunbeauty.analytic.event.FoodDeliveryEvent

class FlashCallSuccessEvent(direction: String) :
    FoodDeliveryEvent(
        category = "auth",
        action = "flash_call_ok",
        params =
            listOf(
                EventParameter(
                    key = "direction",
                    value = direction,
                ),
            ),
    )
