package io.github.andrewdongminyoo.singbridge

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeColors
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeDimensions
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeTheme

@Composable
fun AppNavigationBar(selectedIndex: Int, onSelect: (Int) -> Unit) {
    SingBridgeTheme {
        // The bar shares the screens' paper color, so a hairline in the page border color marks where it starts (#75).
        NavigationBar(
            modifier = Modifier.drawWithContent {
                drawContent()
                val line = SingBridgeDimensions.borderWidth.toPx()
                drawLine(SingBridgeColors.border, Offset(0f, line / 2), Offset(size.width, line / 2), line)
            },
            containerColor = SingBridgeColors.background,
        ) {
            val caption = MaterialTheme.typography.bodySmall
            val selectedCaption = caption.copy(fontWeight = MaterialTheme.typography.labelLarge.fontWeight)
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = SingBridgeColors.text,
                selectedTextColor = SingBridgeColors.text,
                indicatorColor = SingBridgeColors.accent,
                unselectedIconColor = SingBridgeColors.secondary,
                unselectedTextColor = SingBridgeColors.secondary,
            )
            listOf("노래 찾기", "파일 연습", "내 노래").forEachIndexed { index, title ->
                val selected = selectedIndex == index
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(index) },
                    colors = itemColors,
                    label = { Text(title, style = if (selected) selectedCaption else caption) },
                    icon = {
                        val ink = LocalContentColor.current
                        Canvas(Modifier.size(SingBridgeDimensions.controlIconSize)) {
                            val unit = size.width / 24
                            val stroke = Stroke(2 * unit)
                            when (index) {
                                0 -> {
                                    drawCircle(ink, 6.5f * unit, Offset(10 * unit, 10 * unit), style = stroke)
                                    drawLine(ink, Offset(15 * unit, 15 * unit), Offset(21 * unit, 21 * unit), 2 * unit)
                                }

                                1 -> {
                                    drawRoundRect(
                                        ink,
                                        Offset(9 * unit, 2 * unit),
                                        Size(6 * unit, 12 * unit),
                                        CornerRadius(3 * unit),
                                        style = stroke,
                                    )
                                    drawArc(
                                        ink,
                                        0f,
                                        180f,
                                        false,
                                        Offset(5 * unit, 6 * unit),
                                        Size(14 * unit, 12 * unit),
                                        style = stroke,
                                    )
                                    drawLine(ink, Offset(12 * unit, 18 * unit), Offset(12 * unit, 22 * unit), 2 * unit)
                                }

                                else -> listOf(5f, 12f, 19f).forEach { y ->
                                    drawCircle(ink, 1.5f * unit, Offset(4 * unit, y * unit))
                                    drawLine(ink, Offset(9 * unit, y * unit), Offset(22 * unit, y * unit), 2 * unit)
                                }
                            }
                        }
                    },
                )
            }
        }
    }
}
