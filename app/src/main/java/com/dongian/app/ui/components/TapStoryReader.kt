package com.dongian.app.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.dongian.app.domain.AdhdTextHelper
import com.dongian.app.domain.model.PhilosophyItem

@Composable
fun TapStoryReaderView(
    item: PhilosophyItem,
    anchorBoldEnabled: Boolean,
    isBookmarked: Boolean,
    isPinnedToWidget: Boolean,
    tryTodayChecked: Boolean,
    onToggleAnchorBold: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleTryToday: () -> Unit,
    onPinToWidget: (String, String) -> Unit,
    onNextStory: (() -> Unit)?,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val tts = rememberVietnameseTts()
    val scrollState = rememberScrollState()

    val beats = remember(item.id) { AdhdTextHelper.splitIntoBeats(item.story) }
    val totalSteps = beats.size + 1 // beats + takeaway finale
    var revealedCount by remember(item.id) { mutableIntStateOf(1) }
    var autoSpeakOnTap by remember(item.id) { mutableStateOf(false) }
    var selectedReaction by remember(item.id) { mutableStateOf<String?>(null) }

    val allBeatsShown = revealedCount > beats.size

    LaunchedEffect(item.id) {
        tts.stop()
    }

    LaunchedEffect(revealedCount) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    fun revealNext() {
        if (revealedCount <= beats.size) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val nextStep = revealedCount + 1
            revealedCount = nextStep
            if (autoSpeakOnTap) {
                val textToSpeak = if (nextStep <= beats.size) {
                    beats[nextStep - 1]
                } else {
                    "${item.takeaway}. Thử làm xem: ${item.tryToday}"
                }
                tts.speak(textToSpeak)
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Story progress segments
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (i in 0 until totalSteps) {
                    val active = i < revealedCount
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                if (active) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Top bar with Close, Anchor Bold, TTS, Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    tts.stop()
                    onClose()
                }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Đóng")
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FocusTogglePill(
                        label = "Chữ đậm",
                        active = anchorBoldEnabled,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAnchorBold()
                        }
                    )

                    if (!tts.isUnavailable) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (tts.isSpeaking || autoSpeakOnTap) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (tts.isSpeaking) {
                                        autoSpeakOnTap = false
                                        tts.stop()
                                    } else {
                                        autoSpeakOnTap = true
                                        val speakText = if (!allBeatsShown) {
                                            beats.getOrNull(revealedCount - 1) ?: item.story
                                        } else {
                                            "${item.title}. ${item.story}. ${item.takeaway}"
                                        }
                                        tts.speak(speakText)
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (tts.isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Outlined.VolumeUp,
                                    contentDescription = "Nghe đọc",
                                    tint = if (tts.isSpeaking || autoSpeakOnTap) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (tts.isSpeaking) "Dừng" else "Nghe",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (tts.isSpeaking || autoSpeakOnTap) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Lưu",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Main tap-to-reveal reading canvas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !allBeatsShown
                    ) { revealNext() },
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TagPill(
                        text = item.tag,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = item.origin,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                beats.forEachIndexed { idx, beat ->
                    val visible = idx < revealedCount
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn() + slideInVertically { it / 3 }
                    ) {
                        PaperCard(
                            containerColor = if (idx == revealedCount - 1 && !allBeatsShown) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            }
                        ) {
                            Text(
                                text = buildAnchorText(beat, anchorBoldEnabled),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = allBeatsShown,
                    enter = fadeIn() + slideInVertically { it / 3 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Một câu đáng nhớ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "“${item.takeaway}”",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleTryToday()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = if (tryTodayChecked) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = if (tryTodayChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (tryTodayChecked) "Thử làm xem · Đã làm" else "Thử làm xem",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (tryTodayChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.tryToday,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        ReactionAndPinRow(
                            selectedReaction = selectedReaction,
                            isPinnedToWidget = isPinnedToWidget,
                            onSelectReaction = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedReaction = it
                            },
                            onPinToWidget = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPinToWidget(item.title, item.takeaway)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Bottom bar
            if (!allBeatsShown) {
                Button(
                    onClick = { revealNext() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    val label = if (revealedCount == beats.size) {
                        "Xem câu chốt (${revealedCount}/$totalSteps)"
                    } else {
                        "Chạm đọc tiếp (${revealedCount}/$totalSteps)"
                    }
                    Text(label)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val shareText = "${item.title}\n\n${item.story}\n\n— ${item.takeaway}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Chia sẻ"))
                        },
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chia sẻ")
                    }
                    if (onNextStory != null) {
                        Button(
                            onClick = {
                                tts.stop()
                                onNextStory()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Đọc chuyện khác")
                        }
                    } else {
                        Button(
                            onClick = {
                                tts.stop()
                                onClose()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Xong")
                        }
                    }
                }
            }
        }
    }
}
