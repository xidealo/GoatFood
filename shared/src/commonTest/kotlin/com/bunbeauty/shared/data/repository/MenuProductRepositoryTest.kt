package com.bunbeauty.shared.data.repository

import com.bunbeauty.core.ApiError
import com.bunbeauty.core.ApiResult
import com.bunbeauty.shared.data.dao.addition.IAdditionDao
import com.bunbeauty.shared.data.dao.addition_group.IAdditionGroupDao
import com.bunbeauty.shared.data.dao.category.ICategoryDao
import com.bunbeauty.shared.data.dao.menu_product.IMenuProductDao
import com.bunbeauty.shared.data.dao.menu_product_category_reference.IMenuProductCategoryReferenceDao
import com.bunbeauty.shared.data.mapper.menuProduct.IMenuProductMapper
import com.bunbeauty.shared.data.network.api.NetworkConnector
import com.bunbeauty.shared.data.network.model.ListServer
import com.bunbeauty.shared.data.network.model.MenuProductServer
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MenuProductRepositoryTest {
    private val networkConnector: NetworkConnector = mock()
    private val menuProductDao: IMenuProductDao = mock()
    private val categoryDao: ICategoryDao = mock()
    private val menuProductCategoryReferenceDao: IMenuProductCategoryReferenceDao = mock()
    private val menuProductMapper: IMenuProductMapper = mock()
    private val additionDao: IAdditionDao = mock()
    private val additionGroupDao: IAdditionGroupDao = mock()

    private val repository =
        MenuProductRepository(
            networkConnector = networkConnector,
            menuProductDao = menuProductDao,
            categoryDao = categoryDao,
            menuProductCategoryReferenceDao = menuProductCategoryReferenceDao,
            menuProductMapper = menuProductMapper,
            additionDao = additionDao,
            additionGroupDao = additionGroupDao,
        )

    @Test
    fun `network failure returns local menu marked as cache`() =
        runTest {
            everySuspend { networkConnector.getMenuProductListByCafe(CAFE_UUID) } returns
                ApiResult.Error(ApiError())
            everySuspend { menuProductDao.getMenuProductWithCategoryList() } returns emptyList()
            every { menuProductMapper.toMenuProductList(emptyList()) } returns emptyList()

            val result = repository.getMenuProductList(cafeUuid = CAFE_UUID)

            assertTrue(result.isFromCache)
            assertTrue(result.menuProductList.isEmpty())
        }

    @Test
    fun `forced refresh requests network even when memory cache exists`() =
        runTest {
            everySuspend { networkConnector.getMenuProductListByCafe(CAFE_UUID) } returns
                ApiResult.Success(ListServer<MenuProductServer>(count = 0, results = emptyList()))
            every { menuProductMapper.toCategoryEntityList(emptyList()) } returns emptyList()
            every { menuProductMapper.toAdditionGroupEntityList(emptyList()) } returns emptyList()
            every { menuProductMapper.toAdditionEntityList(emptyList()) } returns emptyList()
            everySuspend { categoryDao.insertCategoryList(emptyList()) } returns Unit
            everySuspend { menuProductDao.insertMenuProductList(emptyList()) } returns Unit
            everySuspend { additionGroupDao.insertList(emptyList()) } returns Unit
            everySuspend { additionDao.insertList(emptyList()) } returns Unit
            everySuspend { menuProductCategoryReferenceDao.updateMenuProductReferenceList(emptyList()) } returns Unit
            everySuspend { menuProductDao.getMenuProductWithCategoryList() } returns emptyList()
            every { menuProductMapper.toMenuProductList(emptyList()) } returns emptyList()

            val networkResult = repository.getMenuProductList(cafeUuid = CAFE_UUID)
            assertFalse(networkResult.isFromCache)

            everySuspend { networkConnector.getMenuProductListByCafe(CAFE_UUID) } returns
                ApiResult.Error(ApiError())
            val cachedResult = repository.getMenuProductList(cafeUuid = CAFE_UUID, forceRefresh = true)

            assertTrue(cachedResult.isFromCache)
            verifySuspend(mode = VerifyMode.exactly(2)) {
                networkConnector.getMenuProductListByCafe(CAFE_UUID)
            }
        }

    private companion object {
        const val CAFE_UUID = "cafe-uuid"
    }
}
