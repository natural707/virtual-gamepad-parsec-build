package com.virtualgamepad.parsec

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val PREFS_NAME = "gamepad_prefs"
const val KEY_HOST = "host"
const val KEY_PORT = "port"

@Composable
fun GamepadApp(state: GamepadState, sender: GamepadSender) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    var showSettings by remember { mutableStateOf(false) }

    GamepadScreen(state = state, onOpenSettings = { showSettings = true })

    if (showSettings) {
        SettingsDialog(
            initialHost = prefs.getString(KEY_HOST, GamepadSender.DEFAULT_HOST)
                ?: GamepadSender.DEFAULT_HOST,
            initialPort = prefs.getInt(KEY_PORT, GamepadSender.DEFAULT_PORT).toString(),
            onDismiss = { showSettings = false },
            onSave = { host, port ->
                prefs.edit()
                    .putString(KEY_HOST, host)
                    .putInt(KEY_PORT, port)
                    .apply()
                sender.configure(host, port)
                showSettings = false
            }
        )
    }
}

@Composable
private fun SettingsDialog(
    initialHost: String,
    initialPort: String,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var host by remember { mutableStateOf(initialHost) }
    var port by remember { mutableStateOf(initialPort) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Conexao com o PC") },
        text = {
            Column {
                Text(
                    "Digite o IP do PC que esta rodando o receptor do gamepad (pc_receiver).",
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("IP do PC") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = port,
                    onValueChange = { value -> port = value.filter { it.isDigit() }.take(5) },
                    label = { Text("Porta (UDP)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanHost = host.trim()
                    if (cleanHost.isNotEmpty()) {
                        onSave(cleanHost, port.toIntOrNull() ?: GamepadSender.DEFAULT_PORT)
                    }
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}