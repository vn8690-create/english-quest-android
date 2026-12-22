package com.englishquest.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.englishquest.app.ui.components.petDrawableRes
import com.englishquest.app.ui.theme.CoralSoft
import com.englishquest.app.ui.theme.MintSoft
import com.englishquest.app.ui.theme.WarmCanvas
import com.englishquest.app.ui.theme.WarmCream
import com.englishquest.core.model.AgeStage
import com.englishquest.core.model.PetSpecies
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    onComplete: (nickname: String, age: Int, species: PetSpecies, petName: String) -> Unit,
) {
    var nickname by remember { mutableStateOf("") }
    var ageSlider by remember { mutableFloatStateOf(7f) }
    var selectedSpecies by remember { mutableStateOf(PetSpecies.MOCHI) }
    var petName by remember { mutableStateOf(PetSpecies.MOCHI.defaultName) }

    val age = ageSlider.roundToInt().coerceIn(3, 15)
    val stage = AgeStage.fromAge(age)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCanvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            color = MintSoft,
            shape = RoundedCornerShape(999.dp),
        ) {
            Text(
                text = "An toàn cho trẻ em · Học ngoại tuyến · Không quảng cáo",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }

        Text(
            text = "Chào mừng đến với English Quest!",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Phụ huynh hãy chọn biệt danh thân mật (không cần họ tên thật), độ tuổi từ 3–15 và người bạn thú cưng đồng hành cùng bé.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it.take(24) },
            label = { Text("Biệt danh của bé (ví dụ: Minh, Na, Ken)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = WarmCream),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Độ tuổi của bé: $age tuổi",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stage.labelVi,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = ageSlider,
                    onValueChange = { ageSlider = it },
                    valueRange = 3f..15f,
                    steps = 11,
                )
                Text(
                    text = "Thời lượng gợi ý: ~${stage.recommendedSessionMinutes} phút/phiên. Độ khó sẽ tự động thích nghi theo kết quả học thực tế của bé.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = "Chọn thú cưng đồng hành học tiếng Anh:",
            style = MaterialTheme.typography.titleMedium,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PetSpecies.entries.forEach { species ->
                val selected = species == selectedSpecies
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            selectedSpecies = species
                            petName = species.defaultName
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) CoralSoft else WarmCream,
                    ),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(petDrawableRes(species)),
                            contentDescription = species.titleVi,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = species.defaultName,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = species.titleVi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = petName,
            onValueChange = { petName = it.take(20) },
            label = { Text("Tên gọi của thú cưng") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        )

        Button(
            onClick = { onComplete(nickname, age, selectedSpecies, petName) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Text(
                text = "Bắt đầu hành trình cùng ${petName.ifBlank { selectedSpecies.defaultName }}!",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
