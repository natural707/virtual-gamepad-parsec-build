package com.virtualgamepad.parsec

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.virtualgamepad.parsec.ui.theme.VirtualGamepadTheme

class MainActivity : ComponentActivity() {

    private val state = GamepadState()
    private lateinit var sender: GamepadSender

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sender = GamepadSender(state)
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        sender.configure(
            prefs.getString(KEY_HOST, GamepadSender.DEFAULT_HOST) ?: GamepadSender.DEFAULT_HOST,
            prefs.getInt(KEY_PORT, GamepadSender.DEFAULT_PORT)
        )

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            VirtualGamepadTheme {
                GamepadApp(state = state, sender = sender)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        sender.start()
    }

    override fun onPause() {
        sender.stop()
        super.onPause()
    }
}