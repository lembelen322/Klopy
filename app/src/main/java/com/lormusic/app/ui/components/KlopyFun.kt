package com.lormusic.app.ui.components

import android.content.Context
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.lormusic.app.R

/** Small pile of silly things that make Klopy Klopy. */
object KlopyFun {
    private val claudeAnswers = listOf(
        "Claude считает, что вам стоит послушать ещё один трек.",
        "Я написал этот код, поэтому ничего не гарантирую.",
        "Баг? Нет, это фича. Меня так учили.",
        "Попробуйте выключить и включить. Совет от Claude.",
        "Claude подумал и решил промолчать. Но потом всё равно ответил.",
        "Это приложение сделал ИИ Claude. Если что-то сломалось, вы знаете, к кому идти.",
        "Согласно моим расчётам, сейчас самое время для кота.",
        "Claude был здесь. Claude всё видел. Claude оставил комментарий.",
        "Ошибка 418: я чайник. Шучу, это просто Klopy.",
        "Я бы ответил подробнее, но тетрадь в клеточку сама себя не нарисует.",
        "Вероятность того, что это сработает с первого раза: примерно как у кота не уронить стакан.",
        "Claude рекомендует регулярно гладить кота и реже читать логи.",
    )

    private val tapQuips = listOf(
        "Мяу \uD83D\uDC3E",
        "Мяу. Это сказал Claude",
        "Claude: я тоже умею мяукать",
        "Все сделал ИИ Claude",
        "Не тыкай, у Claude и так дедлайн",
        "Мур. Код писал Claude",
    )

    fun randomAnswer(): String = claudeAnswers.random()

    fun meow(context: Context) {
        runCatching {
            MediaPlayer.create(context, R.raw.klopy_meow)?.apply {
                setOnCompletionListener { it.release() }
                start()
            }
        }
    }

    fun meowWithQuip(context: Context) {
        meow(context)
        Toast.makeText(context, tapQuips.random(), Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun FunStuffDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var pets by rememberSaveable { mutableStateOf(0) }
    var meows by rememberSaveable { mutableStateOf(0) }
    var answer by rememberSaveable { mutableStateOf("Спроси меня о чём-нибудь. Отвечу уверенно, даже если не знаю.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Всякая хрень \uD83D\uDC3E") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(answer, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Погладили: $pets · Мяукнули: $meows",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = {
                        meows++
                        KlopyFun.meow(context)
                    }) { Text("Мяу") }
                    FilledTonalButton(onClick = {
                        pets++
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (pets % 10 == 0) answer = "Мурррр. Кот доволен. Claude тоже."
                    }) { Text("Погладить") }
                }
                Button(
                    onClick = { answer = KlopyFun.randomAnswer() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Спросить Claude") }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } }
    )
}
