package com.englishquest.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.englishquest.app.ui.components.petDrawableRes
import com.englishquest.app.ui.theme.CoralSoft
import com.englishquest.app.ui.theme.HoneySoft
import com.englishquest.app.ui.theme.MintSoft
import com.englishquest.app.ui.theme.SkySoft
import com.englishquest.app.ui.theme.WarmCanvas
import com.englishquest.app.ui.theme.WarmCream
import com.englishquest.app.ui.viewmodel.EnglishQuestUiState

@Composable
fun PetHomeScreen(
    state: EnglishQuestUiState,
    onSpeakLine: (String) -> Unit,
    onStartSmartQuest: () -> Unit,
    onOpenSpeakingTutor: () -> Unit,
) {
    val pet = state.pet
    val stage = pet.growthStage
    val decision = state.currentDecision
    val xpRatio = (pet.learningXp.toFloat() / pet.nextStageXp.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCanvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Pet Sanctuary Hero Card
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = WarmCream),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(color = HoneySoft, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            text = "Cấp ${stage.stageNumber} · ${stage.titleVi}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Surface(color = MintSoft, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            text = pet.emotion.labelVi,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(petDrawableRes(pet.species)),
                        contentDescription = pet.customName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(152.dp)
                            .clip(CircleShape),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "${pet.customName} & ${state.learner.profile.nickname}",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "${state.learner.profile.ageStage.labelVi} · Trình độ thích nghi: ${state.learner.cefrBand.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Bilingual Pet Speech Bubble
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = state.activePetLine.textEn,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.activePetLine.textVi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onSpeakLine(state.activePetLine.textEn) },
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Nghe ${pet.customName} nói")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Kinh nghiệm trưởng thành: ${pet.learningXp}/${pet.nextStageXp} XP",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = "Tình bạn: ${pet.friendshipPoints} ♥",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { xpRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tình bạn và tiến bộ của bé luôn được trân trọng và không bao giờ bị trừ điểm.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Pedagogical Decision Engine Smart Recommendation Card
        if (decision != null) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Nhiệm vụ thông minh hôm nay",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        text = "${decision.unitTitleVi} · ${decision.selectedActivity.titleVi}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = decision.adventureHookVi,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Surface(color = SkySoft, shape = RoundedCornerShape(14.dp)) {
                        Text(
                            text = "Gia sư AI phân tích: ${decision.rationaleVi}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onStartSmartQuest,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Bắt đầu học")
                        }
                        OutlinedButton(
                            onClick = onOpenSpeakingTutor,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Nói cùng Pet")
                        }
                    }
                }
            }
        }

        // Persistent Pet Memory & Shared Adventures
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Ký ức & Vùng đất đã mở khóa cùng ${pet.customName}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Surface(color = CoralSoft, shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = "Bản đồ phiêu lưu: ${pet.unlockedAdventures.joinToString(" • ")}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp),
                    )
                }
                if (pet.memories.isEmpty()) {
                    Text(
                        text = "Hoàn thành bài học đầu tiên để ${pet.customName} lưu giữ kỷ niệm chung đầu tiên của hai bạn nhé!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    pet.memories.take(4).forEach { mem ->
                        Surface(color = WarmCream, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "• ${mem.summaryVi}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
