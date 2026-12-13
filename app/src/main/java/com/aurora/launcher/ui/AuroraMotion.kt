package com.aurora.launcher.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

object AuroraMotion {
    const val FocusedScale = 1.06f
    const val SubtleFocusScale = 1.04f
    const val ScreenTransitionMillis = 280
    const val DrawerEnterMillis = 260
    const val DrawerExitMillis = 200
    const val DialogEnterMillis = 220
    const val AmbientTransitionMillis = 650
    const val HeroAdvanceMillis = 8_000L

    val FocusSpring: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    fun <T> transition(durationMillis: Int): TweenSpec<T> = tween(
        durationMillis = durationMillis,
        easing = FastOutSlowInEasing
    )
}
