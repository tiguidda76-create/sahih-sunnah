package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.DailyHadithNotifier
import com.example.ui.KunuzApp
import com.example.ui.KunuzViewModel
import com.example.ui.theme.KunuzSunnahTheme
import com.example.ui.theme.ReadingTheme

class MainActivity : ComponentActivity() {

    private val viewModel: KunuzViewModel by viewModels()
    private val pendingDeepLinkHadithId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DailyHadithNotifier.createChannel(this)
        handleIncomingIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val readingTheme = uiState.preferences.readingTheme

            LaunchedEffect(readingTheme) {
                val isDark = readingTheme == ReadingTheme.EMERALD_NIGHT
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            KunuzSunnahTheme(readingTheme = readingTheme) {
                KunuzApp(
                    viewModel = viewModel,
                    pendingDeepLinkHadithId = pendingDeepLinkHadithId.value,
                    onDeepLinkConsumed = { pendingDeepLinkHadithId.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val hadithId = DailyHadithNotifier.extractHadithIdFromIntent(intent)
        if (!hadithId.isNullOrBlank()) {
            pendingDeepLinkHadithId.value = hadithId
        }
    }
}
