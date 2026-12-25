package com.callagent.gateway.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * AgentCall Color Palette
 * Inspired by Linear (dark modern UI) + ElevenLabs (warm accents)
 */

// Background - Dark base
val Background = Color(0xFF111827)           // Near-black background
val BackgroundElevated = Color(0xFF1F2937)  // Card surfaces
val BackgroundSurface = Color(0xFF1B1B1F)   // Modal/sheet surfaces

// Primary - Teal (accent)
val Primary = Color(0xFF0F766E)             // Main teak accent
val PrimaryDark = Color(0xFF115E59)         // Darker variant
val PrimaryLight = Color(0xFF14B8A6)       // Lighter accent

// Secondary - Warm coral (ElevenLabs influence)
val Secondary = Color(0xFFF97316)           // Warm orange
val SecondaryDark = Color(0xFFE8620C)
val SecondaryLight = Color(0xFFFB923C)

// Accent colors
val AccentPink = Color(0xFFEC4899)          // Pink highlights
val AccentRed = Color(0xFFEF4444)           // Error/red
val AccentGreen = Color(0xFF22C55E)         // Success green

// Text
val TextPrimary = Color(0xFFF9FAFB)         // White-ish primary
val TextSecondary = Color(0xFF9CA3AF)       // Gray secondary
val TextMuted = Color(0xFF6B7280)           // Muted text

// Borders
val Border = Color(0xFF374151)              // Subtle borders
val BorderFocus = Color(0xFF0F766E)         // Focus ring color

// Status colors
val Success = Color(0xFF22C55E)
val Warning = Color(0xFFF59E0B)
val Error = Color(0xFFEF4444)
val Info = Color(0xFF3B82F6)

// Call states
val CallActive = Color(0xFF22C55E)          // Green - active call
val CallIncoming = Color(0xFF3B82F6)        // Blue - incoming
val CallEnded = Color(0xFF6B7280)           // Gray - ended
val CallDeclined = Color(0xFFEF4444)        // Red - declined

// Glass effect (for cards)
val GlassBackground = Color(0x1AFFFFFF)      // Slight white tint

// Keyboard
val KeyBackground = Color(0xFF374151)
val KeyPressed = Color(0xFF4B5563)

// Tab bar
val TabActive = Color(0xFF14B8A6)           // Teal active tab (matches icon color)
val TabInactive = Color(0xFF6B7280)         // Gray inactive
