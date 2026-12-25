package com.example.notemark.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Pull-to-refresh in which the content itself is pulled down, opening a gap that holds an
 * M3 Expressive [LoadingIndicator], instead of an indicator sliding in over the content.
 *
 * - While dragging, the content follows the pull, and the indicator grows and morphs with
 *   the pull progress.
 * - Released past [threshold], the content stays parked at the threshold while the indicator
 *   morphs and spins continuously, until [isRefreshing] turns false; then it springs back.
 * - The content gets rounded top corners over [gapColor], so the gap reads as its own surface.
 *
 * [onRefresh] must set [isRefreshing] to true straight away: on release the state starts
 * hiding, and only animates back to the threshold once [isRefreshing] is true.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NoteMarkPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    state: PullToRefreshState = rememberPullToRefreshState(),
    threshold: Dp = PullToRefreshDefaults.PositionalThreshold,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    gapColor: Color = lerp(containerColor, MaterialTheme.colorScheme.onSurface, 0.08f),
    cornerRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clipToBounds()
            .background(gapColor)
            .pullToRefresh(
                isRefreshing = isRefreshing,
                state = state,
                threshold = threshold,
                onRefresh = onRefresh,
            )
    ) {
        // The indicator lives behind the content and is revealed by the gap.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(threshold)
                .graphicsLayer {
                    val thresholdPx = threshold.toPx()
                    val progress = state.distanceFraction.coerceIn(0f, 1f)
                    // Keep the indicator centred in whatever part of the gap is open.
                    translationY = (pullOffset(state.distanceFraction, thresholdPx) - thresholdPx) / 2f
                    scaleX = progress
                    scaleY = progress
                    alpha = progress
                },
            contentAlignment = Alignment.Center,
        ) {
            if (isRefreshing) {
                // Indeterminate: morphs through the expressive shapes and spins.
                LoadingIndicator()
            } else {
                // Determinate: the shape morphs with how far the user has pulled.
                LoadingIndicator(progress = { state.distanceFraction.coerceIn(0f, 1f) })
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val progress = state.distanceFraction.coerceIn(0f, 1f)
                    translationY = pullOffset(state.distanceFraction, threshold.toPx())
                    val radius = cornerRadius.toPx() * progress
                    shape = RoundedCornerShape(topStart = radius, topEnd = radius)
                    clip = progress > 0f
                }
                .background(containerColor),
            content = content,
        )
    }
}

/**
 * How far the content is pushed down for a given pull fraction: it tracks the finger up to
 * the threshold, then resists, easing out to at most 1.5x the threshold.
 */
private fun pullOffset(distanceFraction: Float, thresholdPx: Float): Float {
    if (distanceFraction <= 1f) return distanceFraction.coerceAtLeast(0f) * thresholdPx
    val overshoot = (distanceFraction - 1f).coerceAtMost(2f)
    val tension = overshoot - overshoot * overshoot / 4f
    return thresholdPx * (1f + tension * 0.5f)
}
