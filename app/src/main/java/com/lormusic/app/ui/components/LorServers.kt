package com.lormusic.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lormusic.app.BuildConfig
import com.lormusic.app.ui.ios.CircularProgressIndicator
import com.lormusic.llib.LlibClient

/** Official LorMusic fork library. Without a fork key from the LorMusic author nothing is sent. */
object LorServers {
    val configured: Boolean get() = BuildConfig.LLIB_FORK_KEY.startsWith("llib_fk_")

    fun init() {
        if (configured) LlibClient.init(forkKey = BuildConfig.LLIB_FORK_KEY, forkName = "Klopy")
    }
}

@Composable
fun LorServersDialog(onDismiss: () -> Unit) {
    var loading by remember { mutableStateOf(LorServers.configured) }
    var news by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        if (LorServers.configured) {
            LlibClient.news.listNews()
                .onSuccess { list -> news = list.map { it.title to it.body } }
                .onFailure { error = it.message ?: "Сервер не отвечает" }
            loading = false
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Серверы LorMusic") },
        text = {
            Column(
                Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    !LorServers.configured -> Text(
                        "Нет ключа форка. Получи llib_fk_… у автора LorMusic (Telegram-бот, команда /newfork) и пропиши LLIB_FORK_KEY перед сборкой."
                    )
                    loading -> CircularProgressIndicator()
                    error != null -> Text(error.orEmpty())
                    news.isEmpty() -> Text("Подключено через LLIB 1.10.3.1 (аккаунты, профили, друзья, плейлисты и новости активны).")
                    else -> news.take(10).forEach { (title, body) ->
                        Text(title, fontWeight = FontWeight.SemiBold)
                        Text(body.take(400), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Готово") } }
    )
}
