package com.anuragkanojiya.myhealthpassport.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.glance.color.ColorProvider

// Light Theme Colors
val LightPrimary = Color(0xFF0061A4)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD1E4FF)
val LightOnPrimaryContainer = Color(0xFF001D36)

val LightSecondary = Color(0xFF535F70)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFD7E3F7)
val LightOnSecondaryContainer = Color(0xFF101C2B)

val LightTertiary = Color(0xFF6B5778)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFF2DAFF)
val LightOnTertiaryContainer = Color(0xFF251431)

val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)

val LightBackground = Color(0xFFFDFCFF)
val LightOnBackground = Color(0xFF1A1C1E)
val LightSurface = Color(0xFFFDFCFF)
val LightOnSurface = Color(0xFF1A1C1E)
val LightSurfaceVariant = Color(0xFFDFE2EB)
val LightOnSurfaceVariant = Color(0xFF43474E)
val LightOutline = Color(0xFF73777F)

// Dark Theme Colors
val DarkPrimary = Color(0xFF9ECAFF)
val DarkOnPrimary = Color(0xFF003258)
val DarkPrimaryContainer = Color(0xFF00497D)
val DarkOnPrimaryContainer = Color(0xFFD1E4FF)

val DarkSecondary = Color(0xFFBBC7DB)
val DarkOnSecondary = Color(0xFF253140)
val DarkSecondaryContainer = Color(0xFF3B4858)
val DarkOnSecondaryContainer = Color(0xFFD7E3F7)

val DarkTertiary = Color(0xFFD6BEE4)
val DarkOnTertiary = Color(0xFF3B2948)
val DarkTertiaryContainer = Color(0xFF523F5F)
val DarkOnTertiaryContainer = Color(0xFFF2DAFF)

val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

val DarkBackground = Color(0xFF1A1C1E)
val DarkOnBackground = Color(0xFFE2E2E6)
val DarkSurface = Color(0xFF1A1C1E)
val DarkOnSurface = Color(0xFFE2E2E6)
val DarkSurfaceVariant = Color(0xFF43474E)
val DarkOnSurfaceVariant = Color(0xFFC3C7CF)
val DarkOutline = Color(0xFF8D9199)

// Brand specific (e.g. for gradients)
val HealthBlue = Color(0xFF00BCD4)
val HealthBlueDark = Color(0xFF1E88E5)

// Glance widgets cannot read MaterialTheme, so keep their day/night palette centralized here.
val WidgetBackground = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF151C28))
val WidgetTitle = ColorProvider(day = Color(0xFF0F172A), night = Color(0xFFFFFFFF))
val WidgetSubtitle = ColorProvider(day = Color(0xFF64748B), night = Color(0xFF94A3B8))
val WidgetFooter = ColorProvider(day = Color(0xFF94A3B8), night = Color(0xFF64748B))
val WidgetPrimary = ColorProvider(day = Color(0xFF0284C7), night = Color(0xFF38BDF8))
val WidgetProgressTrack = ColorProvider(day = Color(0xFFE2E8F0), night = Color(0xFF1E293B))
val WidgetButtonContent = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF0F172A))
val WidgetSuccessBackground = ColorProvider(day = Color(0xFFDCFCE7), night = Color(0xFF14532D))
val WidgetSuccessText = ColorProvider(day = Color(0xFF166534), night = Color(0xFF86EFAC))
val WidgetUpcomingBackground = ColorProvider(day = Color(0xFFF1F5F9), night = Color(0xFF334155))
val WidgetUpcomingText = ColorProvider(day = Color(0xFF475569), night = Color(0xFF94A3B8))
val WidgetMedicationCard = ColorProvider(day = Color(0xFFF0F9FF), night = Color(0xFF1E293B))
val WidgetTaken = ColorProvider(day = Color(0xFF10B981), night = Color(0xFF34D399))
val WidgetInactive = ColorProvider(day = Color(0xFF94A3B8), night = Color(0xFF64748B))
val WidgetBloodPressure = ColorProvider(day = Color(0xFFD32F2F), night = Color(0xFFFF6B6B))
val WidgetBloodSugar = ColorProvider(day = Color(0xFFD97706), night = Color(0xFFFFD93D))
val WidgetMedication = ColorProvider(day = Color(0xFF2E7D32), night = Color(0xFF6BCB77))
