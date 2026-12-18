package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.SharedConfig;

/** Only the studio's new choices. Existing colors, wallpaper and font retain their owners. */
public final class TswanUiConfig {
    static final String[] ICONS = {"Modern Glass / Duotone", "Rounded Bold", "Minimal Thin", "Neon Glow"};
    static final String[] BUBBLES = {"Liquid Glass", "Soft Modern", "Minimal Flat", "Neon Border", "Telegram Pro"};
    static final String[] POWER = {"Ультра (все эффекты + 120 FPS)", "Сбалансированный", "Макс. экономия батареи"};
    private static volatile boolean loaded;
    private static volatile int icon, bubble, performance = 1;

    private TswanUiConfig() {}

    private static int read(SharedPreferences prefs, String key, int fallback, int count) {
        try {
            int value = prefs.getInt(key, fallback);
            return value >= 0 && value < count ? value : fallback;
        } catch (ClassCastException e) {
            return fallback;
        }
    }

    static synchronized void load() {
        Context c = ApplicationLoader.applicationContext;
        if (loaded || c == null) return;
        SharedPreferences p = c.getSharedPreferences("mainconfig", Context.MODE_PRIVATE);
        icon = read(p, "TSWAN_UiIcons", 0, ICONS.length);
        bubble = read(p, "TSWAN_BubbleMaterial", TswanAppearanceConfig.getChatGlassBubblesEnabled() ? 0 : 4, BUBBLES.length);
        performance = read(p, "TSWAN_RenderMode", 1, POWER.length);
        loaded = true;
    }

    public static int icons() {
        if (!loaded) load();
        return icon;
    }

    public static int bubbles() {
        if (!loaded) load();
        return bubble;
    }

    public static int mode() {
        if (!loaded) load();
        return performance;
    }

    public static int radius() {
        return Math.max(4, Math.min(24, SharedConfig.bubbleRadius));
    }

    private static void write(String key, int value) {
        Context c = ApplicationLoader.applicationContext;
        if (c != null) c.getSharedPreferences("mainconfig", Context.MODE_PRIVATE).edit().putInt(key, value).apply();
    }

    static void setRadius(int value) {
        SharedConfig.bubbleRadius = Math.max(4, Math.min(24, value));
        write("bubbleRadius", SharedConfig.bubbleRadius);
    }

    static void setIcons(int value) {
        if (value < 0 || value >= ICONS.length) return;
        write("TSWAN_UiIcons", icon = value);
        TswanUiIcons.clearCache();
    }

    static void setBubbles(int value) {
        if (value < 0 || value >= BUBBLES.length) return;
        write("TSWAN_BubbleMaterial", bubble = value);
        TswanAppearanceConfig.setChatGlassBubblesEnabled(value == 0);
    }

    static void setMode(int value) {
        if (value >= 0 && value < POWER.length) write("TSWAN_RenderMode", performance = value);
    }
}
