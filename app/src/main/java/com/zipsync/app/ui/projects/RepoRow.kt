package com.zipsync.app.ui.projects

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zipsync.app.github.GitHubApi
import com.zipsync.app.github.GitHubError
import com.zipsync.app.model.AuthState
import com.zipsync.app.model.Project
import com.zipsync.app.model.RepoUrl
import com.zipsync.app.ui.AppViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The repository address with a copy button and a chip showing whether the token works for it. */
@Composable
fun RepoRow(model: AppViewModel, project: Project, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var recheck by remember { mutableIntStateOf(0) }
    val auth by produceState(AuthState.CHECKING, project.repoUrl, model.tokens.saved, recheck) {
        value = AuthState.CHECKING
        val token = model.loadToken()
        val repo = RepoUrl.parse(project.repoUrl)
        value = when {
            token == null -> AuthState.NO_TOKEN
            repo == null -> AuthState.UNKNOWN
            else -> withContext(Dispatchers.IO) {
                val code = try {
                    GitHubApi(token).checkRepository(repo.owner, repo.repo)
                    200
                } catch (e: GitHubError) {
                    e.code
                } catch (e: Exception) {
                    null
                }
                AuthState.fromHttp(code)
            }
        }
    }

    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.weight(1f), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("REMOTE · ORIGIN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        project.repoUrl.removePrefix("https://").removeSuffix(".git"),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(onClick = {
                    context.getSystemService(ClipboardManager::class.java)
                        .setPrimaryClip(ClipData.newPlainText("Repository", project.repoUrl))
                    Toast.makeText(context, "Repository address copied.", Toast.LENGTH_SHORT).show()
                }) { Text("Copy") }
            }
        }
        Surface(
            Modifier.clickable(enabled = auth != AuthState.CHECKING) { recheck++ },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (auth) {
                    AuthState.CHECKING -> CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    AuthState.OK -> Icon(Icons.Default.CheckCircle, "Token works", tint = Color(0xFF2E9E44))
                    else -> Icon(Icons.Default.Warning, auth.label, tint = MaterialTheme.colorScheme.error)
                }
                Text(auth.label, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}
