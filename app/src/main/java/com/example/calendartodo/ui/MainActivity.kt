package com.example.calendartodo.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.calendartodo.data.preferences.ThemeMode
import com.example.calendartodo.ui.screens.MainScreen
import com.example.calendartodo.ui.theme.CalendarTodoTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * ========================================
 * 主活动 - MainActivity
 * ========================================
 * 应用入口 Activity
 * 使用 Compose 作为 UI 框架
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            val viewModel: CalendarViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            
            // 根据设置选择主题
            val darkTheme = when (uiState.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> null
            }
            
            CalendarTodoTheme(
                darkTheme = darkTheme ?: androidx.compose.foundation.isSystemInDarkTheme()
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                }
            }
        }
    }
}
