package com.callagent.gateway.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * AgentCall Color Palette
 * Inspired by Linear (dark modern UI) + ElevenLabs (warm accents)
 */

// Background - Dark blue base matching app screens
val Background = Color(0xFF0F172A)           // Dark blue background (from inline screens)
val BackgroundElevated = Color(0xFF1E293B)  // Elevated surfaces
val BackgroundSurface = Color(0xFF1B1B1F)   // Modal/sheet surfaces

// Primary - Blue (matching app screens)
val Primary = Color(0xFF0EA5E9)             // Main blue accent (matches inline Primary)
val PrimaryDark = Color(0xFF0284C7)         // Darker blue variant
val PrimaryLight = Color(0xFF38BDF8)       // Lighter blue accent (matches inline PrimaryLight)

// Secondary - Blue variants for Material theming
val Secondary = Color(0xFF3B82F6)             // Bright blue for secondary UI
val SecondaryDark = Color(0xFF2563EB)         // Darker blue variant  
val SecondaryLight = Color(0xFF60A5FA)        // Lighter blue variant

// Text
val TextPrimary = Color(0xFFF1F5F9)         // White-ish primary
val TextSecondary = Color(0xFFCBD5E1)       // Gray secondary
val TextMuted = Color(0xFF94A3B8)           // Muted text

// Status colors
val Success = Color(0xFF10B981)
val Warning = Color(0xFFF59E0B)
val Error = Color(0xFFEF4444)
val Info = Color(0xFF3B82F6)

// Borders
val Border = Color(0xFF334155)              // Subtle borders
val BorderFocus = Color(0xFF0EA5E9)         // Focus ring color (blue)

// Call states
val CallActive = Color(0xFF22C55E)          // Green - active call
val CallIncoming = Color(0xFF3B82F6)        // Blue - incoming
val CallEnded = Color(0xFF6B7280)           // Gray - ended
val CallDeclined = Color(0xFFEF4444)        // Red - declined

// Keyboard
val KeyBackground = Color(0xFF374151)
val KeyPressed = Color(0xFF4B5563)

// Tab bar
val TabActive = Color(0xFF0EA5E9)           // Blue active tab
val TabInactive = Color(0xFF6B7280)         // Gray inactive
