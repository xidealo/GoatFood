package com.bunbeauty.shared.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navOptions
import com.bunbeauty.shared.ui.navigation.cafelist.cafeListScreenRoute
import com.bunbeauty.shared.ui.navigation.cafelist.navigateToCafeListScreen
import com.bunbeauty.shared.ui.navigation.confirm.confirmScreenRoute
import com.bunbeauty.shared.ui.navigation.confirm.navigateToConfirmScreen
import com.bunbeauty.shared.ui.navigation.consumercart.ConsumerCartScreenDestination
import com.bunbeauty.shared.ui.navigation.consumercart.consumerCartScreenRoute
import com.bunbeauty.shared.ui.navigation.consumercart.navigateConsumerCartScreen
import com.bunbeauty.shared.ui.navigation.createaddress.createAddressScreenRoute
import com.bunbeauty.shared.ui.navigation.createaddress.navigateToCreateAddressScreenDestination
import com.bunbeauty.shared.ui.navigation.createorder.createOrderScreenRoute
import com.bunbeauty.shared.ui.navigation.createorder.navigateToCreateOrderScreen
import com.bunbeauty.shared.ui.navigation.flashcall.flashCallScreenRoute
import com.bunbeauty.shared.ui.navigation.flashcall.navigateToFlashCallScreen
import com.bunbeauty.shared.ui.navigation.legal.privacyPolicyScreenRoute
import com.bunbeauty.shared.ui.navigation.legal.termsOfServiceScreenRoute
import com.bunbeauty.shared.ui.navigation.legal.userAgreementScreenRoute
import com.bunbeauty.shared.ui.navigation.login.loginScreenRoute
import com.bunbeauty.shared.ui.navigation.login.navigateToLoginScreen
import com.bunbeauty.shared.ui.navigation.menu.MENU_SCROLL_TO_TOP_KEY
import com.bunbeauty.shared.ui.navigation.menu.MenuScreenDestination
import com.bunbeauty.shared.ui.navigation.menu.menuScreenRoute
import com.bunbeauty.shared.ui.navigation.menu.navigateToMenuScreen
import com.bunbeauty.shared.ui.navigation.orderdetails.navigateToOrderDetailsScreen
import com.bunbeauty.shared.ui.navigation.orderdetails.orderDetailsScreenRoute
import com.bunbeauty.shared.ui.navigation.orderlist.navigateToOrderListScreen
import com.bunbeauty.shared.ui.navigation.orderlist.orderListScreenRoute
import com.bunbeauty.shared.ui.navigation.productdetails.navigateToProductDetailsScreen
import com.bunbeauty.shared.ui.navigation.productdetails.productDetailsScreenRoute
import com.bunbeauty.shared.ui.navigation.profile.ProfileScreenDestination
import com.bunbeauty.shared.ui.navigation.profile.navigateToProfileScreen
import com.bunbeauty.shared.ui.navigation.profile.profileScreenRoute
import com.bunbeauty.shared.ui.navigation.selectcity.navigateToSelectCityScreen
import com.bunbeauty.shared.ui.navigation.selectcity.selectCityScreenRoute
import com.bunbeauty.shared.ui.navigation.settings.navigateToSettingsScreen
import com.bunbeauty.shared.ui.navigation.settings.settingsScreenRoute
import com.bunbeauty.shared.ui.navigation.splash.SplashScreenDestination
import com.bunbeauty.shared.ui.navigation.splash.splashScreenRoute
import com.bunbeauty.shared.ui.navigation.update.navigateToUpdateScreen
import com.bunbeauty.shared.ui.navigation.update.updateScreenRoute
import com.bunbeauty.shared.ui.navigation.useraddresslist.navigateToUserAddressListScreen
import com.bunbeauty.shared.ui.navigation.useraddresslist.userAddressListScreenRoute

internal val emptyNavOptions = navOptions { }

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.foodDeliveryNavGraphBuilder(
    navController: NavController,
    showInfoMessage: (String, Int) -> Unit,
    showErrorMessage: (String) -> Unit,
) {
    val back = navController.backAction()

    cafeListScreenRoute(
        back = back,
    )

    splashScreenRoute(
        goToUpdateFragment = {
            navController.navigateToUpdateScreen(emptyNavOptions)
        },
        goToSelectCityFragment = {
            navController.navigateToSelectCityScreen(emptyNavOptions)
        },
        goToMenuFragment = {
            navController.navigateToMenuScreen(
                navOptions =
                    navOptions {
                        popUpTo(SplashScreenDestination) {
                            inclusive = true
                        }
                    },
            )
        },
    )

    updateScreenRoute()

    menuScreenRoute(
        goToProductDetailsFragment = { uuid, name, productDetailsOpenedFrom ->
            navController.navigateToProductDetailsScreen(
                uuid = uuid,
                name = name,
                productDetailsOpenedFrom = productDetailsOpenedFrom,
                additionUuidList = emptyList(),
                cartProductUuid = null,
                navOptions = emptyNavOptions,
            )
        },
        goToProfile = {
            navController.navigateToProfileScreen(emptyNavOptions)
        },
        goToConsumerCart = {
            navController.navigateConsumerCartScreen(emptyNavOptions)
        },
        goToOrderDetailsFragment = { orderUuid ->
            navController.navigateToOrderDetailsScreen(
                navOptions = emptyNavOptions,
                orderUuid = orderUuid,
            )
        },
        showErrorMessage = showErrorMessage,
        showInfoMessage = showInfoMessage,
    )
    productDetailsScreenRoute(
        back = back,
        showErrorMessage = showErrorMessage,
        showInfoMessage = showInfoMessage,
    )
    orderDetailsScreenRoute(back = back)
    settingsScreenRoute(
        back = back,
        showErrorMessage = showErrorMessage,
        showInfoMessage = showInfoMessage,
    )
    userAgreementScreenRoute(back = back)
    privacyPolicyScreenRoute(back = back)
    termsOfServiceScreenRoute(back = back)
    createAddressScreenRoute(
        back = back,
        showErrorMessage = showErrorMessage,
        showInfoMessage = showInfoMessage,
    )
    orderListScreenRoute(
        back = back,
        goToOrderDetails = { orderUuid ->
            navController.navigateToOrderDetailsScreen(
                navOptions = emptyNavOptions,
                orderUuid = orderUuid,
            )
        },
    )

    consumerCartScreenRoute(
        back = back,
        goToMenuFragment = back,
        goToCreateOrderFragment = {
            navController.navigateToCreateOrderScreen(emptyNavOptions)
        },
        goToLoginFragment = { successLoginDirection ->
            navController.navigateToLoginScreen(
                navOptions = emptyNavOptions,
                successLoginDirection = successLoginDirection,
            )
        },
        goToProductFragment = {
            uuid,
            name,
            productDetailsOpenedFrom,
            additionUuidList,
            cartProductUuid,
            ->
            navController.navigateToProductDetailsScreen(
                uuid = uuid,
                name = name,
                productDetailsOpenedFrom = productDetailsOpenedFrom,
                additionUuidList = additionUuidList,
                cartProductUuid = cartProductUuid,
                navOptions = emptyNavOptions,
            )
        },
        showErrorMessage = showErrorMessage,
    )
    selectCityScreenRoute(
        goToMenuFragment = {
            navController.navigateToMenuScreen(
                navOptions =
                    navOptions {
                        popUpTo(SplashScreenDestination) {
                            inclusive = true
                        }
                    },
            )
        },
    )
    createOrderScreenRoute(
        back = back,
        goToMenu = {
            navController
                .getBackStackEntry<MenuScreenDestination>()
                .savedStateHandle[MENU_SCROLL_TO_TOP_KEY] = true
            navController.popBackStack(
                route = MenuScreenDestination,
                inclusive = false,
            )
        },
        goToCreateAddress = {
            navController.navigateToCreateAddressScreenDestination(emptyNavOptions)
        },
        showErrorMessage = showErrorMessage,
        showInfoMessage = showInfoMessage,
    )
    userAddressListScreenRoute(
        back = back,
        goToCreateAddress = {
            navController.navigateToCreateAddressScreenDestination(emptyNavOptions)
        },
    )
    loginScreenRoute(
        back = back,
        goToFlashCall = { phoneNumber, flashCall, successLoginDirection ->
            navController.navigateToFlashCallScreen(
                phoneNumber = phoneNumber,
                flashCall = flashCall,
                successLoginDirection = successLoginDirection,
                navOptions = emptyNavOptions,
            )
        },
        showErrorMessage = showErrorMessage,
    )
    flashCallScreenRoute(
        back = back,
        goToConfirm = { phoneNumber, successLoginDirection ->
            navController.navigateToConfirmScreen(
                phoneNumber = phoneNumber,
                successLoginDirection = successLoginDirection,
                navOptions = emptyNavOptions,
            )
        },
        goBackToProfileFragment = {
            navController.navigateToProfileScreen(
                navOptions =
                    navOptions {
                        popUpTo<ProfileScreenDestination> {
                            inclusive = true
                            saveState = false
                        }
                    },
            )
        },
        goToCreateOrderFragment = {
            navController.navigateToCreateOrderScreen(
                navOptions =
                    navOptions {
                        popUpTo(ConsumerCartScreenDestination) {
                            inclusive = false
                        }
                    },
            )
        },
        showErrorMessage = showErrorMessage,
    )
    confirmScreenRoute(
        back = back,
        goBackToProfileFragment = {
            navController.navigateToProfileScreen(
                navOptions =
                    navOptions {
                        popUpTo<ProfileScreenDestination> {
                            inclusive = true
                            saveState = false
                        }
                    },
            )
        },
        goToCreateOrderFragment = {
            navController.navigateToCreateOrderScreen(
                navOptions =
                    navOptions {
                        popUpTo(ConsumerCartScreenDestination) {
                            inclusive = false
                        }
                    },
            )
        },
        showErrorMessage = showErrorMessage,
    )

    profileScreenRoute(
        back = back,
        goToUserAddress = {
            navController.navigateToUserAddressListScreen(emptyNavOptions)
        },
        goToLogin = { successLoginDirection ->
            navController.navigateToLoginScreen(emptyNavOptions, successLoginDirection)
        },
        goToOrdersFragment = {
            navController.navigateToOrderListScreen(emptyNavOptions)
        },
        goToSettingsFragment = {
            navController.navigateToSettingsScreen(emptyNavOptions)
        },
        goToCafeListFragment = {
            navController.navigateToCafeListScreen(emptyNavOptions)
        },
    )
}
