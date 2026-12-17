package org.telegram.ui;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;

public class LauncherIconController {
    public static void tryFixLauncherIconIfNeeded() {
        try {
            for (LauncherIcon icon : LauncherIcon.values()) {
                if (isEnabled(icon)) {
                    if (icon.replacement != null) {
                        setIcon(icon.replacement);
                    }
                    return;
                }
            }

            setIcon(LauncherIcon.DEFAULT_ICON);
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    public static boolean isEnabled(LauncherIcon icon) {
        if (icon == null) {
            return false;
        }
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) {
                return icon == LauncherIcon.DEFAULT_ICON;
            }
            int i = ctx.getPackageManager().getComponentEnabledSetting(icon.getComponentName(ctx));
            return i == PackageManager.COMPONENT_ENABLED_STATE_ENABLED || i == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == LauncherIcon.DEFAULT_ICON;
        } catch (Throwable e) {
            FileLog.e(e);
            return icon == LauncherIcon.DEFAULT_ICON;
        }
    }

    public static void setIcon(LauncherIcon icon) {
        if (icon == null) {
            return;
        }
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) {
                return;
            }
            PackageManager pm = ctx.getPackageManager();
            for (LauncherIcon i : LauncherIcon.values()) {
                try {
                    pm.setComponentEnabledSetting(i.getComponentName(ctx), i == icon ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED :
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                } catch (Throwable e) {
                    FileLog.e(e);
                }
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    public enum LauncherIcon {
        DEFAULT_ICON("FG_Icon_Default", R.drawable.tswanfine_icon_bg, R.drawable.tswanfine_icon_fg, R.string.Default, false, R.mipmap.icon_launcher_finegram, true, "Стандартная"),

        TSWAN_RUBY_NEON("TswanIcon_RubyNeon", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_ruby_neon, R.string.TswanAppIcon_RubyNeon, false, R.mipmap.icon_launcher_tswan_ruby_neon, true, "Ruby Neon"),
        TSWAN_ELECTRIC_CYAN("TswanIcon_ElectricCyan", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_electric_cyan, R.string.TswanAppIcon_ElectricCyan, false, R.mipmap.icon_launcher_tswan_electric_cyan, true, "Electric Cyan"),
        TSWAN_CYBER_VIOLET("TswanIcon_CyberViolet", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_cyber_violet, R.string.TswanAppIcon_CyberViolet, false, R.mipmap.icon_launcher_tswan_cyber_violet, true, "Cyber Violet"),
        TSWAN_TOXIC_MATRIX("TswanIcon_ToxicMatrix", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_toxic_matrix, R.string.TswanAppIcon_ToxicMatrix, false, R.mipmap.icon_launcher_tswan_toxic_matrix, true, "Toxic Matrix"),
        TSWAN_GOLD_LUX("TswanIcon_GoldLux", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_gold_lux, R.string.TswanAppIcon_GoldLux, false, R.mipmap.icon_launcher_tswan_gold_lux, true, "Gold Lux"),
        TSWAN_SUNSET_WAVE("TswanIcon_SunsetWave", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_sunset_wave, R.string.TswanAppIcon_SunsetWave, false, R.mipmap.icon_launcher_tswan_sunset_wave, true, "Sunset Wave"),
        TSWAN_ICE_FROST("TswanIcon_IceFrost", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_ice_frost, R.string.TswanAppIcon_IceFrost, false, R.mipmap.icon_launcher_tswan_ice_frost, true, "Ice Frost"),
        TSWAN_PLASMA_FLAME("TswanIcon_PlasmaFlame", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_plasma_flame, R.string.TswanAppIcon_PlasmaFlame, false, R.mipmap.icon_launcher_tswan_plasma_flame, true, "Plasma Flame"),
        TSWAN_AMETHYST("TswanIcon_Amethyst", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_amethyst, R.string.TswanAppIcon_Amethyst, false, R.mipmap.icon_launcher_tswan_amethyst, true, "Amethyst"),
        TSWAN_HOLO_CHROME("TswanIcon_HoloChrome", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_holo_chrome, R.string.TswanAppIcon_HoloChrome, false, R.mipmap.icon_launcher_tswan_holo_chrome, true, "Holo Chrome"),
        TSWAN_CARBON_STEALTH("TswanIcon_CarbonStealth", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_carbon_stealth, R.string.TswanAppIcon_CarbonStealth, false, R.mipmap.icon_launcher_tswan_carbon_stealth, true, "Carbon Stealth"),
        TSWAN_AQUA_NEON("TswanIcon_AquaNeon", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_aqua_neon, R.string.TswanAppIcon_AquaNeon, false, R.mipmap.icon_launcher_tswan_aqua_neon, true, "Aqua Neon"),
        TSWAN_NEON_CHROME("TswanIcon_NeonChrome", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_neon_chrome, R.string.TswanAppIcon_NeonChrome, false, R.mipmap.icon_launcher_tswan_neon_chrome, true, "Neon Chrome"),
        TSWAN_COSMIC_GALAXY("TswanIcon_CosmicGalaxy", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_cosmic_galaxy, R.string.TswanAppIcon_CosmicGalaxy, false, R.mipmap.icon_launcher_tswan_cosmic_galaxy, true, "Cosmic Galaxy"),
        TSWAN_VAPORWAVE("TswanIcon_Vaporwave", R.drawable.tswan_ic_bg_dark, R.drawable.tswan_ic_fg_vaporwave, R.string.TswanAppIcon_Vaporwave, false, R.mipmap.icon_launcher_tswan_vaporwave, true, "Vaporwave"),

        DARK("FG_Icon_Dark", R.drawable.icon_background_dark, R.drawable.fg_plane_dark, R.string.AP_ChangeIcon_Dark),
        DARK_ALT("FG_Icon_Dark_Bra", DARK),
        WHITE("FG_Icon_White", R.drawable.icon_background_white, R.drawable.fg_plane_white, R.string.AP_ChangeIcon_White),
        WHITE_ALT("FG_Icon_White_Alt", WHITE),
        LAGUNA("FG_Icon_Laguna", DEFAULT_ICON),
        AQUA("FG_Icon_Aqua", R.drawable.icon_background_aqua, R.drawable.fg_plane_aqua, R.string.AppIconAqua),
        GREEN("FG_Icon_Green", R.drawable.icon_background_green, R.drawable.fg_plane_green, R.string.AP_ChangeIcon_Green),
        LAVANDA("FG_Icon_Lavanda", R.drawable.icon_background_lavanda, R.drawable.fg_plane_lavanda, R.string.AP_ChangeIcon_Lavanda),
        VIOLET_SUNSET("FG_Icon_Violet_Sunset", R.drawable.icon_background_violet_sunset, R.drawable.fg_plane_violet_sunset, R.string.AP_ChangeIcon_Violet_Sunset),
        VIOLET_SUNSET_ALT("FG_Icon_Violet_Sunset_Bra", VIOLET_SUNSET),
        SUNSET("FG_Icon_Sunset", R.drawable.icon_background_sunset, R.drawable.fg_plane_sunset, R.string.AP_ChangeIcon_Sunset),
        SUNRISE("FG_Icon_Sunrise", R.drawable.icon_background_sunrise, R.drawable.fg_plane_sunrise, R.string.AP_ChangeIcon_Sunrise),
        TURBO_ALT("FG_Icon_Turbo", R.drawable.icon_5_background_sa, R.drawable.fg_plane_turbo, R.string.AppIconTurbo),
        NOX_ALT("FG_Icon_Night", R.mipmap.icon_2_background_sa, R.drawable.fg_plane_nox, R.string.AppIconNox),
        NIGHT_SKY("FG_Icon_NightSky", R.mipmap.icon_background_night_sky, R.drawable.fg_plane_night_sky, R.string.FG_AppIcon_NightSky),
        AURORA("FG_Icon_Aurora", R.mipmap.icon_background_aurora, R.drawable.fg_plane_aurora, R.string.FG_AppIcon_Aurora),
        KRAFT("FG_Icon_Kraft", R.mipmap.icon_background_kraft, R.drawable.fg_plane_kraft, R.string.FG_AppIcon_Kraft),
        PIXELS("FG_Icon_Pixels", R.mipmap.icon_background_pixels, R.drawable.fg_plane_pixels, R.string.FG_AppIcon_Pixels),
        HALFTONE("FG_Icon_Halftone", R.mipmap.icon_background_halftone, R.drawable.fg_plane_halftone, R.string.FG_AppIcon_Halftone),
        DEPTH("FG_Icon_Depth", R.mipmap.icon_background_depth, R.drawable.fg_plane_depth, R.string.FG_AppIcon_Depth),
        TOPOGRAPHY("FG_Icon_Topography", R.mipmap.icon_background_topography, R.drawable.fg_plane_topography, R.string.FG_AppIcon_Topography),
        MOUNTAINS("FG_Icon_Mountains", R.mipmap.icon_background_mountains, R.drawable.fg_plane_mountains, R.string.FG_AppIcon_Mountains),
        NEBULA("FG_Icon_Nebula", R.mipmap.icon_background_nebula, R.drawable.fg_plane_nebula, R.string.FG_AppIcon_Nebula),
        ULTRAVIOLET("FG_Icon_Ultraviolet", R.drawable.icon_background_ultraviolet, R.drawable.fg_plane_ultraviolet, R.string.FG_AppIcon_Ultraviolet),
        BAUHAUS("FG_Icon_Bauhaus", R.mipmap.icon_background_bauhaus, R.drawable.fg_plane_bauhaus, R.string.FG_AppIcon_Bauhaus),
        MEMPHIS("FG_Icon_Memphis", R.mipmap.icon_background_memphis, R.drawable.fg_plane_memphis, R.string.FG_AppIcon_Memphis),
        LOW_POLY("FG_Icon_LowPoly", R.mipmap.icon_background_low_poly, R.drawable.fg_plane_low_poly, R.string.FG_AppIcon_LowPoly),
        PAPER_LAYERS("FG_Icon_PaperLayers", R.mipmap.icon_background_paper_layers, R.drawable.fg_plane_paper_layers, R.string.FG_AppIcon_PaperLayers),
        MALACHITE("FG_Icon_Malachite", R.mipmap.icon_background_malachite, R.drawable.fg_plane_malachite, R.string.FG_AppIcon_Malachite),
        DARK_NY("FG_Icon_Dark_NY", R.drawable.icon_background_dark_ny, R.drawable.fg_plane_dark_ny, R.string.AP_ChangeIcon_NewYear),

        PREMIUM("PremiumIcon", R.drawable.icon_3_background_sa, R.drawable.fg_plane_premium, R.string.AppIconPremium, true),
        TURBO("TurboIcon", TURBO_ALT),
        NOX("NoxIcon", NOX_ALT);

        public final String key;
        public final int background;
        public final int foreground;
        public final int title;
        public final boolean premium;
        public final int previewMipmap;
        public final boolean tswanSelectable;
        public final String displayLabel;
        public final LauncherIcon replacement;

        private ComponentName componentName;

        public ComponentName getComponentName(Context ctx) {
            if (componentName == null) {
                componentName = new ComponentName(ctx.getPackageName(), "com.tswan.fine." + key);
            }
            return componentName;
        }

        LauncherIcon(String key, int background, int foreground, int title) {
            this(key, background, foreground, title, false, 0, false, null);
        }

        LauncherIcon(String key, int background, int foreground, int title, boolean premium) {
            this(key, background, foreground, title, premium, 0, false, null);
        }

        LauncherIcon(String key, int background, int foreground, int title, boolean premium,
                     int previewMipmap, boolean tswanSelectable, String displayLabel) {
            this.key = key;
            this.background = background;
            this.foreground = foreground;
            this.title = title;
            this.premium = premium;
            this.previewMipmap = previewMipmap;
            this.tswanSelectable = tswanSelectable;
            this.displayLabel = displayLabel;
            this.replacement = null;
        }

        LauncherIcon(String key, LauncherIcon replacement) {
            this.key = key;
            this.background = replacement.background;
            this.foreground = replacement.foreground;
            this.title = replacement.title;
            this.premium = replacement.premium;
            this.previewMipmap = replacement.previewMipmap;
            this.tswanSelectable = false;
            this.displayLabel = replacement.displayLabel;
            this.replacement = replacement;
        }
    }

    public static java.util.List<LauncherIcon> getTswanSelectableIcons() {
        java.util.ArrayList<LauncherIcon> out = new java.util.ArrayList<>();
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (icon.tswanSelectable && icon.replacement == null) {
                out.add(icon);
            }
        }
        return out;
    }

    public static LauncherIcon getCurrentEnabledIcon() {
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (isEnabled(icon)) {
                return icon.replacement != null ? icon.replacement : icon;
            }
        }
        return LauncherIcon.DEFAULT_ICON;
    }
}
