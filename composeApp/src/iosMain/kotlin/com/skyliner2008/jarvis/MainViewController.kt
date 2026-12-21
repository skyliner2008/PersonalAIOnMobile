package com.skyliner2008.jarvis

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import com.skyliner2008.jarvis.db.DatabaseDriverFactory
import com.skyliner2008.jarvis.voice.VoiceManager

fun MainViewController() = ComposeUIViewController {
    val driverFactory = remember { DatabaseDriverFactory() }
    val voiceManager = remember { VoiceManager() }
    App(driverFactory, voiceManager)
}
