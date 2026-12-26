package com.bunbeauty.analytic.event.auth

import com.bunbeauty.analytic.event.FoodDeliveryEvent

class FlashCallSmsClickEvent :
    FoodDeliveryEvent(
        category = "auth",
        action = "flash_call_sms_click",
    )
