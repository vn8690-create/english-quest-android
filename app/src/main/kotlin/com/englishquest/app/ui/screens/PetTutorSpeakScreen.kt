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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.englishquest.app.ui.theme.CoralSoft
import com.englishquest.app.ui.theme.MintSoft
import com.englishquest.app.ui.theme.SkySoft
import com.englishquest.app.ui.theme.WarmCanvas
import com.englishquest.app.ui.viewmodel.EnglishQuestUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetTutorSpeakScreen(
    state: EnglishQuestUiState,
    onSendMessage: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onTapExplicitMic: () -> Unit,
) {
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onTapExplicitMic()
    }

    var input by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCanvas)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            color = if (state.parentSettings.cloudAiTutorEnabled) MintSoft else SkySoft,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (state.parentSettings.cloudAiTutorEnabled) {
                    "✨ Đang kết nối Gia sư AI qua Máy chủ Bảo mật (không lưu API key trên điện thoại)"
                } else {
                    "🛡️ Chế độ Ngoại tuyến An toàn · Phụ huynh có thể bật AI Máy chủ trong mục Phụ huynh"
                },
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(12.dp),
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.chatEntries, key = { it.id }) { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (entry.fromChild) Arrangement.End else Arrangement.Start,
                ) {
                    Surface(
                        color = if (entry.fromChild) CoralSoft else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(0.88f),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (entry.fromChild) state.learner.profile.nickname else state.pet.customName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (!entry.fromChild) {
                                    IconButton(
                                        onClick = { onSpeak(entry.textEn) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Nghe phát âm")
                                    }
                                }
                            }
                            Text(text = entry.textEn, fontWeight = FontWeight.SemiBold)
                            entry.textVi?.let { vi ->
                                Text(
                                    text = vi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            entry.hintOrFeedbackVi?.let { hint ->
                                Surface(color = MintSoft, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = "💡 $hint",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(8.dp),
                                    )
                                }
                            }
                            if (entry.suggestedReplies.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    entry.suggestedReplies.forEach { suggestion ->
                                        AssistChip(
                                            onClick = { onSendMessage(suggestion) },
                                            label = { Text(suggestion) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        state.micErrorVi?.let { err ->
            Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledIconButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) onTapExplicitMic()
                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Chạm để nói tiếng Anh")
            }

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Nhắn hoặc chạm Micro nói cùng ${state.pet.customName}...") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            )

            FilledIconButton(
                onClick = {
                    val msg = input
                    input = ""
                    onSendMessage(msg)
                },
                enabled = input.isNotBlank() && !state.isSendingTutorTurn,
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Gửi")
            }
        }
    }
}
