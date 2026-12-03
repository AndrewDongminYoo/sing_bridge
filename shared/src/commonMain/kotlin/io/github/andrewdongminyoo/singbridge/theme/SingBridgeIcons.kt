package io.github.andrewdongminyoo.singbridge.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser

// Material Symbols Outlined (Apache-2.0): https://github.com/google/material-design-icons/tree/master/symbols/web
// Bundled license: composeResources/files/LICENSE-material-symbols.txt.
internal object SingBridgeIcons {
    val arrowForward = materialSymbol(
        "ArrowForward",
        "M647-440H160v-80h487L423-744l57-56 320 320-320 320-57-56 224-224Z",
    )
    val check = materialSymbol(
        "Check",
        "M382-240 154-468l57-57 171 171 367-367 57 57-424 424Z",
    )
    val folderOpen = materialSymbol(
        "FolderOpen",
        "M160-160q-33 0-56.5-23.5T80-240v-480q0-33 23.5-56.5T160-800h240l80 80h320q33 0 56.5 23.5T880-640" +
            "H447l-80-80H160v480l96-320h684L837-217q-8 26-29.5 41.5T760-160H160Zm84-80h516l72-240H316" +
            "l-72 240Zm0 0 72-240-72 240Zm-84-400v-80 80Z",
    )
    val info = materialSymbol(
        "Info",
        "M440-280h80v-240h-80v240Zm40-320q17 0 28.5-11.5T520-640q0-17-11.5-28.5T480-680q-17 0-28.5 11.5T440-640" +
            "q0 17 11.5 28.5T480-600Zm0 520q-83 0-156-31.5T197-197q-54-54-85.5-127T80-480q0-83 31.5-156" +
            "T197-763q54-54 127-85.5T480-880q83 0 156 31.5T763-763q54 54 85.5 127T880-480q0 83-31.5 156" +
            "T763-197q-54 54-127 85.5T480-80Zm0-80q134 0 227-93t93-227q0-134-93-227t-227-93q-134 0-227 93" +
            "t-93 227q0 134 93 227t227 93Zm0-320Z",
    )
    val libraryMusic = materialSymbol(
        "LibraryMusic",
        "M500-360q42 0 71-29t29-71v-220h120v-80H560v220q-13-10-28-15t-32-5q-42 0-71 29t-29 71q0 42 29 71t71 29Z" +
            "M320-240q-33 0-56.5-23.5T240-320v-480q0-33 23.5-56.5T320-880h480q33 0 56.5 23.5T880-800v480" +
            "q0 33-23.5 56.5T800-240H320Zm0-80h480v-480H320v480ZM160-80q-33 0-56.5-23.5T80-160v-560h80" +
            "v560h560v80H160Zm160-720v480-480Z",
    )
    val openInNew = materialSymbol(
        "OpenInNew",
        "M200-120q-33 0-56.5-23.5T120-200v-560q0-33 23.5-56.5T200-840h280v80H200v560h560v-280h80v280" +
            "q0 33-23.5 56.5T760-120H200Zm188-212-56-56 372-372H560v-80h280v280h-80v-144L388-332Z",
    )
    val repeat = materialSymbol(
        "Repeat",
        "M280-80 120-240l160-160 56 58-62 62h406v-160h80v240H274l62 62-56 58Z" +
            "m-80-440v-240h486l-62-62 56-58 160 160-160 160-56-58 62-62H280v160h-80Z",
    )
    val skipNext = materialSymbol(
        "SkipNext",
        "M660-240v-480h80v480h-80Zm-440 0v-480l360 240-360 240Zm80-240Zm0 90 136-90-136-90v180Z",
    )
    val skipPrevious = materialSymbol(
        "SkipPrevious",
        "M220-240v-480h80v480h-80Zm520 0L380-480l360-240v480Zm-80-240Zm0 90v-180l-136 90 136 90Z",
    )
    val visibility = materialSymbol(
        "Visibility",
        "M480-320q75 0 127.5-52.5T660-500q0-75-52.5-127.5T480-680q-75 0-127.5 52.5T300-500q0 75 52.5 127.5" +
            "T480-320Zm0-72q-45 0-76.5-31.5T372-500q0-45 31.5-76.5T480-608q45 0 76.5 31.5T588-500q0 45-31.5 76.5" +
            "T480-392Zm0 192q-146 0-266-81.5T40-500q54-137 174-218.5T480-800q146 0 266 81.5T920-500" +
            "q-54 137-174 218.5T480-200Zm0-300Zm0 220q113 0 207.5-59.5T832-500q-50-101-144.5-160.5T480-720" +
            "q-113 0-207.5 59.5T128-500q50 101 144.5 160.5T480-280Z",
    )
    val visibilityOff = materialSymbol(
        "VisibilityOff",
        "m644-428-58-58q9-47-27-88t-93-32l-58-58q17-8 34.5-12t37.5-4q75 0 127.5 52.5T660-500q0 20-4 37.5T644-428Z" +
            "m128 126-58-56q38-29 67.5-63.5T832-500q-50-101-143.5-160.5T480-720q-29 0-57 4t-55 12l-62-62" +
            "q41-17 84-25.5t90-8.5q151 0 269 83.5T920-500q-23 59-60.5 109.5T772-302Zm20 246L624-222" +
            "q-35 11-70.5 16.5T480-200q-151 0-269-83.5T40-500q21-53 53-98.5t73-81.5L56-792l56-56 736 736-56 56Z" +
            "M222-624q-29 26-53 57t-41 67q50 101 143.5 160.5T480-280q20 0 39-2.5t39-5.5l-36-38q-11 3-21 4.5" +
            "t-21 1.5q-75 0-127.5-52.5T300-500q0-11 1.5-21t4.5-21l-84-82Zm319 93Zm-151 75Z",
    )
}

private fun materialSymbol(name: String, data: String) = ImageVector.Builder(
    name = name,
    defaultWidth = SingBridgeDimensions.controlIconSize,
    defaultHeight = SingBridgeDimensions.controlIconSize,
    viewportWidth = 960f,
    viewportHeight = 960f,
).addGroup(translationY = 960f)
    .addPath(PathParser().parsePathString(data).toNodes(), fill = SolidColor(Color.Black))
    .clearGroup()
    .build()
