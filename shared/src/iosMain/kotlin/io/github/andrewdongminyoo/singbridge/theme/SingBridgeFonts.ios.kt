package io.github.andrewdongminyoo.singbridge.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font as PlatformFont
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.FontResource
import org.jetbrains.compose.resources.getFontResourceBytes
import org.jetbrains.compose.resources.rememberResourceEnvironment

private val iosFontByteCache = BundledFontByteCache()

@Composable
internal actual fun rememberVariableFontFamily(
    key: String,
    resource: FontResource,
    weights: List<FontWeight>,
): FontFamily {
    val environment = rememberResourceEnvironment()
    val bytes by produceState(initialValue = iosFontByteCache.getIfLoaded(key), key1 = key) {
        if (value == null) {
            value = try {
                withContext(Dispatchers.IO) {
                    iosFontByteCache.getOrLoad(key) {
                        getFontResourceBytes(environment, resource)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
    }
    return remember(key, weights, bytes) {
        val data = bytes ?: return@remember FontFamily.Default
        FontFamily(
            weights.map { weight ->
                PlatformFont(
                    identity = "${key}_${weight.weight}",
                    data = data,
                    weight = weight,
                    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
                )
            },
        )
    }
}
