package com.bunbeauty.analytic.event.auth

import com.bunbeauty.analytic.event.FoodDeliveryEvent

class FlashCallTimeoutEvent :
    FoodDeliveryEvent(
        category = "auth",
        action = "flash_call_timeout",
    )
