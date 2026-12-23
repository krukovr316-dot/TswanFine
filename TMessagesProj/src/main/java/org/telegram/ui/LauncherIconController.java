package org.telegram.ui;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;

import com.th3nekit.finegram.tswan.TswanAppearanceConfig;

public class LauncherIconController {
    private static LauncherIcon findByKey(String key) {
        if (key == null || key.isEmpty()) {
            return null;
        }
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (icon.key.equals(key)) {
                return icon;
            }
        }
        return null;
    }

    public static void tryFixLauncherIconIfNeeded() {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) {
                return;
            }

            String storedKey = null;
            try {
                storedKey = TswanAppearanceConfig.getSelectedLauncherIcon();
            } catch (Throwable ignored) {
            }
            LauncherIcon storedIcon = findByKey(storedKey);

            boolean hasEnabledAlias = false;
            for (LauncherIcon icon : LauncherIcon.values()) {
                if (isEnabled(icon)) {
                    hasEnabledAlias = true;
                    break;
                }
            }

            if (storedIcon == null || !hasEnabledAlias) {
                try {
                    TswanAppearanceConfig.setSelectedLauncherIcon(LauncherIcon.DEFAULT_ICON.key);
                } catch (Throwable ignored) {
                }
                setIcon(LauncherIcon.DEFAULT_ICON);
            }
        } catch (Throwable ignored) {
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
            try {
                pm.setComponentEnabledSetting(icon.getComponentName(ctx), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            } catch (Throwable e) {
                FileLog.e(e);
            }
            for (LauncherIcon i : LauncherIcon.values()) {
                if (i == icon) {
                    continue;
                }
                try {
                    pm.setComponentEnabledSetting(i.getComponentName(ctx), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                } catch (Throwable e) {
                    FileLog.e(e);
                }
            }
            try {
                TswanAppearanceConfig.setSelectedLauncherIcon(icon.key);
            } catch (Throwable e) {
                FileLog.e(e);
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    public enum LauncherIcon {
        DEFAULT_ICON("FG_Icon_Default", R.drawable.tswan_v2_bg_obsidian_core, R.drawable.tswan_v2_fg_obsidian_core, R.string.TswanAppIcon_ObsidianCore, false, R.mipmap.icon_launcher_finegram, true, "Obsidian Core"),
        CRIMSON_LIQUID_GLASS("TswanIcon_CrimsonLiquidGlass", R.drawable.tswan_v2_bg_crimson_liquid_glass, R.drawable.tswan_v2_fg_crimson_liquid_glass, R.string.TswanAppIcon_CrimsonLiquidGlass, false, R.mipmap.icon_launcher_tswan_crimson_liquid_glass, true, "Liquid Glass"),
        NEON_BLOOD_RING("TswanIcon_NeonBloodRing", R.drawable.tswan_v2_bg_neon_blood_ring, R.drawable.tswan_v2_fg_neon_blood_ring, R.string.TswanAppIcon_NeonBloodRing, false, R.mipmap.icon_launcher_tswan_neon_blood_ring, true, "Blood Ring"),
        SCARLET_CYBER("TswanIcon_ScarletCyber", R.drawable.tswan_v2_bg_scarlet_cyber, R.drawable.tswan_v2_fg_scarlet_cyber, R.string.TswanAppIcon_ScarletCyber, false, R.mipmap.icon_launcher_tswan_scarlet_cyber, true, "Scarlet Cyber"),
        RUBY_ECLIPSE("TswanIcon_RubyEclipse", R.drawable.tswan_v2_bg_ruby_eclipse, R.drawable.tswan_v2_fg_ruby_eclipse, R.string.TswanAppIcon_RubyEclipse, false, R.mipmap.icon_launcher_tswan_ruby_eclipse, true, "Ruby Eclipse"),
        INVERTED_CRIMSON("TswanIcon_InvertedCrimson", R.drawable.tswan_v2_bg_inverted_crimson, R.drawable.tswan_v2_fg_inverted_crimson, R.string.TswanAppIcon_InvertedCrimson, false, R.mipmap.icon_launcher_tswan_inverted_crimson, true, "Inverted Red"),
        DOUBLE_NEON("TswanIcon_DoubleNeon", R.drawable.tswan_v2_bg_double_neon, R.drawable.tswan_v2_fg_double_neon, R.string.TswanAppIcon_DoubleNeon, false, R.mipmap.icon_launcher_tswan_double_neon, true, "Double Neon"),
        DARK_VELVET("TswanIcon_DarkVelvet", R.drawable.tswan_v2_bg_dark_velvet, R.drawable.tswan_v2_fg_dark_velvet, R.string.TswanAppIcon_DarkVelvet, false, R.mipmap.icon_launcher_tswan_dark_velvet, true, "Dark Velvet"),
        CARBON_RED_STRIPES("TswanIcon_CarbonRedStripes", R.drawable.tswan_v2_bg_carbon_red_stripes, R.drawable.tswan_v2_fg_carbon_red_stripes, R.string.TswanAppIcon_CarbonRedStripes, false, R.mipmap.icon_launcher_tswan_carbon_red_stripes, true, "Carbon Red"),
        MOLTEN_MAGMA("TswanIcon_MoltenMagma", R.drawable.tswan_v2_bg_molten_magma, R.drawable.tswan_v2_fg_molten_magma, R.string.TswanAppIcon_MoltenMagma, false, R.mipmap.icon_launcher_tswan_molten_magma, true, "Molten Magma"),
        MINIMAL_AMOLED_RED("TswanIcon_MinimalAmoledRed", R.drawable.tswan_v2_bg_minimal_amoled_red, R.drawable.tswan_v2_fg_minimal_amoled_red, R.string.TswanAppIcon_MinimalAmoledRed, false, R.mipmap.icon_launcher_tswan_minimal_amoled_red, true, "AMOLED Red"),
        GLASS_CUBE_RED("TswanIcon_GlassCubeRed", R.drawable.tswan_v2_bg_glass_cube_red, R.drawable.tswan_v2_fg_glass_cube_red, R.string.TswanAppIcon_GlassCubeRed, false, R.mipmap.icon_launcher_tswan_glass_cube_red, true, "Glass Cube"),
        LASER_GRID("TswanIcon_LaserGrid", R.drawable.tswan_v2_bg_laser_grid, R.drawable.tswan_v2_fg_laser_grid, R.string.TswanAppIcon_LaserGrid, false, R.mipmap.icon_launcher_tswan_laser_grid, true, "Laser Grid"),
        STEALTH_PHANTOM("TswanIcon_StealthPhantom", R.drawable.tswan_v2_bg_stealth_phantom, R.drawable.tswan_v2_fg_stealth_phantom, R.string.TswanAppIcon_StealthPhantom, false, R.mipmap.icon_launcher_tswan_stealth_phantom, true, "Stealth"),
        CHROME_CRIMSON("TswanIcon_ChromeCrimson", R.drawable.tswan_v2_bg_chrome_crimson, R.drawable.tswan_v2_fg_chrome_crimson, R.string.TswanAppIcon_ChromeCrimson, false, R.mipmap.icon_launcher_tswan_chrome_crimson, true, "Chrome Red"),
        WINTER_CRIMSON("TswanIcon_WinterCrimson", R.drawable.tswan_v2_bg_winter_crimson, R.drawable.tswan_v2_fg_winter_crimson, R.string.TswanAppIcon_WinterCrimson, false, R.mipmap.icon_launcher_tswan_winter_crimson, true, "Winter Red"),
        AMOLED_CRIMSON("TswanIcon_AmoledCrimson", R.drawable.tswan_v2_bg_amoled_crimson, R.drawable.tswan_v2_fg_amoled_crimson, R.string.TswanAppIcon_AmoledCrimson, false, R.mipmap.icon_launcher_tswan_amoled_crimson, true, "AMOLED Crimson"),
        INVERTED_SCARLET("TswanIcon_InvertedScarlet", R.drawable.tswan_v2_bg_inverted_scarlet, R.drawable.tswan_v2_fg_inverted_scarlet, R.string.TswanAppIcon_InvertedScarlet, false, R.mipmap.icon_launcher_tswan_inverted_scarlet, true, "Inverted Scarlet"),
        DARK_RUBY_GLOSS("TswanIcon_DarkRubyGloss", R.drawable.tswan_v2_bg_dark_ruby_gloss, R.drawable.tswan_v2_fg_dark_ruby_gloss, R.string.TswanAppIcon_DarkRubyGloss, false, R.mipmap.icon_launcher_tswan_dark_ruby_gloss, true, "Dark Ruby Gloss"),
        CARBON_RED("TswanIcon_CarbonRed", R.drawable.tswan_v2_bg_carbon_red, R.drawable.tswan_v2_fg_carbon_red, R.string.TswanAppIcon_CarbonRed, false, R.mipmap.icon_launcher_tswan_carbon_red, true, "Carbon Neon"),
        BLOOD_VELVET("TswanIcon_BloodVelvet", R.drawable.tswan_v2_bg_blood_velvet, R.drawable.tswan_v2_fg_blood_velvet, R.string.TswanAppIcon_BloodVelvet, false, R.mipmap.icon_launcher_tswan_blood_velvet, true, "Blood Velvet"),
        CRIMSON_SILVER("TswanIcon_CrimsonSilver", R.drawable.tswan_v2_bg_crimson_silver, R.drawable.tswan_v2_fg_crimson_silver, R.string.TswanAppIcon_CrimsonSilver, false, R.mipmap.icon_launcher_tswan_crimson_silver, true, "Crimson Silver"),
        OBSIDIAN_NEON_RED("TswanIcon_ObsidianNeonRed", R.drawable.tswan_v2_bg_obsidian_neon_red, R.drawable.tswan_v2_fg_obsidian_neon_red, R.string.TswanAppIcon_ObsidianNeonRed, false, R.mipmap.icon_launcher_tswan_obsidian_neon_red, true, "Obsidian Neon"),
        BLACK_GOLD("TswanIcon_BlackGold", R.drawable.tswan_v2_bg_black_gold, R.drawable.tswan_v2_fg_black_gold, R.string.TswanAppIcon_BlackGold, false, R.mipmap.icon_launcher_tswan_black_gold, true, "Black & Gold"),
        STEALTH_GRAPHITE("TswanIcon_StealthGraphite", R.drawable.tswan_v2_bg_stealth_graphite, R.drawable.tswan_v2_fg_stealth_graphite, R.string.TswanAppIcon_StealthGraphite, false, R.mipmap.icon_launcher_tswan_stealth_graphite, true, "Stealth Graphite"),
        MIDNIGHT_VIOLET("TswanIcon_MidnightViolet", R.drawable.tswan_v2_bg_midnight_violet, R.drawable.tswan_v2_fg_midnight_violet, R.string.TswanAppIcon_MidnightViolet, false, R.mipmap.icon_launcher_tswan_midnight_violet, true, "Midnight Violet"),
        MIDNIGHT_ORANGE("TswanIcon_MidnightOrange", R.drawable.tswan_v2_bg_midnight_orange, R.drawable.tswan_v2_fg_midnight_orange, R.string.TswanAppIcon_MidnightOrange, false, R.mipmap.icon_launcher_tswan_midnight_orange, true, "Midnight Orange"),
        MIDNIGHT_YELLOW("TswanIcon_MidnightYellow", R.drawable.tswan_v2_bg_midnight_yellow, R.drawable.tswan_v2_fg_midnight_yellow, R.string.TswanAppIcon_MidnightYellow, false, R.mipmap.icon_launcher_tswan_midnight_yellow, true, "Midnight Yellow"),
        MIDNIGHT_LIME("TswanIcon_MidnightLime", R.drawable.tswan_v2_bg_midnight_lime, R.drawable.tswan_v2_fg_midnight_lime, R.string.TswanAppIcon_MidnightLime, false, R.mipmap.icon_launcher_tswan_midnight_lime, true, "Midnight Lime"),
        MIDNIGHT_EMERALD("TswanIcon_MidnightEmerald", R.drawable.tswan_v2_bg_midnight_emerald, R.drawable.tswan_v2_fg_midnight_emerald, R.string.TswanAppIcon_MidnightEmerald, false, R.mipmap.icon_launcher_tswan_midnight_emerald, true, "Midnight Emerald"),
        MIDNIGHT_TURQUOISE("TswanIcon_MidnightTurquoise", R.drawable.tswan_v2_bg_midnight_turquoise, R.drawable.tswan_v2_fg_midnight_turquoise, R.string.TswanAppIcon_MidnightTurquoise, false, R.mipmap.icon_launcher_tswan_midnight_turquoise, true, "Midnight Turquoise"),
        MIDNIGHT_CYAN("TswanIcon_MidnightCyan", R.drawable.tswan_v2_bg_midnight_cyan, R.drawable.tswan_v2_fg_midnight_cyan, R.string.TswanAppIcon_MidnightCyan, false, R.mipmap.icon_launcher_tswan_midnight_cyan, true, "Midnight Cyan"),
        MIDNIGHT_BLUE("TswanIcon_MidnightBlue", R.drawable.tswan_v2_bg_midnight_blue, R.drawable.tswan_v2_fg_midnight_blue, R.string.TswanAppIcon_MidnightBlue, false, R.mipmap.icon_launcher_tswan_midnight_blue, true, "Midnight Blue"),
        MIDNIGHT_MAGENTA("TswanIcon_MidnightMagenta", R.drawable.tswan_v2_bg_midnight_magenta, R.drawable.tswan_v2_fg_midnight_magenta, R.string.TswanAppIcon_MidnightMagenta, false, R.mipmap.icon_launcher_tswan_midnight_magenta, true, "Midnight Magenta"),
        MIDNIGHT_CORAL("TswanIcon_MidnightCoral", R.drawable.tswan_v2_bg_midnight_coral, R.drawable.tswan_v2_fg_midnight_coral, R.string.TswanAppIcon_MidnightCoral, false, R.mipmap.icon_launcher_tswan_midnight_coral, true, "Midnight Coral"),
        MIDNIGHT_ICE("TswanIcon_MidnightIce", R.drawable.tswan_v2_bg_midnight_ice, R.drawable.tswan_v2_fg_midnight_ice, R.string.TswanAppIcon_MidnightIce, false, R.mipmap.icon_launcher_tswan_midnight_ice, true, "Midnight Ice");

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
