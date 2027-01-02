package com.lormusic.app.ui.components

import android.content.Context
import android.os.SystemClock
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lormusic.app.R
import com.lormusic.app.ui.icons.Icon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Master toggle for all Klopy jokes, gimmicks, fake ads, garland, and easter eggs. OFF by default. */
object KlopyJokes {
    private const val PREFS = "klopy_fun"
    private const val KEY_ENABLED = "jokes_enabled"
    private var enabledState: MutableState<Boolean>? = null

    fun enabled(context: Context): MutableState<Boolean> {
        enabledState?.let { return it }
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return mutableStateOf(prefs.getBoolean(KEY_ENABLED, false)).also { enabledState = it }
    }

    fun setEnabled(context: Context, value: Boolean) {
        enabled(context).value = value
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, value).apply()
        if (!value) {
            KlopyAds.current.value = null
            KlopyEpilepsy.enabled.value = false
        }
    }
}

/** Joke ads. Switch lives in Settings and is off by default (gated by KlopyJokes). Every ad is marked РЕКЛАМА. */
object KlopyAds {
    private const val PREFS = "klopy_fun"
    private const val KEY_ENABLED = "ads_enabled"
    private const val COOLDOWN_MS = 45_000L
    private const val AD_COUNT = 5

    val current = mutableStateOf<Int?>(null)
    private var enabledState: MutableState<Boolean>? = null
    private var lastShownAt = 0L
    private var lastIndex = -1

    fun enabled(context: Context): MutableState<Boolean> {
        enabledState?.let { return it }
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return mutableStateOf(prefs.getBoolean(KEY_ENABLED, false)).also { enabledState = it }
    }

    fun setEnabled(context: Context, value: Boolean) {
        enabled(context).value = value
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, value).apply()
        if (!value) current.value = null
    }

    fun request(context: Context, force: Boolean = false) {
        if (!KlopyJokes.enabled(context).value) return
        if (!enabled(context).value) return
        if (current.value != null) return
        val now = SystemClock.elapsedRealtime()
        if (!force && lastShownAt != 0L && now - lastShownAt < COOLDOWN_MS) return
        var next = (0 until AD_COUNT).random()
        if (next == lastIndex) next = (next + 1) % AD_COUNT
        lastIndex = next
        lastShownAt = now
        current.value = next
    }

    fun dismiss() {
        current.value = null
        lastShownAt = SystemClock.elapsedRealtime()
    }
}

/** Put once near the root. Shows an ad on start, every 4th track and when Settings is opened. */
@Composable
fun KlopyAdHost(currentSongId: String?, isSettingsTab: Boolean) {
    val context = LocalContext.current
    val enabledState = remember { KlopyAds.enabled(context) }
    var songChanges by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        delay(8_000)
        KlopyAds.request(context)
    }
    LaunchedEffect(currentSongId) {
        if (currentSongId != null) {
            songChanges++
            if (songChanges % 4 == 0) KlopyAds.request(context)
        }
    }
    LaunchedEffect(isSettingsTab) {
        if (isSettingsTab) {
            delay(600)
            KlopyAds.request(context)
        }
    }
    val jokesEnabled = remember { KlopyJokes.enabled(context) }
    val ad = KlopyAds.current.value
    if (jokesEnabled.value && enabledState.value && ad != null) {
        KlopyAdScreen(index = ad, onClose = { KlopyAds.dismiss() })
    }
}

@Composable
private fun KlopyAdScreen(index: Int, onClose: () -> Unit) {
    var elapsed by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            elapsed++
        }
    }
    // the system Back gesture only works after 10 seconds, the cross is the real way out
    val canGoBack = elapsed >= 10
    Dialog(
        onDismissRequest = { if (canGoBack) onClose() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            when (index) {
                0 -> AdGreyness(elapsed, onClose)
                1 -> AdVibecode(onClose)
                2 -> AdPhone(onClose)
                3 -> AdArch(onClose)
                else -> AdShockedCat(onClose)
            }
            AdLabel(Modifier.align(Alignment.TopStart))
            AdFooter(Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun AdLabel(modifier: Modifier) {
    Surface(
        modifier = modifier.statusBarsPadding().padding(10.dp),
        color = Color(0xCC000000),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            "РЕКЛАМА",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun AdFooter(modifier: Modifier) {
    Text(
        "Реклама. ООО «Серость». ИНН 6767676767. erid: 6767676767",
        modifier = modifier.navigationBarsPadding().padding(horizontal = 56.dp, vertical = 6.dp),
        color = Color(0xAAFFFFFF),
        fontSize = 10.sp,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun AdCloseButton(
    modifier: Modifier,
    size: Dp,
    enabled: Boolean = true,
    countdown: Int = 0,
    tint: Color = Color.White,
    background: Color = Color(0x99000000),
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (enabled) {
            Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = tint, modifier = Modifier.size(size * 0.6f))
        } else {
            Text("$countdown", color = tint, fontSize = (size.value * 0.45f).sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** 1. Giant cat, giant cross that unlocks after 5 seconds. */
@Composable
private fun BoxScope.AdGreyness(elapsed: Int, onClose: () -> Unit) {
    Image(painterResource(R.drawable.ad_cat_grey), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xAA000000), Color.Transparent, Color.Transparent, Color(0xCC000000)))
        )
    )
    Text(
        "Хотите серость тогда идите нахуй",
        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 80.dp, start = 24.dp, end = 24.dp),
        color = Color.White, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
    )
    Text(
        "И кстати твои данные уже знает серость",
        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 56.dp, start = 24.dp, end = 24.dp),
        color = Color.White, fontSize = 18.sp, textAlign = TextAlign.Center
    )
    val left = (5 - elapsed).coerceAtLeast(0)
    AdCloseButton(
        modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp),
        size = 76.dp, enabled = left == 0, countdown = left, onClick = onClose
    )
}

/** 2. Clawd on the whole screen, huge cross in the middle. */
@Composable
private fun BoxScope.AdVibecode(onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.White))
    Image(painterResource(R.drawable.ad_clawd), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
    Text(
        "ВАЙБКОД КЛОД КЛОД КЛОД",
        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 72.dp, start = 24.dp, end = 24.dp),
        color = Color(0xFFD9573A), fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
    )
    AdCloseButton(
        modifier = Modifier.align(Alignment.Center),
        size = 170.dp, background = Color(0xCC000000), onClick = onClose
    )
}

/** 3. Grey phone ad, small cross bottom left. */
@Composable
private fun BoxScope.AdPhone(onClose: () -> Unit) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize().background(Color(0xFF808080)))
    Column(
        modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("+6767676767", color = Color.Black, fontSize = 44.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        Text("звоните и мы подарим вам серость", color = Color(0xFF1A1A1A), fontSize = 24.sp, textAlign = TextAlign.Center)
        Image(
            painterResource(R.drawable.ad_cat_grey), contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.size(200.dp).clip(RoundedCornerShape(28.dp))
        )
        Button(onClick = {
            Toast.makeText(context, "Абонент серый и временно недоступен", Toast.LENGTH_SHORT).show()
        }) { Text("Позвонить") }
    }
    AdCloseButton(
        modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(start = 14.dp, bottom = 28.dp),
        size = 44.dp, onClick = onClose
    )
}

/** 4. Arch install ad. The cross is tiny on purpose. */
@Composable
private fun BoxScope.AdArch(onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var progress by remember { mutableStateOf(0f) }
    var failed by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Color(0xFF14181C)))
    Column(
        modifier = Modifier.align(Alignment.Center).padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Image(painterResource(R.drawable.ad_arch), contentDescription = null, modifier = Modifier.size(170.dp))
        Text("УСТАНОВИ ARCH LINUX", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        Text(
            "Без графического установщика. Без друзей. Зато теперь ты говоришь «btw».",
            color = Color(0xFFB0BEC5), fontSize = 16.sp, textAlign = TextAlign.Center
        )
        Text(
            "Нашёл крестик в углу? Arch установится сам.",
            color = Color(0xFF1793D1), fontSize = 13.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Button(
            enabled = !running,
            onClick = {
                running = true
                failed = false
                scope.launch {
                    progress = 0f
                    while (progress < 0.99f) {
                        delay(60)
                        progress += 0.02f
                    }
                    failed = true
                    running = false
                }
            }
        ) { Text("Установить") }
        if (running || failed || progress > 0f) {
            LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
        }
        if (failed) {
            Text(
                "Ошибка: initramfs не найден. Прочитайте вики (примерно 6 часов).",
                color = Color(0xFFFF8A80), fontSize = 14.sp, textAlign = TextAlign.Center
            )
        }
    }
    AdCloseButton(
        modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(3.dp),
        size = 14.dp, tint = Color(0x66FFFFFF), background = Color.Transparent, onClick = onClose
    )
}

/** 5. Shocked cat that knows about your prompts. The cross runs away four times. */
@Composable
private fun BoxScope.AdShockedCat(onClose: () -> Unit) {
    val context = LocalContext.current
    var dodges by remember { mutableStateOf(0) }
    val corners = listOf(Alignment.TopEnd, Alignment.BottomStart, Alignment.CenterEnd, Alignment.BottomEnd, Alignment.CenterStart)
    Image(painterResource(R.drawable.ad_cat_shock), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xAA000000), Color.Transparent, Color.Transparent, Color(0xDD000000)))
        )
    )
    Text(
        "ЭТОТ КОТ ВИДЕЛ ТВОИ ПРОМПТЫ",
        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 80.dp, start = 24.dp, end = 24.dp),
        color = Color.White, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
    )
    Column(
        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 40.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Подписка «Клопы+»: он промолчит.\n0 ₽ первые 3 секунды, дальше 6767 ₽ в день",
            color = Color.White, fontSize = 17.sp, textAlign = TextAlign.Center
        )
        Button(onClick = {
            Toast.makeText(context, "Кот одобрил. Деньги спишутся когда-нибудь (нет)", Toast.LENGTH_SHORT).show()
        }) { Text("Оформить") }
    }
    AdCloseButton(
        modifier = Modifier.align(corners[dodges % corners.size]).padding(18.dp),
        size = 44.dp,
        onClick = {
            if (dodges >= 4) {
                onClose()
            } else {
                dodges++
                Toast.makeText(context, "Крестик убежал", Toast.LENGTH_SHORT).show()
            }
        }
    )
}
