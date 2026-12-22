package com.englishquest.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.englishquest.app.ui.screens.LearningSessionScreen
import com.englishquest.app.ui.screens.OnboardingScreen
import com.englishquest.app.ui.screens.ParentZoneScreen
import com.englishquest.app.ui.screens.PetHomeScreen
import com.englishquest.app.ui.screens.PetTutorSpeakScreen
import com.englishquest.app.ui.viewmodel.EnglishQuestViewModel

private enum class MainDest(val route: String, val labelVi: String, val icon: ImageVector) {
    PET_HOME("pet_home", "Thú cưng", Icons.Rounded.Pets),
    LEARN("learn", "Học 3–15t", Icons.Rounded.AutoStories),
    SPEAK("speak", "Luyện nói", Icons.Rounded.RecordVoiceOver),
    PARENT("parent", "Phụ huynh", Icons.Rounded.Shield),
}

@Composable
fun EnglishQuestRoot(viewModel: EnglishQuestViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (!state.parentSettings.onboarded) {
        OnboardingScreen(onComplete = viewModel::completeOnboarding)
        return
    }

    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route ?: MainDest.PET_HOME.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainDest.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            navController.navigate(dest.route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.labelVi) },
                        label = { Text(dest.labelVi) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainDest.PET_HOME.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(MainDest.PET_HOME.route) {
                PetHomeScreen(
                    state = state,
                    onSpeakLine = { viewModel.speakEnglish(it) },
                    onStartSmartQuest = {
                        viewModel.startRecommendedSession()
                        navController.navigate(MainDest.LEARN.route)
                    },
                    onOpenSpeakingTutor = { navController.navigate(MainDest.SPEAK.route) },
                )
            }
            composable(MainDest.LEARN.route) {
                LearningSessionScreen(
                    state = state,
                    onSpeak = viewModel::speakEnglish,
                    onSubmitAnswer = { viewModel.submitAnswer(it) },
                    onRequestHint = viewModel::requestNextHint,
                    onNextStep = viewModel::advanceToNextStep,
                    onStartNewSession = viewModel::startRecommendedSession,
                    onTapMicForStep = viewModel::triggerExplicitMicForStep,
                )
            }
            composable(MainDest.SPEAK.route) {
                PetTutorSpeakScreen(
                    state = state,
                    onSendMessage = viewModel::sendTutorMessage,
                    onSpeak = { viewModel.speakEnglish(it) },
                    onTapExplicitMic = viewModel::triggerExplicitMicForTutorChat,
                )
            }
            composable(MainDest.PARENT.route) {
                ParentZoneScreen(
                    state = state,
                    onUpdateAge = viewModel::parentUpdateAge,
                    onSwitchPet = viewModel::parentSwitchPet,
                    onToggleCloudAi = viewModel::parentSetCloudAi,
                    onUpdateGatewayUrl = viewModel::parentSetGatewayUrl,
                    onToggleMic = viewModel::parentSetMicEnabled,
                )
            }
        }
    }
}
