package com.bunbeauty.analytic.event.auth

import com.bunbeauty.analytic.event.FoodDeliveryEvent

class FlashCallClickEvent :
    FoodDeliveryEvent(
        category = "auth",
        action = "flash_call_click",
    )
