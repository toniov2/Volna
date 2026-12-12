package com.example.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Provides safe bottom padding so scrollable screens remain clear of the floating
 * Mini-Player and Navigation Bar.
 */
val LocalBottomOverlayPadding = compositionLocalOf { 172.dp }

/**
 * Controls whether interactive chips, buttons, and player gestures emit subtle haptic feedback.
 */
val LocalHapticsEnabled = compositionLocalOf { true }
