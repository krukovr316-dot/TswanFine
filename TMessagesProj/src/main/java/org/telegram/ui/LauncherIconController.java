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

        TSWAN_RED_NEON_WAVES("TswanIcon_RedNeonWaves", R.drawable.tswan_ic_bg_red_neon_waves, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_RedNeonWaves, false, R.mipmap.icon_launcher_tswan_red_neon_waves, true, "Красный неон"),
        TSWAN_LIQUID_RUBY("TswanIcon_LiquidRuby", R.drawable.tswan_ic_bg_liquid_ruby, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_LiquidRuby, false, R.mipmap.icon_launcher_tswan_liquid_ruby, true, "Жидкое стекло"),
        TSWAN_RUBY_CRYSTAL("TswanIcon_RubyCrystal", R.drawable.tswan_ic_bg_ruby_crystal, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_RubyCrystal, false, R.mipmap.icon_launcher_tswan_ruby_crystal, true, "Рубин кристалл"),
        TSWAN_CRIMSON_VORTEX("TswanIcon_CrimsonVortex", R.drawable.tswan_ic_bg_crimson_vortex, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_CrimsonVortex, false, R.mipmap.icon_launcher_tswan_crimson_vortex, true, "3D-волны"),
        TSWAN_CARBON_CRIMSON("TswanIcon_CarbonCrimson", R.drawable.tswan_ic_bg_carbon_crimson, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_CarbonCrimson, false, R.mipmap.icon_launcher_tswan_carbon_crimson, true, "Карбон неон"),
        TSWAN_FIERY_ORANGE("TswanIcon_FieryOrange", R.drawable.tswan_ic_bg_fiery_orange, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_FieryOrange, false, R.mipmap.icon_launcher_tswan_fiery_orange, true, "Огненный 3D"),
        TSWAN_MAGMA_PRISM("TswanIcon_MagmaPrism", R.drawable.tswan_ic_bg_magma_prism, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_MagmaPrism, false, R.mipmap.icon_launcher_tswan_magma_prism, true, "Призма лавы"),
        TSWAN_VIOLET_CRIMSON("TswanIcon_VioletCrimson", R.drawable.tswan_ic_bg_violet_crimson, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_VioletCrimson, false, R.mipmap.icon_launcher_tswan_violet_crimson, true, "Неон фиолет"),
        TSWAN_HOLOGRAPHIC_3D("TswanIcon_Holographic3D", R.drawable.tswan_ic_bg_holographic_3d, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_Holographic3D, false, R.mipmap.icon_launcher_tswan_holographic_3d, true, "Голография 3D"),
        TSWAN_ROSE_CHROME("TswanIcon_RoseChrome", R.drawable.tswan_ic_bg_rose_chrome, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_RoseChrome, false, R.mipmap.icon_launcher_tswan_rose_chrome, true, "Хром малина"),
        TSWAN_ELECTRIC_COBALT("TswanIcon_ElectricCobalt", R.drawable.tswan_ic_bg_electric_cobalt, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_ElectricCobalt, false, R.mipmap.icon_launcher_tswan_electric_cobalt, true, "Синий 3D"),
        TSWAN_CYBER_EMERALD("TswanIcon_CyberEmerald", R.drawable.tswan_ic_bg_cyber_emerald, R.drawable.tswan_ic_fg_emblem, R.string.TswanAppIcon_CyberEmerald, false, R.mipmap.icon_launcher_tswan_cyber_emerald, true, "Изумруд 3D"),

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
