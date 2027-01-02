package org.telegram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.ColorUtils;

import com.th3nekit.finegram.tswan.TswanAppearanceConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.utils.wallpaper.WallpaperFiles;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public final class TswanWallpaperPresets {

    public static final int CATEGORY_ALL = -1;
    public static final int CATEGORY_CRIMSON = 0;
    public static final int CATEGORY_CLASSIC = 1;
    public static final int CATEGORY_EXTRA = 2;

    /** @deprecated Use {@link #CATEGORY_CRIMSON}. */
    @Deprecated public static final int CATEGORY_GLASS = CATEGORY_CRIMSON;
    /** @deprecated Use {@link #CATEGORY_CLASSIC}. */
    @Deprecated public static final int CATEGORY_ART = CATEGORY_CLASSIC;
    /** @deprecated Use {@link #CATEGORY_EXTRA}. */
    @Deprecated public static final int CATEGORY_MINIMAL = CATEGORY_EXTRA;

    public static final String DEFAULT_PRESET_ID = "obsidian_red_doodles";
    public static final String SLUG_PREFIX = "tswanfine_doodle_v3_";

    public static final int[] TINT_COLORS = {
            0,
            0xFFFF1744,
            0xFFFF5C8A,
            0xFFFF9100,
            0xFFFACC15,
            0xFF2EE6A6,
            0xFF00F5FF,
            0xFF3B82F6,
            0xFFA855F7,
            0xFF94A3B8
    };

    public static final String[] TINT_NAMES = {
            "Оригинал",
            "Алый",
            "Рубин",
            "Янтарь",
            "Золото",
            "Аврора",
            "Циан",
            "Сапфир",
            "Аметист",
            "Платина"
    };

    private static final int RENDER_WIDTH = 1080;
    private static final int RENDER_HEIGHT = 1920;
    private static final int FULL_TILE_SIZE = 540;
    private static final int PREVIEW_TILE_SIZE = 360;
    private static final int DEFAULT_PREVIEW_BRIGHTNESS = 68;
    private static final int DEFAULT_PREVIEW_DIM = 0;

    private static final int MOTIF_GAMING = 0;
    private static final int MOTIF_MESSENGER = 1;
    private static final int MOTIF_SPACE = 2;
    private static final int MOTIF_MATH = 3;
    private static final int MOTIF_MAGIC = 4;
    private static final int MOTIF_FOREST = 5;
    private static final int MOTIF_ARCADE = 6;
    private static final int MOTIF_WINTER = 7;
    private static final int MOTIF_COSMIC_CATS = 8;
    private static final int MOTIF_MUSIC = 9;
    private static final int MOTIF_TECH = 10;
    private static final int MOTIF_LUXURY = 11;

    public static final class Preset {
        public final String id;
        public final String title;
        public final int category;
        public final String categoryLabel;
        public final boolean isDarkBackdrop;
        public final int[] bgColors;
        public final int[] neonColors;
        public final int motifGroup;
        private final int artworkRes;

        Preset(String id, String title, int category, String categoryLabel, boolean isDarkBackdrop,
               int[] bgColors, int[] neonColors, int motifGroup) {
            this(id, title, category, categoryLabel, isDarkBackdrop, bgColors, neonColors, motifGroup, 0);
        }

        Preset(String id, String title, int category, String categoryLabel, int[] bgColors, int glowColor, int artworkRes) {
            this(id, title, category, categoryLabel, true, bgColors, new int[]{glowColor}, -1, artworkRes);
        }

        Preset(String id, String title, int category, String categoryLabel, boolean isDarkBackdrop,
               int[] bgColors, int[] neonColors, int motifGroup, int artworkRes) {
            this.id = id;
            this.title = title;
            this.category = category;
            this.categoryLabel = categoryLabel;
            this.isDarkBackdrop = isDarkBackdrop;
            this.bgColors = bgColors;
            this.neonColors = neonColors;
            this.motifGroup = motifGroup;
            this.artworkRes = artworkRes;
        }
    }

    public static final Preset[] PRESETS = {
            // === TswanFine red-black series (4) ===
            new Preset("crimson_gaming", "Crimson Gaming", CATEGORY_CRIMSON, "TswanFine", true,
                    new int[]{0xFF000000},
                    new int[]{0xFFFF1744, 0xFFFF2A2A, 0xFFFF5E1A, 0xFFFF1E56},
                    MOTIF_GAMING),
            new Preset("obsidian_red_doodles", "Obsidian Red Doodles", CATEGORY_CRIMSON, "TswanFine", true,
                    new int[]{0xFF000000},
                    new int[]{0xFFFF1A40, 0xFFE11D48, 0xFFFF3B6B, 0xFFB91C4A},
                    MOTIF_MESSENGER),
            new Preset("blood_cyber_space", "Blood Cyber Space", CATEGORY_CRIMSON, "TswanFine", true,
                    new int[]{0xFF000000},
                    new int[]{0xFFFF1744, 0xFFC50E29, 0xFF880E2F, 0xFFE11D48},
                    MOTIF_SPACE),
            new Preset("dark_ruby_mesh", "Dark Ruby Mesh", CATEGORY_CRIMSON, "TswanFine", true,
                    new int[]{0xFF14040A, 0xFF330816, 0xFF0B0206},
                    new int[]{0xFFFF8CA8, 0xFFFFB4C8, 0xFFE86A8D, 0xFFD94A73},
                    MOTIF_MESSENGER),

            // === Classic reference series (8) ===
            new Preset("neon_pulse_gradient", "Neon Pulse Gradient", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF0E4D7A, 0xFF382670, 0xFF0C6A82},
                    new int[]{0xFFB8ECFF, 0xFFD8D0FF, 0xFF88F4EE, 0xFFC7E4FF},
                    MOTIF_MESSENGER),
            new Preset("deep_galaxy_scifi", "Deep Galaxy Sci-Fi", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF000000},
                    new int[]{0xFF38BDF8, 0xFF3B82F6, 0xFF6366F1, 0xFFA855F7},
                    MOTIF_SPACE),
            new Preset("math_formulas", "Math & Formulas", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF000000},
                    new int[]{0xFFA3E635, 0xFFD9F99D, 0xFF84CC16, 0xFFFACC15},
                    MOTIF_MATH),
            new Preset("neon_magic_dreams", "Neon Magic & Dreams", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF000000},
                    new int[]{0xFFC084FC, 0xFFD946EF, 0xFFF472B6, 0xFFFF3D9A},
                    MOTIF_MAGIC),
            new Preset("mystic_forest", "Mystic Forest", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF000000},
                    new int[]{0xFFFACC15, 0xFFF59E0B, 0xFFA3B820, 0xFF84CC16},
                    MOTIF_FOREST),
            new Preset("retro_arcade_neon", "Retro Arcade Neon", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF000000},
                    new int[]{0xFF4ADE80, 0xFFFACC15, 0xFFFB7185, 0xFFC084FC, 0xFF22D3EE},
                    MOTIF_ARCADE),
            new Preset("winter_frost_crystals", "Winter Frost Crystals", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF000000},
                    new int[]{0xFF7DD3FC, 0xFF38BDF8, 0xFF818CF8, 0xFFBAE6FD},
                    MOTIF_WINTER),
            new Preset("cosmic_cats_rockets", "Cosmic Cats & Rockets", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF000000},
                    new int[]{0xFFFBBF24, 0xFFFB923C, 0xFF2DD4BF, 0xFF38BDF8},
                    MOTIF_COSMIC_CATS),

            // === Extra stylish series (5) ===
            new Preset("music_beats", "Music & Beats", CATEGORY_EXTRA, "Ещё", true,
                    new int[]{0xFF000000},
                    new int[]{0xFFFF2E63, 0xFFEC4899, 0xFFA855F7, 0xFF6366F1},
                    MOTIF_MUSIC),
            new Preset("cyber_tech_code", "Cyber Tech & Code", CATEGORY_EXTRA, "Ещё", true,
                    new int[]{0xFF000000},
                    new int[]{0xFF10B981, 0xFF00E676, 0xFF14B8A6, 0xFF22D3EE},
                    MOTIF_TECH),
            new Preset("gold_luxury_pattern", "Gold Luxury Pattern", CATEGORY_EXTRA, "Ещё", true,
                    new int[]{0xFF050507},
                    new int[]{0xFFFDE68A, 0xFFF59E0B, 0xFFD97706, 0xFFFEF3C7},
                    MOTIF_LUXURY),

            // === v1.2.0 new neon doodle presets (6) ===
            new Preset("crimson_sakura", "Crimson Sakura", CATEGORY_CRIMSON, "TswanFine", true,
                    new int[]{0xFF0A0308, 0xFF1F0714, 0xFF080206},
                    new int[]{0xFFFF4D8D, 0xFFFF99C2, 0xFFFF1E56, 0xFFF472B6},
                    MOTIF_MAGIC),
            new Preset("neon_katana_red", "Neon Katana Red", CATEGORY_CRIMSON, "TswanFine", true,
                    new int[]{0xFF050205},
                    new int[]{0xFFFF1744, 0xFFFF6D00, 0xFFFF2A5F, 0xFFFFB703},
                    MOTIF_GAMING),
            new Preset("emerald_aurora_doodles", "Emerald Aurora", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF031411, 0xFF062926, 0xFF020C0C},
                    new int[]{0xFF2EE6A6, 0xFF00F5D4, 0xFF38BDF8, 0xFF34D399},
                    MOTIF_FOREST),
            new Preset("solar_amber_cosmos", "Solar Amber Cosmos", CATEGORY_CLASSIC, "Классика", true,
                    new int[]{0xFF0A0602},
                    new int[]{0xFFFFC857, 0xFFFF8F00, 0xFFFF5E1A, 0xFFFDE68A},
                    MOTIF_SPACE),
            new Preset("tokyo_cyber_nights", "Tokyo Cyber Nights", CATEGORY_EXTRA, "Ещё", true,
                    new int[]{0xFF070316, 0xFF190A36, 0xFF050918},
                    new int[]{0xFFFF007F, 0xFF00F5FF, 0xFFA855F7, 0xFFFF4D8D},
                    MOTIF_TECH),
            new Preset("platinum_ice_minimal", "Platinum Ice Lines", CATEGORY_EXTRA, "Ещё", true,
                    new int[]{0xFF05070B, 0xFF0E1420, 0xFF06080D},
                    new int[]{0xFFE2E8F0, 0xFF93C5FD, 0xFFCBD5E1, 0xFFBAE6FD},
                    MOTIF_LUXURY),

            // Keep the original preset indices stable. Show the new collection first in the gallery.
            new Preset("liquid_glass", "Liquid Glass", CATEGORY_CRIMSON, "TswanFine",
                    new int[]{0xFF07121D, 0xFF1B1631, 0xFF071A24}, 0xFF7DEBFF, R.drawable.tswan_wall_liquid_glass),
            new Preset("aurora_silk", "Aurora Silk", CATEGORY_CRIMSON, "TswanFine",
                    new int[]{0xFF06151D, 0xFF142A3D, 0xFF17132E}, 0xFF62FFD2, R.drawable.tswan_wall_aurora_silk),
            new Preset("obsidian_velvet", "Obsidian Velvet", CATEGORY_CRIMSON, "TswanFine",
                    new int[]{0xFF030407, 0xFF141522, 0xFF080A12}, 0xFF94A3B8, R.drawable.tswan_wall_obsidian_velvet),
            new Preset("deep_ruby_mist", "Deep Ruby Mist", CATEGORY_CRIMSON, "TswanFine",
                    new int[]{0xFF130309, 0xFF3B0B26, 0xFF10030D}, 0xFFFF5C8A, R.drawable.tswan_wall_deep_ruby_mist),
            new Preset("northern_glow", "Northern Glow", CATEGORY_CLASSIC, "Классика",
                    new int[]{0xFF031517, 0xFF092C36, 0xFF0D1832}, 0xFF5EEAD4, R.drawable.tswan_wall_northern_glow),
            new Preset("cyber_horizon", "Cyber Horizon", CATEGORY_CLASSIC, "Классика",
                    new int[]{0xFF050713, 0xFF101A3D, 0xFF210D34}, 0xFF00F5FF, R.drawable.tswan_wall_cyber_horizon),
            new Preset("midnight_nebula", "Midnight Nebula", CATEGORY_CLASSIC, "Классика",
                    new int[]{0xFF02030B, 0xFF0A1232, 0xFF170A2A}, 0xFF5DA9FF, R.drawable.tswan_wall_midnight_nebula),
            new Preset("eclipse_silk", "Eclipse Silk", CATEGORY_CLASSIC, "Классика",
                    new int[]{0xFF05070D, 0xFF1A1327, 0xFF0B0B16}, 0xFFFDE68A, R.drawable.tswan_wall_eclipse_silk),
            new Preset("carbon_waves", "Carbon Waves", CATEGORY_EXTRA, "Ещё",
                    new int[]{0xFF050608, 0xFF15171C, 0xFF080A0F}, 0xFFCBD5E1, R.drawable.tswan_wall_carbon_waves),
            new Preset("frosted_prism", "Frosted Prism", CATEGORY_EXTRA, "Ещё",
                    new int[]{0xFF09111A, 0xFF172B43, 0xFF1B1731}, 0xFFBAE6FD, R.drawable.tswan_wall_frosted_prism),
            new Preset("gold_dust_dark", "Gold Dust Dark", CATEGORY_EXTRA, "Ещё",
                    new int[]{0xFF080605, 0xFF21150A, 0xFF0B0907}, 0xFFFDE68A, R.drawable.tswan_wall_gold_dust_dark),
            new Preset("platinum_silk", "Platinum Silk", CATEGORY_EXTRA, "Ещё",
                    new int[]{0xFF070A0F, 0xFF1B2635, 0xFF0B1119}, 0xFFE2E8F0, R.drawable.tswan_wall_platinum_silk)
    };

    private static final LruCache<String, Bitmap> MASK_CACHE = new LruCache<String, Bitmap>(6 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getAllocationByteCount() / 1024);
        }
    };

    private static final LruCache<String, Bitmap> PREVIEW_CACHE = new LruCache<String, Bitmap>(8 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getAllocationByteCount() / 1024);
        }
    };

    private static final Object MASK_LOCK = new Object();
    private static final Object PREVIEW_LOCK = new Object();
    private static final AtomicInteger SLIDER_APPLY_GEN = new AtomicInteger(0);
    private static final PorterDuffXfermode SRC_IN_MODE = new PorterDuffXfermode(PorterDuff.Mode.SRC_IN);

    private static final Typeface TF_MONO_BOLD = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);
    private static final Typeface TF_SANS_BOLD = Typeface.create("sans-serif-medium", Typeface.BOLD);
    private static final Typeface TF_MATH_ITALIC = Typeface.create("sans-serif", Typeface.ITALIC);

    private static volatile boolean legacyChecked = false;

    private TswanWallpaperPresets() {
    }

    public static Preset[] getPresets() {
        return PRESETS;
    }

    public static ArrayList<Integer> galleryIndices(int category) {
        ArrayList<Integer> indices = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < PRESETS.length; i++) {
                Preset preset = PRESETS[i];
                if ((preset.artworkRes != 0) != (pass == 0)) continue;
                if (category == CATEGORY_ALL || preset.category == category) indices.add(i);
            }
        }
        return indices;
    }

    public static int getPresetsCount() {
        return PRESETS.length;
    }

    public static int getCrimsonPresetsCount() {
        return countByCategory(CATEGORY_CRIMSON);
    }

    public static int getClassicPresetsCount() {
        return countByCategory(CATEGORY_CLASSIC);
    }

    public static int getExtraPresetsCount() {
        return countByCategory(CATEGORY_EXTRA);
    }

    public static int getGlassPresetsCount() {
        return getCrimsonPresetsCount();
    }

    public static int getArtPresetsCount() {
        return getClassicPresetsCount();
    }

    public static int getMinimalPresetsCount() {
        return getExtraPresetsCount();
    }

    private static int countByCategory(int category) {
        int c = 0;
        for (Preset p : PRESETS) {
            if (p.category == category) c++;
        }
        return c;
    }

    private static int findPresetIndex(String id) {
        if (TextUtils.isEmpty(id)) {
            return -1;
        }
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i].id.equals(id)) {
                return i;
            }
        }
        return -1;
    }

    public static boolean isValidPresetId(String id) {
        return findPresetIndex(id) >= 0;
    }

    public static boolean isValidPresetSlug(String slug) {
        if (TextUtils.isEmpty(slug) || !slug.startsWith(SLUG_PREFIX)) {
            return false;
        }
        return isValidPresetId(slug.substring(SLUG_PREFIX.length()));
    }

    public static int getCurrentPresetIndex() {
        migrateLegacyWallpaperIfNeeded(null);
        return findPresetIndex(TswanAppearanceConfig.getChatWallpaperPresetId());
    }

    public static String getCurrentPresetTitle() {
        int idx = getCurrentPresetIndex();
        return idx >= 0 ? PRESETS[idx].title : "Стандартные обои";
    }

    public static void migrateLegacyWallpaperIfNeeded(Activity activity) {
        if (legacyChecked) {
            return;
        }
        final String currentId = TswanAppearanceConfig.getChatWallpaperPresetId();
        final boolean stalePref = !TextUtils.isEmpty(currentId) && !isValidPresetId(currentId);
        final Theme.ThemeInfo activeTheme = Theme.getActiveTheme();
        boolean staleOverride = false;
        if (activeTheme != null && activeTheme.overrideWallpaper != null && !TextUtils.isEmpty(activeTheme.overrideWallpaper.slug)) {
            String slug = activeTheme.overrideWallpaper.slug;
            if (slug.startsWith("tswanfine_") && !isValidPresetSlug(slug)) {
                staleOverride = true;
            }
        }
        if (activeTheme != null) {
            legacyChecked = true;
        }
        if (stalePref || staleOverride) {
            TswanAppearanceConfig.selectChatWallpaperPreset(DEFAULT_PRESET_ID);
            if (activeTheme != null) {
                int fallbackIdx = findPresetIndex(DEFAULT_PRESET_ID);
                if (fallbackIdx < 0) fallbackIdx = 0;
                applySilentFallback(activeTheme, fallbackIdx);
            }
        }
    }

    private static void applySilentFallback(Theme.ThemeInfo theme, int index) {
        if (theme == null || index < 0 || index >= PRESETS.length) {
            return;
        }
        final Preset preset = PRESETS[index];
        final int brightness = clampPercent(TswanAppearanceConfig.getWallpaperPatternBrightness());
        final int dim = clampPercent(TswanAppearanceConfig.getWallpaperBgDim());
        final int tint = TswanAppearanceConfig.getWallpaperTint();
        final int glow = clampPercent(TswanAppearanceConfig.getWallpaperGlow());
        final Theme.ThemeAccent accent = theme.getAccent(false);
        final String fileName = theme.generateWallpaperName(accent, false);
        final String originalFileName = theme.generateWallpaperName(accent, true);
        final File wallpaperFile = WallpaperFiles.userPicture(fileName);
        final File originalFile = WallpaperFiles.userPicture(originalFileName);
        Utilities.globalQueue.postRunnable(() -> {
            Bitmap bitmap = null;
            boolean saved = false;
            try {
                bitmap = renderWallpaper(index, RENDER_WIDTH, RENDER_HEIGHT, brightness, dim, tint, glow, FULL_TILE_SIZE);
                saved = WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 95, wallpaperFile)
                        && WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 95, originalFile);
            } catch (Throwable ignored) {
            } finally {
                if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            }
            final boolean ok = saved;
            AndroidUtilities.runOnUIThread(() -> {
                if (!ok) {
                    if (theme.overrideWallpaper != null) {
                        theme.setOverrideWallpaper(null);
                    }
                    Theme.reloadWallpaper(true);
                    return;
                }
                Theme.OverrideWallpaperInfo info = new Theme.OverrideWallpaperInfo();
                info.fileName = fileName;
                info.originalFileName = originalFileName;
                info.slug = SLUG_PREFIX + preset.id;
                info.isBlurred = false;
                info.isMotion = false;
                info.intensity = 0f;
                theme.setOverrideWallpaper(info);
                TswanAppearanceConfig.selectChatWallpaperPreset(preset.id);
                Theme.reloadWallpaper(true);
            });
        });
    }

    public static void loadPreviewAsync(int index, Utilities.Callback<Bitmap> callback) {
        if (index < 0 || index >= PRESETS.length || callback == null) {
            return;
        }
        final int w = 198;
        final int h = 270;
        final String key = previewKey(PRESETS[index].id, DEFAULT_PREVIEW_BRIGHTNESS, DEFAULT_PREVIEW_DIM, w, h);
        Bitmap cached = PREVIEW_CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            callback.run(cached);
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            Bitmap bmp = renderLivePreviewBitmap(index, w, h, DEFAULT_PREVIEW_BRIGHTNESS, DEFAULT_PREVIEW_DIM);
            if (bmp != null && !bmp.isRecycled()) {
                AndroidUtilities.runOnUIThread(() -> callback.run(bmp));
            }
        });
    }

    public static Bitmap renderLivePreviewBitmap(int presetIndex, int w, int h, int brightness, int dim) {
        if (presetIndex < 0 || presetIndex >= PRESETS.length) {
            return null;
        }
        final int safeW = Math.max(64, w);
        final int safeH = Math.max(64, h);
        final int safeBright = clampPercent(brightness);
        final int safeDim = clampPercent(dim);
        final Preset preset = PRESETS[presetIndex];
        final String key = previewKey(preset.id, safeBright, safeDim, safeW, safeH);
        Bitmap cached = PREVIEW_CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        synchronized (PREVIEW_LOCK) {
            cached = PREVIEW_CACHE.get(key);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }
            Bitmap rendered = renderWallpaper(presetIndex, safeW, safeH, safeBright, safeDim, 0, 0, PREVIEW_TILE_SIZE);
            if (rendered != null && !rendered.isRecycled()) {
                PREVIEW_CACHE.put(key, rendered);
            }
            return rendered;
        }
    }

    private static String previewKey(String presetId, int brightness, int dim, int w, int h) {
        return presetId + "_" + brightness + "_" + dim + "_" + w + "x" + h;
    }

    public static String getTintTitle(int tint) {
        for (int i = 0; i < TINT_COLORS.length; i++) {
            if (TINT_COLORS[i] == tint) {
                return TINT_NAMES[i];
            }
        }
        return tint == 0 ? TINT_NAMES[0] : "Свой";
    }

    public static View createTintPaletteSection(Activity activity, TswanAppearanceConfig.Palette palette,
                                                int initialTint, Utilities.Callback<Integer> onSelected) {
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);

        final TextView valueTv = new TextView(activity);
        LinearLayout header = makeSliderHeader(activity, "Палитра оттенков", getTintTitle(initialTint), palette, valueTv);
        wrap.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 2, 0, 2, 6));

        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(2), AndroidUtilities.dp(2), AndroidUtilities.dp(2), AndroidUtilities.dp(2));

        final int[] selectedRef = {initialTint};
        final FrameLayout[] swatches = new FrameLayout[TINT_COLORS.length];
        final ImageView[] icons = new ImageView[TINT_COLORS.length];

        final Runnable updateSelection = () -> {
            valueTv.setText(getTintTitle(selectedRef[0]));
            for (int i = 0; i < TINT_COLORS.length; i++) {
                int c = TINT_COLORS[i];
                boolean isSel = selectedRef[0] == c;
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                if (c == 0) {
                    bg.setColor(palette.getHubBg());
                    bg.setStroke(AndroidUtilities.dp(isSel ? 2.2f : 1.1f),
                            isSel ? palette.getAccent() : palette.getHubCardStroke());
                    icons[i].setImageResource(isSel ? R.drawable.msg_select : R.drawable.msg_reset);
                    icons[i].setColorFilter(isSel ? palette.getAccent() : palette.getHubSubtitle());
                    icons[i].setVisibility(View.VISIBLE);
                } else {
                    bg.setColor(c);
                    boolean light = ColorUtils.calculateLuminance(c) > 0.55;
                    int strokeColor = isSel ? (light ? 0xFF0F172A : Color.WHITE) : 0x44FFFFFF;
                    bg.setStroke(AndroidUtilities.dp(isSel ? 2.4f : 1f), strokeColor);
                    icons[i].setImageResource(R.drawable.msg_select);
                    icons[i].setColorFilter(light ? 0xFF0F172A : Color.WHITE);
                    icons[i].setVisibility(isSel ? View.VISIBLE : View.GONE);
                }
                swatches[i].setBackground(bg);
            }
        };

        for (int i = 0; i < TINT_COLORS.length; i++) {
            final int color = TINT_COLORS[i];
            FrameLayout swatch = new FrameLayout(activity);
            swatch.setContentDescription(TINT_NAMES[i]);
            ImageView icon = new ImageView(activity);
            icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            swatch.addView(icon, LayoutHelper.createFrame(15, 15, Gravity.CENTER));
            swatches[i] = swatch;
            icons[i] = icon;
            swatch.setOnClickListener(v -> {
                selectedRef[0] = color;
                updateSelection.run();
                if (onSelected != null) {
                    onSelected.run(color);
                }
            });
            row.addView(swatch, LayoutHelper.createLinear(28, 28, 0, 0, i == TINT_COLORS.length - 1 ? 0 : 8, 0));
        }
        updateSelection.run();
        hsv.addView(row, new HorizontalScrollView.LayoutParams(
                HorizontalScrollView.LayoutParams.WRAP_CONTENT, HorizontalScrollView.LayoutParams.WRAP_CONTENT));
        wrap.addView(hsv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return wrap;
    }

    public static void showPicker(BaseFragment fragment) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        migrateLegacyWallpaperIfNeeded(fragment.getParentActivity());
        final Activity activity = fragment.getParentActivity();
        final TswanAppearanceConfig.Palette palette = TswanAppearanceConfig.resolvePalette(fragment.getResourceProvider());
        final AlertDialog[] dialogRef = new AlertDialog[1];
        final int[] activeFilter = {CATEGORY_ALL};
        final int selected = getCurrentPresetIndex();
        final int previewIndex = selected >= 0 ? selected : galleryIndices(CATEGORY_ALL).get(0);
        final int[] brightnessState = {clampPercent(TswanAppearanceConfig.getWallpaperPatternBrightness())};
        final int[] dimState = {clampPercent(TswanAppearanceConfig.getWallpaperBgDim())};
        final int[] tintState = {TswanAppearanceConfig.getWallpaperTint()};
        final int[] glowState = {clampPercent(TswanAppearanceConfig.getWallpaperGlow())};

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        // Live mini preview banner with chat bubbles
        FrameLayout previewBox = new FrameLayout(activity);
        GradientDrawable previewBorder = new GradientDrawable();
        previewBorder.setCornerRadius(AndroidUtilities.dp(14));
        previewBorder.setColor(Color.BLACK);
        previewBorder.setStroke(AndroidUtilities.dp(1), palette.getHubCardStroke());
        previewBox.setBackground(previewBorder);
        previewBox.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), AndroidUtilities.dp(14));
            }
        });
        previewBox.setClipToOutline(true);

        LivePreview previewImg = new LivePreview(activity, previewIndex);
        previewBox.addView(previewImg, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout bubblePreview = new LinearLayout(activity);
        bubblePreview.setOrientation(LinearLayout.VERTICAL);
        bubblePreview.setGravity(Gravity.CENTER_VERTICAL);
        bubblePreview.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8));

        TextView inBubble = new TextView(activity);
        inBubble.setText("Как тебе новые обои?");
        inBubble.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
        inBubble.setTextColor(Color.WHITE);
        inBubble.setPadding(AndroidUtilities.dp(9), AndroidUtilities.dp(4), AndroidUtilities.dp(9), AndroidUtilities.dp(4));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setCornerRadius(AndroidUtilities.dp(10));
        inBg.setColor(0xD91A1C24);
        inBubble.setBackground(inBg);
        bubblePreview.addView(inBubble, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.START, 0, 0, 0, 5));

        TextView outBubble = new TextView(activity);
        outBubble.setText("Выглядят шикарно!");
        outBubble.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
        outBubble.setTextColor(palette.getOnAccent());
        outBubble.setPadding(AndroidUtilities.dp(9), AndroidUtilities.dp(4), AndroidUtilities.dp(9), AndroidUtilities.dp(4));
        GradientDrawable outBg = new GradientDrawable();
        outBg.setCornerRadius(AndroidUtilities.dp(10));
        outBg.setColor(palette.getAccent());
        outBubble.setBackground(outBg);
        bubblePreview.addView(outBubble, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.END, 0, 0, 0, 0));

        previewBox.addView(bubblePreview, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        final TextView previewBadge = new TextView(activity);
        previewBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10f);
        previewBadge.setTypeface(AndroidUtilities.bold());
        previewBadge.setTextColor(Color.WHITE);
        previewBadge.setPadding(AndroidUtilities.dp(7), AndroidUtilities.dp(2), AndroidUtilities.dp(7), AndroidUtilities.dp(2));
        GradientDrawable badgePill = new GradientDrawable();
        badgePill.setCornerRadius(AndroidUtilities.dp(8));
        badgePill.setColor(0xAA000000);
        previewBadge.setBackground(badgePill);
        previewBox.addView(previewBadge, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.START, 8, 6, 0, 0));

        previewBadge.setText(PRESETS[previewIndex].title);
        final Runnable refreshLivePreview = () -> previewImg.setSettings(brightnessState[0], dimState[0],
                tintState[0], glowState[0]);

        container.addView(previewBox, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 74, 12, 4, 12, 8));

        // Sliders card
        LinearLayout slidersBox = new LinearLayout(activity);
        slidersBox.setOrientation(LinearLayout.VERTICAL);
        slidersBox.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(6), AndroidUtilities.dp(10), AndroidUtilities.dp(6));
        GradientDrawable sliderBg = new GradientDrawable();
        sliderBg.setCornerRadius(AndroidUtilities.dp(12));
        sliderBg.setColor(palette.getHubCardBg());
        sliderBg.setStroke(AndroidUtilities.dp(1), palette.getHubCardStroke());
        slidersBox.setBackground(sliderBg);

        final ColorStateList accentTint = ColorStateList.valueOf(palette.getAccent());
        final ColorStateList trackTint = ColorStateList.valueOf(ColorUtils.setAlphaComponent(palette.getAccent(), 64));

        final TextView brightValue = new TextView(activity);
        LinearLayout brightHeader = makeSliderHeader(activity, "Яркость узора", brightnessState[0] + "%", palette, brightValue);
        SeekBar brightSeek = makeThemedSeekBar(activity, brightnessState[0], accentTint, trackTint);
        brightSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                brightnessState[0] = clampPercent(progress);
                brightValue.setText(brightnessState[0] + "%");
                if (fromUser) {
                    refreshLivePreview.run();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                TswanAppearanceConfig.setWallpaperPatternBrightness(brightnessState[0]);
                applyCurrentSliderSettings(activity, null);
            }
        });
        slidersBox.addView(brightHeader, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        slidersBox.addView(brightSeek, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

        final TextView dimValue = new TextView(activity);
        LinearLayout dimHeader = makeSliderHeader(activity, "Затемнение фона", dimState[0] + "%", palette, dimValue);
        SeekBar dimSeek = makeThemedSeekBar(activity, dimState[0], accentTint, trackTint);
        dimSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                dimState[0] = clampPercent(progress);
                dimValue.setText(dimState[0] + "%");
                if (fromUser) {
                    refreshLivePreview.run();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                TswanAppearanceConfig.setWallpaperBgDim(dimState[0]);
                applyCurrentSliderSettings(activity, null);
            }
        });
        slidersBox.addView(dimHeader, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        slidersBox.addView(dimSeek, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

        final TextView glowValue = new TextView(activity);
        LinearLayout glowHeader = makeSliderHeader(activity, "Мягкое свечение", glowState[0] + "%", palette, glowValue);
        SeekBar glowSeek = makeThemedSeekBar(activity, glowState[0], accentTint, trackTint);
        glowSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                glowState[0] = clampPercent(progress);
                glowValue.setText(glowState[0] + "%");
                if (fromUser) {
                    refreshLivePreview.run();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                TswanAppearanceConfig.setWallpaperGlow(glowState[0]);
                applyCurrentSliderSettings(activity, null);
            }
        });
        slidersBox.addView(glowHeader, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        slidersBox.addView(glowSeek, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

        View tintSection = createTintPaletteSection(activity, palette, tintState[0], color -> {
            tintState[0] = color;
            TswanAppearanceConfig.setWallpaperTint(color);
            refreshLivePreview.run();
            applyCurrentSliderSettings(activity, null);
        });
        slidersBox.addView(tintSection, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        container.addView(slidersBox, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 12, 0, 12, 8));

        LinearLayout filterRow = new LinearLayout(activity);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(2), AndroidUtilities.dp(12), AndroidUtilities.dp(8));

        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(false);
        scrollView.setClipToPadding(false);

        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        final int bottomInset = Math.max(0, AndroidUtilities.navigationBarHeight);
        rows.setPadding(AndroidUtilities.dp(12), 0, AndroidUtilities.dp(12), AndroidUtilities.dp(14) + bottomInset);
        scrollView.addView(rows, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        final TextView[] filterBtns = new TextView[4];
        final int[] filterCats = {CATEGORY_ALL, CATEGORY_CRIMSON, CATEGORY_CLASSIC, CATEGORY_EXTRA};
        final String[] filterLabels = {
                "Все (" + PRESETS.length + ")",
                "TswanFine",
                "Классика",
                "Ещё"
        };

        final Runnable rebuildRows = () -> {
            rows.removeAllViews();
            final String activePresetId = TswanAppearanceConfig.getChatWallpaperPresetId();

            for (int f = 0; f < 4; f++) {
                boolean sel = activeFilter[0] == filterCats[f];
                GradientDrawable chipBg = new GradientDrawable();
                chipBg.setCornerRadius(AndroidUtilities.dp(16));
                chipBg.setColor(sel ? palette.getAccent() : palette.getHubCardBg());
                chipBg.setStroke(AndroidUtilities.dp(1), sel ? palette.getAccent() : palette.getHubCardStroke());
                filterBtns[f].setBackground(chipBg);
                filterBtns[f].setTextColor(sel ? palette.getOnAccent() : palette.getHubTitle());
            }

            // Reset option
            LinearLayout resetRow = new LinearLayout(activity);
            resetRow.setOrientation(LinearLayout.HORIZONTAL);
            resetRow.setGravity(Gravity.CENTER_VERTICAL);
            resetRow.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(9), AndroidUtilities.dp(12), AndroidUtilities.dp(9));
            GradientDrawable resetBg = new GradientDrawable();
            resetBg.setCornerRadius(AndroidUtilities.dp(14));
            resetBg.setColor(palette.getHubCardBg());
            resetBg.setStroke(AndroidUtilities.dp(1), palette.getHubCardStroke());
            resetRow.setBackground(resetBg);

            TextView resetTitle = new TextView(activity);
            resetTitle.setText("Сбросить на стандартные обои");
            resetTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
            resetTitle.setTextColor(palette.getHubTitle());
            resetTitle.setSingleLine(true);
            resetTitle.setEllipsize(TextUtils.TruncateAt.END);
            resetRow.addView(resetTitle, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
            resetRow.setOnClickListener(v -> {
                resetToDefault(activity);
                if (dialogRef[0] != null) dialogRef[0].dismiss();
            });
            rows.addView(resetRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 10));

            ArrayList<Integer> matched = galleryIndices(activeFilter[0]);
            for (int i = 0; i < matched.size(); i += 3) {
                LinearLayout gridRow = new LinearLayout(activity);
                gridRow.setOrientation(LinearLayout.HORIZONTAL);
                for (int c = 0; c < 3; c++) {
                    int idxPos = i + c;
                    if (idxPos < matched.size()) {
                        final int presetIndex = matched.get(idxPos);
                        final Preset p = PRESETS[presetIndex];
                        final boolean isSelected = p.id.equals(activePresetId);
                        View tile = createPreviewTile(activity, presetIndex, p, isSelected, palette, () -> {
                            applyByIndex(activity, presetIndex, null);
                            if (dialogRef[0] != null) dialogRef[0].dismiss();
                        });
                        gridRow.addView(tile, LayoutHelper.createLinear(0, 130, 1f,
                                c == 0 ? 0 : 4, 0, c == 2 ? 0 : 4, 0));
                    } else {
                        gridRow.addView(new View(activity), LayoutHelper.createLinear(0, 1, 1f,
                                c == 0 ? 0 : 4, 0, c == 2 ? 0 : 4, 0));
                    }
                }
                rows.addView(gridRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
            }
        };

        for (int f = 0; f < 4; f++) {
            final int cat = filterCats[f];
            TextView btn = new TextView(activity);
            btn.setText(filterLabels[f]);
            btn.setGravity(Gravity.CENTER);
            btn.setSingleLine(true);
            btn.setEllipsize(TextUtils.TruncateAt.END);
            btn.setTypeface(AndroidUtilities.bold());
            btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            btn.setPadding(AndroidUtilities.dp(5), AndroidUtilities.dp(7), AndroidUtilities.dp(5), AndroidUtilities.dp(7));
            btn.setOnClickListener(v -> {
                activeFilter[0] = cat;
                rebuildRows.run();
            });
            filterBtns[f] = btn;
            filterRow.addView(btn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f,
                    f == 0 ? 0 : 4, 0, f == 3 ? 0 : 4, 0));
        }

        int gridHeightDp = Math.max(220, Math.min(320,
                Math.round(AndroidUtilities.displaySize.y / AndroidUtilities.density) - 410));
        container.addView(filterRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        container.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, gridHeightDp));
        refreshLivePreview.run();
        rebuildRows.run();

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, fragment.getResourceProvider());
        builder.setTitle("Обои TswanFine (" + PRESETS.length + ")");
        builder.setView(container);
        builder.setNegativeButton("Закрыть", null);
        dialogRef[0] = builder.create();
        fragment.showDialog(dialogRef[0]);
    }

    private static LinearLayout makeSliderHeader(Activity activity, String label, String valueText,
                                                 TswanAppearanceConfig.Palette palette, TextView outValue) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView labelTv = new TextView(activity);
        labelTv.setText(label);
        labelTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        labelTv.setTextColor(palette.getHubTitle());
        labelTv.setTypeface(AndroidUtilities.bold());
        row.addView(labelTv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        outValue.setText(valueText);
        outValue.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        outValue.setTextColor(palette.getAccent());
        outValue.setTypeface(AndroidUtilities.bold());
        row.addView(outValue, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        return row;
    }

    private static SeekBar makeThemedSeekBar(Activity activity, int progress, ColorStateList accent, ColorStateList track) {
        SeekBar bar = new SeekBar(activity);
        bar.setMax(100);
        bar.setProgress(clampPercent(progress));
        bar.setThumbTintList(accent);
        bar.setProgressTintList(accent);
        bar.setProgressBackgroundTintList(track);
        return bar;
    }

    public static View createPreviewTile(Activity activity, int presetIndex, Preset preset, boolean isSelected,
                                         TswanAppearanceConfig.Palette palette, Runnable onClick) {
        FrameLayout card = new FrameLayout(activity);
        int baseFill = preset.bgColors.length > 0 ? preset.bgColors[0] : Color.BLACK;
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(AndroidUtilities.dp(14));
        cardBg.setColor(baseFill);
        cardBg.setStroke(AndroidUtilities.dp(isSelected ? 2.2f : 1f),
                isSelected ? palette.getAccent() : palette.getHubCardStroke());
        card.setBackground(cardBg);
        card.setClipToPadding(true);

        ImageView previewImg = new ImageView(activity);
        previewImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        previewImg.setTag(presetIndex);

        int[] placeholderColors;
        if (preset.bgColors.length >= 2) {
            placeholderColors = preset.bgColors;
        } else {
            int tint = preset.neonColors.length > 0 ? ColorUtils.setAlphaComponent(preset.neonColors[0], 56) : 0x22FFFFFF;
            placeholderColors = new int[]{baseFill, ColorUtils.compositeColors(tint, baseFill), baseFill};
        }
        GradientDrawable placeholder = new GradientDrawable(GradientDrawable.Orientation.TL_BR, placeholderColors);
        placeholder.setCornerRadius(AndroidUtilities.dp(13));
        previewImg.setImageDrawable(placeholder);
        card.addView(previewImg, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT,
                Gravity.FILL, 1.5f, 1.5f, 1.5f, 1.5f));

        final WeakReference<ImageView> imgRef = new WeakReference<>(previewImg);
        loadPreviewAsync(presetIndex, bmp -> {
            ImageView iv = imgRef.get();
            if (iv != null && bmp != null && !bmp.isRecycled() && Integer.valueOf(presetIndex).equals(iv.getTag())) {
                iv.setImageBitmap(bmp);
            }
        });

        FrameLayout labelScrim = new FrameLayout(activity);
        GradientDrawable scrimBg = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0xD9000000, 0x7A000000, 0x00000000});
        scrimBg.setCornerRadius(AndroidUtilities.dp(12));
        labelScrim.setBackground(scrimBg);

        TextView titleTv = new TextView(activity);
        titleTv.setText(preset.title);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.6f);
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextColor(Color.WHITE);
        titleTv.setMaxLines(2);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        labelScrim.addView(titleTv, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START, 6, 0, 6, 6));
        card.addView(labelScrim, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 56, Gravity.BOTTOM));

        if (isSelected) {
            FrameLayout badge = new FrameLayout(activity);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setShape(GradientDrawable.OVAL);
            badgeBg.setColor(palette.getAccent());
            badgeBg.setStroke(AndroidUtilities.dp(1.2f), Color.WHITE);
            badge.setBackground(badgeBg);
            ImageView check = new ImageView(activity);
            check.setImageResource(R.drawable.msg_select);
            check.setColorFilter(palette.getOnAccent());
            badge.addView(check, LayoutHelper.createFrame(14, 14, Gravity.CENTER));
            card.addView(badge, LayoutHelper.createFrame(22, 22, Gravity.TOP | Gravity.END, 0, 6, 6, 0));
        }

        card.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), AndroidUtilities.dp(14));
            }
        });
        card.setClipToOutline(true);
        card.setOnClickListener(v -> {
            if (onClick != null) onClick.run();
        });
        return card;
    }

    public static void resetToDefault(Activity activity) {
        resetToDefault(activity, null);
    }

    public static void resetToDefault(Activity activity, Runnable onDone) {
        if (activity == null) return;
        try {
            SLIDER_APPLY_GEN.incrementAndGet();
            Theme.ThemeInfo theme = Theme.getActiveTheme();
            if (theme != null) {
                theme.setOverrideWallpaper(null);
            }
            TswanAppearanceConfig.selectChatWallpaperPreset("");
            TswanAppearanceConfig.setWallpaperPatternBrightness(DEFAULT_PREVIEW_BRIGHTNESS);
            TswanAppearanceConfig.setWallpaperBgDim(DEFAULT_PREVIEW_DIM);
            TswanAppearanceConfig.setWallpaperTint(0);
            TswanAppearanceConfig.setWallpaperGlow(0);
            Theme.reloadWallpaper(true);
            TswanAppearanceConfig.applyGlobalPalette(false);
            Toast.makeText(activity, "Стандартные обои возвращены", Toast.LENGTH_SHORT).show();
            if (onDone != null) onDone.run();
        } catch (Throwable error) {
            showFailure(activity);
        }
    }

    public static void applyByIndex(Activity activity, int index, Runnable onApplied) {
        if (activity == null || index < 0 || index >= PRESETS.length) {
            return;
        }
        Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme == null) {
            return;
        }
        final int gen = SLIDER_APPLY_GEN.incrementAndGet();
        final Preset preset = PRESETS[index];
        final int brightness = clampPercent(TswanAppearanceConfig.getWallpaperPatternBrightness());
        final int dim = clampPercent(TswanAppearanceConfig.getWallpaperBgDim());
        final int tint = TswanAppearanceConfig.getWallpaperTint();
        final int glow = clampPercent(TswanAppearanceConfig.getWallpaperGlow());
        Theme.ThemeAccent accent = theme.getAccent(false);
        String fileName = theme.generateWallpaperName(accent, false);
        String originalFileName = theme.generateWallpaperName(accent, true);
        File wallpaperFile = WallpaperFiles.userPicture(fileName);
        File originalFile = WallpaperFiles.userPicture(originalFileName);
        WeakReference<Activity> activityRef = new WeakReference<>(activity);

        Utilities.globalQueue.postRunnable(() -> {
            if (gen != SLIDER_APPLY_GEN.get()) {
                return;
            }
            Bitmap bitmap = null;
            boolean saved = false;
            try {
                bitmap = renderWallpaper(index, RENDER_WIDTH, RENDER_HEIGHT, brightness, dim, tint, glow, FULL_TILE_SIZE);
                saved = WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 95, wallpaperFile)
                        && WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 95, originalFile);
            } catch (Throwable ignored) {
            } finally {
                if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            }
            if (!saved) {
                //noinspection ResultOfMethodCallIgnored
                wallpaperFile.delete();
                //noinspection ResultOfMethodCallIgnored
                originalFile.delete();
            }
            final boolean result = saved;
            AndroidUtilities.runOnUIThread(() -> {
                if (gen != SLIDER_APPLY_GEN.get()) {
                    return;
                }
                Activity currentActivity = activityRef.get();
                if (currentActivity == null || currentActivity.isFinishing() || currentActivity.isDestroyed()) return;
                if (!result || Theme.getActiveTheme() != theme) {
                    showFailure(currentActivity);
                    return;
                }
                try {
                    Theme.OverrideWallpaperInfo info = new Theme.OverrideWallpaperInfo();
                    info.fileName = fileName;
                    info.originalFileName = originalFileName;
                    info.slug = SLUG_PREFIX + preset.id;
                    info.isBlurred = false;
                    info.isMotion = false;
                    info.intensity = 0f;
                    theme.setOverrideWallpaper(info);
                    TswanAppearanceConfig.selectChatWallpaperPreset(preset.id);
                    Theme.reloadWallpaper(true);
                    TswanAppearanceConfig.applyGlobalPalette(false);
                    Toast.makeText(currentActivity, "Обои «" + preset.title + "» применены", Toast.LENGTH_SHORT).show();
                    if (onApplied != null) {
                        onApplied.run();
                    }
                } catch (Throwable error) {
                    showFailure(currentActivity);
                }
            });
        });
    }

    public static void applyCurrentSliderSettings(Activity activity, Runnable onDone) {
        if (activity == null) {
            if (onDone != null) onDone.run();
            return;
        }
        migrateLegacyWallpaperIfNeeded(activity);
        final int index = findPresetIndex(TswanAppearanceConfig.getChatWallpaperPresetId());
        if (index < 0) {
            if (onDone != null) onDone.run();
            return;
        }
        final Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme == null) {
            if (onDone != null) onDone.run();
            return;
        }
        final int gen = SLIDER_APPLY_GEN.incrementAndGet();
        final Preset preset = PRESETS[index];
        final int brightness = clampPercent(TswanAppearanceConfig.getWallpaperPatternBrightness());
        final int dim = clampPercent(TswanAppearanceConfig.getWallpaperBgDim());
        final int tint = TswanAppearanceConfig.getWallpaperTint();
        final int glow = clampPercent(TswanAppearanceConfig.getWallpaperGlow());
        Theme.ThemeAccent accent = theme.getAccent(false);
        String fileName = theme.generateWallpaperName(accent, false);
        String originalFileName = theme.generateWallpaperName(accent, true);
        File wallpaperFile = WallpaperFiles.userPicture(fileName);
        File originalFile = WallpaperFiles.userPicture(originalFileName);
        WeakReference<Activity> activityRef = new WeakReference<>(activity);

        Utilities.globalQueue.postRunnable(() -> {
            if (gen != SLIDER_APPLY_GEN.get()) {
                return;
            }
            Bitmap bitmap = null;
            boolean saved = false;
            try {
                bitmap = renderWallpaper(index, RENDER_WIDTH, RENDER_HEIGHT, brightness, dim, tint, glow, FULL_TILE_SIZE);
                saved = WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 95, wallpaperFile)
                        && WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 95, originalFile);
            } catch (Throwable ignored) {
            } finally {
                if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            }
            final boolean result = saved;
            AndroidUtilities.runOnUIThread(() -> {
                if (gen != SLIDER_APPLY_GEN.get()) {
                    return;
                }
                Activity currentActivity = activityRef.get();
                if (result && Theme.getActiveTheme() == theme) {
                    try {
                        Theme.OverrideWallpaperInfo info = new Theme.OverrideWallpaperInfo();
                        info.fileName = fileName;
                        info.originalFileName = originalFileName;
                        info.slug = SLUG_PREFIX + preset.id;
                        info.isBlurred = false;
                        info.isMotion = false;
                        info.intensity = 0f;
                        theme.setOverrideWallpaper(info);
                        Theme.reloadWallpaper(true);
                    } catch (Throwable ignored) {
                        if (currentActivity != null) showFailure(currentActivity);
                    }
                }
                if (onDone != null) {
                    onDone.run();
                }
            });
        });
    }

    private static int clampPercent(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private static void showFailure(Activity activity) {
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            Toast.makeText(activity, "Не удалось применить обои", Toast.LENGTH_SHORT).show();
        }
    }

    // =========================================================================
    //  Seamless Neon Outline Doodle Rendering Engine
    // =========================================================================

    private static Bitmap renderWallpaper(int index, int w, int h, int brightness, int dim, int tint, int glow, int tileSize) {
        final Preset p = PRESETS[index];
        final Bitmap output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(output);
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG | Paint.FILTER_BITMAP_FLAG);

        WallpaperFinish finish = new WallpaperFinish(p, w, h, dim, tint, glow);
        int tintedLayer = tint == 0 ? -1 : canvas.saveLayer(0, 0, w, h, finish.colorPaint);
        // 1. The backdrop stays visible at zero pattern intensity.
        drawBackdrop(canvas, paint, p, w, h);

        // 2. Composite static artwork or the original seamless doodle mask.
        final int safeBright = clampPercent(brightness);
        if (p.artworkRes != 0) {
            if (safeBright > 0) drawArtwork(canvas, paint, p.artworkRes, w, h, safeBright);
        } else if (safeBright > 0) {
            final Bitmap maskTile = getOrRenderMask(p, tileSize);
            if (maskTile != null && !maskTile.isRecycled()) {
                final boolean isGradientBg = p.bgColors.length > 1;
                final float opacityScale = isGradientBg ? 0.76f : 1.0f;
                final int layerAlpha = Math.max(0, Math.min(255, Math.round(safeBright * 2.55f * opacityScale)));

                final Paint layerPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                layerPaint.setAlpha(layerAlpha);
                final int save = canvas.saveLayer(0, 0, w, h, layerPaint);

                // Repeat seamless tile cleanly: exact 2x across width on 1080px, crisp scaled motif density on previews
                final float desiredTilePx = (w >= LivePreview.WIDTH) ? (w * 0.5f) : Math.max(w * 0.88f, Math.min(w * 1.15f, 240f));
                final float scale = desiredTilePx / (float) maskTile.getWidth();
                final Matrix tileMatrix = new Matrix();
                tileMatrix.setScale(scale, scale);

                final BitmapShader tileShader = new BitmapShader(maskTile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
                tileShader.setLocalMatrix(tileMatrix);
                paint.setShader(tileShader);
                paint.setXfermode(null);
                canvas.drawRect(0, 0, w, h, paint);

                // Mask white seamless doodles with smooth diagonal multi-stop neon gradient via SRC_IN
                paint.setXfermode(SRC_IN_MODE);
                paint.setShader(buildNeonShader(p, w, h));
                canvas.drawRect(0, 0, w, h, paint);

                paint.setXfermode(null);
                paint.setShader(null);
                canvas.restoreToCount(save);
            }
        }

        if (tintedLayer >= 0) canvas.restoreToCount(tintedLayer);
        finish.drawLightAndDim(canvas);
        return output;
    }

    private static void drawArtwork(Canvas canvas, Paint paint, int resId, int w, int h, int brightness) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        options.inSampleSize = 1;
        while (RENDER_WIDTH / (2 * options.inSampleSize) >= w && RENDER_HEIGHT / (2 * options.inSampleSize) >= h) {
            options.inSampleSize *= 2;
        }
        Bitmap art = BitmapFactory.decodeResource(ApplicationLoader.applicationContext.getResources(), resId, options);
        if (art == null) throw new IllegalStateException("Missing wallpaper artwork");
        try {
            float scale = Math.max(w / (float) art.getWidth(), h / (float) art.getHeight());
            float dx = (w - art.getWidth() * scale) * .5f;
            float dy = (h - art.getHeight() * scale) * .5f;
            paint.setShader(null);
            paint.setAlpha(Math.round(brightness * 2.55f));
            canvas.drawBitmap(art, null, new RectF(dx, dy, w - dx, h - dy), paint);
        } finally {
            art.recycle();
        }
    }

    // Shared by the preview and the one-time wallpaper export. The chat receives a static JPEG.
    private static final class WallpaperFinish {
        final Paint colorPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint light = new Paint(Paint.DITHER_FLAG);
        private final Shader left, right;
        private final int dimColor;

        WallpaperFinish(Preset preset, int w, int h, int dim, int tint, int glow) {
            if (tint != 0) {
                // Keep some of the original colour in the highlights and tint by luminance.
                float r = Color.red(tint) / 210f;
                float g = Color.green(tint) / 210f;
                float b = Color.blue(tint) / 210f;
                colorPaint.setColorFilter(new ColorMatrixColorFilter(new float[]{
                        .26f + .27f*r, .54f*r, .19f*r, 0, 0,
                        .27f*g, .26f + .54f*g, .19f*g, 0, 0,
                        .27f*b, .54f*b, .26f + .19f*b, 0, 0,
                        0, 0, 0, 1, 0
                }));
            }
            int color = tint != 0 ? tint : preset.neonColors[0];
            int alpha = Math.round(clampPercent(glow) * .94f);
            int transparent = ColorUtils.setAlphaComponent(color, 0);
            left = alpha == 0 ? null : new RadialGradient(w*.07f, h*.35f, w*.78f,
                    ColorUtils.setAlphaComponent(color, alpha), transparent, Shader.TileMode.CLAMP);
            right = alpha == 0 ? null : new RadialGradient(w*.95f, h*.66f, w*.72f,
                    ColorUtils.setAlphaComponent(color, alpha*3/4), transparent, Shader.TileMode.CLAMP);
            dimColor = Color.argb(Math.round(clampPercent(dim) * 2.15f), 0, 0, 0);
        }

        void drawLightAndDim(Canvas canvas) {
            if (left != null) {
                light.setShader(left);
                canvas.drawPaint(light);
                light.setShader(right);
                canvas.drawPaint(light);
            }
            if (dimColor != 0) canvas.drawColor(dimColor);
        }
    }

    /** Decode only the two intensity endpoints off the UI thread, then blend while dragging. */
    public static final class LivePreview extends View {
        private static final int WIDTH = 432, HEIGHT = 768;
        private final int index;
        private Bitmap base, artwork;
        private int intensity;
        private WallpaperFinish finish;

        public LivePreview(Context context, int index) {
            super(context);
            this.index = index;
            setSettings(TswanAppearanceConfig.getWallpaperPatternBrightness(),
                    TswanAppearanceConfig.getWallpaperBgDim(), TswanAppearanceConfig.getWallpaperTint(),
                    TswanAppearanceConfig.getWallpaperGlow());
            WeakReference<LivePreview> ref = new WeakReference<>(this);
            Utilities.globalQueue.postRunnable(() -> {
                if (ref.get() == null) return;
                Bitmap low = renderLivePreviewBitmap(index, WIDTH, HEIGHT, 0, 0);
                Bitmap high = renderLivePreviewBitmap(index, WIDTH, HEIGHT, 100, 0);
                AndroidUtilities.runOnUIThread(() -> {
                    LivePreview view = ref.get();
                    if (view == null) return;
                    view.base = low;
                    view.artwork = high;
                    view.invalidate();
                });
            });
        }

        public void setSettings(int brightness, int dim, int tint, int glow) {
            intensity = Math.round(clampPercent(brightness) * 2.55f);
            finish = new WallpaperFinish(PRESETS[index], WIDTH, HEIGHT, dim, tint, glow);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (base == null || artwork == null) {
                int[] bg = PRESETS[index].bgColors;
                canvas.drawColor(bg != null && bg.length > 0 ? bg[0] : Color.BLACK);
                return;
            }
            int save = canvas.save();
            float scale = Math.max(getWidth() / (float) WIDTH, getHeight() / (float) HEIGHT);
            canvas.translate((getWidth() - WIDTH * scale) * .5f, (getHeight() - HEIGHT * scale) * .5f);
            canvas.scale(scale, scale);
            finish.colorPaint.setAlpha(255);
            if (intensity < 255) canvas.drawBitmap(base, 0, 0, finish.colorPaint);
            if (intensity > 0) {
                finish.colorPaint.setAlpha(intensity);
                canvas.drawBitmap(artwork, 0, 0, finish.colorPaint);
            }
            finish.drawLightAndDim(canvas);
            canvas.restoreToCount(save);
        }
    }

    private static void drawBackdrop(Canvas canvas, Paint paint, Preset p, int w, int h) {
        if (p.bgColors == null || p.bgColors.length == 0) {
            canvas.drawColor(Color.BLACK);
            return;
        }
        if (p.bgColors.length == 1) {
            canvas.drawColor(p.bgColors[0]);
            return;
        }
        paint.setXfermode(null);
        paint.setShader(new LinearGradient(0, 0, w * 0.72f, h,
                p.bgColors, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        if ("dark_ruby_mesh".equals(p.id)) {
            paint.setShader(new RadialGradient(w * 0.52f, h * 0.36f, Math.max(w, h) * 0.62f,
                    new int[]{0x66880E32, 0x264D071D, Color.TRANSPARENT},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new RadialGradient(w * 0.18f, h * 0.80f, Math.max(w, h) * 0.48f,
                    new int[]{0x4D5E0822, Color.TRANSPARENT},
                    new float[]{0f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        } else if ("neon_pulse_gradient".equals(p.id)) {
            paint.setShader(new RadialGradient(w * 0.22f, h * 0.24f, Math.max(w, h) * 0.58f,
                    new int[]{0x661C94C4, 0x26146696, Color.TRANSPARENT},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new RadialGradient(w * 0.82f, h * 0.55f, Math.max(w, h) * 0.56f,
                    new int[]{0x5C5B34A8, 0x22382670, Color.TRANSPARENT},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new RadialGradient(w * 0.35f, h * 0.86f, Math.max(w, h) * 0.52f,
                    new int[]{0x540FA3B1, Color.TRANSPARENT},
                    new float[]{0f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        } else if ("crimson_sakura".equals(p.id)) {
            paint.setShader(new RadialGradient(w * 0.72f, h * 0.24f, Math.max(w, h) * 0.56f,
                    new int[]{0x59FF2E63, 0x20880E32, Color.TRANSPARENT},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new RadialGradient(w * 0.20f, h * 0.76f, Math.max(w, h) * 0.48f,
                    new int[]{0x42F472B6, Color.TRANSPARENT},
                    new float[]{0f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        } else if ("emerald_aurora_doodles".equals(p.id)) {
            paint.setShader(new RadialGradient(w * 0.28f, h * 0.20f, Math.max(w, h) * 0.60f,
                    new int[]{0x5410B981, 0x1F0F766E, Color.TRANSPARENT},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new RadialGradient(w * 0.78f, h * 0.72f, Math.max(w, h) * 0.52f,
                    new int[]{0x420EA5E9, Color.TRANSPARENT},
                    new float[]{0f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        } else if ("tokyo_cyber_nights".equals(p.id)) {
            paint.setShader(new RadialGradient(w * 0.18f, h * 0.26f, Math.max(w, h) * 0.56f,
                    new int[]{0x5EFF007F, 0x227C3AED, Color.TRANSPARENT},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new RadialGradient(w * 0.84f, h * 0.74f, Math.max(w, h) * 0.54f,
                    new int[]{0x5200D2FF, Color.TRANSPARENT},
                    new float[]{0f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        } else if ("platinum_ice_minimal".equals(p.id)) {
            paint.setShader(new RadialGradient(w * 0.52f, h * 0.34f, Math.max(w, h) * 0.62f,
                    new int[]{0x3893C5FD, 0x14334155, Color.TRANSPARENT},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        }
        paint.setShader(null);
    }

    private static Shader buildNeonShader(Preset p, int w, int h) {
        final int[] colors = (p.neonColors != null && p.neonColors.length >= 2)
                ? p.neonColors
                : new int[]{0xFFFF1A40, 0xFFFF5E1A};
        if ("retro_arcade_neon".equals(p.id)) {
            return new LinearGradient(0, 0, w, h, colors,
                    new float[]{0f, 0.25f, 0.52f, 0.78f, 1f}, Shader.TileMode.CLAMP);
        }
        if ("gold_luxury_pattern".equals(p.id) || "platinum_ice_minimal".equals(p.id)) {
            return new LinearGradient(w * 0.08f, 0, w * 0.92f, h, colors, null, Shader.TileMode.CLAMP);
        }
        if ("tokyo_cyber_nights".equals(p.id) || "neon_katana_red".equals(p.id)) {
            return new LinearGradient(w, 0, 0, h, colors, null, Shader.TileMode.CLAMP);
        }
        return new LinearGradient(0, 0, w * 0.92f, h, colors, null, Shader.TileMode.CLAMP);
    }

    private static Bitmap getOrRenderMask(Preset preset, int tileSize) {
        final String key = preset.id + "_" + tileSize;
        Bitmap cached = MASK_CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        synchronized (MASK_LOCK) {
            cached = MASK_CACHE.get(key);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }
            Bitmap bmp = renderPatternMask(preset, tileSize);
            if (bmp != null && !bmp.isRecycled()) {
                MASK_CACHE.put(key, bmp);
            }
            return bmp;
        }
    }

    private static Bitmap renderPatternMask(Preset preset, int tileSize) {
        final Bitmap mask = Bitmap.createBitmap(tileSize, tileSize, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(mask);
        final boolean isGradientBg = preset.bgColors.length > 1;
        final float unitScale = tileSize / 540f;
        final float previewBoost = (tileSize < 450) ? 1.12f : 1.0f;

        final Paint coreStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        coreStroke.setStyle(Paint.Style.STROKE);
        coreStroke.setStrokeCap(Paint.Cap.ROUND);
        coreStroke.setStrokeJoin(Paint.Join.ROUND);
        coreStroke.setColor(Color.WHITE);
        coreStroke.setStrokeWidth((isGradientBg ? 2.75f : 3.45f) * unitScale * previewBoost);

        final Paint glowStroke = new Paint(coreStroke);
        glowStroke.setColor(Color.argb(isGradientBg ? 18 : 34, 255, 255, 255));
        glowStroke.setStrokeWidth((isGradientBg ? 6.0f : 8.2f) * unitScale * previewBoost);

        final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(Color.WHITE);

        final Paint textCore = new Paint(Paint.ANTI_ALIAS_FLAG);
        textCore.setStyle(Paint.Style.FILL);
        textCore.setTextAlign(Paint.Align.CENTER);
        textCore.setColor(Color.WHITE);

        final Paint textGlow = new Paint(textCore);
        textGlow.setColor(Color.argb(isGradientBg ? 16 : 30, 255, 255, 255));
        textGlow.setStyle(Paint.Style.STROKE);
        textGlow.setStrokeJoin(Paint.Join.ROUND);
        textGlow.setStrokeCap(Paint.Cap.ROUND);

        final int cols = 6;
        final int rows = 6;
        final float cell = tileSize / (float) cols;
        final int motifCount = getMotifCount(preset.motifGroup);

        final int seed = preset.id.hashCode() ^ 0x5A7E91;
        final Random rnd = new Random(seed);

        // Build shuffled motif order ensuring diverse neighboring icons
        final int totalCells = cols * rows;
        final int[] assigned = new int[totalCells];
        int[] bag = new int[motifCount];
        int bagPos = motifCount;
        for (int i = 0; i < totalCells; i++) {
            if (bagPos >= motifCount) {
                for (int b = 0; b < motifCount; b++) bag[b] = b;
                for (int b = motifCount - 1; b > 0; b--) {
                    int j = rnd.nextInt(b + 1);
                    int tmp = bag[b];
                    bag[b] = bag[j];
                    bag[j] = tmp;
                }
                bagPos = 0;
            }
            assigned[i] = bag[bagPos++];
        }

        // Light pass 1: main motifs with 3x3 seamless wrap
        final float baseScale = (cell / 68f);
        for (int r = 0; r < rows; r++) {
            final float rowShift = (r % 2 == 1) ? 0.5f * cell : 0f;
            for (int c = 0; c < cols; c++) {
                final int cellIdx = r * cols + c;
                final float jitterX = (rnd.nextFloat() - 0.5f) * cell * 0.14f;
                final float jitterY = (rnd.nextFloat() - 0.5f) * cell * 0.14f;
                float cx = (c + 0.5f) * cell + rowShift + jitterX;
                float cy = (r + 0.5f) * cell + jitterY;
                cx = wrapCoord(cx, tileSize);
                cy = wrapCoord(cy, tileSize);

                final int motifId = assigned[cellIdx];
                final float scaleVar = 0.84f + rnd.nextFloat() * 0.22f;
                final float angle;
                if (preset.motifGroup == MOTIF_MATH || preset.motifGroup == MOTIF_TECH) {
                    angle = (rnd.nextFloat() - 0.5f) * 26f;
                } else if (preset.motifGroup == MOTIF_WINTER || preset.motifGroup == MOTIF_LUXURY) {
                    angle = rnd.nextFloat() * 60f - 30f;
                } else {
                    angle = (rnd.nextFloat() - 0.5f) * 44f;
                }
                final float motifScale = baseScale * scaleVar;
                final float margin = 38f * motifScale;

                drawWrapped(canvas, cx, cy, margin, tileSize, (wx, wy) -> {
                    canvas.save();
                    canvas.translate(wx, wy);
                    canvas.rotate(angle);
                    canvas.scale(motifScale, motifScale);

                    // Adjust stroke width proportionally so all motifs have uniform crisp line thickness
                    float inv = 1f / motifScale;
                    coreStroke.setStrokeWidth((isGradientBg ? 2.75f : 3.45f) * unitScale * previewBoost * inv);
                    glowStroke.setStrokeWidth((isGradientBg ? 6.0f : 8.2f) * unitScale * previewBoost * inv);
                    drawMotif(canvas, preset.motifGroup, motifId, coreStroke, glowStroke, fillPaint, textCore, textGlow, !isGradientBg);

                    canvas.restore();
                });
            }
        }

        // Pass 2: crisp micro filler icons nestled in the inter-cell gaps
        final float fillerStrokeW = (isGradientBg ? 2.2f : 2.6f) * unitScale * previewBoost;
        coreStroke.setStrokeWidth(fillerStrokeW);
        glowStroke.setStrokeWidth(fillerStrokeW * 2.1f);
        for (int r = 0; r < rows; r++) {
            final float rowShift = (r % 2 == 1) ? 0.5f * cell : 0f;
            for (int c = 0; c < cols; c++) {
                float fx = wrapCoord(c * cell + rowShift + (rnd.nextFloat() - 0.5f) * cell * 0.22f, tileSize);
                float fy = wrapCoord(r * cell + (rnd.nextFloat() - 0.5f) * cell * 0.22f, tileSize);
                final int kind = rnd.nextInt(6);
                final float size = (5.2f + rnd.nextFloat() * 4.4f) * unitScale;
                final float fRot = rnd.nextFloat() * 45f;
                final int motifGroup = preset.motifGroup;

                drawWrapped(canvas, fx, fy, size * 1.8f, tileSize, (wx, wy) -> {
                    canvas.save();
                    canvas.translate(wx, wy);
                    canvas.rotate(fRot);
                    drawFiller(canvas, motifGroup, kind, size, coreStroke, glowStroke, fillPaint, !isGradientBg);
                    canvas.restore();
                });
            }
        }

        return mask;
    }

    private interface WrappedDraw {
        void draw(float x, float y);
    }

    private static float wrapCoord(float v, int tileSize) {
        float m = v % tileSize;
        return m < 0 ? m + tileSize : m;
    }

    private static void drawWrapped(Canvas canvas, float cx, float cy, float margin, int tileSize, WrappedDraw fn) {
        for (int dx = -1; dx <= 1; dx++) {
            float tx = cx + dx * tileSize;
            if (tx + margin < 0 || tx - margin > tileSize) continue;
            for (int dy = -1; dy <= 1; dy++) {
                float ty = cy + dy * tileSize;
                if (ty + margin < 0 || ty - margin > tileSize) continue;
                fn.draw(tx, ty);
            }
        }
    }

    private static void emitPath(Canvas canvas, Path path, Paint core, Paint glow, boolean useGlow) {
        if (useGlow) {
            canvas.drawPath(path, glow);
        }
        canvas.drawPath(path, core);
    }

    private static void emitText(Canvas canvas, String txt, float x, float y, float size,
                                 Typeface tf, Paint textCore, Paint textGlow, boolean useGlow) {
        textCore.setTypeface(tf);
        textCore.setTextSize(size);
        if (useGlow) {
            textGlow.setTypeface(tf);
            textGlow.setTextSize(size);
            textGlow.setStrokeWidth(Math.max(2.2f, size * 0.24f));
            canvas.drawText(txt, x, y, textGlow);
        }
        canvas.drawText(txt, x, y, textCore);
    }

    private static void drawFiller(Canvas canvas, int group, int kind, float s,
                                   Paint core, Paint glow, Paint fill, boolean useGlow) {
        Path p = new Path();
        if (kind == 0) {
            // Crisp 4-point diamond sparkle
            p.moveTo(0, -s);
            p.quadTo(0, 0, s, 0);
            p.quadTo(0, 0, 0, s);
            p.quadTo(0, 0, -s, 0);
            p.quadTo(0, 0, 0, -s);
            p.close();
            emitPath(canvas, p, core, glow, useGlow);
        } else if (kind == 1) {
            // Tiny hollow circle or square for tech/gaming
            if (group == MOTIF_GAMING || group == MOTIF_ARCADE || group == MOTIF_TECH) {
                p.addRect(-s * 0.55f, -s * 0.55f, s * 0.55f, s * 0.55f, Path.Direction.CW);
            } else {
                p.addCircle(0, 0, s * 0.55f, Path.Direction.CW);
            }
            emitPath(canvas, p, core, glow, useGlow);
        } else if (kind == 2) {
            // Crisp dot
            canvas.drawCircle(0, 0, Math.max(1.8f, s * 0.30f), fill);
        } else if (kind == 3) {
            // Mini plus / snowflake cross
            p.moveTo(-s * 0.65f, 0);
            p.lineTo(s * 0.65f, 0);
            p.moveTo(0, -s * 0.65f);
            p.lineTo(0, s * 0.65f);
            if (group == MOTIF_WINTER) {
                float d = s * 0.45f;
                p.moveTo(-d, -d);
                p.lineTo(d, d);
                p.moveTo(-d, d);
                p.lineTo(d, -d);
            }
            emitPath(canvas, p, core, glow, useGlow);
        } else if (kind == 4) {
            // Tiny diamond outline
            p.moveTo(0, -s * 0.72f);
            p.lineTo(s * 0.58f, 0);
            p.lineTo(0, s * 0.72f);
            p.lineTo(-s * 0.58f, 0);
            p.close();
            emitPath(canvas, p, core, glow, useGlow);
        } else {
            // Tiny crescent or dash-spark
            if (group == MOTIF_MUSIC) {
                p.addOval(new RectF(-s * 0.42f, s * 0.1f, s * 0.18f, s * 0.6f), Path.Direction.CW);
                p.moveTo(s * 0.18f, s * 0.32f);
                p.lineTo(s * 0.18f, -s * 0.75f);
                p.lineTo(s * 0.62f, -s * 0.42f);
            } else {
                p.moveTo(-s * 0.5f, -s * 0.5f);
                p.lineTo(s * 0.5f, s * 0.5f);
                p.moveTo(s * 0.5f, -s * 0.5f);
                p.lineTo(-s * 0.5f, s * 0.5f);
            }
            emitPath(canvas, p, core, glow, useGlow);
        }
    }

    private static int getMotifCount(int group) {
        switch (group) {
            case MOTIF_GAMING:
            case MOTIF_MESSENGER:
            case MOTIF_MATH:
            case MOTIF_FOREST:
            case MOTIF_ARCADE:
                return 12;
            case MOTIF_SPACE:
            case MOTIF_MAGIC:
            case MOTIF_COSMIC_CATS:
                return 11;
            case MOTIF_WINTER:
            case MOTIF_MUSIC:
            case MOTIF_TECH:
            case MOTIF_LUXURY:
                return 10;
            default:
                return 12;
        }
    }

    private static void drawMotif(Canvas c, int group, int id, Paint core, Paint glow, Paint fill,
                                  Paint textCore, Paint textGlow, boolean useGlow) {
        switch (group) {
            case MOTIF_GAMING:
                drawGamingMotif(c, id, core, glow, fill, textCore, textGlow, useGlow);
                break;
            case MOTIF_MESSENGER:
                drawMessengerMotif(c, id, core, glow, fill, useGlow);
                break;
            case MOTIF_SPACE:
                drawSpaceMotif(c, id, core, glow, fill, useGlow);
                break;
            case MOTIF_MATH:
                drawMathMotif(c, id, core, glow, fill, textCore, textGlow, useGlow);
                break;
            case MOTIF_MAGIC:
                drawMagicMotif(c, id, core, glow, fill, textCore, textGlow, useGlow);
                break;
            case MOTIF_FOREST:
                drawForestMotif(c, id, core, glow, fill, useGlow);
                break;
            case MOTIF_ARCADE:
                drawArcadeMotif(c, id, core, glow, fill, useGlow);
                break;
            case MOTIF_WINTER:
                drawWinterMotif(c, id, core, glow, fill, useGlow);
                break;
            case MOTIF_COSMIC_CATS:
                drawCosmicCatMotif(c, id, core, glow, fill, textCore, textGlow, useGlow);
                break;
            case MOTIF_MUSIC:
                drawMusicMotif(c, id, core, glow, fill, useGlow);
                break;
            case MOTIF_TECH:
                drawTechMotif(c, id, core, glow, fill, textCore, textGlow, useGlow);
                break;
            case MOTIF_LUXURY:
                drawLuxuryMotif(c, id, core, glow, fill, useGlow);
                break;
        }
    }

    // --- Shared crisp primitives ---
    private static void addHeart(Path p, float s) {
        p.moveTo(0, s * 0.78f);
        p.cubicTo(-s * 1.15f, s * 0.12f, -s * 1.02f, -s * 0.85f, 0, -s * 0.25f);
        p.cubicTo(s * 1.02f, -s * 0.85f, s * 1.15f, s * 0.12f, 0, s * 0.78f);
        p.close();
    }

    private static void addStar(Path p, int points, float outerR, float innerR) {
        for (int i = 0; i < points * 2; i++) {
            double a = -Math.PI / 2.0 + i * Math.PI / points;
            float r = (i % 2 == 0) ? outerR : innerR;
            float x = (float) (Math.cos(a) * r);
            float y = (float) (Math.sin(a) * r);
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        p.close();
    }

    private static void addLightning(Path p, float s) {
        p.moveTo(s * 0.15f, -s * 0.92f);
        p.lineTo(-s * 0.56f, s * 0.08f);
        p.lineTo(-s * 0.04f, s * 0.08f);
        p.lineTo(-s * 0.20f, s * 0.92f);
        p.lineTo(s * 0.56f, -s * 0.14f);
        p.lineTo(s * 0.06f, -s * 0.14f);
        p.close();
    }

    private static void addCrown(Path p, float s) {
        p.moveTo(-s * 0.82f, s * 0.56f);
        p.lineTo(-s * 0.94f, -s * 0.34f);
        p.lineTo(-s * 0.42f, s * 0.08f);
        p.lineTo(0, -s * 0.62f);
        p.lineTo(s * 0.42f, s * 0.08f);
        p.lineTo(s * 0.94f, -s * 0.34f);
        p.lineTo(s * 0.82f, s * 0.56f);
        p.close();
        p.moveTo(-s * 0.78f, s * 0.30f);
        p.lineTo(s * 0.78f, s * 0.30f);
    }

    private static void addDiamond(Path p, float s) {
        p.moveTo(-s * 0.56f, -s * 0.54f);
        p.lineTo(s * 0.56f, -s * 0.54f);
        p.lineTo(s * 0.92f, -s * 0.10f);
        p.lineTo(0, s * 0.86f);
        p.lineTo(-s * 0.92f, -s * 0.10f);
        p.close();
        p.moveTo(-s * 0.90f, -s * 0.10f);
        p.lineTo(s * 0.90f, -s * 0.10f);
        p.moveTo(-s * 0.52f, -s * 0.54f);
        p.lineTo(-s * 0.28f, -s * 0.10f);
        p.lineTo(0, s * 0.82f);
        p.moveTo(s * 0.52f, -s * 0.54f);
        p.lineTo(s * 0.28f, -s * 0.10f);
        p.lineTo(0, s * 0.82f);
    }

    private static void addGear(Path p, int teeth, float outerR, float innerR, float holeR) {
        for (int i = 0; i < teeth; i++) {
            double step = 2.0 * Math.PI / teeth;
            double a0 = i * step;
            double a1 = a0 + step * 0.22;
            double a2 = a0 + step * 0.44;
            double a3 = a0 + step * 0.66;
            float x0 = (float) (Math.cos(a0) * innerR), y0 = (float) (Math.sin(a0) * innerR);
            float x1 = (float) (Math.cos(a1) * outerR), y1 = (float) (Math.sin(a1) * outerR);
            float x2 = (float) (Math.cos(a2) * outerR), y2 = (float) (Math.sin(a2) * outerR);
            float x3 = (float) (Math.cos(a3) * innerR), y3 = (float) (Math.sin(a3) * innerR);
            if (i == 0) p.moveTo(x0, y0);
            else p.lineTo(x0, y0);
            p.lineTo(x1, y1);
            p.lineTo(x2, y2);
            p.lineTo(x3, y3);
        }
        p.close();
        p.addCircle(0, 0, holeR, Path.Direction.CW);
    }

    private static void addPaperPlane(Path p, float s) {
        p.moveTo(s * 0.94f, -s * 0.68f);
        p.lineTo(-s * 0.96f, s * 0.04f);
        p.lineTo(-s * 0.20f, s * 0.26f);
        p.lineTo(s * 0.46f, s * 0.80f);
        p.close();
        p.moveTo(s * 0.90f, -s * 0.64f);
        p.lineTo(-s * 0.18f, s * 0.26f);
        p.lineTo(-s * 0.16f, s * 0.72f);
        p.lineTo(s * 0.10f, s * 0.50f);
    }

    private static void addHeadphones(Path p, float s) {
        p.addArc(new RectF(-s * 0.76f, -s * 0.84f, s * 0.76f, s * 0.68f), 180, 180);
        p.addRoundRect(new RectF(-s * 0.92f, -s * 0.04f, -s * 0.46f, s * 0.76f), s * 0.22f, s * 0.22f, Path.Direction.CW);
        p.addRoundRect(new RectF(s * 0.46f, -s * 0.04f, s * 0.92f, s * 0.76f), s * 0.22f, s * 0.22f, Path.Direction.CW);
        p.addArc(new RectF(-s * 0.60f, -s * 0.68f, s * 0.60f, s * 0.52f), 192, 156);
    }

    private static void addGamepad(Path p, float s) {
        p.moveTo(-s * 0.48f, -s * 0.46f);
        p.lineTo(s * 0.48f, -s * 0.46f);
        p.cubicTo(s * 0.92f, -s * 0.46f, s * 1.04f, s * 0.24f, s * 0.80f, s * 0.60f);
        p.cubicTo(s * 0.60f, s * 0.74f, s * 0.36f, s * 0.32f, s * 0.22f, s * 0.28f);
        p.lineTo(-s * 0.22f, s * 0.28f);
        p.cubicTo(-s * 0.36f, s * 0.32f, -s * 0.60f, s * 0.74f, -s * 0.80f, s * 0.60f);
        p.cubicTo(-s * 1.04f, s * 0.24f, -s * 0.92f, -s * 0.46f, -s * 0.48f, -s * 0.46f);
        p.close();
        // D-pad
        p.moveTo(-s * 0.54f, -s * 0.20f);
        p.lineTo(-s * 0.54f, s * 0.14f);
        p.moveTo(-s * 0.71f, -s * 0.03f);
        p.lineTo(-s * 0.37f, -s * 0.03f);
        // Face buttons
        p.addCircle(s * 0.54f, -s * 0.16f, s * 0.07f, Path.Direction.CW);
        p.addCircle(s * 0.54f, s * 0.10f, s * 0.07f, Path.Direction.CW);
        p.addCircle(s * 0.39f, -s * 0.03f, s * 0.07f, Path.Direction.CW);
        p.addCircle(s * 0.69f, -s * 0.03f, s * 0.07f, Path.Direction.CW);
    }

    private static void addArcadeCabinet(Path p, float s) {
        p.moveTo(-s * 0.62f, -s * 0.88f);
        p.lineTo(s * 0.62f, -s * 0.88f);
        p.lineTo(s * 0.54f, -s * 0.54f);
        p.lineTo(s * 0.54f, s * 0.04f);
        p.lineTo(s * 0.78f, s * 0.30f);
        p.lineTo(s * 0.68f, s * 0.88f);
        p.lineTo(-s * 0.68f, s * 0.88f);
        p.lineTo(-s * 0.78f, s * 0.30f);
        p.lineTo(-s * 0.54f, s * 0.04f);
        p.lineTo(-s * 0.54f, -s * 0.54f);
        p.close();
        // Marquee
        p.moveTo(-s * 0.54f, -s * 0.54f);
        p.lineTo(s * 0.54f, -s * 0.54f);
        // Screen
        p.addRoundRect(new RectF(-s * 0.40f, -s * 0.42f, s * 0.40f, s * 0.02f), 2f, 2f, Path.Direction.CW);
        // Joystick + buttons
        p.moveTo(-s * 0.34f, s * 0.24f);
        p.lineTo(-s * 0.34f, s * 0.12f);
        p.addCircle(-s * 0.34f, s * 0.08f, s * 0.07f, Path.Direction.CW);
        p.addCircle(s * 0.22f, s * 0.22f, s * 0.06f, Path.Direction.CW);
        p.addCircle(s * 0.40f, s * 0.16f, s * 0.06f, Path.Direction.CW);
        // Coin door
        p.addRect(-s * 0.26f, s * 0.46f, s * 0.26f, s * 0.78f, Path.Direction.CW);
    }

    private static void addSaturn(Path p, float s) {
        p.addCircle(0, 0, s * 0.48f, Path.Direction.CW);
        Path ring = new Path();
        ring.addArc(new RectF(-s * 1.02f, -s * 0.26f, s * 1.02f, s * 0.26f), -22, 224);
        Matrix m = new Matrix();
        m.setRotate(-24);
        ring.transform(m);
        p.addPath(ring);
        Path band = new Path();
        band.moveTo(-s * 0.38f, -s * 0.12f);
        band.quadTo(0, s * 0.06f, s * 0.38f, -s * 0.12f);
        band.transform(m);
        p.addPath(band);
    }

    private static void addRocket(Path p, float s) {
        // Hull
        p.moveTo(0, -s * 0.96f);
        p.cubicTo(s * 0.44f, -s * 0.48f, s * 0.40f, s * 0.22f, s * 0.30f, s * 0.56f);
        p.lineTo(-s * 0.30f, s * 0.56f);
        p.cubicTo(-s * 0.40f, s * 0.22f, -s * 0.44f, -s * 0.48f, 0, -s * 0.96f);
        p.close();
        // Fins
        p.moveTo(-s * 0.34f, s * 0.14f);
        p.lineTo(-s * 0.72f, s * 0.62f);
        p.lineTo(-s * 0.26f, s * 0.52f);
        p.moveTo(s * 0.34f, s * 0.14f);
        p.lineTo(s * 0.72f, s * 0.62f);
        p.lineTo(s * 0.26f, s * 0.52f);
        // Porthole
        p.addCircle(0, -s * 0.14f, s * 0.17f, Path.Direction.CW);
        // Exhaust flame
        p.moveTo(-s * 0.18f, s * 0.56f);
        p.quadTo(0, s * 1.06f, s * 0.18f, s * 0.56f);
    }

    private static void addEighthNotes(Path p, float s) {
        p.addOval(new RectF(-s * 0.76f, s * 0.24f, -s * 0.24f, s * 0.66f), Path.Direction.CW);
        p.addOval(new RectF(s * 0.22f, s * 0.08f, s * 0.74f, s * 0.50f), Path.Direction.CW);
        p.moveTo(-s * 0.24f, s * 0.42f);
        p.lineTo(-s * 0.24f, -s * 0.62f);
        p.lineTo(s * 0.74f, -s * 0.80f);
        p.lineTo(s * 0.74f, s * 0.28f);
        p.moveTo(-s * 0.24f, -s * 0.36f);
        p.lineTo(s * 0.74f, -s * 0.54f);
    }

    private static void addCassette(Path p, float s) {
        p.addRoundRect(new RectF(-s * 0.90f, -s * 0.58f, s * 0.90f, s * 0.58f), s * 0.14f, s * 0.14f, Path.Direction.CW);
        p.addRoundRect(new RectF(-s * 0.62f, -s * 0.34f, s * 0.62f, s * 0.12f), s * 0.08f, s * 0.08f, Path.Direction.CW);
        p.addCircle(-s * 0.32f, -s * 0.11f, s * 0.14f, Path.Direction.CW);
        p.addCircle(s * 0.32f, -s * 0.11f, s * 0.14f, Path.Direction.CW);
        p.moveTo(-s * 0.56f, s * 0.58f);
        p.lineTo(-s * 0.42f, s * 0.30f);
        p.lineTo(s * 0.42f, s * 0.30f);
        p.lineTo(s * 0.56f, s * 0.58f);
    }

    private static void addShield(Path p, float s) {
        p.moveTo(0, -s * 0.88f);
        p.lineTo(s * 0.72f, -s * 0.58f);
        p.cubicTo(s * 0.72f, s * 0.18f, s * 0.42f, s * 0.62f, 0, s * 0.90f);
        p.cubicTo(-s * 0.42f, s * 0.62f, -s * 0.72f, s * 0.18f, -s * 0.72f, -s * 0.58f);
        p.close();
    }

    private static void addCrescentMoon(Path p, float s) {
        p.addArc(new RectF(-s * 0.78f, -s * 0.78f, s * 0.78f, s * 0.78f), 42, 276);
        p.cubicTo(-s * 0.12f, -s * 0.24f, -s * 0.12f, s * 0.24f, s * 0.58f, s * 0.52f);
    }

    // =========================================================================
    //  12 Motif Collections
    // =========================================================================

    private static void drawGamingMotif(Canvas c, int id, Paint core, Paint glow, Paint fill,
                                        Paint textCore, Paint textGlow, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0:
                addArcadeCabinet(p, 24f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 1:
                addGamepad(p, 25f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2: // Joystick
                p.addRoundRect(new RectF(-20f, 4f, 20f, 20f), 4f, 4f, Path.Direction.CW);
                p.moveTo(0, 4f);
                p.lineTo(0, -10f);
                p.addCircle(0, -17f, 7.5f, Path.Direction.CW);
                p.addCircle(-11f, 11f, 3f, Path.Direction.CW);
                p.addCircle(11f, 11f, 3f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3:
                addCassette(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 4: // 1UP badge
                p.addRoundRect(new RectF(-24f, -12f, 24f, 12f), 11f, 11f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "1UP", 0, 5.5f, 14.5f, TF_MONO_BOLD, textCore, textGlow, useGlow);
                break;
            case 5: // PLAY badge
                p.addRoundRect(new RectF(-25f, -12f, 25f, 12f), 6f, 6f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "PLAY", 0, 5f, 12.8f, TF_MONO_BOLD, textCore, textGlow, useGlow);
                break;
            case 6: // GAME OVER frame
                p.addRoundRect(new RectF(-26f, -16f, 26f, 16f), 5f, 5f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "GAME", 0, -2f, 10.5f, TF_MONO_BOLD, textCore, textGlow, useGlow);
                emitText(c, "OVER", 0, 10.5f, 10.5f, TF_MONO_BOLD, textCore, textGlow, useGlow);
                break;
            case 7: // Broadsword
                p.moveTo(0, -24f);
                p.lineTo(5f, -14f);
                p.lineTo(5f, 7f);
                p.lineTo(-5f, 7f);
                p.lineTo(-5f, -14f);
                p.close();
                p.moveTo(0, -19f);
                p.lineTo(0, 5f);
                p.moveTo(-13f, 7f);
                p.lineTo(13f, 7f);
                p.moveTo(-2.5f, 7f);
                p.lineTo(-2.5f, 19f);
                p.moveTo(2.5f, 7f);
                p.lineTo(2.5f, 19f);
                p.addCircle(0, 22f, 3.2f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8:
                addCrown(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(-21f, -11f, 2f, fill);
                c.drawCircle(0, -18f, 2f, fill);
                c.drawCircle(21f, -11f, 2f, fill);
                break;
            case 9:
                addDiamond(p, 22f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 10:
                addLightning(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            default:
                addHeart(p, 22f);
                p.moveTo(-9f, -6f);
                p.quadTo(-12f, -1f, -8f, 4f);
                emitPath(c, p, core, glow, useGlow);
                break;
        }
    }

    private static void drawMessengerMotif(Canvas c, int id, Paint core, Paint glow, Paint fill, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0:
                addPaperPlane(p, 24f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 1:
                addHeadphones(p, 22f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2:
                addStar(p, 5, 22f, 9.5f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3:
                addHeart(p, 22f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 4:
                addLightning(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 5: // Cloud
                p.moveTo(-14f, 10f);
                p.cubicTo(-25f, 10f, -25f, -5f, -13f, -6f);
                p.cubicTo(-10f, -18f, 8f, -18f, 11f, -6f);
                p.cubicTo(24f, -6f, 24f, 10f, 13f, 10f);
                p.close();
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6: // Chat bubble
                p.moveTo(-16f, -14f);
                p.lineTo(16f, -14f);
                p.quadTo(22f, -14f, 22f, -8f);
                p.lineTo(22f, 4f);
                p.quadTo(22f, 10f, 16f, 10f);
                p.lineTo(-4f, 10f);
                p.lineTo(-14f, 19f);
                p.lineTo(-12f, 10f);
                p.lineTo(-16f, 10f);
                p.quadTo(-22f, 10f, -22f, 4f);
                p.lineTo(-22f, -8f);
                p.quadTo(-22f, -14f, -16f, -14f);
                p.close();
                p.moveTo(-11f, -5f);
                p.lineTo(11f, -5f);
                p.moveTo(-11f, 2f);
                p.lineTo(4f, 2f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7: // Coffee cup with steam
                p.moveTo(-14f, -2f);
                p.lineTo(10f, -2f);
                p.lineTo(8f, 14f);
                p.quadTo(-2f, 19f, -12f, 14f);
                p.close();
                p.addArc(new RectF(7f, 1f, 19f, 12f), -90, 180);
                p.moveTo(-16f, 20f);
                p.lineTo(14f, 20f);
                p.moveTo(-7f, -7f);
                p.cubicTo(-10f, -11f, -4f, -15f, -7f, -20f);
                p.moveTo(2f, -7f);
                p.cubicTo(-1f, -11f, 5f, -15f, 2f, -20f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8:
                addSaturn(p, 22f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 9:
                addGear(p, 8, 20f, 14.5f, 6.5f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 10:
                addEighthNotes(p, 22f);
                emitPath(c, p, core, glow, useGlow);
                break;
            default: // Camera
                p.moveTo(-21f, -8f);
                p.lineTo(-10f, -8f);
                p.lineTo(-6f, -15f);
                p.lineTo(6f, -15f);
                p.lineTo(10f, -8f);
                p.lineTo(21f, -8f);
                p.lineTo(21f, 14f);
                p.lineTo(-21f, 14f);
                p.close();
                p.addCircle(0, 3f, 7.5f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(13f, -2f, 1.8f, fill);
                break;
        }
    }

    private static void drawSpaceMotif(Canvas c, int id, Paint core, Paint glow, Paint fill, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0:
                addSaturn(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 1: // Cratered planet
                p.addCircle(0, 0, 18f, Path.Direction.CW);
                p.addCircle(-6f, -5f, 3.8f, Path.Direction.CW);
                p.addCircle(7f, 4f, 5f, Path.Direction.CW);
                p.addCircle(-4f, 9f, 2.5f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2:
                addRocket(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3: // Twin-wing starfighter
                p.moveTo(0, -22f);
                p.lineTo(5f, 14f);
                p.lineTo(-5f, 14f);
                p.close();
                p.moveTo(-4f, -3f);
                p.lineTo(-24f, 10f);
                p.lineTo(-22f, 16f);
                p.lineTo(-5f, 10f);
                p.moveTo(4f, -3f);
                p.lineTo(24f, 10f);
                p.lineTo(22f, 16f);
                p.lineTo(5f, 10f);
                p.moveTo(-19f, 1f);
                p.lineTo(-19f, 16f);
                p.moveTo(19f, 1f);
                p.lineTo(19f, 16f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 4: // Astronaut helmet
                p.addArc(new RectF(-19f, -20f, 19f, 18f), 145, 250);
                p.moveTo(-16f, 10f);
                p.quadTo(0, 22f, 16f, 10f);
                p.addRoundRect(new RectF(-12f, -11f, 12f, 7f), 9f, 9f, Path.Direction.CW);
                p.moveTo(-7f, -5f);
                p.lineTo(-2f, -8f);
                p.moveTo(19f, -6f);
                p.lineTo(24f, -14f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(24f, -15f, 2f, fill);
                break;
            case 5: // Comet
                p.addCircle(-12f, 8f, 7.5f, Path.Direction.CW);
                p.moveTo(-10f, 0f);
                p.quadTo(6f, -10f, 22f, -16f);
                p.moveTo(-5f, 6f);
                p.quadTo(9f, -2f, 24f, -6f);
                p.moveTo(-6f, 13f);
                p.quadTo(6f, 8f, 16f, 5f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6: // Ray blaster
                p.moveTo(-19f, -6f);
                p.lineTo(14f, -6f);
                p.lineTo(21f, -2f);
                p.lineTo(14f, 2f);
                p.lineTo(-4f, 2f);
                p.lineTo(-9f, 16f);
                p.lineTo(-17f, 14f);
                p.lineTo(-12f, 2f);
                p.lineTo(-19f, 2f);
                p.close();
                p.moveTo(2f, -10f);
                p.lineTo(2f, 2f);
                p.moveTo(8f, -10f);
                p.lineTo(8f, 2f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7: // Crystal cluster
                p.moveTo(-8f, 16f);
                p.lineTo(-10f, -12f);
                p.lineTo(0, -24f);
                p.lineTo(10f, -12f);
                p.lineTo(8f, 16f);
                p.close();
                p.moveTo(-10f, 16f);
                p.lineTo(-20f, 0f);
                p.lineTo(-14f, -8f);
                p.lineTo(-10f, 0f);
                p.moveTo(10f, 16f);
                p.lineTo(20f, 2f);
                p.lineTo(15f, -5f);
                p.lineTo(10f, 2f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8: // Galaxy spiral
                for (int arm = 0; arm < 2; arm++) {
                    double baseA = arm * Math.PI;
                    for (int i = 0; i <= 26; i++) {
                        float t = i / 26f;
                        double a = baseA + t * Math.PI * 2.25;
                        float r = 2f + t * 20f;
                        float x = (float) (Math.cos(a) * r);
                        float y = (float) (Math.sin(a) * r * 0.72f);
                        if (i == 0) p.moveTo(x, y);
                        else p.lineTo(x, y);
                    }
                }
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, 0, 2.5f, fill);
                break;
            case 9: // Constellation
                float[][] pts = {{-20f, 8f}, {-8f, -4f}, {2f, 2f}, {12f, -12f}, {22f, -4f}};
                p.moveTo(pts[0][0], pts[0][1]);
                for (int i = 1; i < pts.length; i++) p.lineTo(pts[i][0], pts[i][1]);
                emitPath(c, p, core, glow, useGlow);
                for (float[] pt : pts) c.drawCircle(pt[0], pt[1], 2.8f, fill);
                break;
            default: // Space owl with goggles
                p.addRoundRect(new RectF(-15f, -12f, 15f, 18f), 14f, 14f, Path.Direction.CW);
                p.moveTo(-12f, -8f);
                p.lineTo(-16f, -19f);
                p.lineTo(-5f, -12f);
                p.moveTo(12f, -8f);
                p.lineTo(16f, -19f);
                p.lineTo(5f, -12f);
                p.addCircle(-6.5f, -1f, 5.5f, Path.Direction.CW);
                p.addCircle(6.5f, -1f, 5.5f, Path.Direction.CW);
                p.moveTo(-1f, -1f);
                p.lineTo(1f, -1f);
                p.moveTo(-2.5f, 5f);
                p.lineTo(0, 10f);
                p.lineTo(2.5f, 5f);
                emitPath(c, p, core, glow, useGlow);
                break;
        }
    }

    private static void drawMathMotif(Canvas c, int id, Paint core, Paint glow, Paint fill,
                                      Paint textCore, Paint textGlow, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0:
                emitText(c, "f(x)=2ˣ+1", 0, 5f, 12.6f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 1:
                emitText(c, "a+b=b+a", 0, 5f, 13.5f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 2: // √(x/y)
                p.moveTo(-21f, 1f);
                p.lineTo(-17f, 1f);
                p.lineTo(-13f, 10f);
                p.lineTo(-7f, -12f);
                p.lineTo(20f, -12f);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "x/y", 6f, 6f, 14f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 3:
                emitText(c, "∑=n", 0, 6f, 16f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 4: // Sn=((a1+an)/2)·n
                emitText(c, "a₁+aₙ", 2f, -4f, 10.8f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                p.moveTo(-12f, 1f);
                p.lineTo(15f, 1f);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "2", 2f, 13.5f, 10.8f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                emitText(c, "Sₙ=", -21f, 4f, 9.8f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                emitText(c, "·n", 22f, 4f, 10.2f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 5:
                emitText(c, "(c·X)'=C", 0, 5f, 12.8f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 6: // π/ab
                emitText(c, "π", 0, -4f, 15.5f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                p.moveTo(-13f, 1f);
                p.lineTo(13f, 1f);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "ab", 0, 15f, 13f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 7:
                emitText(c, "135÷58", 0, 5f, 13.2f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 8: // Integral curve
                p.moveTo(8f, -18f);
                p.cubicTo(0f, -20f, 1f, -4f, -1f, 2f);
                p.cubicTo(-3f, 8f, -2f, 20f, -10f, 18f);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "dx", 12f, 6f, 12f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 9: // Wireframe cylinder
                p.addOval(new RectF(-14f, -20f, 14f, -10f), Path.Direction.CW);
                p.moveTo(-14f, -15f);
                p.lineTo(-14f, 14f);
                p.moveTo(14f, -15f);
                p.lineTo(14f, 14f);
                p.addArc(new RectF(-14f, 9f, 14f, 19f), 0, 180);
                emitPath(c, p, core, glow, useGlow);
                Paint dashed = new Paint(core);
                dashed.setPathEffect(new DashPathEffect(new float[]{4f, 4f}, 0));
                c.drawArc(new RectF(-14f, 9f, 14f, 19f), 180, 180, false, dashed);
                break;
            case 10: // Wireframe cube
                float[][] hex = {{0, -21}, {18, -11}, {18, 11}, {0, 21}, {-18, 11}, {-18, -11}};
                p.moveTo(hex[0][0], hex[0][1]);
                for (int i = 1; i < hex.length; i++) p.lineTo(hex[i][0], hex[i][1]);
                p.close();
                p.moveTo(0, 0);
                p.lineTo(0, 21);
                p.moveTo(0, 0);
                p.lineTo(-18, -11);
                p.moveTo(0, 0);
                p.lineTo(18, -11);
                emitPath(c, p, core, glow, useGlow);
                break;
            default: // Parabola graph with axes
                p.moveTo(-20f, 14f);
                p.lineTo(20f, 14f);
                p.moveTo(16f, 10f);
                p.lineTo(20f, 14f);
                p.lineTo(16f, 18f);
                p.moveTo(0, 20f);
                p.lineTo(0, -20f);
                p.moveTo(-4f, -16f);
                p.lineTo(0, -20f);
                p.lineTo(4f, -16f);
                p.moveTo(-15f, -14f);
                p.quadTo(0, 28f, 15f, -14f);
                emitPath(c, p, core, glow, useGlow);
                break;
        }
    }

    private static void drawMagicMotif(Canvas c, int id, Paint core, Paint glow, Paint fill,
                                       Paint textCore, Paint textGlow, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0: // Butterfly
                p.moveTo(0, -14f);
                p.lineTo(0, 14f);
                p.moveTo(-1f, -13f);
                p.quadTo(-6f, -22f, -11f, -20f);
                p.moveTo(1f, -13f);
                p.quadTo(6f, -22f, 11f, -20f);
                p.moveTo(0, -6f);
                p.cubicTo(-16f, -24f, -28f, -4f, -12f, 4f);
                p.cubicTo(-22f, 14f, -10f, 22f, 0, 8f);
                p.moveTo(0, -6f);
                p.cubicTo(16f, -24f, 28f, -4f, 12f, 4f);
                p.cubicTo(22f, 14f, 10f, 22f, 0, 8f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 1:
                addCrown(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2: // Mystic flame
                p.moveTo(0, -23f);
                p.cubicTo(12f, -10f, 18f, 6f, 0, 22f);
                p.cubicTo(-18f, 6f, -12f, -10f, 0, -23f);
                p.close();
                p.moveTo(0, -6f);
                p.cubicTo(6f, 2f, 7f, 10f, 0, 16f);
                p.cubicTo(-7f, 10f, -6f, 2f, 0, -6f);
                p.close();
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3:
                addHeart(p, 21f);
                p.moveTo(-22f, 14f);
                p.lineTo(22f, -14f);
                p.moveTo(14f, -15f);
                p.lineTo(22f, -14f);
                p.lineTo(18f, -6f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 4: // Teardrop crystal
                p.moveTo(0, -23f);
                p.cubicTo(18f, -2f, 18f, 21f, 0, 21f);
                p.cubicTo(-18f, 21f, -18f, -2f, 0, -23f);
                p.close();
                p.moveTo(-6f, 4f);
                p.quadTo(-8f, 12f, -1f, 14f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 5: // Feathered wing
                p.moveTo(-18f, 16f);
                p.cubicTo(-20f, -8f, -4f, -22f, 20f, -18f);
                p.quadTo(12f, -6f, 4f, -4f);
                p.quadTo(14f, 0f, 4f, 6f);
                p.quadTo(10f, 10f, -4f, 14f);
                p.close();
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6: // LOVE ribbon banner
                p.addRoundRect(new RectF(-24f, -10f, 24f, 10f), 7f, 7f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "LOVE", 0, 4.8f, 12.2f, TF_SANS_BOLD, textCore, textGlow, useGlow);
                break;
            case 7: // Crescent & hanging star
                addCrescentMoon(p, 21f);
                p.moveTo(10f, -6f);
                p.lineTo(10f, 6f);
                emitPath(c, p, core, glow, useGlow);
                Path st = new Path();
                st.moveTo(10f, 5f);
                st.lineTo(13f, 11f);
                st.lineTo(19f, 11f);
                st.lineTo(14f, 15f);
                st.lineTo(16f, 21f);
                st.lineTo(10f, 17f);
                st.lineTo(4f, 21f);
                st.lineTo(6f, 15f);
                st.lineTo(1f, 11f);
                st.lineTo(7f, 11f);
                st.close();
                emitPath(c, st, core, glow, useGlow);
                break;
            case 8: // 5-petal blossom
                for (int i = 0; i < 5; i++) {
                    double a = -Math.PI / 2.0 + i * (2.0 * Math.PI / 5.0);
                    float px = (float) (Math.cos(a) * 11f);
                    float py = (float) (Math.sin(a) * 11f);
                    p.addCircle(px, py, 8.2f, Path.Direction.CW);
                }
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, 0, 4f, fill);
                break;
            case 9: // Radiant 8-point starburst
                addStar(p, 8, 22f, 6.5f);
                emitPath(c, p, core, glow, useGlow);
                break;
            default: // Magic wand
                p.moveTo(-20f, 20f);
                p.lineTo(6f, -6f);
                emitPath(c, p, core, glow, useGlow);
                c.save();
                c.translate(10f, -10f);
                Path st2 = new Path();
                addStar(st2, 5, 11f, 5f);
                emitPath(c, st2, core, glow, useGlow);
                c.restore();
                break;
        }
    }

    private static void drawForestMotif(Canvas c, int id, Paint core, Paint glow, Paint fill, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0: // Potion flask
                p.moveTo(-6f, -20f);
                p.lineTo(6f, -20f);
                p.moveTo(-4f, -20f);
                p.lineTo(-4f, -8f);
                p.cubicTo(-19f, -4f, -20f, 19f, 0, 20f);
                p.cubicTo(20f, 19f, 19f, -4f, 4f, -8f);
                p.lineTo(4f, -20f);
                p.moveTo(-13f, 7f);
                p.quadTo(-4f, 2f, 4f, 7f);
                p.quadTo(10f, 10f, 14f, 6f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(-4f, -1f, 2f, fill);
                c.drawCircle(3f, -13f, 1.8f, fill);
                break;
            case 1: // Forest owl
                p.addOval(new RectF(-15f, -12f, 15f, 20f), Path.Direction.CW);
                p.moveTo(-11f, -10f);
                p.lineTo(-14f, -20f);
                p.lineTo(-4f, -12f);
                p.moveTo(11f, -10f);
                p.lineTo(14f, -20f);
                p.lineTo(4f, -12f);
                p.addCircle(-6f, -2f, 5f, Path.Direction.CW);
                p.addCircle(6f, -2f, 5f, Path.Direction.CW);
                p.moveTo(-2f, 3f);
                p.lineTo(0, 8f);
                p.lineTo(2f, 3f);
                p.moveTo(-15f, 4f);
                p.quadTo(-8f, 11f, -11f, 17f);
                p.moveTo(15f, 4f);
                p.quadTo(8f, 11f, 11f, 17f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(-6f, -2f, 1.7f, fill);
                c.drawCircle(6f, -2f, 1.7f, fill);
                break;
            case 2: // Bat
                p.moveTo(0, -6f);
                p.lineTo(-4f, -13f);
                p.lineTo(-7f, -4f);
                p.cubicTo(-16f, -13f, -25f, -6f, -24f, 6f);
                p.quadTo(-16f, 2f, -13f, 10f);
                p.quadTo(-6f, 4f, 0, 11f);
                p.quadTo(6f, 4f, 13f, 10f);
                p.quadTo(16f, 2f, 24f, 6f);
                p.cubicTo(25f, -6f, 16f, -13f, 7f, -4f);
                p.lineTo(4f, -13f);
                p.close();
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3: // Feather
                p.moveTo(-16f, 18f);
                p.cubicTo(-10f, -6f, 4f, -22f, 19f, -20f);
                p.cubicTo(18f, -2f, 2f, 10f, -11f, 13f);
                p.moveTo(-20f, 22f);
                p.lineTo(15f, -16f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 4: // Spotted mushroom
                p.moveTo(-20f, 2f);
                p.cubicTo(-20f, -21f, 20f, -21f, 20f, 2f);
                p.close();
                p.moveTo(-8f, 2f);
                p.lineTo(-9f, 18f);
                p.quadTo(0, 22f, 9f, 18f);
                p.lineTo(8f, 2f);
                p.addCircle(-7f, -8f, 3.2f, Path.Direction.CW);
                p.addCircle(7f, -6f, 2.8f, Path.Direction.CW);
                p.addCircle(1f, -12f, 2.2f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 5: // Cratered moon
                p.addCircle(0, 0, 19f, Path.Direction.CW);
                p.addCircle(-6f, -6f, 4.2f, Path.Direction.CW);
                p.addCircle(7f, 4f, 5.2f, Path.Direction.CW);
                p.addCircle(-4f, 10f, 2.6f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6:
                addLightning(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7:
                addShield(p, 22f);
                p.moveTo(0, -18f);
                p.lineTo(0, 19f);
                p.moveTo(-14f, -3f);
                p.lineTo(14f, -3f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8: // Campfire
                p.moveTo(-18f, 18f);
                p.lineTo(18f, 12f);
                p.moveTo(-18f, 12f);
                p.lineTo(18f, 18f);
                p.moveTo(0, -21f);
                p.cubicTo(14f, -6f, 16f, 9f, 0, 12f);
                p.cubicTo(-16f, 9f, -14f, -6f, 0, -21f);
                p.close();
                emitPath(c, p, core, glow, useGlow);
                break;
            case 9: // Leaf sprout
                p.moveTo(0, 20f);
                p.lineTo(0, -4f);
                p.moveTo(0, 2f);
                p.cubicTo(-2f, -16f, -18f, -16f, -18f, -6f);
                p.cubicTo(-18f, 4f, -4f, 4f, 0, 2f);
                p.moveTo(0, -2f);
                p.cubicTo(2f, -20f, 19f, -20f, 19f, -10f);
                p.cubicTo(19f, 0f, 4f, 0f, 0, -2f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 10: // Coins
                p.addCircle(-6f, 4f, 12f, Path.Direction.CW);
                p.addCircle(8f, -5f, 11f, Path.Direction.CW);
                p.moveTo(8f, -10f);
                p.lineTo(8f, 0f);
                emitPath(c, p, core, glow, useGlow);
                break;
            default: // Pine tree
                p.moveTo(0, -22f);
                p.lineTo(-10f, -8f);
                p.lineTo(-5f, -8f);
                p.lineTo(-15f, 4f);
                p.lineTo(-8f, 4f);
                p.lineTo(-18f, 15f);
                p.lineTo(18f, 15f);
                p.lineTo(8f, 4f);
                p.lineTo(15f, 4f);
                p.lineTo(5f, -8f);
                p.lineTo(10f, -8f);
                p.close();
                p.moveTo(-3f, 15f);
                p.lineTo(-3f, 22f);
                p.lineTo(3f, 22f);
                p.lineTo(3f, 15f);
                emitPath(c, p, core, glow, useGlow);
                break;
        }
    }

    private static void drawArcadeMotif(Canvas c, int id, Paint core, Paint glow, Paint fill, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0: // Retro console
                p.addRoundRect(new RectF(-22f, -12f, 22f, 14f), 3f, 3f, Path.Direction.CW);
                p.addRect(-15f, -12f, 15f, -4f, Path.Direction.CW);
                p.moveTo(-16f, 4f);
                p.lineTo(-6f, 4f);
                p.moveTo(-16f, 9f);
                p.lineTo(-6f, 9f);
                p.addCircle(12f, 6f, 3.2f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 1: // Classic rectangular controller
                p.addRoundRect(new RectF(-24f, -11f, 24f, 11f), 4f, 4f, Path.Direction.CW);
                p.moveTo(-14f, -5f);
                p.lineTo(-14f, 5f);
                p.moveTo(-19f, 0f);
                p.lineTo(-9f, 0f);
                p.moveTo(-3f, 4f);
                p.lineTo(2f, 4f);
                p.addCircle(10f, 3f, 2.8f, Path.Direction.CW);
                p.addCircle(17f, -2f, 2.8f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2:
                addArcadeCabinet(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3: // Handheld console
                p.addRoundRect(new RectF(-15f, -22f, 15f, 22f), 4f, 4f, Path.Direction.CW);
                p.addRect(-10f, -17f, 10f, -2f, Path.Direction.CW);
                p.moveTo(-8f, 6f);
                p.lineTo(-8f, 14f);
                p.moveTo(-12f, 10f);
                p.lineTo(-4f, 10f);
                p.addCircle(5f, 11f, 2.2f, Path.Direction.CW);
                p.addCircle(10f, 7f, 2.2f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 4: // Banana bunch
                p.moveTo(-14f, -14f);
                p.cubicTo(-18f, 6f, -2f, 18f, 14f, 12f);
                p.cubicTo(4f, 8f, -6f, -2f, -8f, -14f);
                p.moveTo(-8f, -14f);
                p.cubicTo(-4f, 4f, 10f, 10f, 20f, 2f);
                p.moveTo(-12f, -14f);
                p.lineTo(-8f, -20f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 5: // Tetris blocks (T & L)
                p.addRect(-18f, -16f, -8f, -6f, Path.Direction.CW);
                p.addRect(-8f, -16f, 2f, -6f, Path.Direction.CW);
                p.addRect(2f, -16f, 12f, -6f, Path.Direction.CW);
                p.addRect(-8f, -6f, 2f, 4f, Path.Direction.CW);
                p.addRect(-4f, 8f, 6f, 18f, Path.Direction.CW);
                p.addRect(6f, 8f, 16f, 18f, Path.Direction.CW);
                p.addRect(6f, -2f, 16f, 8f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6:
                addGear(p, 8, 20f, 14.5f, 6.5f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7: // Paper boat
                p.moveTo(-24f, 4f);
                p.lineTo(24f, 4f);
                p.lineTo(14f, 15f);
                p.lineTo(-14f, 15f);
                p.close();
                p.moveTo(-12f, 4f);
                p.lineTo(0, -14f);
                p.lineTo(12f, 4f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8:
                addHeart(p, 21f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 9: // Arcade ghost
                p.moveTo(-15f, 16f);
                p.lineTo(-15f, -4f);
                p.arcTo(new RectF(-15f, -19f, 15f, 11f), 180, 180, false);
                p.lineTo(15f, 16f);
                p.lineTo(8f, 10f);
                p.lineTo(0, 16f);
                p.lineTo(-8f, 10f);
                p.close();
                p.addCircle(-6f, -3f, 3.6f, Path.Direction.CW);
                p.addCircle(6f, -3f, 3.6f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 10: // Twin cherries
                p.addCircle(-10f, 10f, 8.5f, Path.Direction.CW);
                p.addCircle(10f, 12f, 8.5f, Path.Direction.CW);
                p.moveTo(-10f, 1f);
                p.quadTo(-4f, -16f, 4f, -19f);
                p.moveTo(10f, 3f);
                p.quadTo(10f, -12f, 4f, -19f);
                p.moveTo(4f, -19f);
                p.quadTo(14f, -22f, 18f, -13f);
                p.quadTo(9f, -12f, 4f, -19f);
                emitPath(c, p, core, glow, useGlow);
                break;
            default:
                addGamepad(p, 24f);
                emitPath(c, p, core, glow, useGlow);
                break;
        }
    }

    private static void drawWinterMotif(Canvas c, int id, Paint core, Paint glow, Paint fill, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0: // Ornate lacy 6-point snowflake A
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
                    p.moveTo(0, 0);
                    p.lineTo(cos * 24f, sin * 24f);
                    for (int b = 1; b <= 2; b++) {
                        float d = b * 9.5f;
                        float bx = cos * d, by = sin * d;
                        float bl = b == 1 ? 7.5f : 5.5f;
                        p.moveTo(bx, by);
                        p.lineTo(bx + (float) Math.cos(a + 0.95) * bl, by + (float) Math.sin(a + 0.95) * bl);
                        p.moveTo(bx, by);
                        p.lineTo(bx + (float) Math.cos(a - 0.95) * bl, by + (float) Math.sin(a - 0.95) * bl);
                    }
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 1: // Royal crystal snowflake B with inner hex
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    float x0 = (float) Math.cos(a) * 8f, y0 = (float) Math.sin(a) * 8f;
                    if (i == 0) p.moveTo(x0, y0);
                    else p.lineTo(x0, y0);
                }
                p.close();
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
                    p.moveTo(cos * 8f, sin * 8f);
                    p.lineTo(cos * 23f, sin * 23f);
                    p.moveTo(cos * 16f, sin * 16f);
                    p.lineTo(cos * 12f - sin * 5.5f, sin * 12f + cos * 5.5f);
                    p.moveTo(cos * 16f, sin * 16f);
                    p.lineTo(cos * 12f + sin * 5.5f, sin * 12f - cos * 5.5f);
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2: // Fern snowflake C
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
                    p.moveTo(cos * 3f, sin * 3f);
                    p.lineTo(cos * 23f, sin * 23f);
                    for (float d = 8f; d <= 19f; d += 5.5f) {
                        float bl = 6.2f - (d - 8f) * 0.25f;
                        p.moveTo(cos * d, sin * d);
                        p.lineTo(cos * d + (float) Math.cos(a + 1.05) * bl, sin * d + (float) Math.sin(a + 1.05) * bl);
                        p.moveTo(cos * d, sin * d);
                        p.lineTo(cos * d + (float) Math.cos(a - 1.05) * bl, sin * d + (float) Math.sin(a - 1.05) * bl);
                    }
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3: // Rounded ice flower A
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    float cx = (float) Math.cos(a) * 12.5f;
                    float cy = (float) Math.sin(a) * 12.5f;
                    p.addCircle(cx, cy, 7.2f, Path.Direction.CW);
                }
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, 0, 3.2f, fill);
                break;
            case 4: // Frosted lotus rosette
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    float tx = (float) Math.cos(a) * 21f, ty = (float) Math.sin(a) * 21f;
                    float lx = (float) Math.cos(a + 0.5) * 9f, ly = (float) Math.sin(a + 0.5) * 9f;
                    float rx = (float) Math.cos(a - 0.5) * 9f, ry = (float) Math.sin(a - 0.5) * 9f;
                    p.moveTo(0, 0);
                    p.quadTo(lx, ly, tx, ty);
                    p.quadTo(rx, ry, 0, 0);
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 5: // Crystalline 8-point star
                addStar(p, 8, 23f, 7f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6: // Double-ringed hex medallion
                for (int ring = 0; ring < 2; ring++) {
                    float r = ring == 0 ? 19f : 11f;
                    double off = ring * (Math.PI / 6.0);
                    for (int i = 0; i < 6; i++) {
                        double a = off + i * Math.PI / 3.0;
                        float x = (float) Math.cos(a) * r, y = (float) Math.sin(a) * r;
                        if (i == 0) p.moveTo(x, y);
                        else p.lineTo(x, y);
                    }
                    p.close();
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7: // Icicle trio
                p.moveTo(-16f, -14f);
                p.lineTo(16f, -14f);
                p.moveTo(-12f, -14f);
                p.lineTo(-9f, 12f);
                p.lineTo(-5f, -14f);
                p.moveTo(-3f, -14f);
                p.lineTo(0, 21f);
                p.lineTo(3f, -14f);
                p.moveTo(6f, -14f);
                p.lineTo(10f, 8f);
                p.lineTo(14f, -14f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8: // Glacial 4-point concave sparkle
                p.moveTo(0, -22f);
                p.quadTo(2f, -2f, 22f, 0);
                p.quadTo(2f, 2f, 0, 22f);
                p.quadTo(-2f, 2f, -22f, 0);
                p.quadTo(-2f, -2f, 0, -22f);
                p.close();
                p.addCircle(0, 0, 4f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            default: // Mini snow cluster
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    p.moveTo(0, 0);
                    p.lineTo((float) Math.cos(a) * 16f, (float) Math.sin(a) * 16f);
                }
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(-17f, -11f, 2.4f, fill);
                c.drawCircle(17f, 10f, 2.2f, fill);
                c.drawCircle(14f, -14f, 1.8f, fill);
                break;
        }
    }

    private static void drawCosmicCatMotif(Canvas c, int id, Paint core, Paint glow, Paint fill,
                                           Paint textCore, Paint textGlow, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0: // Astronaut cat face
                p.addCircle(0, 2f, 19f, Path.Direction.CW);
                p.addCircle(0, 2f, 13.5f, Path.Direction.CW);
                p.moveTo(-11f, -8f);
                p.lineTo(-14f, -21f);
                p.lineTo(-3f, -14f);
                p.moveTo(11f, -8f);
                p.lineTo(14f, -21f);
                p.lineTo(3f, -14f);
                p.moveTo(-2f, 3f);
                p.lineTo(0, 6f);
                p.lineTo(2f, 3f);
                p.moveTo(-12f, 3f);
                p.lineTo(-6f, 4f);
                p.moveTo(12f, 3f);
                p.lineTo(6f, 4f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(-5.5f, -1.5f, 1.8f, fill);
                c.drawCircle(5.5f, -1.5f, 1.8f, fill);
                break;
            case 1: // Wink cat planet
                p.moveTo(-14f, -2f);
                p.lineTo(-13f, -17f);
                p.lineTo(-4f, -10f);
                p.lineTo(4f, -10f);
                p.lineTo(13f, -17f);
                p.lineTo(14f, -2f);
                p.addArc(new RectF(-14f, -10f, 14f, 14f), 0, 180);
                p.moveTo(-8f, -1f);
                p.lineTo(-3f, -1f);
                p.moveTo(-4f, 7f);
                p.quadTo(0, 10f, 4f, 7f);
                p.addArc(new RectF(-23f, 8f, 23f, 20f), 195, 150);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(6f, -1f, 2f, fill);
                break;
            case 2:
                addRocket(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3:
                emitText(c, "E=mc²", 0, 6f, 15f, TF_MATH_ITALIC, textCore, textGlow, useGlow);
                break;
            case 4: // UFO saucer
                p.addArc(new RectF(-11f, -14f, 11f, 6f), 180, 180);
                p.addOval(new RectF(-23f, -5f, 23f, 9f), Path.Direction.CW);
                p.moveTo(-8f, 9f);
                p.lineTo(-14f, 21f);
                p.moveTo(8f, 9f);
                p.lineTo(14f, 21f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(-11f, 2f, 1.9f, fill);
                c.drawCircle(0, 3.5f, 1.9f, fill);
                c.drawCircle(11f, 2f, 1.9f, fill);
                break;
            case 5: // Cute alien
                p.moveTo(0, 19f);
                p.cubicTo(-16f, 10f, -20f, -16f, 0, -16f);
                p.cubicTo(20f, -16f, 16f, 10f, 0, 19f);
                p.close();
                p.addOval(new RectF(-11f, -6f, -3f, 4f), Path.Direction.CW);
                p.addOval(new RectF(3f, -6f, 11f, 4f), Path.Direction.CW);
                p.moveTo(0, -16f);
                p.lineTo(0, -23f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, -23f, 2.2f, fill);
                break;
            case 6: // Earth globe
                p.addCircle(0, 0, 18f, Path.Direction.CW);
                p.addOval(new RectF(-9f, -18f, 9f, 18f), Path.Direction.CW);
                p.moveTo(-17f, 0f);
                p.lineTo(17f, 0f);
                p.moveTo(-14f, -10f);
                p.quadTo(0, -6f, 14f, -10f);
                p.moveTo(-14f, 10f);
                p.quadTo(0, 6f, 14f, 10f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7:
                addCrescentMoon(p, 21f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8:
                addPaperPlane(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 9: // Infinity ∞
                p.moveTo(0, 0);
                p.cubicTo(8f, -13f, 23f, -13f, 23f, 0);
                p.cubicTo(23f, 13f, 8f, 13f, 0, 0);
                p.cubicTo(-8f, -13f, -23f, -13f, -23f, 0);
                p.cubicTo(-23f, 13f, -8f, 13f, 0, 0);
                emitPath(c, p, core, glow, useGlow);
                break;
            default:
                addSaturn(p, 22f);
                emitPath(c, p, core, glow, useGlow);
                break;
        }
    }

    private static void drawMusicMotif(Canvas c, int id, Paint core, Paint glow, Paint fill, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0: // Vinyl record
                p.addCircle(0, 0, 20f, Path.Direction.CW);
                p.addCircle(0, 0, 14f, Path.Direction.CW);
                p.addCircle(0, 0, 6.5f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, 0, 2.2f, fill);
                break;
            case 1: // Studio microphone
                p.addRoundRect(new RectF(-7.5f, -20f, 7.5f, 3f), 7.5f, 7.5f, Path.Direction.CW);
                p.moveTo(-7f, -12f);
                p.lineTo(7f, -12f);
                p.moveTo(-7f, -6f);
                p.lineTo(7f, -6f);
                p.addArc(new RectF(-13f, -6f, 13f, 12f), 0, 180);
                p.moveTo(0, 12f);
                p.lineTo(0, 20f);
                p.moveTo(-9f, 20f);
                p.lineTo(9f, 20f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2:
                addEighthNotes(p, 22f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3: // Treble clef
                p.moveTo(4f, 18f);
                p.cubicTo(4f, 24f, -6f, 24f, -6f, 18f);
                p.moveTo(4f, 18f);
                p.lineTo(2f, -16f);
                p.cubicTo(2f, -24f, 12f, -22f, 8f, -11f);
                p.cubicTo(4f, -1f, -12f, 2f, -9f, 12f);
                p.cubicTo(-6f, 20f, 11f, 17f, 10f, 6f);
                p.cubicTo(9f, -1f, -2f, -1f, -1f, 8f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 4:
                addHeadphones(p, 22f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 5: // Equalizer bars
                float[] heights = {12f, 24f, 17f, 30f, 14f};
                for (int i = 0; i < heights.length; i++) {
                    float x = -18f + i * 9f;
                    p.moveTo(x, 16f);
                    p.lineTo(x, 16f - heights[i]);
                }
                p.moveTo(-22f, 18f);
                p.lineTo(22f, 18f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6:
                addCassette(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7: // Studio speaker
                p.addRoundRect(new RectF(-14f, -21f, 14f, 21f), 4f, 4f, Path.Direction.CW);
                p.addCircle(0, -10f, 4.5f, Path.Direction.CW);
                p.addCircle(0, 7f, 9f, Path.Direction.CW);
                p.addCircle(0, 7f, 3f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8: // Single sixteenth note
                p.addOval(new RectF(-12f, 5f, 3f, 18f), Path.Direction.CW);
                p.moveTo(3f, 11f);
                p.lineTo(3f, -19f);
                p.cubicTo(15f, -14f, 16f, -6f, 12f, -2f);
                p.moveTo(3f, -10f);
                p.cubicTo(14f, -6f, 15f, 2f, 11f, 6f);
                emitPath(c, p, core, glow, useGlow);
                break;
            default: // Guitar pick with wave
                p.moveTo(-16f, -10f);
                p.cubicTo(-16f, -21f, 16f, -21f, 16f, -10f);
                p.cubicTo(16f, 6f, 5f, 20f, 0, 21f);
                p.cubicTo(-5f, 20f, -16f, 6f, -16f, -10f);
                p.close();
                p.moveTo(-9f, -2f);
                p.quadTo(-4f, -10f, 0, -2f);
                p.quadTo(4f, 6f, 9f, -2f);
                emitPath(c, p, core, glow, useGlow);
                break;
        }
    }

    private static void drawTechMotif(Canvas c, int id, Paint core, Paint glow, Paint fill,
                                      Paint textCore, Paint textGlow, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0: // Microchip CPU
                p.addRoundRect(new RectF(-12f, -12f, 12f, 12f), 3f, 3f, Path.Direction.CW);
                p.addRect(-5.5f, -5.5f, 5.5f, 5.5f, Path.Direction.CW);
                for (float d = -7f; d <= 7f; d += 7f) {
                    p.moveTo(d, -12f);
                    p.lineTo(d, -20f);
                    p.moveTo(d, 12f);
                    p.lineTo(d, 20f);
                    p.moveTo(-12f, d);
                    p.lineTo(-20f, d);
                    p.moveTo(12f, d);
                    p.lineTo(20f, d);
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 1: // Padlock
                p.addRoundRect(new RectF(-15f, -3f, 15f, 20f), 4f, 4f, Path.Direction.CW);
                p.addArc(new RectF(-9f, -21f, 9f, -1f), 180, 180);
                p.moveTo(-9f, -11f);
                p.lineTo(-9f, -3f);
                p.moveTo(9f, -11f);
                p.lineTo(9f, -3f);
                p.addCircle(0, 6f, 3.2f, Path.Direction.CW);
                p.moveTo(0, 9.2f);
                p.lineTo(0, 14f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2: // Code tag </>
                p.moveTo(-11f, -10f);
                p.lineTo(-22f, 0);
                p.lineTo(-11f, 10f);
                p.moveTo(11f, -10f);
                p.lineTo(22f, 0);
                p.lineTo(11f, 10f);
                p.moveTo(5f, -15f);
                p.lineTo(-5f, 15f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 3: // Terminal >_
                p.addRoundRect(new RectF(-22f, -16f, 22f, 16f), 4f, 4f, Path.Direction.CW);
                p.moveTo(-22f, -7f);
                p.lineTo(22f, -7f);
                p.moveTo(-14f, 0f);
                p.lineTo(-7f, 5f);
                p.lineTo(-14f, 10f);
                p.moveTo(-2f, 10f);
                p.lineTo(11f, 10f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(-16f, -11.5f, 1.4f, fill);
                c.drawCircle(-10f, -11.5f, 1.4f, fill);
                break;
            case 4: // Hex network nodes
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    float x = (float) Math.cos(a) * 10f, y = (float) Math.sin(a) * 10f;
                    if (i == 0) p.moveTo(x, y);
                    else p.lineTo(x, y);
                }
                p.close();
                for (int i = 0; i < 3; i++) {
                    double a = -Math.PI / 2.0 + i * (2.0 * Math.PI / 3.0);
                    p.moveTo((float) Math.cos(a) * 10f, (float) Math.sin(a) * 10f);
                    p.lineTo((float) Math.cos(a) * 19f, (float) Math.sin(a) * 19f);
                    p.addCircle((float) Math.cos(a) * 21f, (float) Math.sin(a) * 21f, 2.8f, Path.Direction.CW);
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 5:
                addLightning(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6: // Security shield + checkmark
                addShield(p, 22f);
                p.moveTo(-7f, 0f);
                p.lineTo(-2f, 6f);
                p.lineTo(8f, -6f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7: // Circuit traces
                p.moveTo(-20f, -10f);
                p.lineTo(-6f, -10f);
                p.lineTo(2f, -2f);
                p.lineTo(15f, -2f);
                p.moveTo(-18f, 12f);
                p.lineTo(-4f, 12f);
                p.lineTo(4f, 4f);
                p.lineTo(18f, 4f);
                p.addCircle(18f, -2f, 3.2f, Path.Direction.CW);
                p.addCircle(-20f, 12f, 3.2f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 8: // Signal node / Wi-Fi
                p.addArc(new RectF(-20f, -16f, 20f, 24f), 225, 90);
                p.addArc(new RectF(-13f, -9f, 13f, 17f), 225, 90);
                p.addArc(new RectF(-6f, -2f, 6f, 10f), 225, 90);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, 11f, 3f, fill);
                break;
            default: // Binary badge
                p.addRoundRect(new RectF(-21f, -13f, 21f, 13f), 6f, 6f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                emitText(c, "01/10", 0, 4.5f, 11.2f, TF_MONO_BOLD, textCore, textGlow, useGlow);
                break;
        }
    }

    private static void drawLuxuryMotif(Canvas c, int id, Paint core, Paint glow, Paint fill, boolean useGlow) {
        Path p = new Path();
        switch (id) {
            case 0:
                addDiamond(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 1: // Emerald-cut crystal
                p.moveTo(-10f, -21f);
                p.lineTo(10f, -21f);
                p.lineTo(16f, -13f);
                p.lineTo(16f, 13f);
                p.lineTo(10f, 21f);
                p.lineTo(-10f, 21f);
                p.lineTo(-16f, 13f);
                p.lineTo(-16f, -13f);
                p.close();
                p.addRect(-9f, -13f, 9f, 13f, Path.Direction.CW);
                p.moveTo(-10f, -21f);
                p.lineTo(-9f, -13f);
                p.moveTo(10f, -21f);
                p.lineTo(9f, -13f);
                p.moveTo(-10f, 21f);
                p.lineTo(-9f, 13f);
                p.moveTo(10f, 21f);
                p.lineTo(9f, 13f);
                emitPath(c, p, core, glow, useGlow);
                break;
            case 2:
                addCrown(p, 23f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, -17f, 2.2f, fill);
                break;
            case 3: // Orbital astrolabe rings
                Path r1 = new Path();
                r1.addOval(new RectF(-23f, -8f, 23f, 8f), Path.Direction.CW);
                Matrix m1 = new Matrix();
                m1.setRotate(32);
                r1.transform(m1);
                Path r2 = new Path();
                r2.addOval(new RectF(-23f, -8f, 23f, 8f), Path.Direction.CW);
                Matrix m2 = new Matrix();
                m2.setRotate(-32);
                r2.transform(m2);
                p.addPath(r1);
                p.addPath(r2);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, 0, 3.2f, fill);
                break;
            case 4: // 8-point compass rose star
                addStar(p, 8, 23f, 6f);
                emitPath(c, p, core, glow, useGlow);
                c.drawCircle(0, 0, 2.8f, fill);
                break;
            case 5: // Laurel wreath arcs
                p.addArc(new RectF(-19f, -19f, 19f, 19f), 115, 130);
                p.addArc(new RectF(-19f, -19f, 19f, 19f), -65, 130);
                for (int side = -1; side <= 1; side += 2) {
                    for (int k = 0; k < 4; k++) {
                        float y = -10f + k * 7f;
                        float x = side * (17f - Math.abs(y) * 0.25f);
                        p.moveTo(x, y);
                        p.lineTo(x + side * 5f, y - 4f);
                    }
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 6: // Art-deco sunburst fan
                p.addArc(new RectF(-22f, -12f, 22f, 32f), 180, 180);
                p.moveTo(-22f, 10f);
                p.lineTo(22f, 10f);
                for (int i = 0; i <= 6; i++) {
                    double a = Math.PI + i * (Math.PI / 6.0);
                    p.moveTo(0, 10f);
                    p.lineTo((float) Math.cos(a) * 20f, 10f + (float) Math.sin(a) * 20f);
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            case 7: // Crescent & luxury star
                addCrescentMoon(p, 21f);
                emitPath(c, p, core, glow, useGlow);
                Path st = new Path();
                st.moveTo(10f, -12f);
                st.quadTo(10f, -2f, 18f, -2f);
                st.quadTo(10f, -2f, 10f, 8f);
                st.quadTo(10f, -2f, 2f, -2f);
                st.quadTo(10f, -2f, 10f, -12f);
                st.close();
                emitPath(c, st, core, glow, useGlow);
                break;
            case 8: // Faceted octagon signet
                for (int ring = 0; ring < 2; ring++) {
                    float r = ring == 0 ? 20f : 12f;
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI / 8.0 + i * Math.PI / 4.0;
                        float x = (float) Math.cos(a) * r, y = (float) Math.sin(a) * r;
                        if (i == 0) p.moveTo(x, y);
                        else p.lineTo(x, y);
                    }
                    p.close();
                }
                for (int i = 0; i < 8; i += 2) {
                    double a = Math.PI / 8.0 + i * Math.PI / 4.0;
                    p.moveTo((float) Math.cos(a) * 12f, (float) Math.sin(a) * 12f);
                    p.lineTo((float) Math.cos(a) * 20f, (float) Math.sin(a) * 20f);
                }
                emitPath(c, p, core, glow, useGlow);
                break;
            default: // Twin interlocking rings
                p.addCircle(-7f, 0, 13f, Path.Direction.CW);
                p.addCircle(7f, 0, 13f, Path.Direction.CW);
                emitPath(c, p, core, glow, useGlow);
                break;
        }
    }
}
