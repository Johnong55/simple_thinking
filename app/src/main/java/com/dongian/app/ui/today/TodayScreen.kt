package com.dongian.app.ui.today

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dongian.app.domain.model.DrillStatement
import com.dongian.app.domain.model.MentalModel
import com.dongian.app.domain.model.PhilosophyItem
import com.dongian.app.domain.model.SimplificationDrill
import com.dongian.app.ui.components.PaperCard
import com.dongian.app.ui.components.TagPill

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onOpenUnknot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = state.dateLabel,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Bớt rối một chút, đỡ mệt một chút.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TagPill(
                    text = if (state.practiceDays > 0) "${state.practiceDays} ngày" else "Ngày đầu",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        state.drill?.let { drill ->
            item(key = "drill_${drill.id}") {
                DailyDrillCard(
                    drill = drill,
                    mentalModel = state.drillMentalModel,
                    statementAnswers = state.statementAnswers,
                    userSummary = state.userSummary,
                    isAnswerRevealed = state.isAnswerRevealed,
                    isCompleted = state.isDrillCompleted,
                    isBookmarked = state.isDrillBookmarked,
                    onAnswerStatement = viewModel::answerStatement,
                    onSummaryChange = viewModel::updateUserSummary,
                    onReveal = viewModel::revealAnswer,
                    onComplete = viewModel::completeCurrentDrill,
                    onNextDrill = viewModel::nextDrill,
                    onToggleBookmark = viewModel::toggleDrillBookmark
                )
            }
        }

        state.philosophy?.let { phil ->
            item(key = "phil_${phil.id}") {
                DailyPhilosophyCard(
                    item = phil,
                    isBookmarked = state.isPhilosophyBookmarked,
                    tryTodayChecked = state.tryTodayChecked,
                    onToggleTryToday = viewModel::toggleTryToday,
                    onToggleBookmark = viewModel::togglePhilosophyBookmark,
                    onNextPhilosophy = viewModel::nextPhilosophy,
                    onShare = {
                        val shareText = buildString {
                            appendLine(phil.title)
                            appendLine()
                            appendLine(phil.story)
                            appendLine()
                            appendLine("— ${phil.takeaway}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Chia sẻ"))
                    }
                )
            }
        }

        item {
            PaperCard(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Đang có chuyện làm đầu rối?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Viết ra rồi gỡ từng bước mất tầm 2 phút thôi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedButton(onClick = onOpenUnknot) {
                        Text("Gỡ rối")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun DailyDrillCard(
    drill: SimplificationDrill,
    mentalModel: MentalModel?,
    statementAnswers: Map<Int, Boolean>,
    userSummary: String,
    isAnswerRevealed: Boolean,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    onAnswerStatement: (Int, Boolean) -> Unit,
    onSummaryChange: (String) -> Unit,
    onReveal: () -> Unit,
    onComplete: () -> Unit,
    onNextDrill: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    PaperCard(modifier = Modifier.animateContentSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TagPill(
                    text = "Tình huống hôm nay",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                TagPill(
                    text = drill.category,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Lưu tình huống",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onNextDrill, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Đổi tình huống khác",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = drill.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = drill.messyScenario,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "1. Cái nào là chuyện thật, cái nào tự suy diễn?",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(10.dp))

        drill.statements.forEachIndexed { idx, statement ->
            StatementRow(
                statement = statement,
                selectedFact = statementAnswers[idx],
                onSelect = { userSaysFact -> onAnswerStatement(idx, userSaysFact) }
            )
            if (idx < drill.statements.lastIndex) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "2. Gom lại thành 1 câu ngắn (không bắt buộc)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = userSummary,
            onValueChange = onSummaryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    "Viết gọn theo cách của bạn...",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            shape = RoundedCornerShape(14.dp),
            minLines = 2,
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (!isAnswerRevealed) {
            Button(
                onClick = onReveal,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Xem cách nghĩ gọn")
            }
        }

        AnimatedVisibility(visible = isAnswerRevealed) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Nghĩ thoáng hơn",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = drill.simpleEssence,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "“${drill.oneLineTakeaway}”",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = drill.gentleHumorNote,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        mentalModel?.let { model ->
                            Spacer(modifier = Modifier.height(10.dp))
                            TagPill(
                                text = "Mẹo dùng ở đây: ${model.title}",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onComplete,
                        enabled = !isCompleted,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            disabledContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isCompleted) "Đã xong" else "Xong")
                    }
                    OutlinedButton(
                        onClick = onNextDrill,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Đổi tình huống")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatementRow(
    statement: DrillStatement,
    selectedFact: Boolean?,
    onSelect: (Boolean) -> Unit
) {
    val isAnswered = selectedFact != null
    val isCorrect = selectedFact == statement.isFact

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = statement.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceMiniChip(
                    label = "Chuyện thật",
                    selected = selectedFact == true,
                    correctHighlight = isAnswered && selectedFact == true && isCorrect,
                    wrongHighlight = isAnswered && selectedFact == true && !isCorrect,
                    onClick = { onSelect(true) }
                )
                ChoiceMiniChip(
                    label = "Tự suy diễn",
                    selected = selectedFact == false,
                    correctHighlight = isAnswered && selectedFact == false && isCorrect,
                    wrongHighlight = isAnswered && selectedFact == false && !isCorrect,
                    onClick = { onSelect(false) }
                )
            }
            if (isAnswered) {
                Spacer(modifier = Modifier.height(6.dp))
                val feedback = when {
                    isCorrect && statement.isFact -> "Chuẩn rồi — đây là phần có thật."
                    isCorrect && !statement.isFact -> "Đúng luôn — cái này do đầu mình tự vẽ thêm."
                    statement.isFact -> "Cái này thực ra là chuyện có thật xảy ra đó."
                    else -> "Để ý kỹ nè: phần này mình đang tự đoán chứ chưa chắc có thật."
                }
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun ChoiceMiniChip(
    label: String,
    selected: Boolean,
    correctHighlight: Boolean,
    wrongHighlight: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        correctHighlight -> MaterialTheme.colorScheme.primaryContainer
        wrongHighlight -> MaterialTheme.colorScheme.secondaryContainer
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val textColor = when {
        correctHighlight -> MaterialTheme.colorScheme.onPrimaryContainer
        wrongHighlight -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderColor = when {
        correctHighlight -> MaterialTheme.colorScheme.primary
        wrongHighlight -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outline
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DailyPhilosophyCard(
    item: PhilosophyItem,
    isBookmarked: Boolean,
    tryTodayChecked: Boolean,
    onToggleTryToday: () -> Unit,
    onToggleBookmark: () -> Unit,
    onNextPhilosophy: () -> Unit,
    onShare: () -> Unit
) {
    PaperCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TagPill(
                    text = "Đọc chơi mỗi ngày",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                TagPill(
                    text = item.tag,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onNextPhilosophy, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Đọc chuyện khác",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.origin,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.story,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Một câu đáng nhớ",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "“${item.takeaway}”",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleTryToday)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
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

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isBookmarked) "Đã lưu" else "Lưu")
            }
            TextButton(onClick = onShare) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Chia sẻ")
            }
        }
    }
}
