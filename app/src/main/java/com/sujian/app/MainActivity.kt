package com.sujian.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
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
            SuJianTheme {
                SuJianApp(viewModel = viewModel)
            }
        }
    }
}
