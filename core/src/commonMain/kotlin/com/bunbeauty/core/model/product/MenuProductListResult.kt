package com.bunbeauty.core.model.product

data class MenuProductListResult(
    val menuProductList: List<MenuProduct>,
    val isFromCache: Boolean,
)
