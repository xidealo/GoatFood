package com.bunbeauty.analytic.event.auth

import com.bunbeauty.analytic.event.FoodDeliveryEvent

class FlashCallShowEvent :
    FoodDeliveryEvent(
        category = "auth",
        action = "flash_call_show",
    )
