package com.sujian.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sujian.app.ui.SuJianApp
import com.sujian.app.ui.SuJianViewModel
import com.sujian.app.ui.SuJianViewModelFactory
import com.sujian.app.ui.theme.SuJianTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SuJianViewModel by viewModels {
        SuJianViewModelFactory((application as SuJianApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val uiState by viewModel.uiState.collectAsState()
            SuJianTheme(personalizationSettings = uiState.personalizationSettings) {
                SuJianApp(viewModel = viewModel)
            }
        }
    }
}
