package com.bunbeauty.designsystem.ui.animation

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith

@OptIn(ExperimentalAnimationApi::class)
val slideInAndSlideOutVerticallyWithFadeAnimation =
    fadeIn(
        animationSpec =
            tween(
                durationMillis = 220,
                delayMillis = 90,
            ),
    ) +
        slideInVertically(
            animationSpec =
                tween(
                    durationMillis = 220,
                    delayMillis = 90,
                ),
        ) togetherWith fadeOut(
            animationSpec =
                tween(
                    durationMillis = 220,
                ),
        ) +
        slideOutVertically(
            animationSpec =
                tween(
                    durationMillis = 220,
                ),
        )
