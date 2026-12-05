package io.github.andrewdongminyoo.singbridge.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

@Composable
internal actual fun rememberVariableFontFamily(
    key: String,
    resource: FontResource,
    weights: List<FontWeight>,
): FontFamily {
    val fonts = weights.map { weight ->
        Font(
            resource,
            weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    }
    return remember(key, fonts) { FontFamily(fonts) }
}
