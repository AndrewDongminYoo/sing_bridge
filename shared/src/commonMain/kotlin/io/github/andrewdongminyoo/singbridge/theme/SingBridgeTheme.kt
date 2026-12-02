package io.github.andrewdongminyoo.singbridge.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.andrewdongminyoo.singbridge.resources.Res
import io.github.andrewdongminyoo.singbridge.resources.noto_sans_jp
import io.github.andrewdongminyoo.singbridge.resources.noto_sans_kr
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

internal object SingBridgeColors {
    val accent = Color(0xFFE8BE62)
    val background = Color(0xFFFAF7EF)
    val border = Color(0xFFD8E1D9)
    val notice = Color(0xFFF6EDD5)
    val primary = Color(0xFF245E52)
    val secondary = Color(0xFF60756C)
    val subtle = Color(0xFFE9F0E9)
    val surface = Color(0xFFFFFFFF)
    val text = Color(0xFF203B34)
}

internal object SingBridgeShapes {
    val badge = RoundedCornerShape(6.dp)
    val button = RoundedCornerShape(12.dp)
    val card = RoundedCornerShape(20.dp)
    val navigationPill = RoundedCornerShape(18.dp)
    val notice = RoundedCornerShape(12.dp)
}

internal object SingBridgeDimensions {
    val space4 = 4.dp
    val space8 = 8.dp
    val space12 = 12.dp
    val space16 = 16.dp
    val space24 = 24.dp
    val space32 = 32.dp

    val badgeHorizontalPadding = space8
    val badgeVerticalPadding = space4
    val borderWidth = 1.dp
    val buttonHeight = 48.dp
    val cardPadding = space16
    val controlIconSize = 24.dp
    val noticePadding = space16
    val playbackButtonSize = 56.dp
    val practiceMaxWidth = 600.dp
    val progressTrackHeight = space4
    val progressThumbSize = 12.dp
    val repeatBorderWidth = 2.dp
    val screenMargin = space24
}

private val lightColors = lightColorScheme(
    background = SingBridgeColors.background,
    onBackground = SingBridgeColors.text,
    onPrimary = SingBridgeColors.background,
    onSecondaryContainer = SingBridgeColors.primary,
    onSurface = SingBridgeColors.text,
    onSurfaceVariant = SingBridgeColors.secondary,
    outline = SingBridgeColors.border,
    outlineVariant = SingBridgeColors.border,
    primary = SingBridgeColors.primary,
    secondaryContainer = SingBridgeColors.subtle,
    surface = SingBridgeColors.surface,
)

@Composable
fun SingBridgeTheme(content: @Composable () -> Unit) {
    val korean = notoFontFamily(Res.font.noto_sans_kr)
    val typography = remember(korean) {
        val display = textStyle(korean, FontWeight.Bold, 30, 40)
        val section = textStyle(korean, FontWeight.Bold, 18, 28)
        val body = textStyle(korean, FontWeight.Normal, 14, 22)
        val label = textStyle(korean, FontWeight.Bold, 14, 22)
        val caption = textStyle(korean, FontWeight.Normal, 12, 18)
        Typography(
            bodyLarge = body,
            bodyMedium = body,
            bodySmall = caption,
            displayLarge = display,
            displayMedium = display,
            displaySmall = display,
            headlineLarge = display,
            headlineMedium = section,
            headlineSmall = section,
            labelLarge = label,
            labelMedium = caption,
            labelSmall = caption,
            titleLarge = section,
            titleMedium = section,
            titleSmall = label,
        )
    }
    MaterialTheme(colorScheme = lightColors, typography = typography, content = content)
}

// Keep the Material slots used by the other screens unchanged.
internal object SingBridgeTypography {
    val title: TextStyle
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography.titleMedium.copy(fontSize = 24.sp, lineHeight = 34.sp)

    val contentTitle: TextStyle
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, lineHeight = 28.sp)
}

internal class SingBridgeLyricTypography(val original: TextStyle, val reading: TextStyle) {
    val originalLarge = original.copy(fontSize = 26.sp, lineHeight = 40.sp)
    val readingLarge = reading.copy(fontSize = 28.sp, lineHeight = 42.sp)
}

@Composable
internal fun singBridgeLyricTypography(): SingBridgeLyricTypography {
    val japaneseBold = notoBold(Res.font.noto_sans_jp)
    val korean = MaterialTheme.typography.labelLarge.fontFamily
    return remember(japaneseBold, korean) {
        SingBridgeLyricTypography(
            original = textStyle(FontFamily(japaneseBold), FontWeight.Bold, 18, 29),
            reading = textStyle(korean, FontWeight.Bold, 20, 30),
        )
    }
}

@Composable
private fun notoFontFamily(resource: FontResource): FontFamily {
    val regular = Font(
        resource,
        FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    )
    val bold = notoBold(resource)
    return remember(regular, bold) { FontFamily(regular, bold) }
}

@Composable
private fun notoBold(resource: FontResource) =
    Font(resource, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))

private fun textStyle(family: FontFamily?, weight: FontWeight, size: Int, lineHeight: Int) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    letterSpacing = 0.sp,
    lineHeight = lineHeight.sp,
)
