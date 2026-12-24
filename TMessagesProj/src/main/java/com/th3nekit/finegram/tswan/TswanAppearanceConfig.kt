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
        val dotColor: Int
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
        AccentOption("white", "Белый", 0xFFF8FAFC.toInt(), 0xFF252932.toInt(), 0xFFFFFFFF.toInt())
    )

    @JvmField
    val SURFACES: List<SurfaceOption> = listOf(
        SurfaceOption("dark", "Тёмный", true, 0xFF0B0D12.toInt(), 0xFF161923.toInt(), 0xFF2A2F3F.toInt(), 0xF5141720.toInt(), 0xFF161923.toInt()),
        SurfaceOption("light", "Светлый", false, 0xFFF5F7FB.toInt(), 0xFFFFFFFF.toInt(), 0xFFD9E1EC.toInt(), 0xFCFFFFFF.toInt(), 0xFFFFFFFF.toInt()),
        SurfaceOption("red_black", "Чёрный графит", true, 0xFF07080B.toInt(), 0xFF12141B.toInt(), 0xFF2D252B.toInt(), 0xF70E1016.toInt(), 0xFF1C1418.toInt()),
        SurfaceOption("midnight", "Полночь", true, 0xFF070B16.toInt(), 0xFF10182B.toInt(), 0xFF20304F.toInt(), 0xF50D1426.toInt(), 0xFF0B1122.toInt()),
        SurfaceOption("forest", "Лес", true, 0xFF06120D.toInt(), 0xFF0F221A.toInt(), 0xFF1E3E30.toInt(), 0xF50B1C15.toInt(), 0xFF10291F.toInt()),
        SurfaceOption("ocean", "Океан", true, 0xFF06121C.toInt(), 0xFF0D2131.toInt(), 0xFF1A3F5B.toInt(), 0xF50B1B28.toInt(), 0xFF0D283A.toInt()),
        SurfaceOption("sunset", "Закат", true, 0xFF140B10.toInt(), 0xFF23131B.toInt(), 0xFF422232.toInt(), 0xF51D1017.toInt(), 0xFF2D1722.toInt()),
        SurfaceOption("neon", "Неон", true, 0xFF080614.toInt(), 0xFF130F28.toInt(), 0xFF332668.toInt(), 0xF5110E25.toInt(), 0xFF191336.toInt()),
        SurfaceOption("glass", "Мягкий глянец", true, 0xFF0B101A.toInt(), 0xFF141A27.toInt(), 0xFF2B3548.toInt(), 0xF0131926.toInt(), 0xFF1A2436.toInt()),
        SurfaceOption("obsidian_neon", "Обсидиан Неон", true, 0xFF04040A.toInt(), 0xFF0D1020.toInt(), 0xFF323978.toInt(), 0xF7090B16.toInt(), 0xFF1B1F4A.toInt()),
        SurfaceOption("northern_lights", "Северное сияние", true, 0xFF040E10.toInt(), 0xFF0A1D21.toInt(), 0xFF184A4E.toInt(), 0xF508181B.toInt(), 0xFF0F353A.toInt()),
        SurfaceOption("dark_amber", "Тёмный янтарь", true, 0xFF100B06.toInt(), 0xFF1E150C.toInt(), 0xFF52391C.toInt(), 0xF518110A.toInt(), 0xFF3A2611.toInt())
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
        BubbleStyleOption("fill_ice_platinum", "Ледяная платина", 0xFFD8E4F0.toInt(), 0xFFAABCCF.toInt())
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
        PinnedColorOption("ice_white", "Ледяной белый", 0xFFE2E8F0.toInt())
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
    fun pickReadableTextColor(topColor: Int, bottomColor: Int): Int {
        val avg = ColorUtils.blendARGB(topColor, bottomColor, 0.5f)
        val whiteContrast = ColorUtils.calculateContrast(Color.WHITE, avg)
        val darkInk = 0xFF0B1220.toInt()
        val darkContrast = ColorUtils.calculateContrast(darkInk, avg)
        return if (darkContrast > whiteContrast * 1.15) darkInk else Color.WHITE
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
        ProfileColorOption("ultraviolet", "Ультрафиолет", 0xFF651FFF.toInt(), 0xFFD500F9.toInt())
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
        if (!dark && ColorUtils.calculateLuminance(acc.color) > 0.72) {
            return ColorUtils.blendARGB(acc.color, 0xFF0F172A.toInt(), 0.36f)
        }
        return acc.color
    }

    private fun surfaceLightTint(surfaceId: String, fallbackAccent: Int): Int = when (surfaceId) {
        "ocean" -> 0xFF0EA5E9.toInt()
        "forest" -> 0xFF10B981.toInt()
        "sunset" -> 0xFFF97316.toInt()
        "neon" -> 0xFF8B5CF6.toInt()
        "midnight" -> 0xFF3B82F6.toInt()
        "red_black" -> 0xFFE11D48.toInt()
        "obsidian_neon" -> 0xFF6366F1.toInt()
        "northern_lights" -> 0xFF14B8A6.toInt()
        "dark_amber" -> 0xFFD97706.toInt()
        else -> fallbackAccent
    }

    private val listeners = CopyOnWriteArrayList<Runnable>()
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
        Theme.key_chats_tabUnreadActiveBackground, Theme.key_chats_tabUnreadUnactiveBackground,
        Theme.key_chats_unreadCounter, Theme.key_chats_unreadCounterMuted, Theme.key_chats_unreadCounterText,
        Theme.key_topics_unreadCounter, Theme.key_topics_unreadCounterMuted,
        Theme.key_chats_sentCheck, Theme.key_chats_sentReadCheck, Theme.key_chats_sentClock,
        Theme.key_chats_pinnedIcon, Theme.key_chats_pinnedOverlay, Theme.key_chats_actionMessage,
        Theme.key_chats_nameMessage, Theme.key_chats_nameMessage_threeLines,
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

    @JvmStatic
    fun addListener(r: Runnable) {
        listeners.addIfAbsent(r)
    }

    @JvmStatic
    fun removeListener(r: Runnable) {
        listeners.remove(r)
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
            pageBackground = ColorUtils.blendARGB(darkSurface.hubBg, darkSurface.cardBg, 0.30f)
        } else {
            val lightTint = surfaceLightTint(surface.id, accent)
            if (surface.id == "light") {
                background = ColorUtils.blendARGB(surface.hubBg, accent, if (acc.id == "white") 0.0f else 0.045f)
                card = surface.cardBg
                pageBackground = ColorUtils.blendARGB(0xFFEAEFF7.toInt(), accent, if (acc.id == "white") 0.0f else 0.06f)
            } else {
                background = ColorUtils.blendARGB(0xFFF6F7FB.toInt(), lightTint, 0.045f)
                card = Color.WHITE
                pageBackground = ColorUtils.blendARGB(0xFFEAEEF5.toInt(), lightTint, 0.06f)
            }
        }
        val primaryText = if (dark) 0xFFF8FAFC.toInt() else 0xFF111827.toInt()
        val secondaryText = if (dark) 0xFFB8C2D2.toInt() else 0xFF525D6E.toInt()
        val onAccent = if (ColorUtils.calculateLuminance(uiAccent) > 0.60) 0xFF111827.toInt() else Color.WHITE
        val actionBar = if (dark) {
            ColorUtils.blendARGB(background, accent, 0.10f)
        } else {
            ColorUtils.blendARGB(Color.WHITE, accent, if (acc.id == "white") 0.0f else 0.08f)
        }
        val accentSoft = ColorUtils.setAlphaComponent(uiAccent, if (dark) 74 else 46)
        val incomingBubble = if (dark) {
            ColorUtils.blendARGB(card, Color.WHITE, 0.045f)
        } else {
            Color.WHITE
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
            ColorUtils.blendARGB(0xFF282B36.toInt(), accent, 0.20f)
        } else {
            ColorUtils.blendARGB(0xFFCFD6E2.toInt(), accent, 0.16f)
        }
        val senderAccent = if (dark) {
            ColorUtils.blendARGB(primaryText, accent, 0.22f)
        } else {
            ColorUtils.blendARGB(0xFF1F2937.toInt(), accent, 0.34f)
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
        set(Theme.key_chats_pinnedIcon, ColorUtils.blendARGB(uiAccent, if (dark) Color.WHITE else Color.BLACK, 0.12f))
        set(Theme.key_chats_pinnedOverlay, ColorUtils.setAlphaComponent(uiAccent, if (dark) 36 else 24))
        set(Theme.key_chats_actionMessage, uiAccent)
        set(Theme.key_chats_nameMessage, senderAccent)
        set(Theme.key_chats_nameMessage_threeLines, senderAccent)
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
        val cached = cachedPalette
        if (cached != null && cachedAppDark == appDark && cachedAppBg == appBg) {
            return cached
        }
        val acc = currentAccent()
        val surf = currentSurface()

        val isWhiteAccent = acc.id == "white"
        val effectiveAccent = resolveContrastAccent(acc, appDark)

        val hubDark = appDark
        val hubBg: Int
        val hubCardBg: Int
        val hubCardStroke: Int
        val hubPillBg: Int
        if (!hubDark) {
            val lightTint = surfaceLightTint(surf.id, effectiveAccent)
            val strokeAccent = if (isWhiteAccent) 0xFF64748B.toInt() else effectiveAccent
            hubBg = ColorUtils.blendARGB(0xFFF5F7FB.toInt(), lightTint, if (isWhiteAccent) 0.02f else 0.055f)
            hubCardBg = ColorUtils.blendARGB(0xFFFFFFFF.toInt(), lightTint, if (isWhiteAccent) 0.01f else 0.04f)
            hubCardStroke = ColorUtils.setAlphaComponent(strokeAccent, if (isWhiteAccent) 54 else 92)
            hubPillBg = ColorUtils.blendARGB(0xFCFFFFFF.toInt(), lightTint, 0.03f)
        } else {
            val darkSurf = if (surf.isDark) surf else SURFACES[0]
            hubBg = if (isWhiteAccent) 0xFF0D1016.toInt() else darkSurf.hubBg
            val cardTint = when (darkSurf.id) {
                "obsidian_neon" -> 0xFF6366F1.toInt()
                "northern_lights" -> 0xFF14B8A6.toInt()
                "dark_amber" -> 0xFFD97706.toInt()
                else -> effectiveAccent
            }
            val strokeTint = when (darkSurf.id) {
                "obsidian_neon" -> 0xFF818CF8.toInt()
                "northern_lights" -> 0xFF2DD4BF.toInt()
                "dark_amber" -> 0xFFF59E0B.toInt()
                else -> effectiveAccent
            }
            hubCardBg = ColorUtils.blendARGB(darkSurf.cardBg, cardTint, when (darkSurf.id) {
                "neon", "obsidian_neon" -> 0.12f
                "northern_lights", "dark_amber" -> 0.11f
                else -> 0.08f
            })
            hubCardStroke = ColorUtils.setAlphaComponent(
                ColorUtils.blendARGB(darkSurf.cardStroke, strokeTint, 0.55f),
                if (darkSurf.id == "neon" || darkSurf.id == "obsidian_neon") 160 else 132
            )
            hubPillBg = darkSurf.pillBg
        }

        val hubTitle = if (hubDark) 0xFFF8FAFC.toInt() else 0xFF0F172A.toInt()
        val hubSubtitle = if (hubDark) 0xFF9AA5B8.toInt() else 0xFF5A6577.toInt()
        val hubIconBg = if (hubDark) {
            ColorUtils.blendARGB(0xFF1A1E2A.toInt(), effectiveAccent, 0.24f)
        } else {
            ColorUtils.blendARGB(0xFFF1F5F9.toInt(), effectiveAccent, 0.14f)
        }
        val onAccent = if (ColorUtils.calculateLuminance(effectiveAccent) > 0.60) {
            0xFF0F172A.toInt()
        } else {
            0xFFFFFFFF.toInt()
        }
        val accentChipTint = ColorUtils.setAlphaComponent(effectiveAccent, if (hubDark) 48 else 34)

        // Rich, crisp chat cards (zero muddy grey; dark and light themes both showcase the chosen accent!)
        val chatListBase: Int
        val chatCardBase: Int
        val chatStrokeBase: Int
        val pinnedCardBg: Int
        val pinnedCardStroke: Int
        val pinRatio = pinnedIntensity.coerceIn(0, 100) / 100f
        val pinnedAccent = resolvePinnedAccentColor(effectiveAccent, appDark)
        val cardBaseTint = if (isWhiteAccent) {
            if (appDark) 0xFFE2E8F0.toInt() else 0xFF334155.toInt()
        } else {
            effectiveAccent
        }

        if (appDark) {
            val styleMatchDark = if (surf.isDark) surf else SURFACES[0]
            val surfaceMoodColor = when (styleMatchDark.id) {
                "obsidian_neon" -> 0xFF6366F1.toInt()
                "northern_lights" -> 0xFF14B8A6.toInt()
                "dark_amber" -> 0xFFD97706.toInt()
                else -> cardBaseTint
            }
            chatListBase = ColorUtils.blendARGB(styleMatchDark.hubBg, surfaceMoodColor, 0.04f)
            val tintRatio = when (styleMatchDark.id) {
                "neon", "obsidian_neon" -> 0.16f
                "red_black", "northern_lights", "dark_amber" -> 0.14f
                else -> 0.12f
            }
            chatCardBase = ColorUtils.blendARGB(styleMatchDark.cardBg, surfaceMoodColor, tintRatio)
            chatStrokeBase = ColorUtils.setAlphaComponent(
                ColorUtils.blendARGB(styleMatchDark.cardStroke, surfaceMoodColor, 0.55f),
                128
            )
            val pinFillBlend = 0.08f + pinRatio * 0.37f
            val pinStrokeBase = ColorUtils.blendARGB(pinnedAccent, Color.WHITE, pinRatio * 0.18f)
            val pinStrokeAlpha = (128 + pinRatio * 120f).toInt().coerceIn(0, 255)
            pinnedCardBg = ColorUtils.blendARGB(chatCardBase, pinnedAccent, pinFillBlend)
            pinnedCardStroke = ColorUtils.setAlphaComponent(pinStrokeBase, pinStrokeAlpha)
        } else {
            val surfaceTint = surfaceLightTint(surf.id, effectiveAccent)
            val lightAccentForChat = if (isWhiteAccent) 0xFF475569.toInt() else effectiveAccent
            chatListBase = ColorUtils.blendARGB(0xFFF4F6FA.toInt(), surfaceTint, if (isWhiteAccent) 0.02f else 0.048f)
            chatCardBase = ColorUtils.blendARGB(Color.WHITE, lightAccentForChat, if (isWhiteAccent) 0.03f else 0.088f)
            chatStrokeBase = ColorUtils.setAlphaComponent(lightAccentForChat, if (isWhiteAccent) 72 else 118)
            val pinFillBlend = if (pinnedColorId == "ice_white") (0.04f + pinRatio * 0.11f) else (0.06f + pinRatio * 0.24f)
            val pinStrokeAlpha = (124 + pinRatio * 124f).toInt().coerceIn(0, 255)
            pinnedCardBg = ColorUtils.blendARGB(Color.WHITE, pinnedAccent, pinFillBlend)
            pinnedCardStroke = ColorUtils.setAlphaComponent(pinnedAccent, pinStrokeAlpha)
        }

        val chatTitleText = if (appDark) 0xFFF8FAFC.toInt() else 0xFF111111.toInt()
        val chatMessageText = if (appDark) 0xFFC2CBD9.toInt() else 0xFF3E4552.toInt()
        val pinnedStripe = ColorUtils.blendARGB(
            chatStrokeBase,
            ColorUtils.blendARGB(pinnedAccent, if (appDark) Color.WHITE else Color.BLACK, 0.08f),
            0.35f + pinRatio * 0.65f
        )

        val bottomPillBg = if (appDark) {
            ColorUtils.blendARGB(0xF511131B.toInt(), pinnedAccent, 0.06f)
        } else {
            ColorUtils.blendARGB(0xFAFFFFFF.toInt(), effectiveAccent, if (isWhiteAccent) 0.02f else 0.07f)
        }
        val bottomPillStroke = if (appDark) {
            ColorUtils.setAlphaComponent(effectiveAccent, 118)
        } else {
            ColorUtils.setAlphaComponent(if (isWhiteAccent) 0xFF94A3B8.toInt() else effectiveAccent, 98)
        }
        val bottomActiveChip = if (appDark) {
            ColorUtils.setAlphaComponent(pinnedAccent, 68)
        } else {
            ColorUtils.blendARGB(Color.WHITE, pinnedAccent, 0.16f)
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
            hubPillStroke = ColorUtils.setAlphaComponent(effectiveAccent, if (hubDark) 104 else 88),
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
        cachedPalette = result
        return result
    }
}
