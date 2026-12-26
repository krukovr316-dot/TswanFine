package com.th3nekit.finegram.tswan;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.text.TextUtils;

import com.th3nekit.finegram.helpers.ui.FGCustomFont;

import org.lsposed.hiddenapibypass.HiddenApiBypass;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.ui.ActionBar.Theme;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages TswanFine bundled modern UI fonts with verified full Cyrillic support
 * and live preview / runtime switching without crashes.
 */
public final class TswanFonts {

    public static final String FONT_DEFAULT = "default";

    public static final class FontOption {
        public final String id;
        public final String title;
        public final String subtitle;
        public final String assetPath;
        public final int minWeight;
        public final int maxWeight;

        FontOption(String id, String title, String subtitle, String assetPath, int minWeight, int maxWeight) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.assetPath = assetPath;
            this.minWeight = minWeight;
            this.maxWeight = maxWeight;
        }
    }

    public static final List<FontOption> OPTIONS = Collections.unmodifiableList(Arrays.asList(
            new FontOption(FONT_DEFAULT, "Стандартный (Roboto)", "Классический системный шрифт", null, 400, 700),
            new FontOption("inter", "Inter", "Чистый современный UI-гротеск", "fonts/tswan_inter.ttf", 100, 900),
            new FontOption("manrope", "Manrope", "Современный геометричный баланс", "fonts/tswan_manrope.ttf", 200, 800),
            new FontOption("nunito", "Nunito", "Стильный мягкий и округлый", "fonts/tswan_nunito.ttf", 200, 1000),
            new FontOption("montserrat", "Montserrat", "Премиальный выразительный гротеск", "fonts/tswan_montserrat.ttf", 100, 900),
            new FontOption("onest", "Onest", "Аккуратный кириллический стиль", "fonts/tswan_onest.ttf", 100, 900),
            new FontOption("rubik", "Rubik", "Удобный мягкий гуманист", "fonts/tswan_rubik.ttf", 300, 900),
            new FontOption("jetbrains_mono", "JetBrains Mono", "Эстетичный минимализм и техно", "fonts/tswan_jetbrains_mono.ttf", 100, 800),
            new FontOption("golos_text", "Golos Text", "Современный нео-гротеск с эталонной кириллицей", "fonts/tswan_golos_text.ttf", 400, 900),
            new FontOption("tektur", "Tektur", "Футуристичный кибер-техно с чёткой геометрией", "fonts/tswan_tektur.ttf", 400, 900),
            new FontOption("exo2", "Exo 2", "Скоростной техно-футуризм и плавные углы", "fonts/tswan_exo2.ttf", 100, 900),
            new FontOption("wix_display", "Wix Madefor Display", "Выразительный жирный заголовочный стиль", "fonts/tswan_wix_display.ttf", 400, 800),
            new FontOption("geologica", "Geologica", "Мягкий iOS-стиль с округлым характером", "fonts/tswan_geologica.ttf", 100, 900),
            new FontOption("playfair_display", "Playfair Display", "Контрастная журнальная антиква с кириллицей", "fonts/tswan_playfair_display.ttf", 400, 900)
    ));

    private static final Object LOCK = new Object();
    private static final ConcurrentHashMap<String, Typeface> CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> CYRILLIC_VERIFIED = new ConcurrentHashMap<>();
    private static final Paint VERIFY_PAINT = new Paint();

    private static boolean origCaptured = false;
    private static Typeface origDefault;
    private static Typeface origDefaultBold;
    private static Typeface origSansSerif;
    private static Typeface[] origDefaults;
    private static final HashMap<String, Typeface> origSystemMap = new HashMap<>();
    private static boolean hiddenApiDone = false;

    private static volatile String cachedFontId;
    private static volatile FontOption cachedOption;
    private static volatile boolean prefListenerRegistered = false;
    private static final SharedPreferences.OnSharedPreferenceChangeListener FONT_PREF_LISTENER = (prefs, key) -> {
        if (key == null || "TSWAN_UiFontId".equals(key)) {
            refreshSavedFontCache(prefs);
        }
    };

    private TswanFonts() {
    }

    private static void refreshSavedFontCache(SharedPreferences prefs) {
        try {
            String id = prefs != null ? prefs.getString("TSWAN_UiFontId", FONT_DEFAULT) : FONT_DEFAULT;
            if (TextUtils.isEmpty(id)) {
                id = FONT_DEFAULT;
            }
            cachedFontId = id;
            cachedOption = findOption(id);
        } catch (Throwable e) {
            cachedFontId = FONT_DEFAULT;
            cachedOption = OPTIONS.get(0);
        }
    }

    /**
     * Reads the selected font ID from an in-memory cache backed by SharedPreferences
     * without initializing TswanAppearanceConfig or Theme (safe during early ApplicationLoader.onCreate).
     */
    private static String getSavedUiFontId() {
        String id = cachedFontId;
        if (id != null) {
            return id;
        }
        try {
            if (ApplicationLoader.applicationContext == null) {
                return FONT_DEFAULT;
            }
            synchronized (LOCK) {
                if (cachedFontId != null) {
                    return cachedFontId;
                }
                SharedPreferences p = ApplicationLoader.applicationContext
                        .getSharedPreferences("mainconfig", Activity.MODE_PRIVATE);
                if (!prefListenerRegistered) {
                    p.registerOnSharedPreferenceChangeListener(FONT_PREF_LISTENER);
                    prefListenerRegistered = true;
                }
                refreshSavedFontCache(p);
                return cachedFontId != null ? cachedFontId : FONT_DEFAULT;
            }
        } catch (Throwable e) {
            return FONT_DEFAULT;
        }
    }

    public static FontOption currentOption() {
        FontOption opt = cachedOption;
        if (opt != null && cachedFontId != null) {
            return opt;
        }
        return findOption(getSavedUiFontId());
    }

    public static FontOption findOption(String id) {
        if (!TextUtils.isEmpty(id)) {
            for (FontOption opt : OPTIONS) {
                if (opt.id.equals(id)) {
                    return opt;
                }
            }
        }
        return OPTIONS.get(0);
    }

    public static boolean isCustomUiFontActive() {
        try {
            if (FGCustomFont.isActive()) {
                return false;
            }
            final FontOption opt = currentOption();
            return opt != null && !FONT_DEFAULT.equals(opt.id) && !TextUtils.isEmpty(opt.assetPath);
        } catch (Throwable e) {
            return false;
        }
    }

    public static Typeface getTypeface(int weight, boolean italic) {
        try {
            final FontOption opt = currentOption();
            if (opt == null || FONT_DEFAULT.equals(opt.id) || TextUtils.isEmpty(opt.assetPath)) {
                return null;
            }
            return getOptionTypeface(opt.id, weight, italic);
        } catch (Throwable e) {
            return null;
        }
    }

    public static Typeface getPreviewTypeface(String fontId, int weight) {
        final FontOption opt = findOption(fontId);
        if (opt == null || FONT_DEFAULT.equals(opt.id) || TextUtils.isEmpty(opt.assetPath)) {
            captureOriginals();
            if (weight >= 500) {
                if (origDefaultBold != null) return origDefaultBold;
                return Typeface.create("sans-serif-medium", Typeface.NORMAL);
            }
            return origDefault != null ? origDefault : Typeface.SANS_SERIF;
        }
        return getOptionTypeface(opt.id, weight, false);
    }

    public static Typeface getOptionTypeface(String fontId, int weight, boolean italic) {
        final FontOption opt = findOption(fontId);
        if (opt == null || opt.assetPath == null) {
            return null;
        }
        final int normalizedWeight = Math.max(opt.minWeight, Math.min(opt.maxWeight, normalizeWeight(weight)));
        final String key = opt.id + ":" + normalizedWeight + ":" + (italic ? 1 : 0);
        Typeface cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            if (ApplicationLoader.applicationContext == null) {
                return null;
            }
            final AssetManager assets = ApplicationLoader.applicationContext.getAssets();
            if (assets == null) {
                return null;
            }
            Typeface built = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    Typeface.Builder builder = new Typeface.Builder(assets, opt.assetPath);
                    builder.setFontVariationSettings("'wght' " + normalizedWeight);
                    builder.setWeight(normalizedWeight);
                    builder.setItalic(italic);
                    built = builder.build();
                } catch (Throwable ignored) {
                    built = null;
                }
            }
            if (built == null) {
                Typeface base = Typeface.createFromAsset(assets, opt.assetPath);
                if (base != null) {
                    int style = Typeface.NORMAL;
                    if (normalizedWeight >= 600 && italic) style = Typeface.BOLD_ITALIC;
                    else if (normalizedWeight >= 600) style = Typeface.BOLD;
                    else if (italic) style = Typeface.ITALIC;
                    built = style == Typeface.NORMAL ? base : Typeface.create(base, style);
                }
            } else if (italic && !built.isItalic()) {
                built = Typeface.create(built, Typeface.ITALIC);
            }
            if (built != null && hasCyrillicSupport(opt.id, built)) {
                CACHE.put(key, built);
                return built;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Cold-start initialization: never initializes Theme or runs Typeface reflection
     * when the default system font is active.
     */
    public static void initOnAppStart() {
        try {
            if (ApplicationLoader.applicationContext != null) {
                synchronized (LOCK) {
                    SharedPreferences p = ApplicationLoader.applicationContext
                            .getSharedPreferences("mainconfig", Activity.MODE_PRIVATE);
                    if (!prefListenerRegistered) {
                        p.registerOnSharedPreferenceChangeListener(FONT_PREF_LISTENER);
                        prefListenerRegistered = true;
                    }
                    refreshSavedFontCache(p);
                }
            }
            if (FGCustomFont.isActive()) {
                return;
            }
            final FontOption opt = currentOption();
            if (opt == null || FONT_DEFAULT.equals(opt.id) || TextUtils.isEmpty(opt.assetPath)) {
                return;
            }
            captureOriginals();
            installSystemDefaults(opt, false);
            AndroidUtilities.clearTypefaceCache();
            org.telegram.messenger.Utilities.globalQueue.postRunnable(() -> {
                try {
                    if (!opt.equals(currentOption()) || FGCustomFont.isActive()) {
                        return;
                    }
                    getOptionTypeface(opt.id, 800, false);
                    getOptionTypeface(opt.id, 400, true);
                    getOptionTypeface(opt.id, 700, true);
                    AndroidUtilities.runOnUIThread(() -> {
                        try {
                            if (opt.equals(currentOption()) && !FGCustomFont.isActive()) {
                                installSystemDefaults(opt, true);
                            }
                        } catch (Throwable ignored) {
                        }
                    });
                } catch (Throwable ignored) {
                }
            }, 1200);
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    public static void applyCurrentFont(boolean rebuildUi) {
        try {
            if (ApplicationLoader.applicationContext != null) {
                refreshSavedFontCache(ApplicationLoader.applicationContext
                        .getSharedPreferences("mainconfig", Activity.MODE_PRIVATE));
            }
            if (FGCustomFont.isActive()) {
                return;
            }
            final FontOption opt = currentOption();
            final boolean customActive = opt != null && !FONT_DEFAULT.equals(opt.id) && opt.assetPath != null;
            if (!customActive && !origCaptured) {
                return;
            }
            captureOriginals();
            installSystemDefaults(customActive ? opt : null, true);
            AndroidUtilities.clearTypefaceCache();
            try {
                Theme.refreshTswanFonts();
            } catch (Throwable ignored) {
            }
            if (rebuildUi) {
                AndroidUtilities.runOnUIThread(() -> {
                    try {
                        Theme.applyCommonTheme();
                        Theme.applyDialogsTheme();
                        Theme.applyProfileTheme();
                        Theme.applyChatTheme(false, true);
                    } catch (Throwable ignored) {
                    }
                    if (org.telegram.ui.LaunchActivity.instance != null) {
                        org.telegram.ui.LaunchActivity.instance.refreshTswanFonts();
                    }
                });
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    private static int normalizeWeight(int weight) {
        if (weight >= 800) return 800;
        if (weight >= 700) return 700;
        if (weight >= 500) return 600;
        if (weight >= 300) return 400;
        return 400;
    }

    private static boolean hasCyrillicSupport(String fontId, Typeface tf) {
        if (tf == null) return false;
        Boolean cached = CYRILLIC_VERIFIED.get(fontId);
        if (cached != null) {
            return cached;
        }
        boolean ok;
        synchronized (VERIFY_PAINT) {
            VERIFY_PAINT.setTypeface(tf);
            VERIFY_PAINT.setTextSize(32f);
            ok = VERIFY_PAINT.measureText("Аа") > 0f;
        }
        CYRILLIC_VERIFIED.put(fontId, ok);
        return ok;
    }

    private static void ensureHiddenApi() {
        if (!hiddenApiDone && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            hiddenApiDone = true;
            try {
                HiddenApiBypass.addHiddenApiExemptions("Landroid/graphics/Typeface;");
            } catch (Throwable ignored) {
            }
        }
    }

    private static void captureOriginals() {
        synchronized (LOCK) {
            if (origCaptured) return;
            origCaptured = true;
            ensureHiddenApi();
            origDefault = Typeface.DEFAULT;
            origDefaultBold = Typeface.DEFAULT_BOLD;
            origSansSerif = Typeface.SANS_SERIF;
            try {
                Field defaults = Typeface.class.getDeclaredField("sDefaults");
                defaults.setAccessible(true);
                Object arr = defaults.get(null);
                if (arr instanceof Typeface[]) {
                    origDefaults = ((Typeface[]) arr).clone();
                }
            } catch (Throwable ignored) {
            }
            try {
                Field mapField = Typeface.class.getDeclaredField("sSystemFontMap");
                mapField.setAccessible(true);
                Object val = mapField.get(null);
                if (val instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Typeface> map = (Map<String, Typeface>) val;
                    for (Map.Entry<String, Typeface> e : map.entrySet()) {
                        if (isUiFontFamilyKey(e.getKey()) && e.getValue() != null) {
                            origSystemMap.put(e.getKey(), e.getValue());
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void installSystemDefaults(FontOption opt, boolean buildExtraVariants) {
        synchronized (LOCK) {
            ensureHiddenApi();
            final Typeface regular;
            final Typeface medium;
            final Typeface bold;
            final Typeface italic;
            final Typeface boldItalic;

            if (opt == null) {
                regular = origDefault != null ? origDefault : Typeface.SANS_SERIF;
                medium = origSystemMap.getOrDefault("sans-serif-medium", origDefaultBold);
                bold = origDefaultBold != null ? origDefaultBold : Typeface.DEFAULT_BOLD;
                italic = origDefaults != null && origDefaults.length > 2 ? origDefaults[2] : Typeface.create(regular, Typeface.ITALIC);
                boldItalic = origDefaults != null && origDefaults.length > 3 ? origDefaults[3] : Typeface.create(bold, Typeface.BOLD_ITALIC);
            } else {
                Typeface r = getOptionTypeface(opt.id, 400, false);
                Typeface m = getOptionTypeface(opt.id, 600, false);
                Typeface b = getOptionTypeface(opt.id, 700, false);
                if (r == null) return;
                regular = r;
                medium = m != null ? m : r;
                bold = b != null ? b : medium;
                Typeface it = buildExtraVariants ? getOptionTypeface(opt.id, 400, true) : null;
                Typeface bit = buildExtraVariants ? getOptionTypeface(opt.id, 700, true) : null;
                italic = it != null ? it : Typeface.create(regular, Typeface.ITALIC);
                boldItalic = bit != null ? bit : Typeface.create(bold, Typeface.BOLD_ITALIC);
            }

            try {
                Field mapField = Typeface.class.getDeclaredField("sSystemFontMap");
                mapField.setAccessible(true);
                Object value = mapField.get(null);
                if (value instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Typeface> map = (Map<String, Typeface>) value;
                    Map<String, Typeface> updated = new HashMap<>();
                    for (String key : new ArrayList<>(map.keySet())) {
                        if (isUiFontFamilyKey(key)) {
                            if (opt == null) {
                                Typeface orig = origSystemMap.get(key);
                                if (orig != null) updated.put(key, orig);
                            } else {
                                String k = key.toLowerCase(Locale.US);
                                final int w = weightOfFamily(k);
                                final boolean isIt = k.contains("italic");
                                Typeface replacement;
                                if (!buildExtraVariants) {
                                    replacement = w >= 700 ? (isIt ? boldItalic : bold)
                                            : (w >= 600 ? medium : (isIt ? italic : regular));
                                } else {
                                    replacement = getOptionTypeface(opt.id, w, isIt);
                                }
                                if (replacement != null) {
                                    updated.put(key, replacement);
                                }
                            }
                        }
                    }
                    if (!updated.isEmpty()) {
                        if (opt != null) {
                            updated.put("sans-serif", regular);
                            updated.put("sans-serif-medium", medium);
                        }
                        try {
                            map.putAll(updated);
                        } catch (UnsupportedOperationException e) {
                            Map<String, Typeface> copy = new HashMap<>(map);
                            copy.putAll(updated);
                            mapField.set(null, copy);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            try {
                Method setDefault = Typeface.class.getDeclaredMethod("setDefault", Typeface.class);
                setDefault.setAccessible(true);
                setDefault.invoke(null, regular);
            } catch (Throwable ignored) {
            }

            setStatic("DEFAULT", regular);
            setStatic("SANS_SERIF", regular);
            setStatic("DEFAULT_BOLD", bold);

            try {
                Field defaults = Typeface.class.getDeclaredField("sDefaults");
                defaults.setAccessible(true);
                if (opt == null && origDefaults != null) {
                    defaults.set(null, origDefaults.clone());
                } else {
                    defaults.set(null, new Typeface[]{regular, bold, italic, boldItalic});
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void setStatic(String name, Typeface value) {
        if (value == null) return;
        try {
            Field field = Typeface.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, value);
        } catch (Throwable ignored) {
        }
    }

    private static int weightOfFamily(String key) {
        if (key.contains("thin") || key.contains("hairline")) return 400;
        if (key.contains("extralight") || key.contains("ultralight")) return 400;
        if (key.contains("light")) return 400;
        if (key.contains("semibold") || key.contains("demibold")) return 600;
        if (key.contains("extrabold") || key.contains("ultrabold")) return 800;
        if (key.contains("black") || key.contains("heavy")) return 800;
        if (key.contains("medium")) return 600;
        if (key.contains("bold")) return 700;
        return 400;
    }

    private static boolean isUiFontFamilyKey(String key) {
        if (key == null) return false;
        String k = key.toLowerCase(Locale.US);
        if (k.contains("mono") || k.contains("courier") || k.contains("cursive") || k.contains("casual")
                || k.contains("emoji") || k.contains("symbol") || k.contains("handwriting") || k.contains("smallcaps")) {
            return false;
        }
        if (k.contains("serif") && !k.contains("sans")) {
            return false;
        }
        return k.contains("sans") || k.startsWith("roboto") || k.contains("google-sans") || k.equals("system-ui")
                || k.startsWith("arial") || k.startsWith("helvetica") || k.startsWith("tahoma") || k.startsWith("verdana")
                || k.startsWith("sec-") || k.startsWith("miui") || k.startsWith("mipro") || k.startsWith("oplus")
                || k.startsWith("harmony") || k.startsWith("noto-sans");
    }
}
