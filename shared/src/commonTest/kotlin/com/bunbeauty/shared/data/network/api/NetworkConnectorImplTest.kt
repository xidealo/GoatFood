package com.bunbeauty.shared.data.network.api

import com.bunbeauty.shared.data.CompanyUuidProvider
import com.bunbeauty.shared.data.UuidGenerator
import com.bunbeauty.shared.data.network.logger.NetworkErrorLogger
import com.bunbeauty.shared.data.network.socket.SocketService
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeoutCapability
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class NetworkConnectorImplTest {
    @Test
    fun `requests blocking menu loading have five second timeouts`() =
        runTest {
            val requestTimeouts = mutableListOf<RequestTimeouts>()
            val engine =
                MockEngine { request ->
                    val timeout = request.getCapabilityOrNull(HttpTimeoutCapability)
                    requestTimeouts +=
                        RequestTimeouts(
                            request = timeout?.requestTimeoutMillis,
                            connect = timeout?.connectTimeoutMillis,
                            socket = timeout?.socketTimeoutMillis,
                        )
                    respond(content = "")
                }
            val client = HttpClient(engine)
            val networkConnector =
                NetworkConnectorImpl(
                    client = client,
                    socketService = SocketService(UuidGenerator(), client, Json.Default),
                    companyUuidProvider = CompanyUuidProvider(flavor = "papakarlo", isDebug = true),
                    errorLogger =
                        object : NetworkErrorLogger {
                            override fun logWarning(code: Int, message: String, throwable: Throwable) = Unit
                        },
                )

            networkConnector.getForceUpdateVersion()
            networkConnector.getMenuProductListByCafe(cafeUuid = "cafe")
            networkConnector.getCityList()
            networkConnector.getCafeListByCityUuid(cityUuid = "city")
            networkConnector.getDiscount()
            networkConnector.getLastOrder(token = "token")
            networkConnector.getSettings(token = "token")
            networkConnector.getFavoriteList(token = "token")

            assertEquals(8, requestTimeouts.size)
            requestTimeouts.forEach { timeouts ->
                assertEquals(EXPECTED_TIMEOUT, timeouts.request)
                assertEquals(EXPECTED_TIMEOUT, timeouts.connect)
                assertEquals(EXPECTED_TIMEOUT, timeouts.socket)
            }
            client.close()
        }

    private data class RequestTimeouts(
        val request: Long?,
        val connect: Long?,
        val socket: Long?,
    )

    private companion object {
        const val EXPECTED_TIMEOUT = 5000L
    }
}
