package com.englishquest.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.englishquest.app.ui.theme.HoneySoft
import com.englishquest.app.ui.theme.MintSoft
import com.englishquest.app.ui.theme.SkySoft
import com.englishquest.app.ui.theme.WarmCanvas
import com.englishquest.app.ui.theme.WarmCream
import com.englishquest.app.ui.viewmodel.EnglishQuestUiState
import com.englishquest.core.model.ActivityType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningSessionScreen(
    state: EnglishQuestUiState,
    onSpeak: (String, Boolean) -> Unit,
    onSubmitAnswer: (String) -> Unit,
    onRequestHint: () -> Unit,
    onNextStep: () -> Unit,
    onStartNewSession: (ActivityType?) -> Unit,
    onTapMicForStep: () -> Unit,
) {
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onTapMicForStep()
    }

    val decision = state.currentDecision
    if (decision == null || decision.steps.isEmpty()) {
        BoxEmptySession(onStartNewSession)
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCanvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (state.sessionCompleted) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MintSoft),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("🏆", fontSize = 52.sp)
                    Text(
                        text = "Hoàn thành nhiệm vụ xuất sắc!",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "${state.pet.customName} đã lưu lại tiến độ học và chuẩn bị thử thách thích nghi tiếp theo cho ${state.learner.profile.nickname}!",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(
                        onClick = { onStartNewSession(null) },
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Chuyến phiêu lưu tiếp theo")
                    }
                }
            }
            return
        }

        val step = decision.steps[state.currentStepIndex.coerceIn(0, decision.steps.lastIndex)]
        val progress = (state.currentStepIndex + 1).toFloat() / decision.steps.size.toFloat()

        // Progress & Mode Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${decision.selectedActivity.titleVi} (${state.currentStepIndex + 1}/${decision.steps.size})",
                style = MaterialTheme.typography.titleMedium,
            )
            Surface(color = SkySoft, shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = if (step.isReviewItem) "Ôn tập thông minh" else decision.calibration.targetCefrBand.label,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
        )

        // Step Prompt Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(text = step.visualEmoji, fontSize = 44.sp)
                Text(text = step.promptEn, style = MaterialTheme.typography.titleLarge)
                if (decision.calibration.showVietnameseScaffold) {
                    Text(
                        text = step.promptVi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { onSpeak(step.audioTextEn, false) },
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Nghe chuẩn")
                    }
                    OutlinedButton(
                        onClick = { onSpeak(step.audioTextEn, true) },
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text("🐢 Nghe chậm")
                    }
                }
            }
        }

        // Interactive Response Area (Choices / Word Tiles / Speaking / Writing)
        when {
            step.choices.isNotEmpty() -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    step.choices.forEach { choice ->
                        OutlinedButton(
                            onClick = { onSubmitAnswer(choice) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text(choice, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            step.wordTiles.isNotEmpty() -> {
                val chosenWords = remember(step.id) { mutableStateListOf<String>() }
                Surface(
                    color = WarmCream,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (chosenWords.isEmpty()) "Chạm các từ bên dưới để ghép thành câu đúng..."
                        else chosenWords.joinToString(" "),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(14.dp),
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    step.wordTiles.forEach { word ->
                        AssistChip(
                            onClick = { if (word !in chosenWords) chosenWords.add(word) },
                            label = { Text(word, fontWeight = FontWeight.Bold) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { chosenWords.clear() }) { Text("Xếp lại") }
                    Button(
                        onClick = { onSubmitAnswer(chosenWords.joinToString(" ")) },
                        enabled = chosenWords.isNotEmpty(),
                    ) { Text("Kiểm tra câu") }
                }
            }
            decision.selectedActivity == ActivityType.WRITING_AND_REASONING ||
                decision.selectedActivity == ActivityType.MINI_PRESENTATION -> {
                var draftText by remember(step.id) { mutableStateOf("") }
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    label = { Text("Viết câu trả lời hoặc dàn ý thuyết trình bằng tiếng Anh") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                )
                Button(
                    onClick = { onSubmitAnswer(draftText) },
                    enabled = draftText.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Gửi cho ${state.pet.customName} nhận xét")
                }
            }
            else -> {
                // Explicit-Action Speaking Practice
                Button(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO,
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) onTapMicForStep()
                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        if (state.isMicListening) "Đang lắng nghe bạn đọc..."
                        else "Chạm để đọc to: \"${step.audioTextEn}\"",
                    )
                }
            }
        }

        // 3-Tier Hint Ladder Box (Hints always offered before revealing answer)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = HoneySoft),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Thang gợi ý (${state.currentHintTier}/3)", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onRequestHint,
                        enabled = state.currentHintTier < 3,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(if (state.currentHintTier < 3) "Mở gợi ý" else "Đã làm mẫu")
                    }
                }
                if (state.currentHintTier >= 1) {
                    Text("Gợi ý 1: ${step.hintLadder.hint1VisualOrAudioVi}", style = MaterialTheme.typography.bodyMedium)
                }
                if (state.currentHintTier >= 2) {
                    Text("Gợi ý 2: ${step.hintLadder.hint2PartialScaffoldVi}", style = MaterialTheme.typography.bodyMedium)
                }
                if (state.currentHintTier >= 3) {
                    Text(
                        "Mẫu từ ${state.pet.customName}: ${step.hintLadder.hint3GuidedModelVi}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        state.micErrorVi?.let { err ->
            Text(text = err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        state.lastStepFeedbackVi?.let { fb ->
            Surface(
                color = if (state.lastStepCorrect == true) MintSoft else WarmCream,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(fb, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    if (state.lastStepCorrect == true || state.currentHintTier >= 2) {
                        Button(
                            onClick = onNextStep,
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Bước tiếp theo →")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxEmptySession(onStartNewSession: (ActivityType?) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCanvas)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Sẵn sàng cho bài học thông minh tiếp theo!", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = { onStartNewSession(null) }) { Text("Tạo bài học ngay") }
    }
}
