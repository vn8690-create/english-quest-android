package com.englishquest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.englishquest.app.ui.EnglishQuestRoot
import com.englishquest.app.ui.theme.EnglishQuestTheme
import com.englishquest.app.ui.viewmodel.EnglishQuestViewModel
import com.englishquest.app.ui.viewmodel.EnglishQuestViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as EnglishQuestApp).container
        setContent {
            EnglishQuestTheme {
                val vm: EnglishQuestViewModel = viewModel(
                    factory = EnglishQuestViewModelFactory(container),
                )
                EnglishQuestRoot(viewModel = vm)
            }
        }
    }
}
