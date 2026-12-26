package com.lormusic.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lormusic.app.model.AppAccentColor

private val KlopyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun LorMusicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    accentColor: AppAccentColor = AppAccentColor.GINGER_CAT,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> remember(accentColor, darkTheme) {
            buildAccentColorScheme(accentColor, darkTheme)
        }
    }

    val emoji = EmojiFont.file
    val typography = remember(emoji) {
        if (emoji != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) lorTypography(emoji) else LorTypography
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = KlopyShapes,
        content = content
    )
}
