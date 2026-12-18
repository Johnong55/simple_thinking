package com.dongian.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.dongian.app.domain.AdhdTextHelper
import com.dongian.app.domain.model.MentalModel
import com.dongian.app.domain.model.SimplificationDrill
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

fun buildAnchorText(text: String, enabled: Boolean): AnnotatedString {
    if (!enabled) return AnnotatedString(text)
    val ranges = AdhdTextHelper.anchorBoldRanges(text)
    return buildAnnotatedString {
        append(text)
        ranges.forEach { range ->
            addStyle(
                style = SpanStyle(fontWeight = FontWeight.Bold),
                start = range.first,
                end = range.last + 1
            )
        }
    }
}

@Composable
fun SwipeDrillFocusView(
    drill: SimplificationDrill,
    mentalModel: MentalModel?,
    anchorBoldEnabled: Boolean,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    isPinnedToWidget: Boolean,
    onToggleAnchorBold: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPinToWidget: (String, String) -> Unit,
    onComplete: (String) -> Unit,
    onNextDrill: (() -> Unit)?,
    onClose: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val thresholdPx = with(density) { 105.dp.toPx() }
    val flyOffPx = with(density) { 420.dp.toPx() }

    var currentIndex by remember(drill.id) { mutableIntStateOf(0) }
    var correctCount by remember(drill.id) { mutableIntStateOf(0) }
    var lastFeedback by remember(drill.id) { mutableStateOf<Pair<String, Boolean>?>(null) }
    var selectedReaction by remember(drill.id) { mutableStateOf<String?>(null) }
    var showNoteBox by remember(drill.id) { mutableStateOf(false) }
    var userNote by remember(drill.id) { mutableStateOf("") }
    var crossedThreshold by remember(drill.id) { mutableStateOf(false) }

    val dragX = remember(drill.id, currentIndex) { Animatable(0f) }
    val totalCards = drill.statements.size
    val isFinished = currentIndex >= totalCards

    LaunchedEffect(lastFeedback) {
        if (lastFeedback != null) {
            delay(2200)
            lastFeedback = null
        }
    }

    fun commitChoice(userSaysFact: Boolean) {
        if (currentIndex >= totalCards) return
        val statement = drill.statements[currentIndex]
        val isCorrect = statement.isFact == userSaysFact
        if (isCorrect) correctCount++

        val msg = when {
            isCorrect && statement.isFact -> "Chuẩn rồi — chuyện có thật!"
            isCorrect && !statement.isFact -> "Bắt bài liền — cái này tự suy diễn."
            statement.isFact -> "À, cái này là chuyện có thật xảy ra đó."
            else -> "Cẩn thận: phần này mình đang tự đoán thôi."
        }
        lastFeedback = msg to isCorrect
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        scope.launch {
            val targetX = if (userSaysFact) flyOffPx else -flyOffPx
            dragX.animateTo(targetX, animationSpec = tween(220))
            currentIndex++
            crossedThreshold = false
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
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top segmented progress bar (Story style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val segments = totalCards + 1
                val activeStep = currentIndex.coerceAtMost(totalCards)
                for (i in 0 until segments) {
                    val color = when {
                        i < activeStep -> MaterialTheme.colorScheme.primary
                        i == activeStep -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Top action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose) {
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
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Lưu",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!isFinished) {
                // Compact scenario header
                PaperCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TagPill(text = drill.category)
                        Text(
                            text = "Thẻ ${currentIndex + 1}/$totalCards",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = drill.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = buildAnchorText(drill.messyScenario, anchorBoldEnabled),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Feedback toast slot (fixed height so cards don't jump)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    lastFeedback?.let { (msg, good) ->
                        TagPill(
                            text = msg,
                            containerColor = if (good) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = if (good) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                // Swipe Card Deck Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle next card behind
                    if (currentIndex + 1 < totalCards) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(200.dp)
                                .offset(y = 12.dp)
                        ) {}
                    }

                    val statement = drill.statements[currentIndex]
                    val fraction = (dragX.value / thresholdPx).coerceIn(-1f, 1f)
                    val borderColor = when {
                        fraction > 0.2f -> MaterialTheme.colorScheme.primary
                        fraction < -0.2f -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.outline
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(if (abs(fraction) > 0.2f) 2.dp else 1.dp, borderColor),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .offset { IntOffset(dragX.value.roundToInt(), 0) }
                            .graphicsLayer {
                                rotationZ = (dragX.value / 28f).coerceIn(-12f, 12f)
                            }
                            .pointerInput(drill.id, currentIndex) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        when {
                                            dragX.value >= thresholdPx -> commitChoice(true)
                                            dragX.value <= -thresholdPx -> commitChoice(false)
                                            else -> {
                                                crossedThreshold = false
                                                scope.launch {
                                                    dragX.animateTo(
                                                        0f,
                                                        animationSpec = spring(
                                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                                            stiffness = Spring.StiffnessMedium
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onHorizontalDrag = { _, dragAmount ->
                                        scope.launch {
                                            val nextVal = dragX.value + dragAmount
                                            dragX.snapTo(nextVal)
                                            val nowCrossed = abs(nextVal) >= thresholdPx
                                            if (nowCrossed && !crossedThreshold) {
                                                crossedThreshold = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            } else if (!nowCrossed) {
                                                crossedThreshold = false
                                            }
                                        }
                                    }
                                )
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(22.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "← Tự suy diễn",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (fraction < -0.2f) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                )
                                Text(
                                    text = "Chuyện thật →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (fraction > 0.2f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                )
                            }

                            Text(
                                text = buildAnchorText(statement.text, anchorBoldEnabled),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Kéo thẻ sang trái hoặc phải",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                // Thumb buttons for 1-hand tapping
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { commitChoice(false) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("← Tự suy diễn", color = MaterialTheme.colorScheme.secondary)
                    }
                    Button(
                        onClick = { commitChoice(true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Chuyện thật →")
                    }
                }
            } else {
                // Result Reveal Stage
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically { it / 4 }
                    ) {
                        PaperCard {
                            TagPill(
                                text = "Tách chuẩn $correctCount/$totalCards câu",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Nghĩ thoáng hơn",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = buildAnchorText(drill.simpleEssence, anchorBoldEnabled),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "“${drill.oneLineTakeaway}”",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = drill.gentleHumorNote,
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            mentalModel?.let {
                                Spacer(modifier = Modifier.height(10.dp))
                                TagPill(
                                    text = "Mẹo: ${it.title}",
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // 1-tap reactions + Pin to Widget
                    ReactionAndPinRow(
                        selectedReaction = selectedReaction,
                        isPinnedToWidget = isPinnedToWidget,
                        onSelectReaction = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedReaction = it
                        },
                        onPinToWidget = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPinToWidget(drill.title, drill.oneLineTakeaway)
                        }
                    )

                    if (!showNoteBox) {
                        TextButton(onClick = { showNoteBox = true }) {
                            Text("+ Ghi nhanh 1 câu theo ý mình (không bắt buộc)")
                        }
                    } else {
                        OutlinedTextField(
                            value = userNote,
                            onValueChange = { userNote = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            placeholder = { Text("Gom lại 1 câu ngắn...") },
                            minLines = 2,
                            maxLines = 3
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onComplete(userNote)
                            onClose()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors()
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isCompleted) "Đóng" else "Xong")
                    }
                    if (onNextDrill != null) {
                        OutlinedButton(
                            onClick = {
                                onComplete(userNote)
                                onNextDrill()
                            },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Bài khác")
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FocusTogglePill(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.Transparent),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

@Composable
internal fun ReactionAndPinRow(
    selectedReaction: String?,
    isPinnedToWidget: Boolean,
    onSelectReaction: (String) -> Unit,
    onPinToWidget: () -> Unit
) {
    val reactions = listOf("Trúng phóc", "Cười xỉu", "Hay phết")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            reactions.forEach { label ->
                val selected = selectedReaction == label
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectReaction(label) }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 9.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isPinnedToWidget) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (isPinnedToWidget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onPinToWidget)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isPinnedToWidget) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                    contentDescription = null,
                    tint = if (isPinnedToWidget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPinnedToWidget) "Đã ghim câu này lên Widget màn hình chính" else "Ghim câu chốt này lên Widget màn hình chính",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isPinnedToWidget) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
