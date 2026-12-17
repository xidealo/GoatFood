package com.bunbeauty.shared.domain.feature.review

internal const val APP_REVIEW_COOLDOWN_SECONDS = 90L * 24 * 60 * 60

internal fun shouldRequestAppReview(
    orderUuid: String,
    lastOrderUuid: String?,
    lastRequestTimestamp: Long?,
    currentTimeSeconds: Long,
): Boolean {
    if (lastOrderUuid == null || lastRequestTimestamp == null) {
        return true
    }
    if (lastOrderUuid == orderUuid) {
        return false
    }
    return currentTimeSeconds - lastRequestTimestamp >= APP_REVIEW_COOLDOWN_SECONDS
}
