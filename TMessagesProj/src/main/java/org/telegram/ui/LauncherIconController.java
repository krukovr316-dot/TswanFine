package org.telegram.ui;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;

import com.th3nekit.finegram.tswan.TswanAppearanceConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LauncherIconController {
    private static final String ALIAS_PREFIX = "com.tswan.fine.";
    private static final LauncherIcon[] ICONS = LauncherIcon.values();
    private static final List<LauncherIcon> SELECTABLE_ICONS;

    static {
        ArrayList<LauncherIcon> selectable = new ArrayList<>(ICONS.length);
        for (LauncherIcon icon : ICONS) {
            if (icon.tswanSelectable && icon.replacement == null) {
                selectable.add(icon);
            }
        }
        SELECTABLE_ICONS = Collections.unmodifiableList(selectable);
    }

    private static LauncherIcon findByKey(String key) {
        for (LauncherIcon icon : ICONS) {
            if (icon.key.equals(key)) {
                return icon;
            }
        }
        return null;
    }

    // A removed alias can leave the app without a launcher entry before its next manual start.
    public static final class UpdateReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) {
                changeIcon(context, null);
            }
        }
    }

    public static void tryFixLauncherIconIfNeeded() {
        changeIcon(ApplicationLoader.applicationContext, null);
    }

    // Query only this package's launchers, leaving call shortcuts and non-launcher aliases alone.
    private static List<LauncherIcon> enabledAliases(Context context) {
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setPackage(context.getPackageName());
        List<LauncherIcon> enabled = new ArrayList<>(1);
        for (ResolveInfo result : context.getPackageManager().queryIntentActivities(intent, 0)) {
            ActivityInfo activity = result.activityInfo;
            if (activity != null && context.getPackageName().equals(activity.packageName)
                    && activity.name != null && activity.name.startsWith(ALIAS_PREFIX)) {
                LauncherIcon icon = findByKey(activity.name.substring(ALIAS_PREFIX.length()));
                if (icon != null) {
                    enabled.add(icon);
                }
            }
        }
        return enabled;
    }

    public static boolean isEnabled(LauncherIcon icon) {
        if (icon == null) {
            return false;
        }
        Context context = ApplicationLoader.applicationContext;
        if (context != null) {
            try {
                int state = context.getPackageManager().getComponentEnabledSetting(icon.getComponentName(context));
                return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == LauncherIcon.DEFAULT_ICON);
            } catch (RuntimeException e) {
                FileLog.e(e);
            }
        }
        return icon == LauncherIcon.DEFAULT_ICON;
    }

    public static boolean setIcon(LauncherIcon icon) {
        return icon != null && changeIcon(ApplicationLoader.applicationContext, icon);
    }

    // Startup repair and user selections can run on different threads.
    private static synchronized boolean changeIcon(Context context, LauncherIcon requested) {
        if (context == null) {
            return false;
        }
        try {
            List<LauncherIcon> enabled = enabledAliases(context);
            LauncherIcon stored = null;
            try {
                stored = findByKey(TswanAppearanceConfig.getSelectedLauncherIcon());
            } catch (RuntimeException e) {
                FileLog.e(e);
                if (requested == null && !enabled.isEmpty()) {
                    return true;
                }
            }
            LauncherIcon target = requested;
            if (target == null) {
                if (stored == null) {
                    // A removed alias has no component after an upgrade. Repair it even when
                    // the default alias was explicitly disabled by the previous version.
                    target = LauncherIcon.DEFAULT_ICON;
                } else {
                    target = enabled.size() == 1 ? enabled.get(0) : stored;
                }
            }

            // Enable first. If the package manager rejects it, keep the previous working entry.
            PackageManager pm = context.getPackageManager();
            if (!enabled.contains(target)) {
                pm.setComponentEnabledSetting(target.getComponentName(context),
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            }
            if (stored != target) {
                try {
                    TswanAppearanceConfig.setSelectedLauncherIcon(target.key);
                } catch (RuntimeException e) {
                    FileLog.e(e);
                }
            }
            for (LauncherIcon previous : enabled) {
                if (previous != target) {
                    pm.setComponentEnabledSetting(previous.getComponentName(context),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                }
            }
            return true;
        } catch (RuntimeException e) {
            FileLog.e(e);
            return false;
        }
    }

    public enum LauncherIcon {
        DEFAULT_ICON("FG_Icon_Default", R.drawable.tswan_v2_bg_obsidian_core, R.drawable.tswan_v2_fg_obsidian_core, R.string.TswanAppIcon_ObsidianCore, false, R.mipmap.icon_launcher_finegram, true, "Obsidian Core"),
        CRIMSON_LIQUID_GLASS("TswanIcon_CrimsonLiquidGlass", R.drawable.tswan_v2_bg_crimson_liquid_glass, R.drawable.tswan_v2_fg_crimson_liquid_glass, R.string.TswanAppIcon_CrimsonLiquidGlass, false, R.mipmap.icon_launcher_tswan_crimson_liquid_glass, true, "Liquid Glass"),
        RUBY_ECLIPSE("TswanIcon_RubyEclipse", R.drawable.tswan_v2_bg_ruby_eclipse, R.drawable.tswan_v2_fg_ruby_eclipse, R.string.TswanAppIcon_RubyEclipse, false, R.mipmap.icon_launcher_tswan_ruby_eclipse, true, "Ruby Eclipse"),
        INVERTED_CRIMSON("TswanIcon_InvertedCrimson", R.drawable.tswan_v2_bg_inverted_crimson, R.drawable.tswan_v2_fg_inverted_crimson, R.string.TswanAppIcon_InvertedCrimson, false, R.mipmap.icon_launcher_tswan_inverted_crimson, true, "Inverted Red"),
        OBSIDIAN_GLASS("TswanIcon_ObsidianGlass", R.drawable.tswan_v2_bg_obsidian_glass, R.drawable.tswan_v2_fg_obsidian_glass, R.string.TswanAppIcon_ObsidianGlass, false, R.mipmap.icon_launcher_tswan_obsidian_glass, true, "Obsidian Glass"),
        DARK_VELVET("TswanIcon_DarkVelvet", R.drawable.tswan_v2_bg_dark_velvet, R.drawable.tswan_v2_fg_dark_velvet, R.string.TswanAppIcon_DarkVelvet, false, R.mipmap.icon_launcher_tswan_dark_velvet, true, "Dark Velvet"),
        AURORA_QUARTZ("TswanIcon_AuroraQuartz", R.drawable.tswan_v2_bg_aurora_quartz, R.drawable.tswan_v2_fg_aurora_quartz, R.string.TswanAppIcon_AuroraQuartz, false, R.mipmap.icon_launcher_tswan_aurora_quartz, true, "Aurora Quartz"),
        MOLTEN_MAGMA("TswanIcon_MoltenMagma", R.drawable.tswan_v2_bg_molten_magma, R.drawable.tswan_v2_fg_molten_magma, R.string.TswanAppIcon_MoltenMagma, false, R.mipmap.icon_launcher_tswan_molten_magma, true, "Molten Magma"),
        MINIMAL_AMOLED_RED("TswanIcon_MinimalAmoledRed", R.drawable.tswan_v2_bg_minimal_amoled_red, R.drawable.tswan_v2_fg_minimal_amoled_red, R.string.TswanAppIcon_MinimalAmoledRed, false, R.mipmap.icon_launcher_tswan_minimal_amoled_red, true, "AMOLED Red"),
        GLASS_CUBE_RED("TswanIcon_GlassCubeRed", R.drawable.tswan_v2_bg_glass_cube_red, R.drawable.tswan_v2_fg_glass_cube_red, R.string.TswanAppIcon_GlassCubeRed, false, R.mipmap.icon_launcher_tswan_glass_cube_red, true, "Glass Cube"),
        LIQUID_GOLD("TswanIcon_LiquidGold", R.drawable.tswan_v2_bg_liquid_gold, R.drawable.tswan_v2_fg_liquid_gold, R.string.TswanAppIcon_LiquidGold, false, R.mipmap.icon_launcher_tswan_liquid_gold, true, "Liquid Gold"),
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
        MIDNIGHT_ICE("TswanIcon_MidnightIce", R.drawable.tswan_v2_bg_midnight_ice, R.drawable.tswan_v2_fg_midnight_ice, R.string.TswanAppIcon_MidnightIce, false, R.mipmap.icon_launcher_tswan_midnight_ice, true, "Midnight Ice"),
        SAPPHIRE_ECLIPSE("TswanIcon_SapphireEclipse", R.drawable.tswan_v2_bg_sapphire_eclipse, R.drawable.tswan_v2_fg_sapphire_eclipse, R.string.TswanAppIcon_SapphireEclipse, false, R.mipmap.icon_launcher_tswan_sapphire_eclipse, true, "Sapphire Eclipse"),
        PLASMA_VIOLET("TswanIcon_PlasmaViolet", R.drawable.tswan_v2_bg_plasma_violet, R.drawable.tswan_v2_fg_plasma_violet, R.string.TswanAppIcon_PlasmaViolet, false, R.mipmap.icon_launcher_tswan_plasma_violet, true, "Plasma Violet"),
        FROST_CORE("TswanIcon_FrostCore", R.drawable.tswan_v2_bg_frost_core, R.drawable.tswan_v2_fg_frost_core, R.string.TswanAppIcon_FrostCore, false, R.mipmap.icon_launcher_tswan_frost_core, true, "Frost Core"),
        SOLAR_GOLD("TswanIcon_SolarGold", R.drawable.tswan_v2_bg_solar_gold, R.drawable.tswan_v2_fg_solar_gold, R.string.TswanAppIcon_SolarGold, false, R.mipmap.icon_launcher_tswan_solar_gold, true, "Solar Gold"),
        NEBULA_SAPPHIRE("TswanIcon_NebulaSapphire", R.drawable.tswan_v2_bg_nebula_sapphire, R.drawable.tswan_v2_fg_nebula_sapphire, R.string.TswanAppIcon_NebulaSapphire, false, R.mipmap.icon_launcher_tswan_nebula_sapphire, true, "Nebula Sapphire"),
        FROSTED_RUBY("TswanIcon_FrostedRuby", R.drawable.tswan_v2_bg_frosted_ruby, R.drawable.tswan_v2_fg_frosted_ruby, R.string.TswanAppIcon_FrostedRuby, false, R.mipmap.icon_launcher_tswan_frosted_ruby, true, "Frosted Ruby"),
        LIQUID_TITANIUM("TswanIcon_LiquidTitanium", R.drawable.tswan_v2_bg_liquid_titanium, R.drawable.tswan_v2_fg_liquid_titanium, R.string.TswanAppIcon_LiquidTitanium, false, R.mipmap.icon_launcher_tswan_liquid_titanium, true, "Liquid Titanium"),
        CHROME_COBALT("TswanIcon_ChromeCobalt", R.drawable.tswan_v2_bg_chrome_cobalt, R.drawable.tswan_v2_fg_chrome_cobalt, R.string.TswanAppIcon_ChromeCobalt, false, R.mipmap.icon_launcher_tswan_chrome_cobalt, true, "Chrome Cobalt"),
        CHROME_EMERALD("TswanIcon_ChromeEmerald", R.drawable.tswan_v2_bg_chrome_emerald, R.drawable.tswan_v2_fg_chrome_emerald, R.string.TswanAppIcon_ChromeEmerald, false, R.mipmap.icon_launcher_tswan_chrome_emerald, true, "Chrome Emerald"),
        ROSE_CHROME("TswanIcon_RoseChrome", R.drawable.tswan_v2_bg_rose_chrome, R.drawable.tswan_v2_fg_rose_chrome, R.string.TswanAppIcon_RoseChrome, false, R.mipmap.icon_launcher_tswan_rose_chrome, true, "Rose Chrome"),
        PRISM_AURORA("TswanIcon_PrismAurora", R.drawable.tswan_v2_bg_prism_aurora, R.drawable.tswan_v2_fg_prism_aurora, R.string.TswanAppIcon_PrismAurora, false, R.mipmap.icon_launcher_tswan_prism_aurora, true, "Prism Aurora"),
        CRYSTAL_SAPPHIRE("TswanIcon_CrystalSapphire", R.drawable.tswan_v2_bg_crystal_sapphire, R.drawable.tswan_v2_fg_crystal_sapphire, R.string.TswanAppIcon_CrystalSapphire, false, R.mipmap.icon_launcher_tswan_crystal_sapphire, true, "Crystal Sapphire"),
        AMETHYST_PRISM("TswanIcon_AmethystPrism", R.drawable.tswan_v2_bg_amethyst_prism, R.drawable.tswan_v2_fg_amethyst_prism, R.string.TswanAppIcon_AmethystPrism, false, R.mipmap.icon_launcher_tswan_amethyst_prism, true, "Amethyst Prism"),
        DIAMOND_FROST("TswanIcon_DiamondFrost", R.drawable.tswan_v2_bg_diamond_frost, R.drawable.tswan_v2_fg_diamond_frost, R.string.TswanAppIcon_DiamondFrost, false, R.mipmap.icon_launcher_tswan_diamond_frost, true, "Diamond Frost"),
        NEBULA_ROSE("TswanIcon_NebulaRose", R.drawable.tswan_v2_bg_nebula_rose, R.drawable.tswan_v2_fg_nebula_rose, R.string.TswanAppIcon_NebulaRose, false, R.mipmap.icon_launcher_tswan_nebula_rose, true, "Nebula Rose"),
        COSMIC_TEAL("TswanIcon_CosmicTeal", R.drawable.tswan_v2_bg_cosmic_teal, R.drawable.tswan_v2_fg_cosmic_teal, R.string.TswanAppIcon_CosmicTeal, false, R.mipmap.icon_launcher_tswan_cosmic_teal, true, "Cosmic Teal"),
        ECLIPSE_GOLD("TswanIcon_EclipseGold", R.drawable.tswan_v2_bg_eclipse_gold, R.drawable.tswan_v2_fg_eclipse_gold, R.string.TswanAppIcon_EclipseGold, false, R.mipmap.icon_launcher_tswan_eclipse_gold, true, "Eclipse Gold"),
        NOVA_CRIMSON("TswanIcon_NovaCrimson", R.drawable.tswan_v2_bg_nova_crimson, R.drawable.tswan_v2_fg_nova_crimson, R.string.TswanAppIcon_NovaCrimson, false, R.mipmap.icon_launcher_tswan_nova_crimson, true, "Nova Crimson"),
        OBSIDIAN_SAPPHIRE("TswanIcon_ObsidianSapphire", R.drawable.tswan_v2_bg_obsidian_sapphire, R.drawable.tswan_v2_fg_obsidian_sapphire, R.string.TswanAppIcon_ObsidianSapphire, false, R.mipmap.icon_launcher_tswan_obsidian_sapphire, true, "Obsidian Sapphire"),
        VELVET_EMERALD("TswanIcon_VelvetEmerald", R.drawable.tswan_v2_bg_velvet_emerald, R.drawable.tswan_v2_fg_velvet_emerald, R.string.TswanAppIcon_VelvetEmerald, false, R.mipmap.icon_launcher_tswan_velvet_emerald, true, "Velvet Emerald"),
        AMBER_GLOSS("TswanIcon_AmberGloss", R.drawable.tswan_v2_bg_amber_gloss, R.drawable.tswan_v2_fg_amber_gloss, R.string.TswanAppIcon_AmberGloss, false, R.mipmap.icon_launcher_tswan_amber_gloss, true, "Amber Gloss"),
        CYBER_PEARL("TswanIcon_CyberPearl", R.drawable.tswan_v2_bg_cyber_pearl, R.drawable.tswan_v2_fg_cyber_pearl, R.string.TswanAppIcon_CyberPearl, false, R.mipmap.icon_launcher_tswan_cyber_pearl, true, "Cyber Pearl");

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
                componentName = new ComponentName(ctx.getPackageName(), ALIAS_PREFIX + key);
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

    public static List<LauncherIcon> getTswanSelectableIcons() {
        return SELECTABLE_ICONS;
    }

    public static LauncherIcon getCurrentEnabledIcon() {
        try {
            LauncherIcon preferred = findByKey(TswanAppearanceConfig.getSelectedLauncherIcon());
            if (isEnabled(preferred)) {
                return preferred;
            }
        } catch (RuntimeException e) {
            FileLog.e(e);
        }
        Context context = ApplicationLoader.applicationContext;
        if (context != null) {
            try {
                List<LauncherIcon> enabled = enabledAliases(context);
                if (!enabled.isEmpty()) {
                    LauncherIcon icon = enabled.get(0);
                    return icon.replacement != null ? icon.replacement : icon;
                }
            } catch (RuntimeException e) {
                FileLog.e(e);
            }
        }
        return LauncherIcon.DEFAULT_ICON;
    }
}
