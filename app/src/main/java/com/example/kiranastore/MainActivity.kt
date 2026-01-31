package com.example.kiranastore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.kiranastore.screens.KiranaAppNavigation
import com.example.kiranastore.ui.theme.KiranaStoreTheme
import com.example.kiranastore.viewmodels.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val themeMode by settingsViewModel.themeMode.collectAsState()
            
            KiranaStoreTheme(themeMode = themeMode) {
                Surface {
                    KiranaAppNavigation()
                }
            }
        }
    }
}
