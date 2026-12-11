package com.bunbeauty.core.domain.menu_product

import com.bunbeauty.core.domain.cafe.GetSelectedCafeUseCase
import com.bunbeauty.core.domain.repo.MenuProductRepo
import com.bunbeauty.core.model.product.MenuProductListResult

interface GetMenuProductListUseCase {
    suspend operator fun invoke(forceRefresh: Boolean = false): MenuProductListResult
}

class GetMenuProductListUseCaseImpl(
    private val menuProductRepo: MenuProductRepo,
    private val getSelectedCafeUseCase: GetSelectedCafeUseCase,
) : GetMenuProductListUseCase {
    override suspend operator fun invoke(forceRefresh: Boolean): MenuProductListResult {
        val cafeUuid = getSelectedCafeUseCase().uuid
        val result =
            menuProductRepo.getMenuProductList(
                cafeUuid = cafeUuid,
                forceRefresh = forceRefresh,
            )
        return result.copy(
            menuProductList =
                result.menuProductList
                    .filter { menuProduct ->
                        menuProduct.visible
                    }.map { menuProduct ->
                        menuProduct.copy(
                            additionGroups =
                                menuProduct.additionGroups.filter { additionGroup ->
                                    additionGroup.isVisible
                                },
                        )
                    },
        )
    }
}
