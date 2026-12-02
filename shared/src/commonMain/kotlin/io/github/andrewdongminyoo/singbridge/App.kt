package io.github.andrewdongminyoo.singbridge

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeColors
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeDimensions
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeIcons
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeLyricTypography
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeShapes
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeTheme
import io.github.andrewdongminyoo.singbridge.theme.singBridgeLyricTypography
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private data class PracticeScreenState(
    val playback: PlaybackSnapshot,
    val selectedLine: Int,
    val repeatEnabled: Boolean,
    val lyricsHidden: Boolean,
)

private fun PracticeSession.screenState(playback: PlaybackSnapshot) = PracticeScreenState(
    playback,
    selectedLine,
    repeatEnabled,
    lyricsHidden,
)

@Composable
fun LibraryApp(
    library: SongLibrary,
    onPickAudio: () -> Unit,
    onPickLyrics: () -> Unit,
    onSample: () -> Unit,
    onYouTube: (() -> Unit)? = null,
    onImport: (() -> Unit)? = library::openImport,
) {
    val song = library.song
    App(
        song.player,
        song.track,
        song.title,
        song.imported,
        library.importOpen || library.busy || !library.practiceActive,
        onImport,
        onSample,
        if (library.importOpen) null else library.error,
        onYouTube,
    )
    if (library.importOpen) {
        SingBridgeTheme {
            AlertDialog(
                onDismissRequest = library::cancelImport,
                title = { Text("내 노래 불러오기") },
                containerColor = SingBridgeColors.surface,
                text = {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space12),
                    ) {
                        Text("오디오를 선택한 뒤 같은 곡의 LRC 가사를 선택해 주세요. 가져온 가사는 원문으로 표시돼요.")
                        Text("마지막 한 곡을 앱에 복사해 보관해요. 샘플곡으로 돌아가면 저장한 곡은 삭제돼요.")
                        PracticePrimaryButton("1. 오디오 선택", onClick = onPickAudio, enabled = !library.busy)
                        library.pendingAudio?.let { Text(it.name) }
                        PracticePrimaryButton(
                            "2. LRC 선택하고 연습 시작",
                            onClick = onPickLyrics,
                            enabled = !library.busy && library.pendingAudio != null,
                        )
                        if (library.busy) Text("파일을 읽고 있어요…")
                        library.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Text("오디오 최대 256 MiB · UTF-8 LRC 최대 1 MiB · 시간 보정과 단어별 타이밍은 아직 지원하지 않아요.")
                    }
                },
                confirmButton = {
                    TextButton(onClick = library::cancelImport, enabled = !library.busy) { Text("취소") }
                },
            )
        }
    }
}

@Composable
fun App(
    player: AudioPlayer,
    track: PracticeTrack = sampleTrack,
    title: String = "아침의 리듬",
    imported: Boolean = false,
    suspended: Boolean = false,
    onImport: (() -> Unit)? = null,
    onSample: (() -> Unit)? = null,
    notice: String? = null,
    onYouTube: (() -> Unit)? = null,
) {
    val session = remember(player, track) { PracticeSession(track, player) }
    var state by remember(session) { mutableStateOf(session.screenState(player.snapshot())) }
    var draggedPosition by remember(session) { mutableStateOf<Float?>(null) }
    val listState = rememberLazyListState()
    fun update(action: () -> Unit) {
        action()
        state = session.screenState(player.snapshot())
    }
    LaunchedEffect(session, suspended) {
        while (isActive) {
            state = session.screenState(if (suspended) player.snapshot() else session.poll())
            delay(80)
        }
    }
    val activeLine = track.activeLineAt(state.playback.positionMs)
    val controlsEnabled = !suspended && state.playback.isReady && state.playback.error == null
    LaunchedEffect(session) { listState.scrollToItem(0) }
    LaunchedEffect(activeLine) {
        if (state.playback.isPlaying && activeLine != null) {
            val firstLyric = if (state.playback.error == null) 1 else 2
            listState.animateScrollToItem(firstLyric + activeLine)
        }
    }

    SingBridgeTheme {
        val lyricTypography = singBridgeLyricTypography()
        Scaffold(
            containerColor = SingBridgeColors.background,
            bottomBar = {
                PracticeControls(
                    state = state,
                    durationMs = track.durationMs,
                    position = draggedPosition ?: state.playback.positionMs.toFloat(),
                    enabled = controlsEnabled,
                    onPositionChange = { draggedPosition = it },
                    onPositionChangeFinished = {
                        draggedPosition?.let { position -> update { session.seekTo(position.toLong()) } }
                        draggedPosition = null
                    },
                    onRestart = { update { session.seekTo(0) } },
                    onTogglePlayback = { update(session::togglePlayback) },
                    onToggleRepeat = { update(session::toggleRepeat) },
                    onToggleLyrics = { update(session::toggleLyrics) },
                )
            },
        ) { insets ->
            Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    Modifier.widthIn(max = SingBridgeDimensions.practiceMaxWidth).fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(
                        horizontal = SingBridgeDimensions.screenMargin,
                        vertical = SingBridgeDimensions.space12,
                    ),
                    verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space12),
                ) {
                    item {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space4, Alignment.End),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (imported) {
                                    "내 가사 · 원문 · 기기에 저장됨"
                                } else {
                                    "일본어 → 한글 음차 · 보컬 없는 28초 반주"
                                },
                                Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                color = SingBridgeColors.secondary,
                            )
                            onImport?.let {
                                PracticeHeaderAction(
                                    "내 노래 불러오기",
                                    icon = SingBridgeIcons.folderOpen,
                                    enabled = !suspended,
                                    onClick = it,
                                )
                            }
                            if (imported || notice != null) {
                                onSample?.let {
                                    PracticeHeaderAction(
                                        "샘플곡으로",
                                        icon = SingBridgeIcons.libraryMusic,
                                        enabled = !suspended,
                                        onClick = it,
                                    )
                                }
                            }
                            onYouTube?.let {
                                PracticeHeaderAction(
                                    "YouTube 영상 열기",
                                    icon = SingBridgeIcons.openInNew,
                                    enabled = !suspended,
                                ) {
                                    update(session::leavePractice)
                                    it()
                                }
                            }
                        }
                        notice?.let { PracticeNotice(it) }
                    }
                    state.playback.error?.let { message ->
                        item {
                            PracticeNotice(message)
                        }
                    }
                    itemsIndexed(track.lines, key = { _, line -> line.id }) { index, line ->
                        LyricCard(
                            line = line,
                            index = index,
                            active = activeLine == index,
                            isSelected = state.selectedLine == index,
                            isRepeating = state.repeatEnabled && state.selectedLine == index,
                            hidden = state.lyricsHidden,
                            enabled = controlsEnabled,
                            typography = lyricTypography,
                            onClick = { update { session.selectLine(index) } },
                        )
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space4)) {
                            PracticeCaption("구절을 누르면 그 부분부터 연습할 수 있어요.")
                            PracticeCaption(
                                if (imported) {
                                    "가져온 가사를 그대로 표시해요. 자동 음차 변환은 아직 지원하지 않아요."
                                } else {
                                    "한글 음차는 따라 부르기를 돕는 참고 표기예요."
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeHeaderAction(text: String, icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.heightIn(min = SingBridgeDimensions.buttonHeight),
        contentPadding = PaddingValues(horizontal = SingBridgeDimensions.space8),
    ) {
        PracticeActionIcon(icon)
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PracticeActionIcon(icon: ImageVector) {
    Icon(
        icon,
        contentDescription = null,
        modifier = Modifier.padding(end = SingBridgeDimensions.space4).size(ButtonDefaults.IconSize),
    )
}

@Composable
private fun PracticeCaption(text: String) {
    Text(text, color = SingBridgeColors.secondary, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun PracticeControls(
    state: PracticeScreenState,
    durationMs: Long,
    position: Float,
    enabled: Boolean,
    onPositionChange: (Float) -> Unit,
    onPositionChangeFinished: () -> Unit,
    onRestart: () -> Unit,
    onTogglePlayback: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleLyrics: () -> Unit,
) {
    Surface(color = SingBridgeColors.background) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = SingBridgeDimensions.practiceMaxWidth).fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = SingBridgeDimensions.screenMargin, vertical = SingBridgeDimensions.space4),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space4),
                ) {
                    PracticeFilterChip(
                        "선택 구절 반복",
                        icon = if (state.repeatEnabled) SingBridgeIcons.repeatOne else SingBridgeIcons.repeat,
                        selected = state.repeatEnabled,
                        onClick = onToggleRepeat,
                        enabled = enabled,
                    )
                    PracticeFilterChip(
                        if (state.lyricsHidden) "가사 보기" else "가사 가리기",
                        icon = if (state.lyricsHidden) SingBridgeIcons.visibility else SingBridgeIcons.visibilityOff,
                        selected = state.lyricsHidden,
                        onClick = onToggleLyrics,
                    )
                }
                PracticePlayerCard(
                    playback = state.playback,
                    durationMs = durationMs,
                    position = position,
                    enabled = enabled,
                    onPositionChange = onPositionChange,
                    onPositionChangeFinished = onPositionChangeFinished,
                    onRestart = onRestart,
                    onTogglePlayback = onTogglePlayback,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PracticePlayerCard(
    playback: PlaybackSnapshot,
    durationMs: Long,
    position: Float,
    enabled: Boolean,
    onPositionChange: (Float) -> Unit,
    onPositionChangeFinished: () -> Unit,
    onRestart: () -> Unit,
    onTogglePlayback: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SingBridgeShapes.card,
        color = SingBridgeColors.primary,
        contentColor = SingBridgeColors.background,
    ) {
        Row(
            Modifier.padding(horizontal = SingBridgeDimensions.space12, vertical = SingBridgeDimensions.space8),
            horizontalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val label = when {
                playback.error != null -> "재생 불가"
                !playback.isReady -> "음원 준비 중"
                playback.isPlaying -> "일시정지"
                else -> "재생"
            }
            Button(
                onClick = onTogglePlayback,
                modifier = if (enabled) {
                    Modifier.size(SingBridgeDimensions.buttonHeight)
                } else {
                    Modifier.heightIn(min = SingBridgeDimensions.buttonHeight)
                },
                enabled = enabled,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SingBridgeColors.background,
                    contentColor = SingBridgeColors.primary,
                    disabledContainerColor = SingBridgeColors.subtle,
                    disabledContentColor = SingBridgeColors.secondary,
                ),
                contentPadding = PaddingValues(SingBridgeDimensions.space8),
            ) {
                if (enabled) {
                    PlaybackIcon(label, playing = playback.isPlaying)
                } else {
                    Text(label)
                }
            }
            TextButton(
                onClick = onRestart,
                modifier = Modifier.heightIn(min = SingBridgeDimensions.buttonHeight),
                enabled = enabled,
                shape = SingBridgeShapes.button,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = SingBridgeColors.background,
                    disabledContentColor = SingBridgeColors.border,
                ),
                contentPadding = PaddingValues(SingBridgeDimensions.space4),
            ) {
                PracticeActionIcon(SingBridgeIcons.replay)
                Text("처음부터")
            }
            Column(Modifier.weight(1f).padding(top = SingBridgeDimensions.space4)) {
                Text(
                    "${formatTime(playback.positionMs)} / ${formatTime(durationMs)}",
                    style = MaterialTheme.typography.bodySmall,
                )
                val progressColors = SliderDefaults.colors(
                    activeTrackColor = SingBridgeColors.accent,
                    inactiveTrackColor = SingBridgeColors.background,
                    disabledActiveTrackColor = SingBridgeColors.secondary,
                    disabledInactiveTrackColor = SingBridgeColors.border,
                )
                Slider(
                    value = position,
                    onValueChange = onPositionChange,
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "재생 위치" },
                    enabled = enabled,
                    onValueChangeFinished = onPositionChangeFinished,
                    colors = progressColors,
                    valueRange = 0f..durationMs.toFloat(),
                    thumb = {},
                    track = {
                        SliderDefaults.Track(
                            sliderState = it,
                            modifier = Modifier.height(SingBridgeDimensions.progressTrackHeight),
                            enabled = enabled,
                            colors = progressColors,
                            drawStopIndicator = null,
                            thumbTrackGapSize = Dp.Hairline,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun PlaybackIcon(label: String, playing: Boolean) {
    Canvas(
        Modifier.size(SingBridgeDimensions.controlIconSize).semantics { text = AnnotatedString(label) },
    ) {
        if (playing) {
            listOf(size.width * 0.32f, size.width * 0.68f).forEach { x ->
                drawLine(
                    SingBridgeColors.primary,
                    start = Offset(x, size.height * 0.18f),
                    end = Offset(x, size.height * 0.82f),
                    strokeWidth = size.width / 12f,
                )
            }
        } else {
            drawPath(
                Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.12f)
                    lineTo(size.width * 0.84f, center.y)
                    lineTo(size.width * 0.28f, size.height * 0.88f)
                    close()
                },
                SingBridgeColors.primary,
            )
        }
    }
}

@Composable
private fun PracticePrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    Button(
        onClick = onClick,
        modifier = Modifier.heightIn(min = SingBridgeDimensions.buttonHeight),
        enabled = enabled,
        shape = SingBridgeShapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = SingBridgeColors.primary,
            contentColor = SingBridgeColors.background,
            disabledContainerColor = SingBridgeColors.subtle,
            disabledContentColor = SingBridgeColors.secondary,
        ),
    ) {
        Text(text)
    }
}

@Composable
private fun PracticeFilterChip(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = { Icon(icon, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) },
        enabled = enabled,
        shape = SingBridgeShapes.button,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = SingBridgeColors.surface,
            labelColor = SingBridgeColors.primary,
            iconColor = SingBridgeColors.primary,
            disabledContainerColor = SingBridgeColors.subtle,
            disabledLabelColor = SingBridgeColors.secondary,
            disabledLeadingIconColor = SingBridgeColors.secondary,
            disabledSelectedContainerColor = SingBridgeColors.subtle,
            selectedContainerColor = SingBridgeColors.subtle,
            selectedLabelColor = SingBridgeColors.primary,
            selectedLeadingIconColor = SingBridgeColors.primary,
        ),
        border = if (enabled && !selected) {
            BorderStroke(SingBridgeDimensions.borderWidth, SingBridgeColors.border)
        } else {
            null
        },
    )
}

@Composable
private fun PracticeNotice(message: String) {
    Text(
        message,
        Modifier.fillMaxWidth().padding(vertical = SingBridgeDimensions.space8),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun LyricCard(
    line: LyricLine,
    index: Int,
    active: Boolean,
    isSelected: Boolean,
    isRepeating: Boolean,
    hidden: Boolean,
    enabled: Boolean,
    typography: SingBridgeLyricTypography,
    onClick: () -> Unit,
) {
    val meta = "${index + 1}번 구절 · ${formatTime(line.startMs)}"
    val showCurrent = active && !isRepeating
    val containerColor = when {
        showCurrent -> SingBridgeColors.primary
        isSelected -> SingBridgeColors.subtle
        else -> SingBridgeColors.surface
    }
    val contentColor = if (showCurrent) SingBridgeColors.background else SingBridgeColors.text
    val border = if (showCurrent) {
        null
    } else {
        BorderStroke(
            SingBridgeDimensions.borderWidth,
            if (isSelected) SingBridgeColors.primary else SingBridgeColors.border,
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth()
            .semantics {
                selected = isSelected
                if (hidden) contentDescription = meta
                when {
                    isRepeating -> stateDescription = "반복 중"
                    active -> stateDescription = "지금 부르는 구절"
                    isSelected -> stateDescription = "선택한 구절"
                }
            }
            .clickable(enabled = enabled, onClickLabel = "${index + 1}번 구절로 이동", onClick = onClick),
        shape = SingBridgeShapes.card,
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
        border = border,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(SingBridgeDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space4),
        ) {
            Text(
                if (isRepeating) "$meta · 반복 중" else meta,
                modifier = if (hidden) Modifier.clearAndSetSemantics {} else Modifier,
                color = if (showCurrent) SingBridgeColors.background else SingBridgeColors.secondary,
                style = MaterialTheme.typography.bodySmall,
            )
            if (!hidden) {
                Text(line.original, style = typography.original)
                if (line.pronunciation.isNotEmpty()) {
                    Text(line.pronunciation, style = typography.reading)
                }
            }
        }
    }
}

private fun formatTime(positionMs: Long): String {
    val seconds = positionMs.coerceAtLeast(0) / 1000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
