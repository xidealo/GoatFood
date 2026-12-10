package com.bunbeauty.core.domain.city

import com.bunbeauty.core.model.city.City
import com.bunbeauty.core.model.city.SelectableCity
import com.bunbeauty.core.domain.repo.CafeRepo
import com.bunbeauty.core.domain.repo.CityRepo
import com.bunbeauty.core.domain.repo.MenuProductRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CityInteractor(
    private val cityRepo: CityRepo,
    private val cafeRepo: CafeRepo,
    private val menuProductRepo: MenuProductRepo,
) : ICityInteractor {
    override suspend fun getCityList(): List<City>? = cityRepo.getCityList().ifEmpty { null }

    override suspend fun checkIsCitySelected(): Boolean =
        !cityRepo.getSelectedCityUuid().isNullOrBlank()

    override suspend fun saveSelectedCity(city: City) {
        val previousCityUuid = cityRepo.getSelectedCityUuid()
        cityRepo.saveSelectedCityUuid(cityUuid = city.uuid)
        if (previousCityUuid != city.uuid) {
            cafeRepo.clearCache()
            menuProductRepo.clearCache()
        }
    }

    override fun observeCityList(): Flow<List<SelectableCity>> =
        cityRepo
            .observeCityList()
            .map { cityList ->
                cityList.map { city ->
                    SelectableCity(
                        city = city,
                        isSelected = cityRepo.getSelectedCityUuid() == city.uuid,
                    )
                }
            }
}
