package com.bunbeauty.shared.domain.feature.review

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppReviewRequestPolicyTest {
    @Test
    fun `allows first request`() {
        assertTrue(
            shouldRequestAppReview(
                orderUuid = ORDER_UUID,
                lastOrderUuid = null,
                lastRequestTimestamp = null,
                currentTimeSeconds = CURRENT_TIME_SECONDS,
            ),
        )
    }

    @Test
    fun `rejects repeated order`() {
        assertFalse(
            shouldRequestAppReview(
                orderUuid = ORDER_UUID,
                lastOrderUuid = ORDER_UUID,
                lastRequestTimestamp = CURRENT_TIME_SECONDS - APP_REVIEW_COOLDOWN_SECONDS,
                currentTimeSeconds = CURRENT_TIME_SECONDS,
            ),
        )
    }

    @Test
    fun `rejects new order during cooldown`() {
        assertFalse(
            shouldRequestAppReview(
                orderUuid = NEW_ORDER_UUID,
                lastOrderUuid = ORDER_UUID,
                lastRequestTimestamp = CURRENT_TIME_SECONDS - APP_REVIEW_COOLDOWN_SECONDS + 1,
                currentTimeSeconds = CURRENT_TIME_SECONDS,
            ),
        )
    }

    @Test
    fun `allows new order after cooldown`() {
        assertTrue(
            shouldRequestAppReview(
                orderUuid = NEW_ORDER_UUID,
                lastOrderUuid = ORDER_UUID,
                lastRequestTimestamp = CURRENT_TIME_SECONDS - APP_REVIEW_COOLDOWN_SECONDS,
                currentTimeSeconds = CURRENT_TIME_SECONDS,
            ),
        )
    }

    private companion object {
        const val ORDER_UUID = "order-uuid"
        const val NEW_ORDER_UUID = "new-order-uuid"
        const val CURRENT_TIME_SECONDS = 10_000_000L
    }
}
