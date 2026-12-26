package com.bunbeauty.shared.ui.navigation.flashcall

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeOut
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.bunbeauty.auth.ui.FlashCallRoute
import com.bunbeauty.core.model.FlashCall
import com.bunbeauty.core.model.SuccessLoginDirection
import com.bunbeauty.shared.ui.navigation.NavAnimationSpec.navAnimationSpecDurationForEnterFade
import com.bunbeauty.shared.ui.navigation.NavAnimationSpec.navAnimationSpecDurationForSlide
import kotlinx.serialization.Serializable

@Serializable
data class FlashCallScreenDestination(
    val phoneNumber: String,
    val callPhone: String,
    val callPhonePretty: String,
    val callPhone2: String?,
    val callPhone2Pretty: String?,
    val successLoginDirection: String,
)

fun NavController.navigateToFlashCallScreen(
    navOptions: NavOptions,
    phoneNumber: String,
    flashCall: FlashCall,
    successLoginDirection: SuccessLoginDirection,
) = navigate(
    route =
        FlashCallScreenDestination(
            phoneNumber = phoneNumber,
            callPhone = flashCall.callPhone,
            callPhonePretty = flashCall.callPhonePretty,
            callPhone2 = flashCall.callPhone2,
            callPhone2Pretty = flashCall.callPhone2Pretty,
            successLoginDirection = successLoginDirection.name,
        ),
    navOptions = navOptions,
)

fun NavGraphBuilder.flashCallScreenRoute(
    back: () -> Unit,
    goToConfirm: (phoneNumber: String, successLoginDirection: SuccessLoginDirection) -> Unit,
    goBackToProfileFragment: () -> Unit,
    goToCreateOrderFragment: () -> Unit,
    showErrorMessage: (String) -> Unit,
) {
    composable<FlashCallScreenDestination>(
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                navAnimationSpecDurationForSlide,
            )
        },
        exitTransition = {
            fadeOut(
                animationSpec = navAnimationSpecDurationForEnterFade,
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                navAnimationSpecDurationForSlide,
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                navAnimationSpecDurationForSlide,
            )
        },
    ) { backStackEntry ->
        val args = backStackEntry.toRoute<FlashCallScreenDestination>()

        FlashCallRoute(
            phoneNumber = args.phoneNumber,
            flashCall =
                FlashCall(
                    callPhone = args.callPhone,
                    callPhonePretty = args.callPhonePretty,
                    callPhone2 = args.callPhone2,
                    callPhone2Pretty = args.callPhone2Pretty,
                ),
            successLoginDirection = SuccessLoginDirection.valueOf(args.successLoginDirection),
            back = back,
            goToConfirm = goToConfirm,
            goBackToProfileFragment = goBackToProfileFragment,
            goToCreateOrderFragment = goToCreateOrderFragment,
            showErrorMessage = showErrorMessage,
        )
    }
}
