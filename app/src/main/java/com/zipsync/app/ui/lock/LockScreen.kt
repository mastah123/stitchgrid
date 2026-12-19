package com.zipsync.app.ui.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zipsync.app.security.AppLock
import com.zipsync.app.ui.LockController

@Composable
fun LockScreen(lock: LockController) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { lock.unlock(context) }

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("ZipSync is locked", style = MaterialTheme.typography.headlineSmall)
            lock.message?.let { Text(it) }
            Button(onClick = { lock.unlock(context) }) { Text("Unlock") }
            if (!AppLock.available(context)) {
                Text("No fingerprint or screen lock is set up on this phone.")
                OutlinedButton(onClick = lock::turnOff) { Text("Turn off app lock") }
            }
        }
    }
}
