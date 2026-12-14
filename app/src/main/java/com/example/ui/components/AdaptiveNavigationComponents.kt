package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

data class NavTabItem(
    val routeObj: Any,
    val qualifiedName: String,
    val label: String,
    val kind: NavTabKind,
    val testTag: String,
    val tabIndex: Int
)

/**
 * Clean container wrapper for top-level tab routes; page-level slide/scale/fade transitions
 * are driven smoothly by NavHost without double transforms or 3D perspective distortion.
 */
@Composable
fun TabPerspectiveTurnContainer(
    tabIndex: Int,
    activeTabIndex: Int,
    tabDirection: Int,
    transitionStyle: String,
    animationsLevel: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Parameters retained for API compatibility while NavHost owns the full-screen transition.
    @Suppress("UNUSED_EXPRESSION")
    tabIndex + activeTabIndex + tabDirection + transitionStyle.length + animationsLevel.length
    Box(modifier = modifier.fillMaxSize()) {
        content()
    }
}

/**
 * Pixel Player-inspired floating navigation pill with a steady outer capsule
 * and a smoothly gliding inner active-tab indicator.
 */
@Composable
fun FloatingPixelNavPill(
    items: List<NavTabItem>,
    currentRoute: String?,
    compact: Boolean,
    cornerRadius: Dp,
    animationsLevel: String,
    tapTickFor: (NavTabKind) -> Int,
    onNavigate: (Any) -> Unit,
    modifier: Modifier = Modifier,
    hasLiveBackdropBlur: Boolean = false,
    glassOpacity: Float = 0.72f,
    onPillBoundsInWindow: ((left: Float, top: Float, right: Float, bottom: Float) -> Unit)? = null
) {
    val density = LocalDensity.current
    val hostView = LocalView.current
    val windowLoc = remember { IntArray(2) }
    DisposableEffect(Unit) {
        onDispose { onPillBoundsInWindow?.invoke(0f, 0f, 0f, 0f) }
    }
    val pillShape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape((cornerRadius - 4.dp).coerceAtLeast(10.dp))

    val selectedIndex = items.indexOfFirst { it.qualifiedName == currentRoute }.coerceAtLeast(0)
    val slotBounds = remember { mutableStateMapOf<Int, Pair<Int, Int>>() }
    val activeSlot = slotBounds[selectedIndex]
    val targetIndicatorX = with(density) { (activeSlot?.first ?: 0).toDp() }
    val targetIndicatorW = with(density) { (activeSlot?.second ?: 0).toDp() }

    val animIndicatorX by animateDpAsState(
        targetValue = targetIndicatorX,
        animationSpec = if (animationsLevel == "minimal") {
            tween(120)
        } else {
            spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "navPillIndicatorX"
    )
    val animIndicatorW by animateDpAsState(
        targetValue = targetIndicatorW,
        animationSpec = if (animationsLevel == "minimal") {
            tween(120)
        } else {
            spring(
                dampingRatio = 0.80f,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "navPillIndicatorW"
    )

    val pillHeight = if (compact) 44.dp else 50.dp

    val pillAlpha = if (hasLiveBackdropBlur) glassOpacity.coerceIn(0.45f, 0.92f) else 0.96f
    val pillBorder = if (hasLiveBackdropBlur) {
        Color.White.copy(alpha = 0.24f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
    }

    Surface(
        shape = pillShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = pillAlpha),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = if (hasLiveBackdropBlur) 0.dp else 6.dp,
        border = BorderStroke(
            width = 0.8.dp,
            color = pillBorder
        ),
        modifier = modifier
            .widthIn(min = 260.dp, max = 440.dp)
            .onGloballyPositioned { coords ->
                if (coords.isAttached && onPillBoundsInWindow != null) {
                    val b = coords.boundsInRoot()
                    hostView.getLocationInWindow(windowLoc)
                    onPillBoundsInWindow.invoke(
                        windowLoc[0] + b.left,
                        windowLoc[1] + b.top,
                        windowLoc[0] + b.right,
                        windowLoc[1] + b.bottom
                    )
                }
            }
            .testTag("floating_nav_pill")
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = if (compact) 4.dp else 5.dp)
        ) {
            if (activeSlot != null && animIndicatorW > 0.dp) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = with(density) { animIndicatorX.roundToPx() },
                                y = 0
                            )
                        }
                        .width(animIndicatorW)
                        .height(pillHeight)
                        .clip(innerShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items.forEachIndexed { index, item ->
                    val selected = currentRoute == item.qualifiedName
                    val interactionSource = remember { MutableInteractionSource() }
                    val tintColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(200),
                        label = "pillTabTint"
                    )
                    val itemHighlightFallback = if (activeSlot == null && selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        Color.Transparent
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(pillHeight)
                            .onGloballyPositioned { coords ->
                                val x = coords.positionInParent().x.roundToInt()
                                val w = coords.size.width
                                if (slotBounds[index] != (x to w)) {
                                    slotBounds[index] = x to w
                                }
                            }
                            .clip(innerShape)
                            .background(itemHighlightFallback)
                            .expressivePressBounce(interactionSource, pressedScale = 1.06f)
                            .minimumInteractiveComponentSize()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onNavigate(item.routeObj) }
                            )
                            .padding(horizontal = if (compact) 14.dp else 16.dp)
                            .testTag(item.testTag)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            AnimatedBottomNavIcon(
                                kind = item.kind,
                                selected = selected,
                                tapTick = tapTickFor(item.kind),
                                tint = tintColor,
                                animationsLevel = animationsLevel
                            )
                            if (!compact || selected) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = tintColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

