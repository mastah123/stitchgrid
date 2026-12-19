package com.zipsync.app.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zipsync.app.model.TokenGuideText
import com.zipsync.app.ui.common.ButtonLabel

/** Step by step: get a GitHub account, create the token and tick the right permissions. */
@Composable
fun TokenGuide(saved: Boolean) {
    val context = LocalContext.current
    var open by rememberSaveable { mutableStateOf(!saved) }
    TextButton(onClick = { open = !open }) { Text(if (open) "Hide guide" else "How to get a token") }
    if (!open) return

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { openLink(context, TokenGuideText.SIGNUP_URL) }) { Text("No account yet? Create one") }
        Button(onClick = { openLink(context, TokenGuideText.TOKEN_URL) }) { Text("Open the token page") }
        TokenGuideText.steps.forEachIndexed { index, step -> SettingNote("${index + 1}. $step") }
        Text("Permissions to set", style = MaterialTheme.typography.titleSmall)
        TokenGuideText.permissions.forEach { (name, access) -> SettingNote("• $name: $access") }
        OutlinedButton(onClick = { copy(context, TokenGuideText.copyText()) }) {
            ButtonLabel(Icons.Default.Check, "Copy permission list")
        }
    }
}

private fun openLink(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, "No browser could open the link.", Toast.LENGTH_LONG).show() }
}

private fun copy(context: Context, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    clipboard.setPrimaryClip(ClipData.newPlainText("Token permissions", text))
    Toast.makeText(context, "Permission list copied.", Toast.LENGTH_SHORT).show()
}
