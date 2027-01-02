package com.lormusic.app.model

import androidx.compose.runtime.Immutable

@Immutable
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: String,
    val coverColorSeed: Int,
    val albumArtUri: String? = null,
    val isLocal: Boolean = false,
    val filePath: String? = null,
    val folderName: String = "Музыка",
    val dateAddedSec: Long = 0L,
    val genre: String = "",
    val year: String = "",
    val trackNumber: String = "",
    val customLyrics: String? = null,
    val isRemoteYt: Boolean = false,
    val isRemoteSc: Boolean = false
) {
    fun withOverride(ov: SongTagOverride?): Song {
        if (ov == null) return this
        return copy(
            title = ov.title.ifBlank { title },
            artist = ov.artist.ifBlank { artist },
            album = ov.album.ifBlank { album },
            genre = ov.genre.ifBlank { genre },
            year = ov.year.ifBlank { year },
            trackNumber = ov.trackNumber.ifBlank { trackNumber },
            albumArtUri = ov.albumArtUri ?: albumArtUri,
            customLyrics = ov.customLyrics ?: customLyrics
        )
    }
}

@Immutable
data class SongTagOverride(
    val songId: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String = "",
    val year: String = "",
    val trackNumber: String = "",
    val albumArtUri: String? = null,
    val customLyrics: String? = null
)

@Immutable
data class TagFixProposal(
    val originalSong: Song,
    val proposedTitle: String,
    val proposedArtist: String,
    val proposedAlbum: String,
    val proposedYear: String = "",
    val proposedGenre: String = "",
    val proposedCoverUri: String? = null,
    val isAudioRecognized: Boolean = false,
    val reason: String = "",
    val isSelected: Boolean = true
)

@Immutable
data class LyricLine(
    val timeStampMs: Long = 0L,
    val content: String = "",
    val isTranslation: Boolean = false,
    val isInstrumental: Boolean = false,
    val timedSpans: List<LyricSpan> = emptyList(),
    val endTimeMs: Long = 0L,
    val second: Boolean = false,
    val behind: LyricLine? = null
)

@Immutable
data class LyricSpan(val start: Int, val end: Int, val timeMs: Long, val endTimeMs: Long? = null)

const val HIDDEN_TRACKS_PLAYLIST_ID = "sys_hidden_tracks"

@Immutable
data class Playlist(
    val id: String,
    val name: String,
    val songs: List<Song>,
    val coverColorSeed: Int = name.hashCode(),
    val isSystem: Boolean = false,
    val isUnified: Boolean = false
)

data class SoundCloudUserProfile(
    val username: String,
    val avatarUrl: String? = null,
    val permalinkUrl: String? = null,
    val trackCount: Int = 0,
    val likesCount: Int = 0,
    val followersCount: Int = 0,
    val followingsCount: Int = 0
)

data class GoogleAccountProfile(
    val displayName: String,
    val email: String,
    val avatarUrl: String? = null
)

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class ThemeMode(val label: String) {
    SYSTEM("Системная"),
    DARK("Тёмная"),
    LIGHT("Светлая");

    fun getDisplayName(strings: AppStrings): String {
        return when (this) {
            SYSTEM -> strings.themeSystem
            DARK -> strings.themeDark
            LIGHT -> strings.themeLight
        }
    }
}

enum class AppAccentColor(
    val baseName: String,
    val primaryHex: Long,
    val isDefault: Boolean = false,
    val lightHex: Long? = null,
    val deepHex: Long? = null
) {
    GINGER_CAT("Ginger Cat", 0xFFE8883A, isDefault = true, lightHex = 0xFFFFC08A, deepHex = 0xFF6E3A14),
    CLAWD_CORAL("Clawd Coral", 0xFFFF8A5C, lightHex = 0xFFFFC4A8, deepHex = 0xFF7C3319),
    GREY_CAT("Grey Cat", 0xFF8EA0BF, lightHex = 0xFFC3CFE4, deepHex = 0xFF3A4660),
    GREEN_EYES("Green Eyes", 0xFF8FB35A, lightHex = 0xFFC6E09A, deepHex = 0xFF3E5424),
    IOS_BLUE("iOS Blue", 0xFF0A84FF, lightHex = 0xFF64B5FF, deepHex = 0xFF0A3D73),
    MONOCHROME("Monochrome", 0xFFFFFFFF, lightHex = 0xFFD4D4D4, deepHex = 0xFF474747),
    PIXEL_BLUE("Pixel Blue", 0xFF6489D8),
    SOFT_LAVENDER("Soft Lavender", 0xFFA18BD4),
    SAGE_GREEN("Sage Green", 0xFF719B83),
    PEACH_CORAL("Peach Coral", 0xFFD98B79),
    GOLDEN_SAND("Golden Sand", 0xFFC6A15D),
    DUSTY_TEAL("Dusty Teal", 0xFF5D9EAA),
    DUSTY_ROSE("Dusty Rose", 0xFFC47FA3),
    CHERRY_WINE("Cherry Wine", 0xFFB65D70, lightHex = 0xFFE8A3B2, deepHex = 0xFF713344),
    SMOKY_INDIGO("Smoky Indigo", 0xFF6469AD, lightHex = 0xFFB2B5EF, deepHex = 0xFF393C76),
    BURNT_AMBER("Burnt Amber", 0xFFC48250, lightHex = 0xFFF0B98F, deepHex = 0xFF80502F),
    VELVET_PLUM("Velvet Plum", 0xFF805477, lightHex = 0xFFD5B4D2, deepHex = 0xFF432C46);

    fun getDisplayName(strings: AppStrings): String {
        if (!isDefault) return baseName
        val suffix = when (strings) {
            StringsEn -> "Default"
            StringsUk -> "За замовчуванням"
            StringsDe -> "Standard"
            StringsPl -> "Domyślny"
            else -> "По умолчанию"
        }
        return "$baseName | $suffix"
    }
}

enum class AppIconOption(val label: String, val subtitle: String, val aliasClassName: String) {
    APPLE_RUBY("Apple Ruby", "Классическая нота на алом градиенте", "com.lormusic.app.MainActivityAliasAppleRuby"),
    MIDNIGHT_AURA("Midnight", "Студийная волна в неоновом кольце", "com.lormusic.app.MainActivityAliasMidnightAura"),
    AURORA_GLASS("Aurora Glass", "Прозрачный диск на градиенте океана", "com.lormusic.app.MainActivityAliasAuroraGlass"),
    STUDIO_AMBER("Studio", "Тёплый золотой винил на графите", "com.lormusic.app.MainActivityAliasStudioAmber"),
    REGULAR("Рыжий кот", "Рыжий кот с большими глазами", "com.lormusic.app.MainActivityAliasRegular"),
    PULSE("Полосатый кот", "Полосатый кот с большими глазами", "com.lormusic.app.MainActivityAliasPulse"),
    MINIMAL("Серый кот", "Серый кот с оранжевыми глазами", "com.lormusic.app.MainActivityAliasMinimal"),
    SURPRISED("Удивлённый кот", "Кот, который только что увидел баг", "com.lormusic.app.MainActivityAliasSurprised"),
    CLAWD("Clawd", "Пиксельный Clawd с ноутбуком", "com.lormusic.app.MainActivityAliasClawd"),
    CALICO("Трёхцветный кот", "Кот, у которого глаза больше, чем планы", "com.lormusic.app.MainActivityAliasCalico"),
    SHOCKED("Кот в шоке", "Кот, который увидел код от ИИ", "com.lormusic.app.MainActivityAliasShocked"),
    SERNOST("Серность", "Серость, но золотая", "com.lormusic.app.MainActivityAliasSernost"),
    COMMON("Кот обыкновенный", "Самый обыкновенный кот. Ничего особенного", "com.lormusic.app.MainActivityAliasCommon"),
    IOS_TEST("iOS (тест)", "Тестовая иконка Клопы в стиле iOS", "com.lormusic.app.MainActivityAliasIosTest"),
    IOS_GLASS("iOS Glass", "Глянцевая иконка в стиле Apple Music с кошачьими ушками", "com.lormusic.app.MainActivityAliasIosGlass");

    fun getDisplayName(strings: AppStrings): String = when (this) {
        APPLE_RUBY -> label
        MIDNIGHT_AURA -> label
        AURORA_GLASS -> label
        STUDIO_AMBER -> label
        REGULAR -> when (strings) {
            StringsEn -> "Ginger cat"
            StringsUk -> "Рудий кіт"
            StringsDe -> "Ingwer-Katze"
            StringsPl -> "Rudy kot"
            else -> label
        }
        PULSE -> when (strings) {
            StringsEn -> "Tabby cat"
            StringsUk -> "Смугастий кіт"
            StringsDe -> "Tigerkatze"
            StringsPl -> "Pręgowany kot"
            else -> label
        }
        MINIMAL -> when (strings) {
            StringsEn -> "Grey cat"
            StringsUk -> "Сірий кіт"
            StringsDe -> "Graue Katze"
            StringsPl -> "Szary kot"
            else -> label
        }
        SURPRISED -> when (strings) {
            StringsEn -> "Surprised cat"
            StringsUk -> "Здивований кіт"
            StringsDe -> "Überraschte Katze"
            StringsPl -> "Zdziwiony kot"
            else -> label
        }
        CLAWD -> "Clawd"
        CALICO -> when (strings) {
            StringsEn -> "Calico cat"
            StringsUk -> "Триколірний кіт"
            StringsDe -> "Dreifarbige Katze"
            StringsPl -> "Kot trójkolorowy"
            else -> label
        }
        SHOCKED -> when (strings) {
            StringsEn -> "Shocked cat"
            StringsUk -> "Кіт у шоці"
            StringsDe -> "Schockierte Katze"
            StringsPl -> "Kot w szoku"
            else -> label
        }
        SERNOST -> when (strings) {
            StringsEn -> "Greyishness"
            StringsUk -> "Сірість"
            StringsDe -> "Grauheit"
            StringsPl -> "Szarość"
            else -> label
        }
        COMMON -> when (strings) {
            StringsEn -> "Common cat"
            StringsUk -> "Звичайний кіт"
            StringsDe -> "Hauskatze"
            StringsPl -> "Zwykły kot"
            else -> label
        }
        IOS_TEST -> label
        IOS_GLASS -> when (strings) {
            StringsEn -> "iOS Glass"
            else -> label
        }
    }

    fun getDisplaySubtitle(strings: AppStrings): String = when (this) {
        APPLE_RUBY -> when (strings) {
            StringsEn -> "Classic double note on crimson gradient"
            else -> subtitle
        }
        MIDNIGHT_AURA -> when (strings) {
            StringsEn -> "Studio waveform inside an aura ring"
            else -> subtitle
        }
        AURORA_GLASS -> when (strings) {
            StringsEn -> "Frosted disc on sapphire-teal glass"
            else -> subtitle
        }
        STUDIO_AMBER -> when (strings) {
            StringsEn -> "Warm gold vinyl on matte graphite"
            else -> subtitle
        }
        REGULAR -> when (strings) {
            StringsEn -> "Ginger cat with big eyes"
            StringsUk -> "Рудий кіт із великими очима"
            StringsDe -> "Ingwer-Katze mit großen Augen"
            StringsPl -> "Rudy kot z dużymi oczami"
            else -> subtitle
        }
        PULSE -> when (strings) {
            StringsEn -> "Tabby cat with big eyes"
            StringsUk -> "Смугастий кіт із великими очима"
            StringsDe -> "Tigerkatze mit großen Augen"
            StringsPl -> "Pręgowany kot z dużymi oczami"
            else -> subtitle
        }
        MINIMAL -> when (strings) {
            StringsEn -> "Grey cat with orange eyes"
            StringsUk -> "Сірий кіт із помаранчевими очима"
            StringsDe -> "Graue Katze mit orangefarbenen Augen"
            StringsPl -> "Szary kot z pomarańczowymi oczami"
            else -> subtitle
        }
        SURPRISED -> when (strings) {
            StringsEn -> "A cat that just saw a bug"
            StringsUk -> "Кіт, який щойно побачив баг"
            StringsDe -> "Eine Katze, die gerade einen Bug gesehen hat"
            StringsPl -> "Kot, który właśnie zobaczył buga"
            else -> subtitle
        }
        CLAWD -> when (strings) {
            StringsEn -> "Pixel Clawd with a laptop"
            StringsUk -> "Піксельний Clawd з ноутбуком"
            StringsDe -> "Pixel-Clawd mit Laptop"
            StringsPl -> "Pikselowy Clawd z laptopem"
            else -> subtitle
        }
        CALICO -> when (strings) {
            StringsEn -> "A cat whose eyes are bigger than its plans"
            StringsUk -> "Кіт, у якого очі більші за плани"
            StringsDe -> "Eine Katze, deren Augen größer sind als ihre Pläne"
            StringsPl -> "Kot, którego oczy są większe niż plany"
            else -> subtitle
        }
        SHOCKED -> when (strings) {
            StringsEn -> "A cat that just saw AI-written code"
            StringsUk -> "Кіт, який побачив код від ШІ"
            StringsDe -> "Eine Katze, die KI-Code gesehen hat"
            StringsPl -> "Kot, który zobaczył kod napisany przez AI"
            else -> subtitle
        }
        SERNOST -> when (strings) {
            StringsEn -> "Greyness, but golden"
            StringsUk -> "Сірість, але золота"
            StringsDe -> "Grauheit, aber golden"
            StringsPl -> "Szarość, ale złota"
            else -> subtitle
        }
        COMMON -> when (strings) {
            StringsEn -> "The most ordinary cat. Nothing special"
            StringsUk -> "Найзвичайніший кіт. Нічого особливого"
            StringsDe -> "Die gewöhnlichste Katze. Nichts Besonderes"
            StringsPl -> "Najzwyklejszy kot. Nic szczególnego"
            else -> subtitle
        }
        IOS_TEST -> subtitle
        IOS_GLASS -> when (strings) {
            StringsEn -> "Apple Music-inspired glass icon with cat ears"
            else -> subtitle
        }
    }
}

enum class LibraryFilter(val label: String) {
    ALL("Все"),
    FAVORITES("Избранное"),
    RECENT("Недавние"),
    FOLDERS("По папкам"),
    LOCAL("На устройстве"),
    HIDDEN("Скрытые"),
    DEMO("Демо");

    fun getDisplayName(strings: AppStrings): String {
        return when (this) {
            ALL -> when (strings) {
                StringsEn -> "All"
                StringsUk -> "Всі"
                StringsDe -> "Alle"
                StringsPl -> "Wszystkie"
                else -> "Все"
            }
            FAVORITES -> strings.favorites
            RECENT -> strings.recentsTitle
            FOLDERS -> when (strings) {
                StringsEn -> "Folders"
                StringsUk -> "Папки"
                StringsDe -> "Ordner"
                StringsPl -> "Foldery"
                else -> "По папкам"
            }
            LOCAL -> strings.deviceMusicTitle
            HIDDEN -> strings.hiddenFolderName
            DEMO -> "Demo"
        }
    }
}

enum class SortOption(val label: String) {
    TITLE_ASC("По названию (А–Я)"),
    TITLE_DESC("По названию (Я–А)"),
    DATE_DESC("Сначала новые"),
    ARTIST("По исполнителю"),
    DURATION("По длительности");

    fun getDisplayName(strings: AppStrings): String {
        return when (this) {
            TITLE_ASC -> strings.sortOptionTitleAsc
            TITLE_DESC -> strings.sortOptionTitleDesc
            DATE_DESC -> strings.sortOptionDateDesc
            ARTIST -> strings.sortOptionArtist
            DURATION -> strings.sortOptionDuration
        }
    }
}
