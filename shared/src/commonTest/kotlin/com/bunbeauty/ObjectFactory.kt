package com.bunbeauty

import com.bunbeauty.core.model.addition.Addition
import com.bunbeauty.core.model.addition.AdditionGroup
import com.bunbeauty.core.model.addition.CartProductAddition
import com.bunbeauty.core.model.cafe.Cafe
import com.bunbeauty.core.model.cart.CartProduct
import com.bunbeauty.core.model.category.Category
import com.bunbeauty.core.model.city.City
import com.bunbeauty.core.model.payment_method.PaymentMethod
import com.bunbeauty.core.model.payment_method.PaymentMethodName
import com.bunbeauty.core.model.payment_method.SelectablePaymentMethod
import com.bunbeauty.core.model.product.MenuProduct
import com.bunbeauty.core.model.product.MenuProductListResult
import kotlin.String

fun getMenuProductListResult(
    menuProductList: List<MenuProduct>,
    isFromCache: Boolean = false,
) = MenuProductListResult(
    menuProductList = menuProductList,
    isFromCache = isFromCache,
)

fun getMenuProductListResult(vararg menuProducts: MenuProduct) =
    MenuProductListResult(
        menuProductList = menuProducts.toList(),
        isFromCache = false,
    )

fun getMenuProduct(
    uuid: String = "1",
    newPrice: Int = 0,
    oldPrice: Int? = null,
    categoryList: List<Category> = emptyList(),
    isRecommended: Boolean = false,
    visible: Boolean = true,
    additionGroups: List<AdditionGroup> = emptyList(),
) = MenuProduct(
    uuid = uuid,
    name = "Kapusta",
    newPrice = newPrice,
    oldPrice = oldPrice,
    utils = "г",
    nutrition = 1,
    description = "",
    comboDescription = "",
    photoLink = "",
    categoryList = categoryList,
    visible = visible,
    isRecommended = isRecommended,
    additionGroups = additionGroups,
)

fun getCartProduct(
    uuid: String = "1",
    count: Int = 0,
    menuProduct: MenuProduct = getMenuProduct(),
    cartProductAdditionList: List<CartProductAddition> = emptyList(),
) = CartProduct(
    uuid = uuid,
    count = count,
    product = menuProduct,
    additionList = cartProductAdditionList,
)

fun getCategoryProduct(
    uuid: String,
    name: String = "",
    priority: Int = 0,
) = Category(
    uuid = uuid,
    name = name,
    priority = priority,
)

fun getCartProductAddition(
    uuid: String = "1",
    additionUuid: String = "1",
    price: Int? = 100,
) = CartProductAddition(
    uuid = uuid,
    name = "",
    fullName = null,
    price = price,
    cartProductUuid = "",
    additionUuid = additionUuid,
    priority = null,
)

fun getAddition(
    uuid: String = "1",
    priority: Int = 0,
    additionGroupUuid: String = "",
    isVisible: Boolean = true,
    price: Int? = 0,
    isSelected: Boolean = false,
) = Addition(
    uuid = uuid,
    name = "",
    fullName = null,
    price = price,
    isSelected = isSelected,
    isVisible = isVisible,
    photoLink = "",
    additionGroupUuid = additionGroupUuid,
    priority = priority,
)

fun getAdditionGroup(
    uuid: String = "1",
    priority: Int = 0,
    additions: List<Addition> = emptyList(),
    isVisible: Boolean = true,
    singleChoice: Boolean = false,
) = AdditionGroup(
    uuid = uuid,
    name = "",
    isVisible = isVisible,
    priority = priority,
    additionList = additions,
    singleChoice = singleChoice,
)

fun getCity(
    uuid: String = "1",
    name: String = "",
    timeZone: String = "",
    isVisible: Boolean = true,
    singleChoice: Boolean = false,
) = City(
    uuid = uuid,
    name = name,
    timeZone = timeZone,
)

fun getCafe(
    uuid: String,
    workType: Cafe.WorkType = Cafe.WorkType.DELIVERY_AND_PICKUP,
    workload: Cafe.Workload = Cafe.Workload.LOW,
    additionalUtensils: Boolean = false,
) = Cafe(
    uuid = uuid,
    fromTime = 0,
    toTime = 0,
    phone = "phone",
    address = "address",
    latitude = 0.0,
    longitude = 0.0,
    cityUuid = "cityUuid",
    isVisible = true,
    workType = workType,
    workload = workload,
    additionalUtensils = additionalUtensils,
)

fun getSelectablePaymentMethod(
    paymentMethod: PaymentMethod,
    isSelected: Boolean,
) = SelectablePaymentMethod(
    paymentMethod = paymentMethod,
    isSelected = isSelected,
)

fun getPaymentMethod(
    uuid: String = "",
    name: PaymentMethodName = PaymentMethodName.CASH,
    valueToShow: String? = null,
    valueToCopy: String? = null,
) = PaymentMethod(
    uuid = uuid,
    name = name,
    valueToShow = valueToShow,
    valueToCopy = valueToCopy,
)
