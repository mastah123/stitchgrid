package com.zipsync.app.ui.build

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.zipsync.app.install.ApkInstaller
import java.io.File

@Composable
fun ApkList(paths: List<String>) {
    val context = LocalContext.current
    paths.forEach { path ->
        Button(onClick = { ApkInstaller.install(context, path) }, modifier = Modifier.fillMaxWidth()) {
            Text("Install ${File(path).name}")
        }
    }
}
