package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = ParchmentOnPrimary,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = ForestOnPrimaryContainer,
    secondary = AntiqueGold,
    onSecondary = GoldOnSecondary,
    secondaryContainer = SoftGoldContainer,
    onSecondaryContainer = DeepBronzeOnSecondary,
    tertiary = WalnutTertiary,
    onTertiary = OnWalnutTertiary,
    tertiaryContainer = WarmSandTertiaryContainer,
    onTertiaryContainer = DeepWalnutOnTertiaryContainer,
    background = LinenBackground,
    onBackground = CharcoalPineText,
    surface = VellumSurface,
    onSurface = CharcoalPineText,
    surfaceVariant = SoftSandSurfaceVariant,
    onSurfaceVariant = MutedSageText,
    surfaceContainerLowest = PureCreamSurface,
    surfaceContainerLow = VellumSurface,
    surfaceContainer = SoftSandSurfaceVariant,
    surfaceContainerHigh = SoftSandSurfaceVariant,
    surfaceContainerHighest = FineRuleVariant,
    outline = RuleOutline,
    outlineVariant = FineRuleVariant,
    error = QuietError,
    onError = OnQuietError,
    errorContainer = SoftErrorContainer,
    onErrorContainer = OnSoftErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = NightLuminousSage,
    onPrimary = NightOnPrimary,
    primaryContainer = NightEmeraldContainer,
    onPrimaryContainer = NightOnPrimaryContainer,
    secondary = NightGoldLeaf,
    onSecondary = NightOnSecondary,
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = NightOnSecondaryContainer,
    tertiary = NightTerracotta,
    onTertiary = NightOnTertiary,
    tertiaryContainer = NightWalnutContainer,
    onTertiaryContainer = NightOnTertiaryContainer,
    background = NightSanctuaryBg,
    onBackground = NightIvoryText,
    surface = NightCypressSurface,
    onSurface = NightIvoryText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightMutedSageText,
    surfaceContainerLowest = NightSanctuaryBg,
    surfaceContainerLow = NightCypressSurface,
    surfaceContainer = NightSurfaceVariant,
    surfaceContainerHigh = NightSurfaceVariant,
    surfaceContainerHighest = NightOutlineVariant,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = QuietError,
    onError = OnQuietError,
    errorContainer = OnSoftErrorContainer,
    onErrorContainer = SoftErrorContainer
)

val BibleScanShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BibleScanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BibleScanTypography,
        shapes = BibleScanShapes,
        content = content
    )
}
