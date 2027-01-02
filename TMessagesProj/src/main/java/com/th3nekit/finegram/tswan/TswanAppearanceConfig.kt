package com.th3nekit.finegram.tswan

import android.app.Activity
import android.content.SharedPreferences
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import com.th3nekit.finegram.preferences.boolean
import com.th3nekit.finegram.preferences.int
import com.th3nekit.finegram.preferences.string
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.UserConfig
import org.telegram.ui.ActionBar.Theme
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Persists and resolves Material 3 Expressive accents, surfaces, independent outgoing bubble styles,
 * vibrant profile colors, chat card styling, and Snow/Garland overlay effects for TswanFine.
 */
object TswanAppearanceConfig {

    private val prefs: SharedPreferences =
        ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", Activity.MODE_PRIVATE)

    @JvmStatic var chatCardsEnabled by prefs.boolean("TSWAN_ChatCardsEnabled", true)
    @JvmStatic var drawerCardsEnabled by prefs.boolean("TSWAN_DrawerCardsEnabled", true)
    @JvmStatic var topicsSidebarCompactMode = false
    @JvmStatic var pinnedHighlightEnabled by prefs.boolean("TSWAN_PinnedHighlight", true)
    @JvmStatic var pinnedIntensity by prefs.int("TSWAN_PinnedIntensity", 55)
    @JvmStatic var pinnedColorId by prefs.string("TSWAN_PinnedColorId", "accent")
    @JvmStatic var profileBrightness by prefs.int("TSWAN_ProfileBrightness", 100)
    @JvmStatic var accentId by prefs.string("TSWAN_AccentId", "red")
    @JvmStatic var surfaceStyleId by prefs.string("TSWAN_SurfaceStyleId", "dark")
    @JvmStatic var bubbleStyleId by prefs.string("TSWAN_BubbleStyleId", "accent")
    @JvmStatic var uiFontId by prefs.string("TSWAN_UiFontId", "default")
    @JvmStatic var fallingSnowEnabled by prefs.boolean("TSWAN_FallingSnow", false)
    @JvmStatic var garlandEnabled by prefs.boolean("TSWAN_Garland", false)
    @JvmStatic var garlandDoubleMode by prefs.boolean("TSWAN_GarlandDoubleMode", false)
    @JvmStatic var garlandPaletteId by prefs.string("TSWAN_GarlandPaletteId", "classic")
    @JvmStatic var garlandDensity by prefs.int("TSWAN_GarlandDensity", 1)
    @JvmStatic var garlandGlowBrightness by prefs.int("TSWAN_GarlandGlowBrightness", 65)
    @JvmStatic var garlandAnimationMode by prefs.int("TSWAN_GarlandAnimationMode", 1)
    @JvmStatic var cornerDecorEnabled by prefs.boolean("TSWAN_CornerDecorEnabled", false)
    @JvmStatic var antiBurnInEnabled by prefs.boolean("TSWAN_AntiBurnIn", false)
    @JvmStatic var neonGlowEnabled by prefs.boolean("TSWAN_NeonGlowEnabled", true)
    @JvmStatic var glassSpecularEnabled by prefs.boolean("TSWAN_GlassSpecularEnabled", true)
    @JvmStatic var chatWallpaperPresetId by prefs.string("TSWAN_ChatWallpaperPresetId", "")
    @JvmStatic var wallpaperPatternBrightness by prefs.int("TSWAN_WallpaperPatternBrightness", 68)
    @JvmStatic var wallpaperBgDim by prefs.int("TSWAN_WallpaperBgDim", 0)
    @JvmStatic var wallpaperTint by prefs.int("TSWAN_WallpaperTint", 0)
    @JvmStatic var wallpaperGlow by prefs.int("TSWAN_WallpaperGlow", 0)
    @JvmStatic var selectedLauncherIcon by prefs.string("TSWAN_SelectedLauncherIcon", "FG_Icon_Default")
    @JvmStatic var viewOnceAllowForwardAndCapture by prefs.boolean("TSWAN_ViewOnceForwardCapture", true)
    @JvmStatic var secretChatAllowScreenshots by prefs.boolean("TSWAN_SecretChatAllowScreenshots", true)
    @JvmStatic var secretChatAllowForward by prefs.boolean("TSWAN_SecretChatAllowForward", true)
    @JvmStatic var perTrackMusicSpeedEnabled by prefs.boolean("TSWAN_PerTrackMusicSpeed", true)
    @JvmStatic var protectMusicCache by prefs.boolean("TSWAN_ProtectMusicCache", true)
    @JvmStatic var unlimitedLocalPinsEnabled by prefs.boolean("TSWAN_UnlimitedLocalPins", true)
    @JvmStatic var chatGlassBubblesEnabled by prefs.boolean("TSWAN_ChatGlassBubbles", false)
    @JvmStatic var christmasTreeEnabled by prefs.boolean("TSWAN_ChristmasTree", false)
    @JvmStatic var auroraEffectEnabled by prefs.boolean("TSWAN_AuroraEffect", false)
    @JvmStatic var neonSparksEnabled by prefs.boolean("TSWAN_NeonSparks", false)
    @JvmStatic var frostCrystalsEnabled by prefs.boolean("TSWAN_FrostCrystals", false)
    @JvmStatic var festiveParticlesStyle by prefs.int("TSWAN_FestiveParticlesStyle", 0)
    @JvmStatic var effectsIntensity by prefs.int("TSWAN_EffectsIntensity", 70)

    private const val LIQUID_GLASS_DEFAULT_OFF_MIGRATION_KEY = "tswan_liquid_glass_default_off_v2"

    init {
        migrateLiquidGlassDefaultOff()
    }

    private fun migrateLiquidGlassDefaultOff() {
        try {
            if (!prefs.getBoolean(LIQUID_GLASS_DEFAULT_OFF_MIGRATION_KEY, false)) {
                prefs.edit()
                    .putBoolean("TSWAN_ChatGlassBubbles", false)
                    .putBoolean(LIQUID_GLASS_DEFAULT_OFF_MIGRATION_KEY, true)
                    .apply()
                chatGlassBubblesEnabled = false
            }
        } catch (_: Throwable) {
        }
    }

    data class AccentOption(
        val id: String,
        val title: String,
        val color: Int,
        val darkTint: Int,
        val lightTint: Int
    )

    data class SurfaceOption(
        val id: String,
        val title: String,
        val isDark: Boolean,
        val hubBg: Int,
        val cardBg: Int,
        val cardStroke: Int,
        val pillBg: Int,
        val dotColor: Int,
        val moodTint: Int = 0,
        val strokeTint: Int = 0
    )

    data class BubbleStyleOption(
        val id: String,
        val title: String,
        val fillColor: Int,
        val gradientBottomColor: Int = 0,
        val borderColor: Int = 0,
        val borderWidthDp: Float = 0f
    ) {
        val hasBorder: Boolean get() = borderColor != 0 && borderWidthDp > 0f
    }

    data class ProfileColorOption(
        val id: String,
        val title: String,
        val color: Int,
        val secondaryColor: Int = 0
    )

    data class PinnedColorOption(
        val id: String,
        val title: String,
        val color: Int
    )

    data class GarlandPaletteOption(
        val id: String,
        val title: String,
        val colors: IntArray
    )

    data class Palette(
        val accent: Int,
        val pinnedAccent: Int,
        val onAccent: Int,
        val accentChipTint: Int,
        val hubDark: Boolean,
        val hubBg: Int,
        val hubCardBg: Int,
        val hubCardStroke: Int,
        val hubIconBg: Int,
        val hubTitle: Int,
        val hubSubtitle: Int,
        val hubPillBg: Int,
        val hubPillStroke: Int,
        val chatListBg: Int,
        val chatCardBg: Int,
        val chatCardStroke: Int,
        val chatTitleText: Int,
        val chatMessageText: Int,
        val pinnedCardBg: Int,
        val pinnedCardStroke: Int,
        val pinnedStripe: Int,
        val pinnedRatio: Float,
        val bottomPillBg: Int,
        val bottomPillStroke: Int,
        val bottomActiveChip: Int
    )

    @JvmField
    val ACCENTS: List<AccentOption> = listOf(
        AccentOption("red", "Красный", 0xFFEF233C.toInt(), 0xFF2B0D12.toInt(), 0xFFFFEEF0.toInt()),
        AccentOption("scarlet_neon", "Алый неон", 0xFFFF1E42.toInt(), 0xFF2E0B14.toInt(), 0xFFFFEDF1.toInt()),
        AccentOption("crimson", "Рубин", 0xFFDC143C.toInt(), 0xFF290C14.toInt(), 0xFFFEECEF.toInt()),
        AccentOption("neon_pink", "Неоновый розовый", 0xFFFF007F.toInt(), 0xFF2E091E.toInt(), 0xFFFFECF6.toInt()),
        AccentOption("raspberry", "Малина", 0xFFE91E63.toInt(), 0xFF29111E.toInt(), 0xFFFFEEF4.toInt()),
        AccentOption("coral", "Коралл", 0xFFFF5A5F.toInt(), 0xFF2D1214.toInt(), 0xFFFFF0F0.toInt()),
        AccentOption("orange_vivid", "Яркий оранжевый", 0xFFFF6D00.toInt(), 0xFF2E1708.toInt(), 0xFFFFF2E8.toInt()),
        AccentOption("sunset", "Закат", 0xFFF97316.toInt(), 0xFF2B1A10.toInt(), 0xFFFFF4EC.toInt()),
        AccentOption("golden_sunset", "Золотой янтарь", 0xFFF59E0B.toInt(), 0xFF29200D.toInt(), 0xFFFFF8E8.toInt()),
        AccentOption("lime", "Лайм", 0xFF84CC16.toInt(), 0xFF1D280E.toInt(), 0xFFF4FCEB.toInt()),
        AccentOption("emerald_neon", "Изумрудный неон", 0xFF00E676.toInt(), 0xFF09281A.toInt(), 0xFFE9FFF2.toInt()),
        AccentOption("emerald", "Изумруд", 0xFF059669.toInt(), 0xFF0C251D.toInt(), 0xFFEAFAF3.toInt()),
        AccentOption("mint", "Мята", 0xFF10B981.toInt(), 0xFF0E2821.toInt(), 0xFFECFDF5.toInt()),
        AccentOption("aurora", "Бирюза", 0xFF14B8A6.toInt(), 0xFF0C2724.toInt(), 0xFFEAFCFA.toInt()),
        AccentOption("cyan_neon", "Циан / неон", 0xFF00D2FF.toInt(), 0xFF092533.toInt(), 0xFFE6FAFF.toInt()),
        AccentOption("neon_ice", "Неоновый лёд", 0xFF38BDF8.toInt(), 0xFF0C2233.toInt(), 0xFFE8F7FF.toInt()),
        AccentOption("deep_ocean", "Глубокий океан", 0xFF0284C7.toInt(), 0xFF091E2F.toInt(), 0xFFEAF6FF.toInt()),
        AccentOption("electric_blue", "Электрик-синий", 0xFF2563EB.toInt(), 0xFF0C1A36.toInt(), 0xFFEBF2FF.toInt()),
        AccentOption("cobalt", "Кобальт", 0xFF1D4ED8.toInt(), 0xFF0D1733.toInt(), 0xFFEAF0FF.toInt()),
        AccentOption("cosmic_indigo", "Космический индиго", 0xFF6366F1.toInt(), 0xFF171A36.toInt(), 0xFFEEF0FF.toInt()),
        AccentOption("cyber_violet", "Кибер-фиолет", 0xFF7C3AED.toInt(), 0xFF1D1336.toInt(), 0xFFF3EEFF.toInt()),
        AccentOption("ultraviolet", "Ультрафиолет", 0xFF9333EA.toInt(), 0xFF221236.toInt(), 0xFFF5ECFF.toInt()),
        AccentOption("magenta_neon", "Пурпурный неон", 0xFFD946EF.toInt(), 0xFF2B1133.toInt(), 0xFFFDF0FF.toInt()),
        AccentOption("sakura", "Сакура", 0xFFF472B6.toInt(), 0xFF2D1224.toInt(), 0xFFFFEFF7.toInt()),
        AccentOption("rose", "Роза", 0xFFF43F5E.toInt(), 0xFF2C121B.toInt(), 0xFFFFEFF3.toInt()),
        AccentOption("burgundy", "Бордовый", 0xFFB91C4A.toInt(), 0xFF260D18.toInt(), 0xFFFFEEF3.toInt()),
        AccentOption("red_black", "Красно-чёрный", 0xFFF43B4F.toInt(), 0xFF260D12.toInt(), 0xFFFFEEF0.toInt()),
        AccentOption("graphite", "Графит", 0xFF64748B.toInt(), 0xFF1A2029.toInt(), 0xFFF1F5F9.toInt()),
        AccentOption("white", "Белый", 0xFFF8FAFC.toInt(), 0xFF252932.toInt(), 0xFFFFFFFF.toInt()),
        // 8 new v1.2.0 vivid accents
        AccentOption("acid_yellow", "Кислотный жёлтый", 0xFFFACC15.toInt(), 0xFF2B2406.toInt(), 0xFFFEFCE8.toInt()),
        AccentOption("amber_glow", "Огненный янтарь", 0xFFFFB300.toInt(), 0xFF2D1E04.toInt(), 0xFFFFF8E1.toInt()),
        AccentOption("neon_teal", "Неоновый тил", 0xFF00F5D4.toInt(), 0xFF062925.toInt(), 0xFFE6FFF9.toInt()),
        AccentOption("electric_cyan", "Электрик-циан", 0xFF00E5FF.toInt(), 0xFF06242C.toInt(), 0xFFE5FCFF.toInt()),
        AccentOption("sky_azure", "Небесная лазурь", 0xFF0EA5E9.toInt(), 0xFF082130.toInt(), 0xFFEBF8FF.toInt()),
        AccentOption("lavender_glow", "Лавандовое сияние", 0xFFA78BFA.toInt(), 0xFF1E1733.toInt(), 0xFFF4F1FF.toInt()),
        AccentOption("peach_sunset", "Персиковый закат", 0xFFFB923C.toInt(), 0xFF2B180B.toInt(), 0xFFFFF4EA.toInt()),
        AccentOption("silver_chrome", "Серебряный хром", 0xFF94A3B8.toInt(), 0xFF1A202B.toInt(), 0xFFF3F6FA.toInt())
    )

    @JvmField
    val SURFACES: List<SurfaceOption> = listOf(
        // 12 original surfaces (preserved verbatim)
        SurfaceOption("dark", "Тёмный", true, 0xFF0B0D12.toInt(), 0xFF161923.toInt(), 0xFF2A2F3F.toInt(), 0xF5141720.toInt(), 0xFF161923.toInt()),
        SurfaceOption("light", "Светлый", false, 0xFFF5F7FB.toInt(), 0xFFFFFFFF.toInt(), 0xFFD9E1EC.toInt(), 0xFCFFFFFF.toInt(), 0xFFFFFFFF.toInt()),
        SurfaceOption("red_black", "Чёрный графит", true, 0xFF07080B.toInt(), 0xFF12141B.toInt(), 0xFF2D252B.toInt(), 0xF70E1016.toInt(), 0xFF1C1418.toInt(), 0xFFE11D48.toInt(), 0xFFF43F5E.toInt()),
        SurfaceOption("midnight", "Полночь", true, 0xFF070B16.toInt(), 0xFF10182B.toInt(), 0xFF20304F.toInt(), 0xF50D1426.toInt(), 0xFF0B1122.toInt(), 0xFF3B82F6.toInt(), 0xFF60A5FA.toInt()),
        SurfaceOption("forest", "Лес", true, 0xFF06120D.toInt(), 0xFF0F221A.toInt(), 0xFF1E3E30.toInt(), 0xF50B1C15.toInt(), 0xFF10291F.toInt(), 0xFF10B981.toInt(), 0xFF34D399.toInt()),
        SurfaceOption("ocean", "Океан", true, 0xFF06121C.toInt(), 0xFF0D2131.toInt(), 0xFF1A3F5B.toInt(), 0xF50B1B28.toInt(), 0xFF0D283A.toInt(), 0xFF0EA5E9.toInt(), 0xFF38BDF8.toInt()),
        SurfaceOption("sunset", "Закат", true, 0xFF140B10.toInt(), 0xFF23131B.toInt(), 0xFF422232.toInt(), 0xF51D1017.toInt(), 0xFF2D1722.toInt(), 0xFFF97316.toInt(), 0xFFFB923C.toInt()),
        SurfaceOption("neon", "Неон", true, 0xFF080614.toInt(), 0xFF130F28.toInt(), 0xFF332668.toInt(), 0xF5110E25.toInt(), 0xFF191336.toInt(), 0xFF8B5CF6.toInt(), 0xFFA78BFA.toInt()),
        SurfaceOption("glass", "Мягкий глянец", true, 0xFF0B101A.toInt(), 0xFF141A27.toInt(), 0xFF2B3548.toInt(), 0xF0131926.toInt(), 0xFF1A2436.toInt(), 0xFF64748B.toInt(), 0xFF94A3B8.toInt()),
        SurfaceOption("obsidian_neon", "Обсидиан Неон", true, 0xFF04040A.toInt(), 0xFF0D1020.toInt(), 0xFF323978.toInt(), 0xF7090B16.toInt(), 0xFF1B1F4A.toInt(), 0xFF6366F1.toInt(), 0xFF818CF8.toInt()),
        SurfaceOption("northern_lights", "Северное сияние", true, 0xFF040E10.toInt(), 0xFF0A1D21.toInt(), 0xFF184A4E.toInt(), 0xF508181B.toInt(), 0xFF0F353A.toInt(), 0xFF14B8A6.toInt(), 0xFF2DD4BF.toInt()),
        SurfaceOption("dark_amber", "Тёмный янтарь", true, 0xFF100B06.toInt(), 0xFF1E150C.toInt(), 0xFF52391C.toInt(), 0xF518110A.toInt(), 0xFF3A2611.toInt(), 0xFFD97706.toInt(), 0xFFF59E0B.toInt()),
        // 12 new v1.2.0 dark / AMOLED surfaces
        SurfaceOption("amoled_black", "AMOLED Чёрный", true, 0xFF000000.toInt(), 0xFF0B0B0F.toInt(), 0xFF1F202B.toInt(), 0xF7060609.toInt(), 0xFF050507.toInt(), 0xFF64748B.toInt(), 0xFF94A3B8.toInt()),
        SurfaceOption("volcanic_obsidian", "Вулканический обсидиан", true, 0xFF090505.toInt(), 0xFF170D0D.toInt(), 0xFF3D1E1D.toInt(), 0xF7110909.toInt(), 0xFF2B1211.toInt(), 0xFFEF4444.toInt(), 0xFFF97316.toInt()),
        SurfaceOption("cyber_ruby", "Кибер-рубин", true, 0xFF0B0308.toInt(), 0xFF1A0914.toInt(), 0xFF4A1834.toInt(), 0xF613060E.toInt(), 0xFF360E24.toInt(), 0xFFFF1E56.toInt(), 0xFFFF4D8D.toInt()),
        SurfaceOption("blood_moon", "Кровавая луна", true, 0xFF0E0406.toInt(), 0xFF200A0F.toInt(), 0xFF561B28.toInt(), 0xF617070A.toInt(), 0xFF40111B.toInt(), 0xFFDC143C.toInt(), 0xFFFF3B5C.toInt()),
        SurfaceOption("emerald_depth", "Изумрудная глубина", true, 0xFF030D09.toInt(), 0xFF0A1F17.toInt(), 0xFF164A36.toInt(), 0xF6071711.toInt(), 0xFF0D3324.toInt(), 0xFF10B981.toInt(), 0xFF34D399.toInt()),
        SurfaceOption("cosmic_sapphire", "Космический сапфир", true, 0xFF030714.toInt(), 0xFF0A142E.toInt(), 0xFF1B346E.toInt(), 0xF6070F22.toInt(), 0xFF11234E.toInt(), 0xFF3B82F6.toInt(), 0xFF60A5FA.toInt()),
        SurfaceOption("violet_nebula", "Фиолетовая туманность", true, 0xFF080412.toInt(), 0xFF160D2B.toInt(), 0xFF3E2270.toInt(), 0xF6100921.toInt(), 0xFF29174D.toInt(), 0xFF8B5CF6.toInt(), 0xFFC084FC.toInt()),
        SurfaceOption("golden_onyx", "Золотой оникс", true, 0xFF080704.toInt(), 0xFF17130A.toInt(), 0xFF473A18.toInt(), 0xF6120E07.toInt(), 0xFF302610.toInt(), 0xFFF59E0B.toInt(), 0xFFFBBF24.toInt()),
        SurfaceOption("carbon", "Карбон", true, 0xFF090A0D.toInt(), 0xFF15171D.toInt(), 0xFF2E323D.toInt(), 0xF6101217.toInt(), 0xFF23262E.toInt(), 0xFF94A3B8.toInt(), 0xFFCBD5E1.toInt()),
        SurfaceOption("chocolate_mocha", "Шоколадный мокко", true, 0xFF0D0806.toInt(), 0xFF1E1410.toInt(), 0xFF4A3126.toInt(), 0xF6160F0B.toInt(), 0xFF332119.toInt(), 0xFFD97706.toInt(), 0xFFF59E0B.toInt()),
        SurfaceOption("neon_tokyo", "Неоновый Токио", true, 0xFF060410.toInt(), 0xFF140C28.toInt(), 0xFF4B1E6E.toInt(), 0xF60F0920.toInt(), 0xFF2D1247.toInt(), 0xFFFF007F.toInt(), 0xFF00E5FF.toInt()),
        SurfaceOption("arctic_night", "Арктическая ночь", true, 0xFF030B12.toInt(), 0xFF0A1B2A.toInt(), 0xFF1B4563.toInt(), 0xF6071521.toInt(), 0xFF113149.toInt(), 0xFF38BDF8.toInt(), 0xFF7DD3FC.toInt()),
        // 4 new v1.2.0 refined light / pastel surfaces
        SurfaceOption("snow_crystal", "Снежный кристалл", false, 0xFFF4F8FC.toInt(), 0xFFFFFFFF.toInt(), 0xFFD1DFEE.toInt(), 0xFCFFFFFF.toInt(), 0xFFE8F1FA.toInt(), 0xFF38BDF8.toInt(), 0xFF93C5FD.toInt()),
        SurfaceOption("warm_parchment", "Тёплый пергамент", false, 0xFFF8F3EA.toInt(), 0xFFFFFCF6.toInt(), 0xFFE2D4BD.toInt(), 0xFCFFFDF8.toInt(), 0xFFEFE3CE.toInt(), 0xFFD97706.toInt(), 0xFFD6B98C.toInt()),
        SurfaceOption("ice_dawn", "Ледяной рассвет", false, 0xFFEEF4FA.toInt(), 0xFFF8FBFF.toInt(), 0xFFC4D7EC.toInt(), 0xFCF7FBFF.toInt(), 0xFFDCE8F6.toInt(), 0xFF0EA5E9.toInt(), 0xFF7DD3FC.toInt()),
        SurfaceOption("mint_breeze", "Мятный бриз", false, 0xFFEDF8F4.toInt(), 0xFFF7FEFB.toInt(), 0xFFB8E2D2.toInt(), 0xFCF6FDFA.toInt(), 0xFFD4F1E5.toInt(), 0xFF10B981.toInt(), 0xFF6EE7B7.toInt())
    )

    @JvmField
    val BUBBLE_STYLES: List<BubbleStyleOption> = listOf(
        BubbleStyleOption("accent", "Как акцент темы", 0),

        // 8 black bubbles with crisp colored borders
        BubbleStyleOption("black_border_red", "Чёрный · красная обводка", 0xFF0A0C10.toInt(), 0xFF111319.toInt(), 0xFFFF2442.toInt(), 1.65f),
        BubbleStyleOption("black_border_cyan", "Чёрный · голубая обводка", 0xFF0A0C10.toInt(), 0xFF111319.toInt(), 0xFF00D2FF.toInt(), 1.65f),
        BubbleStyleOption("black_border_white", "Чёрный · белая обводка", 0xFF0A0C10.toInt(), 0xFF111319.toInt(), 0xFFF8FAFC.toInt(), 1.65f),
        BubbleStyleOption("black_border_violet", "Чёрный · фиолетовая обводка", 0xFF0A0C10.toInt(), 0xFF111319.toInt(), 0xFF9D4EDD.toInt(), 1.65f),
        BubbleStyleOption("black_border_orange", "Чёрный · оранжевая обводка", 0xFF0A0C10.toInt(), 0xFF111319.toInt(), 0xFFFF7B00.toInt(), 1.65f),
        BubbleStyleOption("black_border_emerald", "Чёрный · зелёная обводка", 0xFF0A0C10.toInt(), 0xFF111319.toInt(), 0xFF00E676.toInt(), 1.65f),
        BubbleStyleOption("black_border_pink", "Чёрный · малиновая обводка", 0xFF0A0C10.toInt(), 0xFF111319.toInt(), 0xFFFF2A85.toInt(), 1.65f),
        BubbleStyleOption("black_border_gold", "Чёрный · золотая обводка", 0xFF0A0C10.toInt(), 0xFF111319.toInt(), 0xFFFFC300.toInt(), 1.65f),

        // 12 vibrant solid/gradient fills
        BubbleStyleOption("fill_crimson", "Насыщенный красный", 0xFFEF1D3B.toInt(), 0xFFB80D29.toInt()),
        BubbleStyleOption("fill_deep_blue", "Глубокий синий", 0xFF2563EB.toInt(), 0xFF1D4ED8.toInt()),
        BubbleStyleOption("fill_emerald", "Изумрудный", 0xFF059669.toInt(), 0xFF047857.toInt()),
        BubbleStyleOption("fill_violet", "Фиолетовый", 0xFF7C3AED.toInt(), 0xFF5B21B6.toInt()),
        BubbleStyleOption("fill_graphite", "Графит", 0xFF2C323E.toInt(), 0xFF1B1F27.toInt()),
        BubbleStyleOption("fill_orange", "Оранжевый", 0xFFF97316.toInt(), 0xFFC2410C.toInt()),
        BubbleStyleOption("fill_cherry", "Вишнёвый", 0xFFBE123C.toInt(), 0xFF881337.toInt()),
        BubbleStyleOption("fill_lime", "Лайм", 0xFF65A30D.toInt(), 0xFF3F6212.toInt()),
        BubbleStyleOption("fill_cyan", "Циан / неон", 0xFF0891B2.toInt(), 0xFF155E75.toInt()),
        BubbleStyleOption("fill_sakura", "Сакура", 0xFFEC4899.toInt(), 0xFFBE185D.toInt()),
        BubbleStyleOption("fill_indigo", "Космический индиго", 0xFF4F46E5.toInt(), 0xFF312E81.toInt()),
        BubbleStyleOption("fill_ruby", "Рубиновый неон", 0xFFFF1E56.toInt(), 0xFF9B0937.toInt()),
        // 8 new v1.1.0 vibrant solid/gradient fills
        BubbleStyleOption("fill_gold_amber", "Золотой янтарь", 0xFFD97706.toInt(), 0xFF92400E.toInt()),
        BubbleStyleOption("fill_mint_neon", "Мятный неон", 0xFF2EE6A6.toInt(), 0xFF0FB57D.toInt()),
        BubbleStyleOption("fill_electric_blue", "Электрик-синий", 0xFF2962FF.toInt(), 0xFF1435B8.toInt()),
        BubbleStyleOption("fill_deep_teal", "Глубокая бирюза", 0xFF0F766E.toInt(), 0xFF0A4744.toInt()),
        BubbleStyleOption("fill_neon_fuchsia", "Неоновая фуксия", 0xFFD926A9.toInt(), 0xFF86198F.toInt()),
        BubbleStyleOption("fill_coral", "Коралл", 0xFFE5504B.toInt(), 0xFFB32D3A.toInt()),
        BubbleStyleOption("fill_lavender", "Лаванда", 0xFF8F6EE8.toInt(), 0xFF623DC2.toInt()),
        BubbleStyleOption("fill_ice_platinum", "Ледяная платина", 0xFFD8E4F0.toInt(), 0xFFAABCCF.toInt()),
        // 10 new v1.2.0 juicy solid/gradient fills
        BubbleStyleOption("fill_sunset_fire", "Огненный закат", 0xFFFF5E1A.toInt(), 0xFFD91E48.toInt()),
        BubbleStyleOption("fill_cyber_magenta", "Кибер-маджента", 0xFFFF0080.toInt(), 0xFF7928CA.toInt()),
        BubbleStyleOption("fill_ocean_wave", "Океанская волна", 0xFF00B4D8.toInt(), 0xFF0057B8.toInt()),
        BubbleStyleOption("fill_aurora_teal", "Северное сияние", 0xFF00E5C3.toInt(), 0xFF0E7490.toInt()),
        BubbleStyleOption("fill_royal_purple", "Королевский пурпур", 0xFF9333EA.toInt(), 0xFF4C1D95.toInt()),
        BubbleStyleOption("fill_rose_quartz", "Розовый кварц", 0xFFF472B6.toInt(), 0xFFBE185D.toInt()),
        BubbleStyleOption("fill_acid_lime", "Кислотный лайм", 0xFFA3E635.toInt(), 0xFF4D7C0F.toInt()),
        BubbleStyleOption("fill_solar_amber", "Солнечный янтарь", 0xFFFBBF24.toInt(), 0xFFD97706.toInt()),
        BubbleStyleOption("fill_obsidian_slate", "Обсидиан", 0xFF1E293B.toInt(), 0xFF0B0F19.toInt()),
        BubbleStyleOption("fill_peach_coral", "Персиковый коралл", 0xFFFB923C.toInt(), 0xFFE11D48.toInt())
    )

    @JvmField
    val PINNED_COLORS: List<PinnedColorOption> = listOf(
        PinnedColorOption("accent", "В цвет акцента темы", 0),
        PinnedColorOption("red", "Красный", 0xFFEF233C.toInt()),
        PinnedColorOption("scarlet_neon", "Алый неон", 0xFFFF1E42.toInt()),
        PinnedColorOption("orange", "Оранжевый", 0xFFFF6D00.toInt()),
        PinnedColorOption("gold_amber", "Золотой янтарь", 0xFFF59E0B.toInt()),
        PinnedColorOption("lime", "Лайм", 0xFF84CC16.toInt()),
        PinnedColorOption("emerald", "Изумруд", 0xFF10B981.toInt()),
        PinnedColorOption("teal", "Бирюза", 0xFF14B8A6.toInt()),
        PinnedColorOption("cyan", "Циан", 0xFF00D2FF.toInt()),
        PinnedColorOption("electric_blue", "Электрик-синий", 0xFF2563EB.toInt()),
        PinnedColorOption("violet", "Фиолетовый", 0xFF8B5CF6.toInt()),
        PinnedColorOption("sakura", "Сакура / Розовый", 0xFFF472B6.toInt()),
        PinnedColorOption("ice_white", "Ледяной белый", 0xFFE2E8F0.toInt()),
        // 7 new v1.2.0 pinned colors
        PinnedColorOption("crimson", "Рубин", 0xFFDC143C.toInt()),
        PinnedColorOption("neon_pink", "Неоновый розовый", 0xFFFF007F.toInt()),
        PinnedColorOption("coral", "Коралл", 0xFFFF5A5F.toInt()),
        PinnedColorOption("amber", "Янтарь", 0xFFFFB300.toInt()),
        PinnedColorOption("sky", "Небесный", 0xFF38BDF8.toInt()),
        PinnedColorOption("indigo", "Индиго", 0xFF6366F1.toInt()),
        PinnedColorOption("magenta", "Пурпурный", 0xFFD946EF.toInt())
    )

    @JvmField
    val GARLAND_PALETTES: List<GarlandPaletteOption> = listOf(
        GarlandPaletteOption("classic", "Классическая", intArrayOf(0xFFFF4D6D.toInt(), 0xFFFFC857.toInt(), 0xFF2EE59D.toInt(), 0xFF4CC9F0.toInt(), 0xFFB5179E.toInt())),
        GarlandPaletteOption("theme_accent", "В цвет акцента темы", intArrayOf()),
        GarlandPaletteOption("warm_gold", "Тёплое золото", intArrayOf(0xFFFFD166.toInt(), 0xFFFFB703.toInt(), 0xFFFFEAA7.toInt(), 0xFFFB8500.toInt(), 0xFFFFF3B0.toInt())),
        GarlandPaletteOption("ice_neon", "Ледяной неон", intArrayOf(0xFF38BDF8.toInt(), 0xFF22D3EE.toInt(), 0xFFE0F2FE.toInt(), 0xFF60A5FA.toInt(), 0xFF818CF8.toInt())),
        GarlandPaletteOption("cyberpunk", "Киберпанк", intArrayOf(0xFFFF007F.toInt(), 0xFF00F5FF.toInt(), 0xFFA855F7.toInt(), 0xFFFEE440.toInt(), 0xFFFF2A85.toInt()))
    )

    @JvmStatic
    fun resolveGarlandColors(themeAccent: Int): IntArray {
        val id = garlandPaletteId
        if (id == "theme_accent") {
            val c1 = themeAccent or (0xFF shl 24)
            val c2 = ColorUtils.blendARGB(c1, Color.WHITE, 0.32f)
            val c3 = ColorUtils.blendARGB(c1, 0xFF00E5FF.toInt(), 0.28f)
            val c4 = ColorUtils.blendARGB(c1, 0xFFFFD166.toInt(), 0.22f)
            val c5 = ColorUtils.blendARGB(c1, 0xFFA855F7.toInt(), 0.26f)
            return intArrayOf(c1, c2, c3, c4, c5)
        }
        return GARLAND_PALETTES.firstOrNull { it.id == id }?.colors?.takeIf { it.isNotEmpty() }
            ?: GARLAND_PALETTES[0].colors
    }

    @JvmStatic
    fun resolvePinnedAccentColor(effectiveAccent: Int, appDark: Boolean): Int {
        val id = pinnedColorId
        if (id == "accent" || id.isEmpty()) {
            return if (currentAccent().id == "white") {
                if (appDark) 0xFFE2E8F0.toInt() else 0xFF334155.toInt()
            } else {
                effectiveAccent
            }
        }
        val opt = PINNED_COLORS.firstOrNull { it.id == id } ?: return effectiveAccent
        if (opt.id == "ice_white") {
            return if (appDark) 0xFFE2E8F0.toInt() else 0xFF334155.toInt()
        }
        if (!appDark && ColorUtils.calculateLuminance(opt.color) > 0.72) {
            return ColorUtils.blendARGB(opt.color, 0xFF0F172A.toInt(), 0.36f)
        }
        return opt.color
    }

    @JvmStatic
    @JvmOverloads
    fun readableOn(bgColor: Int, backdropColor: Int = 0): Int {
        val opaqueBg = if (Color.alpha(bgColor) < 255) {
            val base = if (backdropColor != 0 && Color.alpha(backdropColor) == 255) {
                backdropColor
            } else {
                try {
                    val fallback = if (Theme.isCurrentThemeDark()) 0xFF0B0D12.toInt() else 0xFFFFFFFF.toInt()
                    val w = Theme.getColor(Theme.key_windowBackgroundWhite)
                    if (Color.alpha(w) == 255) w else ColorUtils.compositeColors(w, fallback)
                } catch (_: Throwable) {
                    0xFF0B0D12.toInt()
                }
            }
            ColorUtils.compositeColors(bgColor, base)
        } else {
            bgColor
        }
        val darkInk = 0xFF111318.toInt()
        val whiteContrast = ColorUtils.calculateContrast(Color.WHITE, opaqueBg)
        val darkContrast = ColorUtils.calculateContrast(darkInk, opaqueBg)
        return if (darkContrast > whiteContrast * 1.15) darkInk else Color.WHITE
    }

    @JvmStatic
    fun pickReadableTextColor(topColor: Int, bottomColor: Int): Int {
        val avg = ColorUtils.blendARGB(topColor, bottomColor, 0.5f)
        return readableOn(avg)
    }

    @JvmField
    val PROFILE_COLORS: List<ProfileColorOption> = listOf(
        ProfileColorOption("vivid_red", "Сочный красный", 0xFFFF1744.toInt(), 0xFFD5002B.toInt()),
        ProfileColorOption("bright_orange", "Яркий оранжевый", 0xFFFF6D00.toInt(), 0xFFFF3D00.toInt()),
        ProfileColorOption("juicy_orange", "Сочный мандарин", 0xFFFF8F00.toInt(), 0xFFFF5100.toInt()),
        ProfileColorOption("scarlet_flame", "Огненно-алый", 0xFFFF2A3B.toInt(), 0xFFC50E29.toInt()),
        ProfileColorOption("neon_pink", "Неоновый розовый", 0xFFFF007F.toInt(), 0xFFD5006D.toInt()),
        ProfileColorOption("electric_blue", "Электрик-синий", 0xFF2962FF.toInt(), 0xFF0091EA.toInt()),
        ProfileColorOption("emerald", "Изумрудный", 0xFF00E676.toInt(), 0xFF00A850.toInt()),
        ProfileColorOption("cobalt_cyan", "Яркий голубой", 0xFF00B8FF.toInt(), 0xFF0077E6.toInt()),
        ProfileColorOption("rich_violet", "Сочный фиолет", 0xFF8B5CF6.toInt(), 0xFF6D28D9.toInt()),
        ProfileColorOption("crimson_ruby", "Малиновый рубин", 0xFFE11D74.toInt(), 0xFFAA0F55.toInt()),
        ProfileColorOption("gold_amber", "Яркое золото", 0xFFFFAB00.toInt(), 0xFFFF6F00.toInt()),
        ProfileColorOption("turquoise", "Неоновый бирюзовый", 0xFF00E5C3.toInt(), 0xFF009688.toInt()),
        ProfileColorOption("deep_graphite", "Глубокий графит", 0xFF262B38.toInt(), 0xFF11141C.toInt()),
        ProfileColorOption("obsidian_black", "Чистый обсидиан", 0xFF16181F.toInt(), 0xFF07080C.toInt()),
        ProfileColorOption("cyber_neon", "Кибер-градиент", 0xFFFF1744.toInt(), 0xFF7C3AED.toInt()),
        ProfileColorOption("ocean_aura", "Океанская волна", 0xFF00B0FF.toInt(), 0xFF00E676.toInt()),
        ProfileColorOption("sunset_glow", "Огненный закат", 0xFFFF6D00.toInt(), 0xFFFF007F.toInt()),
        ProfileColorOption("ultraviolet", "Ультрафиолет", 0xFF651FFF.toInt(), 0xFFD500F9.toInt()),
        // 8 new v1.2.0 vibrant profile colors
        ProfileColorOption("neon_lime", "Неоновый лайм", 0xFF84CC16.toInt(), 0xFF22C55E.toInt()),
        ProfileColorOption("solar_gold", "Солнечное золото", 0xFFFACC15.toInt(), 0xFFF59E0B.toInt()),
        ProfileColorOption("plasma_magenta", "Плазма-маджента", 0xFFFF2A85.toInt(), 0xFFA855F7.toInt()),
        ProfileColorOption("arctic_ice", "Арктический лёд", 0xFF38BDF8.toInt(), 0xFF0EA5E9.toInt()),
        ProfileColorOption("lavender_mist", "Лавандовый неон", 0xFFA78BFA.toInt(), 0xFF6366F1.toInt()),
        ProfileColorOption("blood_coral", "Огненный коралл", 0xFFFF5A5F.toInt(), 0xFFE11D48.toInt()),
        ProfileColorOption("mint_spark", "Мятная искра", 0xFF2EE6A6.toInt(), 0xFF059669.toInt()),
        ProfileColorOption("chrome_silver", "Серебряный титан", 0xFFCBD5E1.toInt(), 0xFF64748B.toInt())
    )

    private const val PROFILE_COLOR_KEY = "TSWAN_ProfileColorId"

    @JvmStatic
    fun getProfileColorId(): String {
        val stored = prefs.getString(PROFILE_COLOR_KEY, "") ?: ""
        val migrated = when (stored) {
            "crimson", "ruby", "burgundy", "deep_crimson", "blood_sunset" -> "crimson_ruby"
            "scarlet" -> "vivid_red"
            "orange_bright" -> "bright_orange"
            "emerald_vivid", "green", "smoked_emerald", "northern_lights" -> "emerald"
            "blue", "telegram_blue", "midnight_blue", "deep_sapphire" -> "electric_blue"
            "violet", "indigo", "obsidian_violet", "deep_plum", "night_cosmos" -> "rich_violet"
            "gold", "bronze", "dark_amber_gold" -> "gold_amber"
            "dark_teal" -> "turquoise"
            "graphite", "steel", "cold_titanium" -> "deep_graphite"
            else -> stored
        }
        if (migrated != stored) {
            prefs.edit().putString(PROFILE_COLOR_KEY, migrated).apply()
        }
        return migrated
    }

    @JvmStatic
    fun getProfileColor(): Int = PROFILE_COLORS.firstOrNull { it.id == getProfileColorId() }?.color ?: 0

    @JvmStatic
    fun getProfileColor2(): Int = PROFILE_COLORS.firstOrNull { it.id == getProfileColorId() }?.secondaryColor ?: 0

    @JvmStatic
    fun setProfileColorId(id: String) {
        val valid = PROFILE_COLORS.any { it.id == id }
        prefs.edit().putString(PROFILE_COLOR_KEY, if (valid) id else "").apply()
    }

    /** Returns the locally selected color only for this account's own profile. */
    @JvmStatic
    fun getLocalProfileColor(account: Int, peerId: Long): Int {
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT) return 0
        val selfId = UserConfig.getInstance(account).getClientUserId()
        return if (peerId != 0L && peerId == selfId) getProfileColor() else 0
    }

    @JvmStatic
    fun getLocalProfileColor2(account: Int, peerId: Long): Int {
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT) return 0
        val selfId = UserConfig.getInstance(account).getClientUserId()
        return if (peerId != 0L && peerId == selfId) getProfileColor2() else 0
    }

    /** Persists wallpaper preset metadata only; NEVER modifies theme accents or message bubbles. */
    @JvmStatic
    fun selectChatWallpaperPreset(id: String) {
        chatWallpaperPresetId = id
        cachedPalette = null
    }

    @JvmStatic
    fun currentBubbleStyle(): BubbleStyleOption {
        val id = bubbleStyleId
        return BUBBLE_STYLES.firstOrNull { it.id == id } ?: BUBBLE_STYLES[0]
    }

    @JvmStatic
    fun getOutBubbleBorderColor(): Int = currentBubbleStyle().borderColor

    @JvmStatic
    fun getOutBubbleBorderWidthDp(): Float = currentBubbleStyle().borderWidthDp

    private fun resolveContrastAccent(acc: AccentOption, dark: Boolean): Int {
        if (acc.id == "white" && !dark) {
            return 0xFF334155.toInt()
        }
        if (!dark && ColorUtils.calculateLuminance(acc.color) > 0.55) {
            return ColorUtils.blendARGB(acc.color, 0xFF0F172A.toInt(), 0.38f)
        }
        return acc.color
    }

    private fun surfaceLightTint(surfaceId: String, fallbackAccent: Int): Int {
        val surf = SURFACES.firstOrNull { it.id == surfaceId }
        if (surf != null && surf.moodTint != 0) {
            return surf.moodTint
        }
        return fallbackAccent
    }

    private val listeners = CopyOnWriteArrayList<Runnable>()
    private val garlandListeners = CopyOnWriteArrayList<Runnable>()
    @Volatile private var garlandNotificationQueued = false
    private val globalThemeBaseColors = HashMap<Int, Int>()
    private var capturedTheme: Theme.ThemeInfo? = null
    private var capturedAccentId = Int.MIN_VALUE
    private var capturedThemeDark: Boolean? = null

    private val globalThemeColorKeys by lazy {
        intArrayOf(
            Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundGray,
        Theme.key_windowBackgroundWhiteBlackText, Theme.key_windowBackgroundWhiteGrayText,
        Theme.key_windowBackgroundWhiteGrayText2, Theme.key_windowBackgroundWhiteGrayText3,
        Theme.key_windowBackgroundWhiteGrayText4, Theme.key_windowBackgroundWhiteGrayText5,
        Theme.key_windowBackgroundWhiteGrayText6, Theme.key_windowBackgroundWhiteGrayText7,
        Theme.key_windowBackgroundWhiteGrayText8, Theme.key_windowBackgroundWhiteHintText,
        Theme.key_windowBackgroundWhiteBlueText, Theme.key_windowBackgroundWhiteBlueText2,
        Theme.key_windowBackgroundWhiteBlueText3, Theme.key_windowBackgroundWhiteBlueText4,
        Theme.key_windowBackgroundWhiteBlueText5, Theme.key_windowBackgroundWhiteBlueText6,
        Theme.key_windowBackgroundWhiteBlueText7, Theme.key_windowBackgroundWhiteLinkText,
        Theme.key_windowBackgroundWhiteBlueIcon, Theme.key_windowBackgroundWhiteGrayIcon,
        Theme.key_windowBackgroundWhiteInputField, Theme.key_windowBackgroundWhiteInputFieldActivated,
        Theme.key_windowBackgroundWhiteBlueButton, Theme.key_actionBarDefault,
        Theme.key_actionBarDefaultArchived, Theme.key_actionBarDefaultTitle,
        Theme.key_actionBarDefaultArchivedTitle, Theme.key_actionBarDefaultSubtitle,
        Theme.key_actionBarDefaultIcon, Theme.key_actionBarDefaultArchivedIcon,
        Theme.key_actionBarDefaultSearch, Theme.key_actionBarDefaultSearchPlaceholder,
        Theme.key_actionBarDefaultArchivedSearch, Theme.key_actionBarDefaultArchivedSearchPlaceholder,
        Theme.key_actionBarDefaultSelector, Theme.key_actionBarDefaultArchivedSelector,
        Theme.key_glass_tabUnselected, Theme.key_glass_tabSelected, Theme.key_glass_tabSelectedText,
        Theme.key_actionBarTabActiveText, Theme.key_actionBarTabUnactiveText, Theme.key_actionBarTabLine,
        Theme.key_actionBarTabSelector,
        Theme.key_actionBarDefaultSubmenuBackground, Theme.key_actionBarDefaultSubmenuItem,
        Theme.key_actionBarDefaultSubmenuItemIcon, Theme.key_chat_inBubble, Theme.key_chat_outBubble,
        Theme.key_chat_outBubbleSelected, Theme.key_chat_outBubbleSelectedOverlay, Theme.key_chat_outBubbleGradientSelectedOverlay,
        Theme.key_chat_outBubbleGradient1, Theme.key_chat_outBubbleGradient2, Theme.key_chat_outBubbleGradient3,
        Theme.key_chat_outBubbleGradientAnimated,
        Theme.key_chat_messageTextIn, Theme.key_chat_messageTextOut, Theme.key_chat_messageLinkOut,
        Theme.key_chat_outReplyLine, Theme.key_chat_outReplyLine2, Theme.key_chat_outReplyNameText,
        Theme.key_chat_outReplyMessageText, Theme.key_chat_outReplyMediaMessageText,
        Theme.key_chat_outSentCheck, Theme.key_chat_outSentCheckRead, Theme.key_chat_outSentClock,
        Theme.key_chat_outTimeText, Theme.key_chat_messagePanelBackground,
        Theme.key_chat_messagePanelText, Theme.key_chat_messagePanelHint, Theme.key_chat_messagePanelIcons,
        Theme.key_chat_messagePanelCursor, Theme.key_chat_messagePanelSend,
        Theme.key_chats_actionBackground, Theme.key_chats_actionIcon, Theme.key_chats_actionPressedBackground,
        Theme.key_featuredStickers_addButton, Theme.key_featuredStickers_addButton2, Theme.key_featuredStickers_addButtonPressed,
        Theme.key_featuredStickers_buttonText, Theme.key_featuredStickers_buttonProgress,
        Theme.key_chats_date, Theme.key_chats_date_bold,
        Theme.key_chats_name, Theme.key_chats_nameArchived,
        Theme.key_chats_message, Theme.key_chats_messageArchived, Theme.key_chats_message_threeLines,
        Theme.key_chats_nameMessageArchived, Theme.key_chats_nameMessageArchived_threeLines,
        Theme.key_chats_muteIcon, Theme.key_chats_mentionIcon,
        Theme.key_chats_tabUnreadActiveBackground, Theme.key_chats_tabUnreadUnactiveBackground,
        Theme.key_chats_unreadCounter, Theme.key_chats_unreadCounterMuted, Theme.key_chats_unreadCounterText,
        Theme.key_topics_unreadCounter, Theme.key_topics_unreadCounterMuted,
        Theme.key_chats_sentCheck, Theme.key_chats_sentReadCheck, Theme.key_chats_sentClock,
        Theme.key_chats_pinnedIcon, Theme.key_chats_pinnedOverlay, Theme.key_chats_actionMessage,
        Theme.key_chats_nameMessage, Theme.key_chats_nameMessage_threeLines,
        Theme.key_chats_secretName, Theme.key_chats_draft,
        Theme.key_dialogTextBlack, Theme.key_dialogTextGray, Theme.key_dialogTextGray2,
        Theme.key_chat_inTimeText, Theme.key_chat_inReplyNameText,
        Theme.key_chat_inReplyMessageText, Theme.key_chat_inReplyMediaMessageText, Theme.key_chat_inSentClock,
        Theme.key_telegram_color_text,
        Theme.key_checkbox, Theme.key_checkboxCheck, Theme.key_radioBackgroundChecked,
        Theme.key_switchTrackChecked, Theme.key_switch2TrackChecked,
        Theme.key_switchTrackBlueChecked, Theme.key_switchTrackBlueThumbChecked,
            Theme.key_dialogButton, Theme.key_profile_actionBackground, Theme.key_profile_actionIcon,
            Theme.key_avatar_backgroundSaved, Theme.key_avatar_background2Saved
        )
    }

    @Volatile
    private var cachedPalette: Palette? = null
    @Volatile
    private var cachedAppDark: Boolean? = null
    @Volatile
    private var cachedAppBg: Int = 0
    @Volatile
    private var cachedAccentKey: String = ""
    @Volatile
    private var cachedSurfaceKey: String = ""
    @Volatile
    private var cachedPinKey: String = ""
    @Volatile
    private var cachedPinIntensity: Int = -1

    @JvmStatic
    fun addListener(r: Runnable) {
        listeners.addIfAbsent(r)
    }

    @JvmStatic
    fun removeListener(r: Runnable) {
        listeners.remove(r)
    }

    @JvmStatic
    fun addGarlandListener(r: Runnable) {
        garlandListeners.addIfAbsent(r)
    }

    @JvmStatic
    fun removeGarlandListener(r: Runnable) {
        garlandListeners.remove(r)
    }

    @JvmStatic
    fun notifyGarlandChanged() {
        if (garlandNotificationQueued) return
        synchronized(garlandListeners) {
            if (garlandNotificationQueued) return
            garlandNotificationQueued = true
        }
        AndroidUtilities.runOnUIThread {
            garlandNotificationQueued = false
            for (r in garlandListeners) {
                try { r.run() } catch (_: Throwable) { }
            }
        }
    }

    @JvmStatic
    fun notifyProfileAppearanceChanged() {
        cachedPalette = null
        AndroidUtilities.runOnUIThread {
            for (r in listeners) {
                try {
                    r.run()
                } catch (_: Throwable) {
                }
            }
        }
    }

    @JvmStatic
    fun notifyChanged() {
        cachedPalette = null
        AndroidUtilities.runOnUIThread {
            org.telegram.ui.LaunchActivity.instance?.refreshTswanEffects()
            for (r in listeners) {
                try {
                    r.run()
                } catch (_: Throwable) {
                }
            }
            NotificationCenter.getGlobalInstance().postNotificationName(
                NotificationCenter.didSetNewTheme,
                Theme.isCurrentThemeDark(),
                true,
                true
            )
        }
    }

    @JvmStatic
    fun applyGlobalPalette(forceCaptureBaseColors: Boolean) {
        try {
        val activeTheme = Theme.getActiveTheme()
        val activeAccentId = activeTheme?.currentAccentId ?: -1
        val themeDark = Theme.isCurrentThemeDark()
        if (forceCaptureBaseColors || capturedTheme !== activeTheme ||
            capturedAccentId != activeAccentId || capturedThemeDark != themeDark || globalThemeBaseColors.isEmpty()
        ) {
            globalThemeBaseColors.clear()
            for (key in globalThemeColorKeys) {
                globalThemeBaseColors[key] = Theme.getColor(key, null, true)
            }
            capturedTheme = activeTheme
            capturedAccentId = activeAccentId
            capturedThemeDark = themeDark
        }

        fun base(key: Int): Int = globalThemeBaseColors[key] ?: Theme.getColor(key, null, true)
        fun set(key: Int, color: Int) = Theme.setColor(key, color, false)

        val acc = currentAccent()
        val surface = currentSurface()
        val dark = themeDark
        val accent = resolveContrastAccent(acc, dark)
        val uiAccent = if (acc.id == "white") {
            if (dark) 0xFFF8FAFC.toInt() else 0xFF334155.toInt()
        } else {
            accent
        }

        val background: Int
        val card: Int
        val pageBackground: Int
        if (dark) {
            val darkSurface = if (surface.isDark) surface else SURFACES[0]
            background = darkSurface.hubBg
            card = darkSurface.cardBg
            pageBackground = ColorUtils.blendARGB(darkSurface.hubBg, darkSurface.cardBg, 0.36f)
        } else {
            val lightTint = surfaceLightTint(surface.id, accent)
            if (!surface.isDark) {
                val blendAmt = if (acc.id == "white") 0.0f else if (surface.id == "light") 0.045f else 0.025f
                background = ColorUtils.blendARGB(surface.hubBg, accent, blendAmt)
                card = surface.cardBg
                pageBackground = ColorUtils.blendARGB(surface.hubBg, surface.cardStroke, 0.55f)
            } else {
                background = ColorUtils.blendARGB(0xFFF5F7FB.toInt(), lightTint, 0.09f)
                card = ColorUtils.blendARGB(Color.WHITE, lightTint, 0.03f)
                pageBackground = ColorUtils.blendARGB(0xFFE7ECF4.toInt(), lightTint, 0.12f)
            }
        }
        val primaryText = if (dark) 0xFFF8FAFC.toInt() else 0xFF111318.toInt()
        val secondaryText = if (dark) 0xFFB8C2D2.toInt() else 0xFF475569.toInt()
        val onAccent = readableOn(uiAccent, background)
        val actionBar = if (dark) {
            ColorUtils.blendARGB(background, if (acc.id == "white") 0xFF64748B.toInt() else accent, 0.10f)
        } else {
            ColorUtils.blendARGB(card, if (acc.id == "white") 0xFF64748B.toInt() else accent, if (acc.id == "white") 0.02f else 0.08f)
        }
        val accentSoft = ColorUtils.setAlphaComponent(uiAccent, if (dark) 74 else 46)
        val incomingBubble = if (dark) {
            ColorUtils.blendARGB(card, Color.WHITE, 0.05f)
        } else {
            if (surface.id == "warm_parchment") 0xFFFFFDF8.toInt() else Color.WHITE
        }
        val submenuBg = if (dark) card else Color.WHITE

        // Independent outgoing bubble styling (never altered by wallpapers!)
        val bubbleStyle = currentBubbleStyle()
        val outFillTop: Int
        val outFillBottom: Int
        val outSelected: Int
        val outText: Int
        val outSecondary: Int
        val outReplyHighlight: Int
        if (bubbleStyle.id == "accent" || bubbleStyle.fillColor == 0) {
            val defaultOutAccent = if (acc.id == "white") 0xFFEF233C.toInt() else accent
            outFillTop = defaultOutAccent
            outFillBottom = ColorUtils.blendARGB(defaultOutAccent, Color.BLACK, 0.14f)
            outSelected = ColorUtils.blendARGB(defaultOutAccent, Color.BLACK, 0.22f)
            outText = pickReadableTextColor(outFillTop, outFillBottom)
            outSecondary = ColorUtils.setAlphaComponent(outText, 215)
            outReplyHighlight = outText
        } else if (bubbleStyle.hasBorder) {
            // Sleek black bubble with crisp colored border
            outFillTop = bubbleStyle.fillColor
            outFillBottom = if (bubbleStyle.gradientBottomColor != 0) bubbleStyle.gradientBottomColor else bubbleStyle.fillColor
            outSelected = ColorUtils.blendARGB(bubbleStyle.fillColor, bubbleStyle.borderColor, 0.24f)
            outText = Color.WHITE
            outSecondary = ColorUtils.setAlphaComponent(bubbleStyle.borderColor, 225)
            outReplyHighlight = bubbleStyle.borderColor
        } else {
            outFillTop = bubbleStyle.fillColor
            outFillBottom = if (bubbleStyle.gradientBottomColor != 0) bubbleStyle.gradientBottomColor else ColorUtils.blendARGB(bubbleStyle.fillColor, Color.BLACK, 0.14f)
            outSelected = ColorUtils.blendARGB(outFillTop, Color.BLACK, 0.22f)
            outText = pickReadableTextColor(outFillTop, outFillBottom)
            outSecondary = ColorUtils.setAlphaComponent(outText, 215)
            outReplyHighlight = outText
        }
        val panelAccent = if (bubbleStyle.hasBorder) bubbleStyle.borderColor else outFillTop

        val mutedCounter = if (dark) {
            if (onAccent == 0xFF111318.toInt()) {
                0xFF94A3B8.toInt()
            } else {
                ColorUtils.blendARGB(0xFF2B3140.toInt(), if (acc.id == "white") 0xFF64748B.toInt() else accent, 0.18f)
            }
        } else {
            if (onAccent == 0xFF111318.toInt()) {
                ColorUtils.blendARGB(0xFFD5DCE8.toInt(), accent, 0.12f)
            } else {
                0xFF64748B.toInt()
            }
        }
        val senderAccent = if (dark) {
            ColorUtils.blendARGB(primaryText, accent, 0.20f)
        } else {
            ColorUtils.blendARGB(0xFF1F2937.toInt(), accent, 0.30f)
        }
        val pinnedIconColor = if (acc.id == "white") {
            if (dark) 0xFFE2E8F0.toInt() else 0xFF334155.toInt()
        } else {
            ColorUtils.blendARGB(uiAccent, if (dark) Color.WHITE else Color.BLACK, 0.14f)
        }

        set(Theme.key_windowBackgroundWhite, background)
        set(Theme.key_windowBackgroundGray, pageBackground)
        set(Theme.key_windowBackgroundWhiteBlackText, primaryText)
        set(Theme.key_windowBackgroundWhiteGrayText, secondaryText)
        set(Theme.key_windowBackgroundWhiteGrayText2, secondaryText)
        set(Theme.key_windowBackgroundWhiteGrayText3, secondaryText)
        set(Theme.key_windowBackgroundWhiteGrayText4, secondaryText)
        set(Theme.key_windowBackgroundWhiteGrayText5, secondaryText)
        set(Theme.key_windowBackgroundWhiteGrayText6, secondaryText)
        set(Theme.key_windowBackgroundWhiteGrayText7, secondaryText)
        set(Theme.key_windowBackgroundWhiteGrayText8, secondaryText)
        set(Theme.key_windowBackgroundWhiteHintText, secondaryText)
        set(Theme.key_windowBackgroundWhiteBlueText, uiAccent)
        set(Theme.key_windowBackgroundWhiteBlueText2, uiAccent)
        set(Theme.key_windowBackgroundWhiteBlueText3, uiAccent)
        set(Theme.key_windowBackgroundWhiteBlueText4, uiAccent)
        set(Theme.key_windowBackgroundWhiteBlueText5, uiAccent)
        set(Theme.key_windowBackgroundWhiteBlueText6, uiAccent)
        set(Theme.key_windowBackgroundWhiteBlueText7, uiAccent)
        set(Theme.key_windowBackgroundWhiteLinkText, uiAccent)
        set(Theme.key_windowBackgroundWhiteBlueIcon, uiAccent)
        set(Theme.key_windowBackgroundWhiteGrayIcon, secondaryText)
        set(Theme.key_windowBackgroundWhiteInputField, ColorUtils.setAlphaComponent(secondaryText, 115))
        set(Theme.key_windowBackgroundWhiteInputFieldActivated, uiAccent)
        set(Theme.key_windowBackgroundWhiteBlueButton, uiAccent)

        set(Theme.key_actionBarDefault, actionBar)
        set(Theme.key_actionBarDefaultArchived, actionBar)
        set(Theme.key_actionBarDefaultTitle, primaryText)
        set(Theme.key_actionBarDefaultArchivedTitle, primaryText)
        set(Theme.key_actionBarDefaultSubtitle, secondaryText)
        set(Theme.key_actionBarDefaultIcon, primaryText)
        set(Theme.key_actionBarDefaultArchivedIcon, primaryText)
        set(Theme.key_actionBarDefaultSearch, primaryText)
        set(Theme.key_actionBarDefaultSearchPlaceholder, secondaryText)
        set(Theme.key_actionBarDefaultArchivedSearch, primaryText)
        set(Theme.key_actionBarDefaultArchivedSearchPlaceholder, secondaryText)
        set(Theme.key_actionBarDefaultSelector, accentSoft)
        set(Theme.key_actionBarDefaultArchivedSelector, accentSoft)
        set(Theme.key_glass_tabUnselected, if (dark) 0xFFB8C2D2.toInt() else 0xFF475569.toInt())
        set(Theme.key_glass_tabSelected, uiAccent)
        set(Theme.key_glass_tabSelectedText, if (dark) Color.WHITE else uiAccent)
        set(Theme.key_actionBarTabActiveText, onAccent)
        set(Theme.key_actionBarTabUnactiveText, secondaryText)
        set(Theme.key_actionBarTabLine, uiAccent)
        set(Theme.key_actionBarTabSelector, ColorUtils.setAlphaComponent(uiAccent, 52))
        set(Theme.key_actionBarDefaultSubmenuBackground, submenuBg)
        set(Theme.key_actionBarDefaultSubmenuItem, primaryText)
        set(Theme.key_actionBarDefaultSubmenuItemIcon, uiAccent)

        // Independent chat bubbles
        set(Theme.key_chat_inBubble, incomingBubble)
        set(Theme.key_chat_outBubble, outFillTop)
        set(Theme.key_chat_outBubbleSelected, outSelected)
        set(Theme.key_chat_outBubbleSelectedOverlay, 0x26000000)
        set(Theme.key_chat_outBubbleGradientSelectedOverlay, 0x26000000)
        set(Theme.key_chat_outBubbleGradient1, outFillTop)
        set(Theme.key_chat_outBubbleGradient2, outFillTop)
        set(Theme.key_chat_outBubbleGradient3, outFillBottom)
        set(Theme.key_chat_outBubbleGradientAnimated, 0)
        set(Theme.key_chat_messageTextIn, primaryText)
        set(Theme.key_chat_inTimeText, ColorUtils.setAlphaComponent(secondaryText, 225))
        set(Theme.key_chat_inReplyNameText, if (acc.id == "white") primaryText else uiAccent)
        set(Theme.key_chat_inReplyMessageText, primaryText)
        set(Theme.key_chat_inReplyMediaMessageText, secondaryText)
        set(Theme.key_chat_inSentClock, secondaryText)
        set(Theme.key_chat_messageTextOut, outText)
        set(Theme.key_chat_messageLinkOut, outReplyHighlight)
        set(Theme.key_chat_outReplyLine, outReplyHighlight)
        set(Theme.key_chat_outReplyLine2, outReplyHighlight)
        set(Theme.key_chat_outReplyNameText, outReplyHighlight)
        set(Theme.key_chat_outReplyMessageText, outText)
        set(Theme.key_chat_outReplyMediaMessageText, outSecondary)
        set(Theme.key_chat_outSentCheck, outReplyHighlight)
        set(Theme.key_chat_outSentCheckRead, outReplyHighlight)
        set(Theme.key_chat_outSentClock, outSecondary)
        set(Theme.key_chat_outTimeText, outSecondary)
        set(Theme.key_chat_messagePanelBackground, card)
        set(Theme.key_chat_messagePanelText, primaryText)
        set(Theme.key_chat_messagePanelHint, secondaryText)
        set(Theme.key_chat_messagePanelIcons, panelAccent)
        set(Theme.key_chat_messagePanelCursor, panelAccent)
        set(Theme.key_chat_messagePanelSend, panelAccent)

        // Sync FAB (+), tab badges, checkmarks, pinned markers, and counters to accent (eliminates alien purple)
        set(Theme.key_chats_actionBackground, uiAccent)
        set(Theme.key_chats_actionIcon, onAccent)
        set(Theme.key_chats_actionPressedBackground, ColorUtils.blendARGB(uiAccent, Color.BLACK, 0.14f))
        set(Theme.key_featuredStickers_addButton, uiAccent)
        set(Theme.key_featuredStickers_addButton2, uiAccent)
        set(Theme.key_featuredStickers_addButtonPressed, ColorUtils.blendARGB(uiAccent, Color.BLACK, 0.14f))
        set(Theme.key_featuredStickers_buttonText, onAccent)
        set(Theme.key_featuredStickers_buttonProgress, onAccent)
        set(Theme.key_chats_date, secondaryText)
        set(Theme.key_chats_date_bold, primaryText)
        set(Theme.key_chats_name, primaryText)
        set(Theme.key_chats_nameArchived, primaryText)
        set(Theme.key_chats_message, secondaryText)
        set(Theme.key_chats_messageArchived, secondaryText)
        set(Theme.key_chats_message_threeLines, secondaryText)
        set(Theme.key_chats_nameMessageArchived, senderAccent)
        set(Theme.key_chats_nameMessageArchived_threeLines, senderAccent)
        set(Theme.key_chats_muteIcon, secondaryText)
        set(Theme.key_chats_mentionIcon, uiAccent)
        set(Theme.key_chats_tabUnreadActiveBackground, if (dark) Color.WHITE else uiAccent)
        set(Theme.key_chats_tabUnreadUnactiveBackground, ColorUtils.setAlphaComponent(uiAccent, 185))
        set(Theme.key_chats_unreadCounter, uiAccent)
        set(Theme.key_chats_unreadCounterMuted, mutedCounter)
        set(Theme.key_chats_unreadCounterText, onAccent)
        set(Theme.key_topics_unreadCounter, uiAccent)
        set(Theme.key_topics_unreadCounterMuted, mutedCounter)
        set(Theme.key_chats_sentCheck, uiAccent)
        set(Theme.key_chats_sentReadCheck, uiAccent)
        set(Theme.key_chats_sentClock, secondaryText)
        set(Theme.key_chats_pinnedIcon, pinnedIconColor)
        set(Theme.key_chats_pinnedOverlay, ColorUtils.setAlphaComponent(if (acc.id == "white" && dark) 0xFF94A3B8.toInt() else uiAccent, if (dark) 26 else 22))
        set(Theme.key_chats_actionMessage, uiAccent)
        set(Theme.key_chats_nameMessage, senderAccent)
        set(Theme.key_chats_nameMessage_threeLines, senderAccent)
        set(Theme.key_chats_secretName, if (dark) 0xFF4ADE80.toInt() else 0xFF047857.toInt())
        set(Theme.key_chats_draft, if (dark) 0xFFFF6B81.toInt() else 0xFFD92D4E.toInt())
        set(Theme.key_dialogTextBlack, primaryText)
        set(Theme.key_dialogTextGray, secondaryText)
        set(Theme.key_dialogTextGray2, secondaryText)
        set(Theme.key_telegram_color_text, uiAccent)

        set(Theme.key_checkbox, uiAccent)
        set(Theme.key_checkboxCheck, onAccent)
        set(Theme.key_radioBackgroundChecked, uiAccent)
        set(Theme.key_switchTrackChecked, ColorUtils.setAlphaComponent(uiAccent, 145))
        set(Theme.key_switch2TrackChecked, ColorUtils.setAlphaComponent(uiAccent, 145))
        set(Theme.key_switchTrackBlueChecked, ColorUtils.setAlphaComponent(uiAccent, 145))
        set(Theme.key_switchTrackBlueThumbChecked, uiAccent)
        set(Theme.key_dialogButton, uiAccent)
        set(Theme.key_profile_actionBackground, uiAccent)
        set(Theme.key_profile_actionIcon, onAccent)
        set(Theme.key_avatar_backgroundSaved, uiAccent)
        set(Theme.key_avatar_background2Saved, ColorUtils.blendARGB(uiAccent, Color.BLACK, 0.16f))

        Theme.applyCommonTheme()
        Theme.applyDialogsTheme()
        Theme.applyProfileTheme()
        Theme.applyChatTheme(false, true)
        } catch (_: Throwable) {
        }
    }

    @JvmStatic
    fun currentAccent(): AccentOption {
        val id = accentId
        return ACCENTS.firstOrNull { it.id == id } ?: ACCENTS.first { it.id == "red" }
    }

    @JvmStatic
    fun currentSurface(): SurfaceOption {
        val id = surfaceStyleId
        return SURFACES.firstOrNull { it.id == id } ?: SURFACES.first { it.id == "dark" }
    }

    @JvmStatic
    fun isAnyGlobalEffectEnabled(): Boolean =
        fallingSnowEnabled || garlandEnabled || cornerDecorEnabled || auroraEffectEnabled || neonSparksEnabled || frostCrystalsEnabled || festiveParticlesStyle != 0

    @JvmStatic
    @JvmOverloads
    fun resolvePalette(resourcesProvider: Theme.ResourcesProvider? = null): Palette {
        val appDark = Theme.isCurrentThemeDark()
        val appBg = Theme.getColor(Theme.key_windowBackgroundWhite, resourcesProvider)
        val acc = currentAccent()
        val surf = currentSurface()
        val curPinColorId = pinnedColorId
        val curPinIntensity = pinnedIntensity
        val cached = cachedPalette
        if (cached != null && cachedAppDark == appDark && cachedAppBg == appBg &&
            cachedAccentKey == acc.id && cachedSurfaceKey == surf.id &&
            cachedPinKey == curPinColorId && cachedPinIntensity == curPinIntensity
        ) {
            return cached
        }

        val isWhiteAccent = acc.id == "white"
        val effectiveAccent = resolveContrastAccent(acc, appDark)
        val surfMoodTint = if (surf.moodTint != 0) surf.moodTint else effectiveAccent
        val surfStrokeTint = if (surf.strokeTint != 0) surf.strokeTint else effectiveAccent

        val hubDark = appDark
        val hubBg: Int
        val hubCardBg: Int
        val hubCardStroke: Int
        val hubPillBg: Int
        if (!hubDark) {
            val lightTint = surfaceLightTint(surf.id, effectiveAccent)
            val strokeAccent = if (isWhiteAccent) 0xFF64748B.toInt() else (if (!surf.isDark && surf.strokeTint != 0) ColorUtils.blendARGB(effectiveAccent, surf.strokeTint, 0.35f) else effectiveAccent)
            if (!surf.isDark) {
                hubBg = ColorUtils.blendARGB(surf.hubBg, lightTint, if (isWhiteAccent) 0.015f else 0.04f)
                hubCardBg = ColorUtils.blendARGB(surf.cardBg, lightTint, if (isWhiteAccent) 0.008f else 0.03f)
                hubCardStroke = ColorUtils.blendARGB(surf.cardStroke, strokeAccent, if (isWhiteAccent) 0.25f else 0.35f)
                hubPillBg = ColorUtils.blendARGB(surf.pillBg, lightTint, 0.025f)
            } else {
                hubBg = ColorUtils.blendARGB(0xFFF5F7FB.toInt(), lightTint, 0.09f)
                hubCardBg = ColorUtils.blendARGB(0xFFFFFFFF.toInt(), lightTint, 0.03f)
                hubCardStroke = ColorUtils.setAlphaComponent(strokeAccent, 96)
                hubPillBg = ColorUtils.blendARGB(0xFCFFFFFF.toInt(), lightTint, 0.045f)
            }
        } else {
            val darkSurf = if (surf.isDark) surf else SURFACES[0]
            hubBg = if (isWhiteAccent && darkSurf.id == "dark") 0xFF0D1016.toInt() else darkSurf.hubBg
            val cardTint = if (darkSurf.moodTint != 0) {
                if (isWhiteAccent) darkSurf.moodTint else ColorUtils.blendARGB(darkSurf.moodTint, effectiveAccent, 0.38f)
            } else {
                if (isWhiteAccent) 0xFF64748B.toInt() else effectiveAccent
            }
            val strokeTint = if (darkSurf.strokeTint != 0) {
                if (isWhiteAccent) darkSurf.strokeTint else ColorUtils.blendARGB(darkSurf.strokeTint, effectiveAccent, 0.42f)
            } else {
                effectiveAccent
            }
            hubCardBg = ColorUtils.blendARGB(darkSurf.cardBg, cardTint, when (darkSurf.id) {
                "amoled_black" -> 0.045f
                "neon", "obsidian_neon", "neon_tokyo", "violet_nebula", "cyber_ruby" -> 0.11f
                "northern_lights", "dark_amber", "emerald_depth", "cosmic_sapphire" -> 0.10f
                else -> 0.075f
            })
            hubCardStroke = ColorUtils.setAlphaComponent(
                ColorUtils.blendARGB(darkSurf.cardStroke, strokeTint, 0.52f),
                if (darkSurf.id == "neon" || darkSurf.id == "obsidian_neon" || darkSurf.id == "neon_tokyo") 162 else 132
            )
            hubPillBg = darkSurf.pillBg
        }

        val hubTitle = if (hubDark) 0xFFF8FAFC.toInt() else 0xFF111318.toInt()
        val hubSubtitle = if (hubDark) 0xFF9AA5B8.toInt() else 0xFF475569.toInt()
        val hubIconBg = if (hubDark) {
            ColorUtils.blendARGB(hubCardBg, if (isWhiteAccent) 0xFF64748B.toInt() else effectiveAccent, 0.22f)
        } else {
            ColorUtils.blendARGB(0xFFF1F5F9.toInt(), if (isWhiteAccent) 0xFF64748B.toInt() else effectiveAccent, 0.14f)
        }
        val onAccent = readableOn(effectiveAccent, hubCardBg)
        val accentChipTint = ColorUtils.setAlphaComponent(effectiveAccent, if (hubDark) 48 else 34)

        // Rich, crisp chat cards (zero muddy grey; white/bright accents never wash dark cards out!)
        val chatListBase: Int
        val chatCardBase: Int
        val chatStrokeBase: Int
        val pinnedCardBg: Int
        val pinnedCardStroke: Int
        val pinRatio = curPinIntensity.coerceIn(0, 100) / 100f
        val pinnedAccent = resolvePinnedAccentColor(effectiveAccent, appDark)
        val pinnedLum = ColorUtils.calculateLuminance(pinnedAccent)
        val isBrightAccent = isWhiteAccent || ColorUtils.calculateLuminance(effectiveAccent) > 0.62
        val cardBaseTint = if (isWhiteAccent) {
            if (appDark) 0xFF64748B.toInt() else 0xFF475569.toInt()
        } else {
            effectiveAccent
        }

        if (appDark) {
            val styleMatchDark = if (surf.isDark) surf else SURFACES[0]
            val surfaceMoodColor = if (styleMatchDark.moodTint != 0) {
                if (isWhiteAccent) styleMatchDark.moodTint else ColorUtils.blendARGB(styleMatchDark.moodTint, cardBaseTint, 0.42f)
            } else {
                cardBaseTint
            }
            chatListBase = ColorUtils.blendARGB(styleMatchDark.hubBg, surfaceMoodColor, if (styleMatchDark.id == "amoled_black") 0.0f else 0.04f)
            val tintRatio = when {
                styleMatchDark.id == "amoled_black" -> 0.04f
                isBrightAccent -> 0.065f
                styleMatchDark.id == "neon" || styleMatchDark.id == "obsidian_neon" || styleMatchDark.id == "neon_tokyo" -> 0.14f
                styleMatchDark.id == "red_black" || styleMatchDark.id == "northern_lights" || styleMatchDark.id == "dark_amber" || styleMatchDark.id == "cyber_ruby" -> 0.12f
                else -> 0.10f
            }
            chatCardBase = ColorUtils.blendARGB(styleMatchDark.cardBg, surfaceMoodColor, tintRatio)
            val strokeColorRef = if (styleMatchDark.strokeTint != 0 && isWhiteAccent) styleMatchDark.strokeTint else (if (isWhiteAccent) 0xFFCBD5E1.toInt() else surfaceMoodColor)
            chatStrokeBase = ColorUtils.setAlphaComponent(
                ColorUtils.blendARGB(styleMatchDark.cardStroke, strokeColorRef, 0.50f),
                128
            )
            // Keep bright/white pinned accents sleek and dark — NEVER blend into washed-out mid-gray!
            val pinFillBlend = if (pinnedLum > 0.55) {
                0.055f + pinRatio * 0.135f
            } else {
                0.08f + pinRatio * 0.24f
            }
            val pinFillTint = if (pinnedLum > 0.80) 0xFF94A3B8.toInt() else pinnedAccent
            val pinStrokeBase = ColorUtils.blendARGB(pinnedAccent, Color.WHITE, pinRatio * 0.16f)
            val pinStrokeAlpha = (132 + pinRatio * 116f).toInt().coerceIn(0, 255)
            pinnedCardBg = ColorUtils.blendARGB(chatCardBase, pinFillTint, pinFillBlend)
            pinnedCardStroke = ColorUtils.setAlphaComponent(pinStrokeBase, pinStrokeAlpha)
        } else {
            val surfaceTint = surfaceLightTint(surf.id, effectiveAccent)
            val lightAccentForChat = if (isWhiteAccent) 0xFF475569.toInt() else effectiveAccent
            val baseListColor = if (!surf.isDark) surf.hubBg else 0xFFF4F6FA.toInt()
            val baseCardColor = if (!surf.isDark) surf.cardBg else Color.WHITE
            chatListBase = ColorUtils.blendARGB(baseListColor, surfaceTint, if (isWhiteAccent) 0.015f else (if (surf.isDark) 0.085f else 0.035f))
            chatCardBase = ColorUtils.blendARGB(baseCardColor, lightAccentForChat, if (isWhiteAccent) 0.025f else 0.065f)
            val strokeSeed = if (!surf.isDark && surf.strokeTint != 0 && isWhiteAccent) surf.strokeTint else lightAccentForChat
            chatStrokeBase = ColorUtils.setAlphaComponent(strokeSeed, if (isWhiteAccent) 88 else 118)
            val pinFillBlend = if (curPinColorId == "ice_white" || isWhiteAccent && curPinColorId == "accent") {
                0.04f + pinRatio * 0.10f
            } else {
                0.06f + pinRatio * 0.18f
            }
            val pinFillTint = if (curPinColorId == "ice_white") 0xFF64748B.toInt() else pinnedAccent
            val pinStrokeAlpha = (124 + pinRatio * 124f).toInt().coerceIn(0, 255)
            pinnedCardBg = ColorUtils.blendARGB(baseCardColor, pinFillTint, pinFillBlend)
            pinnedCardStroke = ColorUtils.setAlphaComponent(pinnedAccent, pinStrokeAlpha)
        }

        val chatTitleText = readableOn(chatCardBase, chatListBase)
        val chatMessageText = ColorUtils.blendARGB(chatTitleText, chatCardBase, 0.24f)
        val pinnedStripe = ColorUtils.blendARGB(
            chatStrokeBase,
            ColorUtils.blendARGB(pinnedAccent, if (appDark) Color.WHITE else Color.BLACK, 0.08f),
            0.40f + pinRatio * 0.60f
        )

        val bottomPillBg = if (appDark) {
            ColorUtils.blendARGB(hubPillBg, if (pinnedLum > 0.72) surfMoodTint else pinnedAccent, 0.055f)
        } else {
            ColorUtils.blendARGB(hubPillBg, if (isWhiteAccent) 0xFF64748B.toInt() else effectiveAccent, if (isWhiteAccent) 0.02f else 0.06f)
        }
        val bottomPillStroke = if (appDark) {
            ColorUtils.setAlphaComponent(if (isWhiteAccent) surfStrokeTint else effectiveAccent, 118)
        } else {
            ColorUtils.setAlphaComponent(if (isWhiteAccent) 0xFF94A3B8.toInt() else effectiveAccent, 98)
        }
        val bottomActiveChip = if (appDark) {
            val chipTint = if (pinnedLum > 0.72) 0xFF64748B.toInt() else pinnedAccent
            ColorUtils.setAlphaComponent(chipTint, 68)
        } else {
            ColorUtils.blendARGB(Color.WHITE, if (pinnedLum > 0.72) 0xFF475569.toInt() else pinnedAccent, 0.16f)
        }

        val result = Palette(
            accent = effectiveAccent,
            pinnedAccent = pinnedAccent,
            onAccent = onAccent,
            accentChipTint = accentChipTint,
            hubDark = hubDark,
            hubBg = hubBg,
            hubCardBg = hubCardBg,
            hubCardStroke = hubCardStroke,
            hubIconBg = hubIconBg,
            hubTitle = hubTitle,
            hubSubtitle = hubSubtitle,
            hubPillBg = hubPillBg,
            hubPillStroke = ColorUtils.setAlphaComponent(if (isWhiteAccent) surfStrokeTint else effectiveAccent, if (hubDark) 104 else 88),
            chatListBg = chatListBase,
            chatCardBg = chatCardBase,
            chatCardStroke = chatStrokeBase,
            chatTitleText = chatTitleText,
            chatMessageText = chatMessageText,
            pinnedCardBg = pinnedCardBg,
            pinnedCardStroke = pinnedCardStroke,
            pinnedStripe = pinnedStripe,
            pinnedRatio = pinRatio,
            bottomPillBg = bottomPillBg,
            bottomPillStroke = bottomPillStroke,
            bottomActiveChip = bottomActiveChip
        )
        cachedAppDark = appDark
        cachedAppBg = appBg
        cachedAccentKey = acc.id
        cachedSurfaceKey = surf.id
        cachedPinKey = curPinColorId
        cachedPinIntensity = curPinIntensity
        cachedPalette = result
        return result
    }
}
