package com.bunbeauty.domain.feature.city

import com.bunbeauty.core.domain.city.CityInteractor
import com.bunbeauty.core.domain.repo.CafeRepo
import com.bunbeauty.core.domain.repo.CityRepo
import com.bunbeauty.core.domain.repo.MenuProductRepo
import com.bunbeauty.getCity
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class CityInteractorTest {
    private val cityRepo: CityRepo = mock()
    private val cafeRepo: CafeRepo = mock()
    private val menuProductRepo: MenuProductRepo = mock()

    private val cityInteractor =
        CityInteractor(
            cityRepo = cityRepo,
            cafeRepo = cafeRepo,
            menuProductRepo = menuProductRepo,
        )

    @Test
    fun `changing city clears cafe and menu caches`() =
        runTest {
            everySuspend { cityRepo.getSelectedCityUuid() } returns "old-city"
            everySuspend { cityRepo.saveSelectedCityUuid(cityUuid = "new-city") } returns Unit
            every { cafeRepo.clearCache() } returns Unit
            every { menuProductRepo.clearCache() } returns Unit

            cityInteractor.saveSelectedCity(getCity(uuid = "new-city"))

            verifySuspend(mode = VerifyMode.exactly(1)) {
                cityRepo.saveSelectedCityUuid(cityUuid = "new-city")
            }
            verify(mode = VerifyMode.exactly(1)) { cafeRepo.clearCache() }
            verify(mode = VerifyMode.exactly(1)) { menuProductRepo.clearCache() }
        }

    @Test
    fun `selecting current city keeps cafe and menu caches`() =
        runTest {
            everySuspend { cityRepo.getSelectedCityUuid() } returns "current-city"
            everySuspend { cityRepo.saveSelectedCityUuid(cityUuid = "current-city") } returns Unit

            cityInteractor.saveSelectedCity(getCity(uuid = "current-city"))

            verify(mode = VerifyMode.exactly(0)) { cafeRepo.clearCache() }
            verify(mode = VerifyMode.exactly(0)) { menuProductRepo.clearCache() }
        }
}
