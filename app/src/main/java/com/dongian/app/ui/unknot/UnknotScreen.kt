package com.dongian.app.ui.unknot

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dongian.app.domain.model.OneYearImportance
import com.dongian.app.domain.model.UnknotEntry
import com.dongian.app.ui.components.PaperCard
import com.dongian.app.ui.components.TagPill
import com.dongian.app.ui.components.UntangleLineCanvas

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnknotScreen(
    viewModel: UnknotViewModel,
    onGoToJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Gỡ rối",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            val badgeText = if (state.step < 4) "Bước ${state.step + 1}/4" else "Xong rồi"
            TagPill(
                text = badgeText,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        UntangleLineCanvas(progress = state.progress)
        Spacer(modifier = Modifier.height(8.dp))

        AnimatedContent(
            targetState = state.step,
            label = "unknotStep"
        ) { step ->
            when (step) {
                0 -> PaperCard {
                    Text(
                        text = "Đang rối chuyện gì?",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cứ viết ra y nguyên trong đầu, lộn xộn cũng được.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        viewModel.quickTopicStarters.forEach { topic ->
                            SelectableChip(
                                text = topic,
                                selected = state.messyText.contains(topic),
                                strikethroughWhenSelected = false,
                                onClick = { viewModel.applyQuickTopic(topic) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = state.messyText,
                        onValueChange = viewModel::updateMessyText,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 7,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text("Ví dụ: Tuần này nhiều việc dồn cùng lúc mà lại lỡ nhận thêm việc hộ...") }
                    )
                }

                1 -> PaperCard {
                    Text(
                        text = "Nói thẳng ra là chuyện gì?",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bỏ hết cảm xúc với suy đoán sang một bên. Gói gọn trong 1 câu sự thật thôi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.coreFact,
                        onValueChange = viewModel::updateCoreFact,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text("Ví dụ: Mình có 3 việc gấp nhưng chỉ đủ giờ làm 2 việc.") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Bấm gạch bỏ mấy thứ mình không kiểm soát được:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        viewModel.outOfControlChips.forEach { chip ->
                            SelectableChip(
                                text = chip,
                                selected = chip in state.selectedLetGo,
                                strikethroughWhenSelected = true,
                                onClick = { viewModel.toggleLetGo(chip) }
                            )
                        }
                    }
                }

                2 -> PaperCard {
                    Text(
                        text = "Đổi vai một chút",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Nếu bạn thân gặp chuyện y chang vầy, bạn sẽ nói với họ câu gì?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.friendAdvice,
                        onValueChange = viewModel::updateFriendAdvice,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text("Không bắt buộc — nhưng viết ra thường thấy nhẹ đầu hẳn...") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "1 năm nữa còn nhớ chuyện này không?",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OneYearImportance.entries.forEach { option ->
                            val selected = state.oneYearImportance == option
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.selectOneYearImportance(option) }
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                        .align(Alignment.CenterVertically)
                                )
                            }
                        }
                    }
                }

                3 -> PaperCard {
                    Text(
                        text = "Làm gì trước?",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Không cần giải quyết hết ngay. Chọn đúng 1 việc nhỏ làm mất tầm 5 phút thôi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.tinyStep,
                        onValueChange = viewModel::updateTinyStep,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text("Ví dụ: Nhắn báo sếp dời việc thứ 3 sang sáng thứ Năm.") }
                    )
                }

                else -> state.savedEntry?.let { entry ->
                    FinishedUnknotSummary(
                        entry = entry,
                        onReset = viewModel::reset,
                        onGoToJournal = onGoToJournal
                    )
                }
            }
        }

        if (state.step < 4) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.step > 0) {
                    OutlinedButton(
                        onClick = viewModel::previousStep,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Quay lại")
                    }
                }
                Button(
                    onClick = viewModel::nextStep,
                    enabled = state.canGoNext,
                    modifier = Modifier.weight(1.6f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (state.step == 3) "Chốt lại & Lưu" else "Tiếp theo")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FinishedUnknotSummary(
    entry: UnknotEntry,
    onReset: () -> Unit,
    onGoToJournal: () -> Unit
) {
    PaperCard {
        TagPill(
            text = "Chốt lại · Đã lưu",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.height(12.dp))

        SummaryBlock(label = "Chuyện chính", body = entry.coreFact)

        if (entry.letGoItems.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            SummaryBlock(
                label = "Kệ nó (không lo thêm)",
                body = entry.letGoItems.joinToString(" · ")
            )
        }

        if (entry.friendAdvice.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            SummaryBlock(label = "Câu khuyên bạn thân", body = entry.friendAdvice)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Làm trước việc này",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.tinyStep,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onGoToJournal,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Xem trong Của tôi")
            }
            Button(
                onClick = onReset,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Gỡ chuyện khác")
            }
        }
    }
}

@Composable
private fun SummaryBlock(label: String, body: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
        text = body,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun SelectableChip(
    text: String,
    selected: Boolean,
    strikethroughWhenSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        selected && strikethroughWhenSelected -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val fg = when {
        selected && strikethroughWhenSelected -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        selected -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val border = when {
        selected && !strikethroughWhenSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                textDecoration = if (selected && strikethroughWhenSelected) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
