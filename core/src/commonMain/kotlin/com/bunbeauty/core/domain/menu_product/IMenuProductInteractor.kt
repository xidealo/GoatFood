package com.bunbeauty.core.domain.menu_product

import com.bunbeauty.core.model.menu.MenuSection
import com.bunbeauty.core.model.product.MenuProduct
import kotlinx.coroutines.flow.Flow

data class MenuSectionListResult(
    val menuSectionList: List<MenuSection>,
    val isFromCache: Boolean,
)

interface IMenuProductInteractor {
    suspend fun getMenuSectionList(forceRefresh: Boolean = false): MenuSectionListResult

    fun observeMenuProductByUuid(menuProductUuid: String): Flow<MenuProduct?>
}
