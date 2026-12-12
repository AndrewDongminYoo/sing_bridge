package io.github.andrewdongminyoo.singbridge

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeColors
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeDimensions
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeIcons
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeShapes
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeTheme
import io.github.andrewdongminyoo.singbridge.theme.SingBridgeTypography

@Composable
fun ImportScreen(library: SongLibrary, onPickAudio: () -> Unit, onPickLyrics: () -> Unit, onPractice: () -> Unit) {
    SingBridgeTheme {
        Scaffold { insets ->
            Box(
                Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    Modifier.widthIn(max = SingBridgeDimensions.practiceMaxWidth).fillMaxWidth()
                        .padding(SingBridgeDimensions.screenMargin),
                    verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space16),
                ) {
                    Text("내 노래", style = SingBridgeTypography.title)
                    if (library.song.imported) {
                        RecentSongCard(library.song.title, enabled = !library.busy, onPractice = onPractice)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space8)) {
                        Text("새 파일 가져오기", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "오디오와 같은 곡의 LRC 가사를 가져오세요. 파일은 기기에 보관되며 구독 없이 연습할 수 있어요.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SingBridgeColors.secondary,
                        )
                    }
                    ImportSteps(
                        audioName = library.pendingAudio?.name,
                        busy = library.busy,
                        onPickAudio = onPickAudio,
                        onPickLyrics = onPickLyrics,
                        onCancel = library::cancelImport,
                    )
                    if (library.busy) ImportCaption("파일을 읽고 있어요…")
                    library.error?.let { ImportNotice(it) }
                    Column(verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space4)) {
                        ImportCaption("마지막 한 곡을 앱에 복사해 보관해요. 새 곡을 가져오면 이전 곡을 대체해요.")
                        ImportCaption("오디오 최대 256 MiB · UTF-8 LRC 최대 1 MiB")
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentSongCard(title: String, enabled: Boolean, onPractice: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SingBridgeShapes.card,
        color = SingBridgeColors.subtle,
        contentColor = SingBridgeColors.text,
    ) {
        Column(
            Modifier.padding(SingBridgeDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space8),
        ) {
            Text("최근 파일 · 바로 이어서", style = MaterialTheme.typography.bodySmall)
            Text(title, style = SingBridgeTypography.contentTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("오디오 + LRC · 이 기기에 저장됨", style = MaterialTheme.typography.bodySmall)
            TextButton(
                onClick = onPractice,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().heightIn(min = SingBridgeDimensions.buttonHeight),
                contentPadding = PaddingValues(),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space4),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("이 파일로 연습 계속하기", style = MaterialTheme.typography.labelLarge)
                    Icon(
                        SingBridgeIcons.arrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportSteps(
    audioName: String?,
    busy: Boolean,
    onPickAudio: () -> Unit,
    onPickLyrics: () -> Unit,
    onCancel: () -> Unit,
) {
    var helpOpen by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SingBridgeShapes.card,
        color = SingBridgeColors.surface,
        border = BorderStroke(SingBridgeDimensions.borderWidth, SingBridgeColors.border),
    ) {
        Column(
            Modifier.padding(SingBridgeDimensions.cardPadding),
            verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space16),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space8)) {
                if (audioName == null) {
                    Text("1 오디오 선택", style = MaterialTheme.typography.labelLarge)
                    ImportPrimaryButton("오디오 선택", enabled = !busy, onClick = onPickAudio)
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space8),
                    ) {
                        Icon(
                            SingBridgeIcons.check,
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                            tint = SingBridgeColors.primary,
                        )
                        Text("1 오디오 선택 완료", style = MaterialTheme.typography.labelLarge)
                    }
                    Text(audioName, style = MaterialTheme.typography.bodyMedium)
                    ImportSecondaryButton("오디오 다시 선택", enabled = !busy, onClick = onPickAudio)
                }
            }
            HorizontalDivider(thickness = SingBridgeDimensions.borderWidth, color = SingBridgeColors.border)
            Column(verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space8)) {
                Text("2 같은 곡의 가사 연결", style = MaterialTheme.typography.labelLarge)
                ImportCaption("구절별 시간이 담긴 .lrc 가사를 선택해 주세요.")
                ImportPrimaryButton(
                    "LRC 선택하고 연습 시작",
                    enabled = !busy && audioName != null,
                    onClick = onPickLyrics,
                )
            }
            TextButton(
                onClick = { helpOpen = !helpOpen },
                modifier = Modifier.heightIn(min = SingBridgeDimensions.buttonHeight),
                contentPadding = PaddingValues(end = SingBridgeDimensions.space8),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space4),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        SingBridgeIcons.info,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Text(
                        if (helpOpen) "LRC 도움말 닫기" else "LRC 파일이란?",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            if (helpOpen) LrcHelp()
            if (audioName != null) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.heightIn(min = SingBridgeDimensions.buttonHeight),
                    enabled = !busy,
                ) { Text("선택 취소", style = MaterialTheme.typography.labelLarge) }
            }
        }
    }
}

@Composable
private fun LrcHelp() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SingBridgeShapes.notice,
        color = SingBridgeColors.subtle,
        contentColor = SingBridgeColors.text,
    ) {
        Column(
            Modifier.padding(SingBridgeDimensions.noticePadding),
            verticalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space4),
        ) {
            Text("LRC 파일이란?", style = MaterialTheme.typography.labelLarge)
            Text(".lrc는 가사와 구절 시작 시간이 담긴 파일이에요.", style = MaterialTheme.typography.bodyMedium)
            Text("예: [00:12.00] 朝の風を感じて", style = MaterialTheme.typography.bodyMedium)
            Text("선택한 오디오와 같은 녹음에 맞는 파일을 준비해 주세요.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ImportNotice(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SingBridgeShapes.notice,
        color = SingBridgeColors.notice,
        contentColor = SingBridgeColors.text,
    ) {
        Row(
            Modifier.padding(SingBridgeDimensions.noticePadding),
            horizontalArrangement = Arrangement.spacedBy(SingBridgeDimensions.space8),
        ) {
            Icon(
                SingBridgeIcons.info,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
                tint = SingBridgeColors.primary,
            )
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ImportCaption(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = SingBridgeColors.secondary)
}

@Composable
private fun ImportPrimaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = SingBridgeDimensions.buttonHeight),
        enabled = enabled,
        shape = SingBridgeShapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = SingBridgeColors.primary,
            contentColor = SingBridgeColors.background,
            disabledContainerColor = SingBridgeColors.subtle,
            disabledContentColor = SingBridgeColors.secondary,
        ),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ImportSecondaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = SingBridgeDimensions.buttonHeight),
        enabled = enabled,
        shape = SingBridgeShapes.button,
        border = BorderStroke(SingBridgeDimensions.borderWidth, SingBridgeColors.controlBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SingBridgeColors.surface,
            contentColor = SingBridgeColors.primary,
            disabledContainerColor = SingBridgeColors.subtle,
            disabledContentColor = SingBridgeColors.secondary,
        ),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
