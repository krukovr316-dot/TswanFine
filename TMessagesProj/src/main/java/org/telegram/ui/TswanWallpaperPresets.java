package org.telegram.ui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.ColorUtils;

import com.th3nekit.finegram.tswan.TswanAppearanceConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.utils.wallpaper.WallpaperFiles;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Random;

public final class TswanWallpaperPresets {

    public static final int CATEGORY_ALL = -1;
    public static final int CATEGORY_GLASS = 0;
    public static final int CATEGORY_ART = 1;
    public static final int CATEGORY_MINIMAL = 2;

    public static final String DEFAULT_PRESET_ID = "midnight_sapphire";
    private static final String SLUG_PREFIX = "tswanfine_v2_";
    private static final int RENDER_WIDTH = 1080;
    private static final int RENDER_HEIGHT = 1920;

    public static final class Preset {
        public final String id;
        public final String title;
        public final String categoryLabel;
        public final int category;
        public final boolean isLight;
        public final int top;
        public final int mid;
        public final int bottom;
        public final int accent1;
        public final int accent2;
        public final int artStyle;

        Preset(String id, String title, int category, String categoryLabel, boolean isLight,
               int top, int mid, int bottom, int accent1, int accent2, int artStyle) {
            this.id = id;
            this.title = title;
            this.category = category;
            this.categoryLabel = categoryLabel;
            this.isLight = isLight;
            this.top = top;
            this.mid = mid;
            this.bottom = bottom;
            this.accent1 = accent1;
            this.accent2 = accent2;
            this.artStyle = artStyle;
        }
    }

    private static final int STYLE_MESH = 0;
    private static final int STYLE_AURORA = 1;
    private static final int STYLE_COSMOS = 2;
    private static final int STYLE_CRYSTAL = 3;
    private static final int STYLE_BOKEH = 4;
    private static final int STYLE_METROPOLIS = 5;
    private static final int STYLE_GLACIER = 6;
    private static final int STYLE_GRAPHITE = 7;
    private static final int STYLE_SILK = 8;
    private static final int STYLE_WAVES = 9;
    private static final int STYLE_AMOLED_GLOW = 10;

    public static final Preset[] PRESETS = {
            // === Liquid Glass / Mesh (6) ===
            new Preset("midnight_sapphire", "Полночный сапфир", CATEGORY_GLASS, "Liquid Glass", false,
                    0xFF060B1E, 0xFF0E1D48, 0xFF050A18, 0xFF3B82F6, 0xFF06B6D4, STYLE_MESH),
            new Preset("dark_ruby", "Тёмный рубин", CATEGORY_GLASS, "Liquid Glass", false,
                    0xFF1A060E, 0xFF3D0C1D, 0xFF110409, 0xFFE11D48, 0xFFF43F5E, STYLE_MESH),
            new Preset("emerald_depth", "Изумрудная глубина", CATEGORY_GLASS, "Liquid Glass", false,
                    0xFF041411, 0xFF0A2E25, 0xFF030D0B, 0xFF10B981, 0xFF14B8A6, STYLE_MESH),
            new Preset("neon_amethyst", "Неоновый аметист", CATEGORY_GLASS, "Liquid Glass", false,
                    0xFF120824, 0xFF2B1354, 0xFF0B0517, 0xFFA855F7, 0xFFEC4899, STYLE_MESH),
            new Preset("obsidian_gold", "Обсидиан и золото", CATEGORY_GLASS, "Liquid Glass", false,
                    0xFF100E0C, 0xFF241D15, 0xFF090807, 0xFFF59E0B, 0xFFD97706, STYLE_MESH),
            new Preset("sunset_cyberpunk", "Закатный киберпанк", CATEGORY_GLASS, "Liquid Glass", false,
                    0xFF140928, 0xFF2F1240, 0xFF0D081D, 0xFFF43F5E, 0xFFF97316, STYLE_MESH),

            // === Атмосферные / Арт (6) ===
            new Preset("northern_aurora", "Северное сияние", CATEGORY_ART, "Арт", false,
                    0xFF050D1A, 0xFF091B2C, 0xFF040812, 0xFF2DD4BF, 0xFF38BDF8, STYLE_AURORA),
            new Preset("deep_cosmos", "Глубокий космос", CATEGORY_ART, "Арт", false,
                    0xFF040410, 0xFF120F2E, 0xFF03030B, 0xFF818CF8, 0xFFC084FC, STYLE_COSMOS),
            new Preset("liquid_metal", "Тёмный хрусталь", CATEGORY_ART, "Арт", false,
                    0xFF0D1017, 0xFF1D2432, 0xFF090B10, 0xFF94A3B8, 0xFF60A5FA, STYLE_CRYSTAL),
            new Preset("winter_bokeh", "Зимняя ночь с боке", CATEGORY_ART, "Арт", false,
                    0xFF06111F, 0xFF0F253E, 0xFF050B16, 0xFF7DD3FC, 0xFFE0F2FE, STYLE_BOKEH),
            new Preset("neon_metropolis", "Неоновый мегаполис", CATEGORY_ART, "Арт", false,
                    0xFF0A0817, 0xFF1A1432, 0xFF070712, 0xFFEC4899, 0xFF22D3EE, STYLE_METROPOLIS),
            new Preset("moonlit_glacier", "Лунный ледник", CATEGORY_ART, "Арт", false,
                    0xFF09131E, 0xFF172B42, 0xFF070E18, 0xFF93C5FD, 0xFFC7D2FE, STYLE_GLACIER),

            // === Премиальный минимализм (6) ===
            new Preset("matte_graphite", "Матовый графит", CATEGORY_MINIMAL, "Минимал", false,
                    0xFF16181D, 0xFF1E2128, 0xFF111317, 0xFF475569, 0xFF334155, STYLE_GRAPHITE),
            new Preset("dark_silk", "Тёмный шёлк", CATEGORY_MINIMAL, "Минимал", false,
                    0xFF110F18, 0xFF1C1928, 0xFF0C0A12, 0xFF64748B, 0xFF818CF8, STYLE_SILK),
            new Preset("soft_light_waves", "Световые волны", CATEGORY_MINIMAL, "Минимал", false,
                    0xFF080E1C, 0xFF111C35, 0xFF060A15, 0xFF38BDF8, 0xFF6366F1, STYLE_WAVES),
            new Preset("amoled_emerald", "AMOLED Изумруд", CATEGORY_MINIMAL, "Минимал", false,
                    0xFF000000, 0xFF000000, 0xFF000000, 0xFF10B981, 0xFF06B6D4, STYLE_AMOLED_GLOW),
            new Preset("amoled_cobalt", "AMOLED Кобальт", CATEGORY_MINIMAL, "Минимал", false,
                    0xFF000000, 0xFF000000, 0xFF000000, 0xFF3B82F6, 0xFF8B5CF6, STYLE_AMOLED_GLOW),
            new Preset("platinum_mist", "Платиновый рассвет", CATEGORY_MINIMAL, "Минимал", true,
                    0xFFEAF0F8, 0xFFE2E8F4, 0xFFF4F7FB, 0xFF60A5FA, 0xFFA78BFA, STYLE_SILK)
    };

    private static final Bitmap[] PREVIEWS = new Bitmap[PRESETS.length];
    private static volatile boolean legacyChecked = false;

    private TswanWallpaperPresets() {
    }

    public static int getPresetsCount() {
        return PRESETS.length;
    }

    public static int getGlassPresetsCount() {
        return countByCategory(CATEGORY_GLASS);
    }

    public static int getArtPresetsCount() {
        return countByCategory(CATEGORY_ART);
    }

    public static int getMinimalPresetsCount() {
        return countByCategory(CATEGORY_MINIMAL);
    }

    public static int getTelegramDoodlePresetsCount() {
        return 0;
    }

    public static int getPatternPresetsCount() {
        return getArtPresetsCount();
    }

    public static int getGradientPresetsCount() {
        return getGlassPresetsCount();
    }

    private static int countByCategory(int category) {
        int c = 0;
        for (Preset p : PRESETS) {
            if (p.category == category) c++;
        }
        return c;
    }

    public static Preset[] getPresets() {
        return PRESETS;
    }

    public static boolean isValidPresetId(String id) {
        if (TextUtils.isEmpty(id)) {
            return false;
        }
        for (Preset p : PRESETS) {
            if (p.id.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isValidPresetSlug(String slug) {
        if (TextUtils.isEmpty(slug) || !slug.startsWith(SLUG_PREFIX)) {
            return false;
        }
        String id = slug.substring(SLUG_PREFIX.length());
        return isValidPresetId(id);
    }

    public static String getCurrentPresetTitle() {
        migrateLegacyWallpaperIfNeeded(null);
        final String id = TswanAppearanceConfig.getChatWallpaperPresetId();
        if (!TextUtils.isEmpty(id)) {
            for (Preset preset : PRESETS) {
                if (preset.id.equals(id)) {
                    return preset.title;
                }
            }
        }
        return "Стандартные обои";
    }

    public static void migrateLegacyWallpaperIfNeeded(Activity activity) {
        if (legacyChecked) {
            return;
        }
        legacyChecked = true;
        final String currentId = TswanAppearanceConfig.getChatWallpaperPresetId();
        Theme.ThemeInfo activeTheme = Theme.getActiveTheme();
        boolean staleOverride = false;
        if (activeTheme != null && activeTheme.overrideWallpaper != null && !TextUtils.isEmpty(activeTheme.overrideWallpaper.slug)) {
            String slug = activeTheme.overrideWallpaper.slug;
            if (slug.startsWith("tswanfine_") && !isValidPresetSlug(slug)) {
                staleOverride = true;
            }
        }
        boolean stalePref = !TextUtils.isEmpty(currentId) && !isValidPresetId(currentId);
        if (stalePref || staleOverride) {
            TswanAppearanceConfig.selectChatWallpaperPreset(DEFAULT_PRESET_ID);
            if (activeTheme != null) {
                applySilentFallback(activeTheme, 0);
            }
        }
    }

    private static void applySilentFallback(Theme.ThemeInfo theme, int index) {
        if (theme == null || index < 0 || index >= PRESETS.length) {
            return;
        }
        final Preset preset = PRESETS[index];
        Theme.ThemeAccent accent = theme.getAccent(false);
        String fileName = theme.generateWallpaperName(accent, false);
        String originalFileName = theme.generateWallpaperName(accent, true);
        File wallpaperFile = WallpaperFiles.userPicture(fileName);
        File originalFile = WallpaperFiles.userPicture(originalFileName);
        Utilities.globalQueue.postRunnable(() -> {
            Bitmap bitmap = null;
            boolean saved = false;
            try {
                bitmap = renderWallpaper(index, RENDER_WIDTH, RENDER_HEIGHT);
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
        synchronized (PREVIEWS) {
            if (PREVIEWS[index] != null && !PREVIEWS[index].isRecycled()) {
                callback.run(PREVIEWS[index]);
                return;
            }
        }
        Utilities.globalQueue.postRunnable(() -> {
            Bitmap bmp;
            synchronized (PREVIEWS) {
                bmp = PREVIEWS[index];
                if (bmp == null || bmp.isRecycled()) {
                    bmp = renderWallpaper(index, 220, 320);
                    PREVIEWS[index] = bmp;
                }
            }
            final Bitmap finalBmp = bmp;
            AndroidUtilities.runOnUIThread(() -> callback.run(finalBmp));
        });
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

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        LinearLayout filterRow = new LinearLayout(activity);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(4), AndroidUtilities.dp(12), AndroidUtilities.dp(8));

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
        final int[] filterCats = {CATEGORY_ALL, CATEGORY_GLASS, CATEGORY_ART, CATEGORY_MINIMAL};
        final String[] filterLabels = {
                "Все (" + PRESETS.length + ")",
                "Glass",
                "Арт",
                "Минимал"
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

            java.util.ArrayList<Integer> matched = new java.util.ArrayList<>();
            for (int i = 0; i < PRESETS.length; i++) {
                if (activeFilter[0] == CATEGORY_ALL || PRESETS[i].category == activeFilter[0]) {
                    matched.add(i);
                }
            }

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
                        gridRow.addView(tile, LayoutHelper.createLinear(0, AndroidUtilities.dp(132), 1f,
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
            btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
            btn.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(7), AndroidUtilities.dp(6), AndroidUtilities.dp(7));
            btn.setOnClickListener(v -> {
                activeFilter[0] = cat;
                rebuildRows.run();
            });
            filterBtns[f] = btn;
            filterRow.addView(btn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f,
                    f == 0 ? 0 : 4, 0, f == 3 ? 0 : 4, 0));
        }

        container.addView(filterRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        container.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(430)));
        rebuildRows.run();

        AlertDialog.Builder builder = new AlertDialog.Builder(activity, fragment.getResourceProvider());
        builder.setTitle("Обои чатов TswanFine (" + PRESETS.length + ")");
        builder.setView(container);
        builder.setNegativeButton("Закрыть", null);
        dialogRef[0] = builder.create();
        fragment.showDialog(dialogRef[0]);
    }

    public static View createPreviewTile(Activity activity, int presetIndex, Preset preset, boolean isSelected,
                                         TswanAppearanceConfig.Palette palette, Runnable onClick) {
        FrameLayout card = new FrameLayout(activity);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(AndroidUtilities.dp(14));
        cardBg.setColor(preset.mid);
        cardBg.setStroke(AndroidUtilities.dp(isSelected ? 2.2f : 1f),
                isSelected ? palette.getAccent() : palette.getHubCardStroke());
        card.setBackground(cardBg);
        card.setClipToPadding(true);

        ImageView previewImg = new ImageView(activity);
        previewImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable placeholder = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{preset.top, preset.mid, preset.bottom});
        placeholder.setCornerRadius(AndroidUtilities.dp(13));
        previewImg.setImageDrawable(placeholder);
        card.addView(previewImg, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.FILL, 1.5f, 1.5f, 1.5f, 1.5f));

        final WeakReference<ImageView> imgRef = new WeakReference<>(previewImg);
        loadPreviewAsync(presetIndex, bmp -> {
            ImageView iv = imgRef.get();
            if (iv != null && bmp != null && !bmp.isRecycled()) {
                iv.setImageBitmap(bmp);
            }
        });

        // Subtle scrim + label
        FrameLayout labelScrim = new FrameLayout(activity);
        GradientDrawable scrimBg = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0xC8000000, 0x70000000, 0x00000000});
        scrimBg.setCornerRadius(AndroidUtilities.dp(12));
        labelScrim.setBackground(scrimBg);

        TextView titleTv = new TextView(activity);
        titleTv.setText(preset.title);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.8f);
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
            Theme.ThemeInfo theme = Theme.getActiveTheme();
            if (theme != null) {
                theme.setOverrideWallpaper(null);
            }
            TswanAppearanceConfig.selectChatWallpaperPreset("");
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
        final Preset preset = PRESETS[index];
        Theme.ThemeAccent accent = theme.getAccent(false);
        String fileName = theme.generateWallpaperName(accent, false);
        String originalFileName = theme.generateWallpaperName(accent, true);
        File wallpaperFile = WallpaperFiles.userPicture(fileName);
        File originalFile = WallpaperFiles.userPicture(originalFileName);
        WeakReference<Activity> activityRef = new WeakReference<>(activity);

        Utilities.globalQueue.postRunnable(() -> {
            Bitmap bitmap = null;
            boolean saved = false;
            try {
                bitmap = renderWallpaper(index, RENDER_WIDTH, RENDER_HEIGHT);
                saved = WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 96, wallpaperFile)
                        && WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 96, originalFile);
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

    private static Bitmap renderWallpaper(int index, int w, int h) {
        final Preset p = PRESETS[index];
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);

        // Smooth multi-stop backdrop gradient
        paint.setShader(new LinearGradient(0, 0, w * 0.65f, h,
                new int[]{p.top, p.mid, p.bottom},
                new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        final int alphaPrimary = p.isLight ? 85 : 115;
        final int alphaSecondary = p.isLight ? 65 : 95;

        switch (p.artStyle) {
            case STYLE_MESH: {
                drawBloom(canvas, paint, w * 0.16f, h * 0.20f, w * 0.85f, p.accent1, alphaPrimary);
                drawBloom(canvas, paint, w * 0.86f, h * 0.56f, w * 0.90f, p.accent2, alphaSecondary);
                drawBloom(canvas, paint, w * 0.25f, h * 0.86f, w * 0.78f, ColorUtils.blendARGB(p.accent1, p.accent2, 0.5f), alphaSecondary - 15);
                // Soft diagonal glass refraction rib
                Paint rib = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
                rib.setShader(new LinearGradient(0, h * 0.25f, w, h * 0.75f,
                        new int[]{0x00FFFFFF, 0x16FFFFFF, 0x05FFFFFF, 0x00FFFFFF},
                        new float[]{0f, 0.45f, 0.62f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, w, h, rib);
                break;
            }
            case STYLE_AURORA: {
                drawAuroraCurtains(canvas, w, h, p.accent1, p.accent2);
                drawStars(canvas, w, h, 55, p.id.hashCode(), 0.55f);
                break;
            }
            case STYLE_COSMOS: {
                drawBloom(canvas, paint, w * 0.30f, h * 0.28f, w * 0.95f, p.accent1, 95);
                drawBloom(canvas, paint, w * 0.75f, h * 0.62f, w * 0.85f, p.accent2, 90);
                drawBloom(canvas, paint, w * 0.50f, h * 0.48f, w * 0.55f, 0xFFF472B6, 42);
                drawStars(canvas, w, h, 140, p.id.hashCode(), 0.85f);
                break;
            }
            case STYLE_CRYSTAL: {
                drawLiquidMetal(canvas, w, h, p.accent1, p.accent2);
                break;
            }
            case STYLE_BOKEH: {
                drawBloom(canvas, paint, w * 0.5f, h * 0.22f, w * 0.9f, p.accent1, 70);
                drawBokeh(canvas, w, h, p.accent1, p.accent2, p.id.hashCode(), 28);
                break;
            }
            case STYLE_METROPOLIS: {
                drawBloom(canvas, paint, w * 0.20f, h * 0.72f, w * 0.95f, p.accent1, 105);
                drawBloom(canvas, paint, w * 0.82f, h * 0.30f, w * 0.85f, p.accent2, 95);
                drawBokeh(canvas, w, h, p.accent1, p.accent2, p.id.hashCode(), 34);
                break;
            }
            case STYLE_GLACIER: {
                drawBloom(canvas, paint, w * 0.72f, h * 0.18f, w * 0.75f, p.accent2, 85);
                drawGlacierRidges(canvas, w, h, p.accent1, p.mid, p.bottom);
                drawStars(canvas, w, h, 40, p.id.hashCode(), 0.45f);
                break;
            }
            case STYLE_GRAPHITE: {
                drawBloom(canvas, paint, w * 0.50f, h * 0.24f, w * 0.95f, p.accent1, 52);
                drawSubtleNoiseGrain(canvas, w, h, p.id.hashCode(), 7);
                break;
            }
            case STYLE_SILK: {
                drawSilkWaves(canvas, w, h, p.accent1, p.accent2, p.isLight);
                break;
            }
            case STYLE_WAVES: {
                drawSoftLightWaves(canvas, w, h, p.accent1, p.accent2);
                break;
            }
            case STYLE_AMOLED_GLOW: {
                drawBloom(canvas, paint, w * 0.08f, h * 0.12f, w * 0.65f, p.accent1, 78);
                drawBloom(canvas, paint, w * 0.92f, h * 0.88f, w * 0.65f, p.accent2, 72);
                // Keep pure black core untouched for OLED power savings
                drawBloom(canvas, paint, w * 0.5f, h * 0.5f, w * 0.42f, Color.BLACK, 215);
                break;
            }
        }
        return bitmap;
    }

    private static void drawBloom(Canvas canvas, Paint paint, float cx, float cy, float radius, int color, int alpha) {
        paint.setShader(new RadialGradient(cx, cy, Math.max(1f, radius),
                new int[]{ColorUtils.setAlphaComponent(color, alpha), ColorUtils.setAlphaComponent(color, alpha / 3), Color.TRANSPARENT},
                new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setShader(null);
    }

    private static void drawAuroraCurtains(Canvas canvas, int w, int h, int c1, int c2) {
        Paint ribbon = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        for (int r = 0; r < 3; r++) {
            Path p = new Path();
            float baseY = h * (0.14f + r * 0.11f);
            p.moveTo(-w * 0.1f, baseY);
            p.cubicTo(w * 0.25f, baseY - h * 0.09f, w * 0.65f, baseY + h * 0.10f, w * 1.1f, baseY - h * 0.04f);
            p.lineTo(w * 1.1f, baseY + h * 0.28f);
            p.cubicTo(w * 0.7f, baseY + h * 0.36f, w * 0.3f, baseY + h * 0.18f, -w * 0.1f, baseY + h * 0.24f);
            p.close();
            int color = r % 2 == 0 ? c1 : c2;
            ribbon.setShader(new LinearGradient(0, baseY - h * 0.1f, w, baseY + h * 0.3f,
                    new int[]{ColorUtils.setAlphaComponent(color, 18), ColorUtils.setAlphaComponent(color, 105), ColorUtils.setAlphaComponent(color, 14)},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawPath(p, ribbon);
        }
    }

    private static void drawStars(Canvas canvas, int w, int h, int count, int seed, float maxOpacityScale) {
        Random rnd = new Random(seed ^ 0x51A7);
        Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < count; i++) {
            float x = rnd.nextFloat() * w;
            float y = rnd.nextFloat() * h * 0.78f;
            float r = (0.7f + rnd.nextFloat() * 1.8f) * (w / 1080f);
            int a = (int) ((35 + rnd.nextInt(140)) * maxOpacityScale);
            sp.setColor(ColorUtils.setAlphaComponent(i % 7 == 0 ? 0xFFBAE6FD : Color.WHITE, Math.min(220, a)));
            canvas.drawCircle(x, y, Math.max(0.8f, r), sp);
        }
    }

    private static void drawBokeh(Canvas canvas, int w, int h, int c1, int c2, int seed, int count) {
        Random rnd = new Random(seed ^ 0xB04E);
        Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        for (int i = 0; i < count; i++) {
            float x = rnd.nextFloat() * w;
            float y = rnd.nextFloat() * h;
            float r = (w * 0.04f) + rnd.nextFloat() * (w * 0.14f);
            int base = (i % 3 == 0) ? c1 : (i % 3 == 1 ? c2 : Color.WHITE);
            int a = 14 + rnd.nextInt(32);
            bp.setShader(new RadialGradient(x, y, r,
                    new int[]{ColorUtils.setAlphaComponent(base, a / 2), ColorUtils.setAlphaComponent(base, a), Color.TRANSPARENT},
                    new float[]{0f, 0.78f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(x, y, r, bp);
        }
    }

    private static void drawLiquidMetal(Canvas canvas, int w, int h, int c1, int c2) {
        Paint fold = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        for (int i = 0; i < 4; i++) {
            Path p = new Path();
            float yOff = h * (0.12f + i * 0.22f);
            p.moveTo(-w * 0.15f, yOff);
            p.cubicTo(w * 0.28f, yOff - h * 0.12f, w * 0.70f, yOff + h * 0.14f, w * 1.15f, yOff - h * 0.03f);
            p.lineTo(w * 1.15f, yOff + h * 0.26f);
            p.lineTo(-w * 0.15f, yOff + h * 0.26f);
            p.close();
            int col = i % 2 == 0 ? c1 : c2;
            fold.setShader(new LinearGradient(0, yOff - h * 0.1f, w, yOff + h * 0.25f,
                    new int[]{0x00000000, ColorUtils.setAlphaComponent(col, 48), ColorUtils.setAlphaComponent(Color.WHITE, 26), 0x00000000},
                    new float[]{0f, 0.35f, 0.56f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawPath(p, fold);
        }
    }

    private static void drawGlacierRidges(Canvas canvas, int w, int h, int highlight, int mid, int base) {
        Paint gp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        for (int layer = 0; layer < 3; layer++) {
            Path path = new Path();
            float topY = h * (0.58f + layer * 0.11f);
            path.moveTo(0, h);
            path.lineTo(0, topY + h * 0.04f);
            path.lineTo(w * 0.26f, topY - h * (0.04f - layer * 0.008f));
            path.lineTo(w * 0.54f, topY + h * 0.02f);
            path.lineTo(w * 0.80f, topY - h * 0.05f);
            path.lineTo(w, topY + h * 0.03f);
            path.lineTo(w, h);
            path.close();
            int topC = ColorUtils.blendARGB(mid, highlight, 0.22f - layer * 0.06f);
            int botC = ColorUtils.blendARGB(base, Color.BLACK, 0.2f * layer);
            gp.setShader(new LinearGradient(0, topY - h * 0.05f, 0, h, topC, botC, Shader.TileMode.CLAMP));
            canvas.drawPath(path, gp);
        }
    }

    private static void drawSilkWaves(Canvas canvas, int w, int h, int c1, int c2, boolean isLight) {
        Paint wp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        for (int i = 0; i < 4; i++) {
            Path p = new Path();
            float y = h * (0.20f + i * 0.19f);
            p.moveTo(-w * 0.1f, y + h * 0.06f);
            p.quadTo(w * 0.45f, y - h * 0.12f, w * 1.1f, y + h * 0.02f);
            p.lineTo(w * 1.1f, h);
            p.lineTo(-w * 0.1f, h);
            p.close();
            int col = i % 2 == 0 ? c1 : c2;
            wp.setShader(new LinearGradient(0, y - h * 0.08f, w * 0.5f, y + h * 0.35f,
                    ColorUtils.setAlphaComponent(col, isLight ? 28 : 34),
                    Color.TRANSPARENT, Shader.TileMode.CLAMP));
            canvas.drawPath(p, wp);
        }
    }

    private static void drawSoftLightWaves(Canvas canvas, int w, int h, int c1, int c2) {
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        float scale = Math.max(1f, w / 1080f);
        for (int i = 0; i < 8; i++) {
            Path p = new Path();
            float y = h * (0.18f + i * 0.085f);
            p.moveTo(0, y);
            p.cubicTo(w * 0.33f, y - h * (0.04f + (i % 3) * 0.015f),
                    w * 0.67f, y + h * (0.04f + (i % 2) * 0.015f),
                    w, y - h * 0.02f);
            int col = ColorUtils.blendARGB(c1, c2, i / 7f);
            stroke.setStrokeWidth((2.5f + (i % 3) * 1.4f) * scale);
            stroke.setColor(ColorUtils.setAlphaComponent(col, 34 + (i % 2) * 16));
            canvas.drawPath(p, stroke);
        }
    }

    private static void drawSubtleNoiseGrain(Canvas canvas, int w, int h, int seed, int alpha) {
        Random rnd = new Random(seed ^ 0x67A1);
        Paint gp = new Paint();
        int step = Math.max(3, w / 180);
        for (int y = 0; y < h; y += step * 2) {
            for (int x = 0; x < w; x += step * 2) {
                if (rnd.nextInt(4) == 0) {
                    gp.setColor(rnd.nextBoolean() ? ColorUtils.setAlphaComponent(Color.WHITE, alpha) : ColorUtils.setAlphaComponent(Color.BLACK, alpha));
                    canvas.drawRect(x, y, x + step, y + step, gp);
                }
            }
        }
    }

    private static void showFailure(Activity activity) {
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            Toast.makeText(activity, "Не удалось применить обои", Toast.LENGTH_SHORT).show();
        }
    }
}
