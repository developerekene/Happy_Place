package com.devekene.happyplace.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HappyPlaceLightColorScheme = lightColorScheme(
    primary = BloodRedPrimary,
    onPrimary = PureWhite,
    primaryContainer = BloodRedContainer,
    onPrimaryContainer = OnBloodRedContainer,
    secondary = DeepBurgundy,
    onSecondary = PureWhite,
    secondaryContainer = BurgundyContainer,
    onSecondaryContainer = OnBurgundyContainer,
    tertiary = CrimsonAccent,
    onTertiary = PureWhite,
    tertiaryContainer = CrimsonContainer,
    onTertiaryContainer = InkCharcoal,
    background = PureWhite,
    onBackground = InkCharcoal,
    surface = SoftBlushSurface,
    onSurface = InkCharcoal,
    surfaceVariant = SoftBlushElevated,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = SoftBlushSurface,
    surfaceContainer = SoftBlushElevated,
    surfaceContainerHigh = SoftBlushHighest,
    outline = HairlineOutline,
    outlineVariant = HairlineSubtle,
    error = CrimsonAlert,
    onError = PureWhite,
    errorContainer = CrimsonAlertContainer,
    onErrorContainer = InkCharcoal
)

val HappyPlaceShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HappyPlaceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HappyPlaceLightColorScheme,
        typography = HappyPlaceTypography,
        shapes = HappyPlaceShapes,
        content = content
    )
}
