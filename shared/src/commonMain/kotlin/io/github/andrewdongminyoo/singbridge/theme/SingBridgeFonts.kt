package io.github.andrewdongminyoo.singbridge.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.FontResource

@Composable
internal expect fun rememberVariableFontFamily(
    key: String,
    resource: FontResource,
    weights: List<FontWeight>,
): FontFamily
