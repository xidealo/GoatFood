package com.bunbeauty.shared.domain.feature.review

import com.bunbeauty.analytic.AnalyticService
import com.bunbeauty.analytic.event.review.AppReviewErrorEvent
import com.bunbeauty.analytic.event.review.AppReviewFinishEvent
import com.bunbeauty.analytic.event.review.AppReviewLaunchEvent
import com.bunbeauty.analytic.event.review.AppReviewRequestEvent
import com.bunbeauty.core.Logger
import com.bunbeauty.core.domain.review.AppReviewManager
import com.bunbeauty.core.domain.review.AppReviewSource
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import platform.Foundation.NSUserDefaults
import platform.posix.time

private const val APP_REVIEW_LOG_TAG = "AppReviewManager"
private const val LAUNCH_STAGE = "launch"
private const val NO_ACTIVE_SCENE_ERROR = "no_active_scene"
private const val UNKNOWN_ERROR = "unknown"
private const val LAST_ORDER_UUID_KEY = "app_review_last_order_uuid"
private const val LAST_REQUEST_TIMESTAMP_KEY = "app_review_last_request_timestamp"

class IosAppReviewManager(
    private val analyticService: AnalyticService,
) : AppReviewManager {
    private val storage = IosAppReviewStorage()
    private val requestMutex = Mutex()
    private var launcher: ((AppReviewSource) -> Boolean)? = null

    @OptIn(ExperimentalForeignApi::class)
    private val currentTimeSeconds: () -> Long = { time(null) }

    fun register(launcher: (AppReviewSource) -> Boolean) {
        this.launcher = launcher
    }

    fun unregister() {
        launcher = null
    }

    override suspend fun request(
        orderUuid: String,
        source: AppReviewSource,
    ) {
        requestMutex.withLock {
            val currentLauncher = launcher ?: return
            val lastRequest = storage.getLastRequest()
            val currentTime = currentTimeSeconds()
            if (!shouldRequestAppReview(
                    orderUuid = orderUuid,
                    lastOrderUuid = lastRequest?.orderUuid,
                    lastRequestTimestamp = lastRequest?.timestamp,
                    currentTimeSeconds = currentTime,
                )
            ) {
                return
            }

            storage.saveRequest(
                StoredIosAppReviewRequest(
                    orderUuid = orderUuid,
                    timestamp = currentTime,
                ),
            )
            val analyticSource = source.toAnalyticValue()
            analyticService.sendEvent(AppReviewRequestEvent(source = analyticSource))
            analyticService.sendEvent(AppReviewLaunchEvent(source = analyticSource))

            val launched =
                try {
                    currentLauncher(source)
                } catch (throwable: Throwable) {
                    Logger.logE(APP_REVIEW_LOG_TAG, throwable.stackTraceToString())
                    sendError(source = analyticSource, error = throwable.toAnalyticError())
                    return
                }
            if (launched) {
                analyticService.sendEvent(AppReviewFinishEvent(source = analyticSource))
            } else {
                Logger.logE(APP_REVIEW_LOG_TAG, NO_ACTIVE_SCENE_ERROR)
                sendError(source = analyticSource, error = NO_ACTIVE_SCENE_ERROR)
            }
        }
    }

    private fun sendError(
        source: String,
        error: String,
    ) {
        analyticService.sendEvent(
            AppReviewErrorEvent(
                source = source,
                stage = LAUNCH_STAGE,
                error = error,
            ),
        )
    }

    private fun Throwable.toAnalyticError(): String = this::class.simpleName ?: UNKNOWN_ERROR

    private fun AppReviewSource.toAnalyticValue(): String = name.lowercase()
}

internal data class StoredIosAppReviewRequest(
    val orderUuid: String,
    val timestamp: Long,
)

internal class IosAppReviewStorage {
    private val userDefaults = NSUserDefaults.standardUserDefaults

    fun getLastRequest(): StoredIosAppReviewRequest? {
        val orderUuid = userDefaults.stringForKey(LAST_ORDER_UUID_KEY) ?: return null
        val timestamp = userDefaults.integerForKey(LAST_REQUEST_TIMESTAMP_KEY)
        if (timestamp == 0L) {
            return null
        }
        return StoredIosAppReviewRequest(orderUuid = orderUuid, timestamp = timestamp)
    }

    fun saveRequest(request: StoredIosAppReviewRequest) {
        userDefaults.setObject(request.orderUuid, LAST_ORDER_UUID_KEY)
        userDefaults.setInteger(request.timestamp, LAST_REQUEST_TIMESTAMP_KEY)
    }
}
