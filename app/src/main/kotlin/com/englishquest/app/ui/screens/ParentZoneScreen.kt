package com.englishquest.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.englishquest.app.ui.theme.MintSoft
import com.englishquest.app.ui.theme.WarmCanvas
import com.englishquest.app.ui.theme.WarmCream
import com.englishquest.app.ui.viewmodel.EnglishQuestUiState
import com.englishquest.core.model.PetSpecies
import kotlin.math.roundToInt

/**
 * Parent-Gated Zone (math challenge) protecting age settings, privacy controls,
 * Cloud AI Gateway toggle, and rich Learner Intelligence analytics.
 */
@Composable
fun ParentZoneScreen(
    state: EnglishQuestUiState,
    onUpdateAge: (Int) -> Unit,
    onSwitchPet: (PetSpecies) -> Unit,
    onToggleCloudAi: (Boolean) -> Unit,
    onUpdateGatewayUrl: (String) -> Unit,
    onToggleMic: (Boolean) -> Unit,
) {
    var unlocked by remember { mutableStateOf(false) }
    var gateAnswer by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf<String?>(null) }

    if (!unlocked) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCanvas)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("🔒 Cổng Phụ Huynh (Parent Gate)", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Để bảo vệ cài đặt an toàn cho trẻ, phụ huynh vui lòng giải phép tính nhỏ: 7 × 6 = ?",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = gateAnswer,
                        onValueChange = { gateAnswer = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Nhập kết quả") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    )
                    gateError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = {
                            if (gateAnswer.trim() == "42") {
                                unlocked = true
                                gateError = null
                            } else {
                                gateError = "Kết quả chưa đúng, phụ huynh vui lòng thử lại."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Mở Khu vực Phụ huynh")
                    }
                }
            }
        }
        return
    }

    var ageDraft by remember(state.learner.profile.age) { mutableFloatStateOf(state.learner.profile.age.toFloat()) }
    var gatewayDraft by remember(state.parentSettings.gatewayBaseUrl) { mutableStateOf(state.parentSettings.gatewayBaseUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCanvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Khu vực Phụ huynh & Báo cáo Trí tuệ Học tập", style = MaterialTheme.typography.headlineMedium)

        // Child Safety & Privacy Assurance Card
        Surface(color = MintSoft, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("🛡️ Cam kết An toàn Trẻ em", fontWeight = FontWeight.Bold)
                Text(
                    "• Không lưu Gemini API key trong ứng dụng Android (AI chỉ chạy qua máy chủ Ktor bảo mật).\n" +
                        "• Không quảng cáo, không mua hàng trong ứng dụng hướng tới trẻ, không chat công khai với người lạ.\n" +
                        "• Micro chỉ bật khi bé chủ động bấm nút nói.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        // Learner Intelligence Dashboard
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hồ sơ năng lực thực tế của ${state.learner.profile.nickname}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Nhóm tuổi: ${state.learner.profile.ageStage.labelVi} · CEFR ước tính: ${state.learner.cefrBand.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                SkillBar("Nghe (Listening)", state.learner.skills.listening)
                SkillBar("Nói (Speaking)", state.learner.skills.speaking)
                SkillBar("Từ vựng (Vocabulary)", state.learner.skills.vocabulary)
                SkillBar("Ngữ pháp (Grammar)", state.learner.skills.grammar)
                SkillBar("Đọc (Reading)", state.learner.skills.reading)
                SkillBar("Viết (Writing)", state.learner.skills.writing)

                if (state.learner.phonemeDifficulties.isNotEmpty()) {
                    Text(
                        "Âm cần luyện thêm: ${state.learner.phonemeDifficulties.take(3).joinToString { "${it.phonemeTag} (${it.lastScore}%)" }}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        // Age & Pet Controls
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = WarmCream),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Điều chỉnh độ tuổi: ${ageDraft.roundToInt()} tuổi", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = ageDraft,
                    onValueChange = { ageDraft = it },
                    valueRange = 3f..15f,
                    steps = 11,
                )
                Button(
                    onClick = { onUpdateAge(ageDraft.roundToInt()) },
                    shape = RoundedCornerShape(14.dp),
                ) { Text("Cập nhật độ tuổi & lộ trình") }

                Spacer(modifier = Modifier.height(4.dp))
                Text("Đổi thú cưng (giữ nguyên toàn bộ XP và ký ức):", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PetSpecies.entries.forEach { sp ->
                        OutlinedButton(onClick = { onSwitchPet(sp) }) {
                            Text(sp.defaultName)
                        }
                    }
                }
            }
        }

        // Secure AI Gateway & Mic Controls
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Cài đặt AI Máy chủ & Micro", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bật Gia sư AI qua Ktor Gateway", fontWeight = FontWeight.Bold)
                        Text(
                            "Khi tắt hoặc mất mạng, ứng dụng vẫn học 100% ngoại tuyến.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.parentSettings.cloudAiTutorEnabled,
                        onCheckedChange = onToggleCloudAi,
                    )
                }

                OutlinedTextField(
                    value = gatewayDraft,
                    onValueChange = { gatewayDraft = it },
                    label = { Text("URL Máy chủ Ktor AI Gateway (HTTPS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedButton(onClick = { onUpdateGatewayUrl(gatewayDraft) }) {
                    Text("Lưu địa chỉ Gateway")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cho phép Micro luyện phát âm chủ động", fontWeight = FontWeight.Bold)
                        Text(
                            "Micro chỉ kích hoạt khi bé chạm nút Micro.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.parentSettings.explicitMicEnabled,
                        onCheckedChange = onToggleMic,
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillBar(label: String, value: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("${(value * 100).roundToInt()}%", fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { value.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
        )
    }
}
