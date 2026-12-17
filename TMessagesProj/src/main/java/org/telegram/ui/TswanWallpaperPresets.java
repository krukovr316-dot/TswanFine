package org.telegram.ui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.ColorUtils;

import com.th3nekit.finegram.tswan.TswanAppearanceConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.SvgHelper;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.utils.wallpaper.WallpaperFiles;

import java.io.File;
import java.lang.ref.WeakReference;

/**
 * Curated modern wallpapers + classic Telegram repeating doodle pattern themes for TswanFine.
 * Changing wallpaper ONLY alters the chat background (never theme accents or message bubbles).
 */
public final class TswanWallpaperPresets {

    private static final int WIDTH = 1080;
    private static final int HEIGHT = 2340;

    private static final int STYLE_GRADIENT = 0;
    private static final int STYLE_WAVES = 1;
    private static final int STYLE_COSMOS = 2;
    private static final int STYLE_HEX = 3;
    private static final int STYLE_TOPO = 4;
    private static final int STYLE_SILK = 5;
    private static final int STYLE_ORBITS = 6;
    private static final int STYLE_TG_DOODLE = 7;

    private static final class Preset {
        final String id;
        final String title;
        final String subtitle;
        final boolean isLight;
        final boolean motionPattern;
        final int style;
        final int top;
        final int mid;
        final int bottom;
        final int accentGlow;
        final int patternColor;
        final int patternAlpha;
        final int gradient1;
        final int gradient2;
        final int gradient3;

        Preset(String id, String title, String subtitle, boolean isLight, int style,
               int top, int mid, int bottom, int accentGlow, int patternColor) {
            this(id, title, subtitle, isLight, style, top, mid, bottom, accentGlow, patternColor, isLight ? 44 : 34);
        }

        Preset(String id, String title, String subtitle, boolean isLight, int style,
               int top, int mid, int bottom, int accentGlow, int patternColor, int patternAlpha) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.isLight = isLight;
            this.motionPattern = false;
            this.style = style;
            this.top = top;
            this.mid = mid;
            this.bottom = bottom;
            this.accentGlow = accentGlow;
            this.patternColor = patternColor;
            this.patternAlpha = patternAlpha;
            this.gradient1 = mid;
            this.gradient2 = bottom;
            this.gradient3 = 0;
        }

        Preset(String id, String title, String subtitle, boolean isLight,
               int top, int gradient1, int gradient2, int gradient3) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.isLight = isLight;
            this.motionPattern = true;
            this.style = STYLE_GRADIENT;
            this.top = top;
            this.mid = gradient1;
            this.bottom = gradient2;
            this.accentGlow = gradient3;
            this.patternColor = gradient3;
            this.patternAlpha = 0;
            this.gradient1 = gradient1;
            this.gradient2 = gradient2;
            this.gradient3 = gradient3;
        }
    }

    private static final Preset[] PRESETS = {
            // ===== 8 CLASSIC TELEGRAM REPEATING DOODLE PATTERN WALLPAPERS (5 DARK + 3 LIGHT) =====
            new Preset(
                    "tg_doodle_night", "Telegram Полночь", "Фирменный узор TG · глубокий синий", false, STYLE_TG_DOODLE,
                    0xFF0A1426, 0xFF132645, 0xFF0B162C, 0xFF3B82F6, 0xFFFFFFFF, 36
            ),
            new Preset(
                    "tg_doodle_ruby", "Telegram Рубин", "Фирменный узор TG · бархатный красный", false, STYLE_TG_DOODLE,
                    0xFF180810, 0xFF3A1021, 0xFF16080E, 0xFFE11D48, 0xFFFFE4E8, 34
            ),
            new Preset(
                    "tg_doodle_emerald", "Telegram Изумруд", "Фирменный узор TG · тёмный лес", false, STYLE_TG_DOODLE,
                    0xFF071611, 0xFF113529, 0xFF081A14, 0xFF10B981, 0xFFD1FAE5, 34
            ),
            new Preset(
                    "tg_doodle_violet", "Telegram Индиго", "Фирменный узор TG · фиолетовая ночь", false, STYLE_TG_DOODLE,
                    0xFF100B24, 0xFF27174A, 0xFF130D2B, 0xFF8B5CF6, 0xFFEDE9FE, 35
            ),
            new Preset(
                    "tg_doodle_graphite", "Telegram Графит", "Фирменный узор TG · тёмный шёлк", false, STYLE_TG_DOODLE,
                    0xFF0D0F14, 0xFF181C26, 0xFF10131B, 0xFF64748B, 0xFFE2E8F0, 30
            ),
            new Preset(
                    "tg_doodle_classic", "Telegram Классика", "Фирменный узор TG · дневной зелёный", true, STYLE_TG_DOODLE,
                    0xFFDBECC8, 0xFFC5E1C8, 0xFFD5E9D6, 0xFF52A875, 0xFF3B7A57, 46
            ),
            new Preset(
                    "tg_doodle_sky", "Telegram Небо", "Фирменный узор TG · светлая лазурь", true, STYLE_TG_DOODLE,
                    0xFFE7F2FF, 0xFFD5E9FF, 0xFFEAF4FF, 0xFF38BDF8, 0xFF2A6FA8, 42
            ),
            new Preset(
                    "tg_doodle_rose", "Telegram Сакура", "Фирменный узор TG · пудровый закат", true, STYLE_TG_DOODLE,
                    0xFFFCEBF1, 0xFFF7D7E4, 0xFFFBEFF5, 0xFFF43F5E, 0xFFA84266, 40
            ),

            // ===== 6 MODERN PROCEDURAL ART PATTERNS (4 DARK + 2 LIGHT) =====
            new Preset(
                    "obsidian_waves", "Волны обсидиана", "Арт-узор · алые волны", false, STYLE_WAVES,
                    0xFF07080D, 0xFF160D1A, 0xFF0A0D16, 0xFFFF2442, 0xFFFF4D6D
            ),
            new Preset(
                    "cosmic_nebula", "Космическая туманность", "Арт-узор · глубокий космос", false, STYLE_COSMOS,
                    0xFF040611, 0xFF11153A, 0xFF09081D, 0xFF6366F1, 0xFFA5B4FC
            ),
            new Preset(
                    "cyber_hex", "Кибер-соты", "Арт-узор · неоновый циан", false, STYLE_HEX,
                    0xFF060B12, 0xFF0B1C2B, 0xFF08101C, 0xFF00D2FF, 0xFF38BDF8
            ),
            new Preset(
                    "emerald_topo", "Изумрудный рельеф", "Арт-узор · топография", false, STYLE_TOPO,
                    0xFF04100C, 0xFF0A241A, 0xFF061511, 0xFF10B981, 0xFF34D399
            ),
            new Preset(
                    "cream_silk", "Шёлковый рассвет", "Светлый арт-узор · тёплый шёлк", true, STYLE_SILK,
                    0xFFFCF8F5, 0xFFFAE8EC, 0xFFFDF4F0, 0xFFF43F5E, 0xFFE11D48
            ),
            new Preset(
                    "pearl_orbits", "Жемчужные орбиты", "Светлый арт-узор · лаванда", true, STYLE_ORBITS,
                    0xFFF8F5FF, 0xFFEBE3FF, 0xFFF3EEFF, 0xFF8B5CF6, 0xFF7C3AED
            ),

            // ===== 8 ANIMATED MULTI-STOP GRADIENTS (5 DARK + 3 LIGHT) =====
            new Preset(
                    "velvet_crimson", "Бархатный рубин", "Тёмный градиент · глубокий красный", false,
                    0xFF11060A, 0xFF5A0E22, 0xFF220813, 0xFF8E132F
            ),
            new Preset(
                    "electric_midnight", "Электрик-полночь", "Тёмный градиент · глубокий синий", false,
                    0xFF050C1C, 0xFF113572, 0xFF081938, 0xFF1D4ED8
            ),
            new Preset(
                    "neon_violet", "Неоновый пурпур", "Тёмный градиент · фиолетовый неон", false,
                    0xFF0E071E, 0xFF42157D, 0xFF190A36, 0xFF7C3AED
            ),
            new Preset(
                    "obsidian_gold", "Обсидиан и золото", "Тёмный градиент · тёплый янтарь", false,
                    0xFF0B0A08, 0xFF3A290D, 0xFF181209, 0xFF785113
            ),
            new Preset(
                    "arctic_aurora", "Северное сияние", "Тёмный градиент · бирюзовый закат", false,
                    0xFF051318, 0xFF0E4554, 0xFF0C2242, 0xFF14B8A6
            ),
            new Preset(
                    "blush_cloud", "Розовое облако", "Светлый градиент · нежный румянец", true,
                    0xFFFFF5F8, 0xFFFFDCE6, 0xFFFFEEF3, 0xFFF9C8D9
            ),
            new Preset(
                    "morning_sky", "Утреннее небо", "Светлый градиент · чистый воздух", true,
                    0xFFF4F9FF, 0xFFD4E8FF, 0xFFEBF4FF, 0xFFBEDBFF
            ),
            new Preset(
                    "pistachio_mist", "Фисташковый туман", "Светлый градиент · свежая мята", true,
                    0xFFF4FBF6, 0xFFD4F0DD, 0xFFE8F8ED, 0xFFBAE3C8
            )
    };

    private static final Bitmap[] PREVIEWS = new Bitmap[PRESETS.length];
    private static Bitmap cachedPreviewDoodleMask;

    private TswanWallpaperPresets() {
    }

    public static int getPresetsCount() {
        return PRESETS.length;
    }

    public static int getTelegramDoodlePresetsCount() {
        int count = 0;
        for (Preset preset : PRESETS) {
            if (preset.style == STYLE_TG_DOODLE) count++;
        }
        return count;
    }

    public static int getPatternPresetsCount() {
        int count = 0;
        for (Preset preset : PRESETS) {
            if (!preset.motionPattern && preset.style != STYLE_TG_DOODLE) count++;
        }
        return count;
    }

    public static int getGradientPresetsCount() {
        int count = 0;
        for (Preset preset : PRESETS) {
            if (preset.motionPattern) count++;
        }
        return count;
    }

    public static String getCurrentPresetTitle() {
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

    public static void showPicker(BaseFragment fragment) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        final Activity activity = fragment.getParentActivity();
        final TswanAppearanceConfig.Palette palette = TswanAppearanceConfig.resolvePalette(fragment.getResourceProvider());
        final AlertDialog[] dialogRef = new AlertDialog[1];
        final int[] activeFilter = {0}; // 0 = All, 1 = TG Patterns, 2 = Dark, 3 = Light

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
        rows.setPadding(0, 0, 0, AndroidUtilities.dp(14) + bottomInset);
        scrollView.addView(rows, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        final TextView[] filterBtns = new TextView[4];
        final String[] filterLabels = {
                "Все (" + PRESETS.length + ")",
                "Узоры TG",
                "Тёмные",
                "Светлые"
        };

        final Runnable rebuildRows = () -> {
            rows.removeAllViews();
            final String activePresetId = TswanAppearanceConfig.getChatWallpaperPresetId();

            for (int f = 0; f < 4; f++) {
                boolean sel = activeFilter[0] == f;
                GradientDrawable chipBg = new GradientDrawable();
                chipBg.setCornerRadius(AndroidUtilities.dp(16));
                chipBg.setColor(sel ? palette.getAccent() : palette.getHubCardBg());
                chipBg.setStroke(AndroidUtilities.dp(1), sel ? palette.getAccent() : palette.getHubCardStroke());
                filterBtns[f].setBackground(chipBg);
                filterBtns[f].setTextColor(sel ? palette.getOnAccent() : palette.getHubTitle());
            }

            LinearLayout resetRow = new LinearLayout(activity);
            resetRow.setOrientation(LinearLayout.HORIZONTAL);
            resetRow.setGravity(Gravity.CENTER_VERTICAL);
            resetRow.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(8), AndroidUtilities.dp(14), AndroidUtilities.dp(8));
            GradientDrawable resetSwatch = new GradientDrawable();
            resetSwatch.setCornerRadius(AndroidUtilities.dp(8));
            resetSwatch.setColor(palette.getHubIconBg());
            resetSwatch.setStroke(AndroidUtilities.dp(1), palette.getHubCardStroke());
            TextView resetIcon = new TextView(activity);
            resetIcon.setText("↺");
            resetIcon.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
            resetIcon.setTypeface(AndroidUtilities.bold());
            resetIcon.setTextColor(palette.getAccent());
            resetIcon.setGravity(Gravity.CENTER);
            resetIcon.setBackground(resetSwatch);
            resetRow.addView(resetIcon, new LinearLayout.LayoutParams(AndroidUtilities.dp(44), AndroidUtilities.dp(50)));

            LinearLayout resetLabels = new LinearLayout(activity);
            resetLabels.setOrientation(LinearLayout.VERTICAL);
            TextView resetTitle = new TextView(activity);
            resetTitle.setText("Сбросить обои (по умолчанию)");
            resetTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
            resetTitle.setTypeface(AndroidUtilities.bold());
            resetTitle.setTextColor(palette.getHubTitle());
            TextView resetSub = new TextView(activity);
            resetSub.setText("Меняет только фон чата · цвет сообщений сохраняется");
            resetSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            resetSub.setTextColor(palette.getHubSubtitle());
            resetLabels.addView(resetTitle);
            resetLabels.addView(resetSub);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            rlp.leftMargin = AndroidUtilities.dp(12);
            resetRow.addView(resetLabels, rlp);
            resetRow.setBackground(Theme.createSelectorDrawable(palette.getAccentChipTint(), Theme.RIPPLE_MASK_ALL));
            resetRow.setOnClickListener(v -> {
                if (dialogRef[0] != null) dialogRef[0].dismiss();
                resetToDefault(activity);
            });
            rows.addView(resetRow, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            for (int i = 0; i < PRESETS.length; i++) {
                final Preset preset = PRESETS[i];
                if (activeFilter[0] == 1 && preset.style != STYLE_TG_DOODLE) continue;
                if (activeFilter[0] == 2 && preset.isLight) continue;
                if (activeFilter[0] == 3 && !preset.isLight) continue;

                final int index = i;
                final boolean selected = preset.id.equals(activePresetId);

                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(6), AndroidUtilities.dp(14), AndroidUtilities.dp(6));

                ImageView preview = new ImageView(activity);
                preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                GradientDrawable previewBackground = new GradientDrawable();
                previewBackground.setColor(preset.top);
                previewBackground.setCornerRadius(AndroidUtilities.dp(10));
                if (selected) {
                    previewBackground.setStroke(AndroidUtilities.dp(2), palette.getAccent());
                }
                preview.setBackground(previewBackground);
                preview.setClipToOutline(true);
                preview.setImageBitmap(getPreview(index));
                row.addView(preview, new LinearLayout.LayoutParams(AndroidUtilities.dp(46), AndroidUtilities.dp(62)));

                LinearLayout labels = new LinearLayout(activity);
                labels.setOrientation(LinearLayout.VERTICAL);
                labels.setGravity(Gravity.CENTER_VERTICAL);

                TextView title = new TextView(activity);
                title.setText(preset.title);
                title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
                title.setTypeface(selected ? AndroidUtilities.bold() : null);
                title.setTextColor(selected ? palette.getAccent() : Theme.getColor(Theme.key_dialogTextBlack));

                TextView subtitle = new TextView(activity);
                subtitle.setText(selected ? ("Выбраны · " + preset.subtitle) : preset.subtitle);
                subtitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
                subtitle.setTextColor(selected ? palette.getAccent() : Theme.getColor(Theme.key_dialogTextGray2));

                labels.addView(title);
                labels.addView(subtitle);
                LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                labelsParams.leftMargin = AndroidUtilities.dp(14);
                row.addView(labels, labelsParams);

                row.setBackground(Theme.createSelectorDrawable(palette.getAccentChipTint(), Theme.RIPPLE_MASK_ALL));
                row.setOnClickListener(v -> {
                    if (dialogRef[0] != null) dialogRef[0].dismiss();
                    apply(fragment, index);
                });
                rows.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(74)));
            }
        };

        for (int f = 0; f < 4; f++) {
            final int fi = f;
            TextView btn = new TextView(activity);
            btn.setText(filterLabels[f]);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            btn.setTypeface(AndroidUtilities.bold());
            btn.setGravity(Gravity.CENTER);
            btn.setSingleLine(true);
            btn.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(7), AndroidUtilities.dp(8), AndroidUtilities.dp(7));
            btn.setOnClickListener(v -> {
                activeFilter[0] = fi;
                rebuildRows.run();
            });
            filterBtns[f] = btn;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (f > 0) lp.leftMargin = AndroidUtilities.dp(5);
            filterRow.addView(btn, lp);
        }

        rebuildRows.run();
        container.addView(filterRow);
        container.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Обои чатов (" + PRESETS.length + ")");
        final int availableHeight = Math.max(AndroidUtilities.dp(280), AndroidUtilities.displaySize.y
                - AndroidUtilities.statusBarHeight - bottomInset - AndroidUtilities.dp(150));
        builder.setView(container, availableHeight);
        dialogRef[0] = builder.create();
        fragment.showDialog(dialogRef[0]);
    }

    private static void resetToDefault(Activity activity) {
        try {
            Theme.ThemeInfo theme = Theme.getActiveTheme();
            if (theme != null) {
                theme.setOverrideWallpaper(null);
            }
            TswanAppearanceConfig.selectChatWallpaperPreset("");
            Theme.reloadWallpaper(true);
            TswanAppearanceConfig.applyGlobalPalette(false);
            Toast.makeText(activity, "Стандартные обои возвращены", Toast.LENGTH_SHORT).show();
        } catch (Throwable error) {
            showFailure(activity);
        }
    }

    private static void apply(BaseFragment fragment, int index) {
        Activity activity = fragment != null ? fragment.getParentActivity() : null;
        if (activity == null || index < 0 || index >= PRESETS.length) {
            return;
        }
        Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme == null) {
            return;
        }
        final Preset preset = PRESETS[index];
        if (preset.motionPattern) {
            applyMotionPreset(activity, theme, preset);
            return;
        }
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
                bitmap = renderWallpaper(index, WIDTH, HEIGHT, false);
                saved = WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 92, wallpaperFile)
                        && WallpaperFiles.saveBitmap(bitmap, Bitmap.CompressFormat.JPEG, 92, originalFile);
            } catch (Throwable ignored) {
            } finally {
                if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            }
            if (!saved) {
                wallpaperFile.delete();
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
                    info.slug = "tswanfine_local_" + preset.id;
                    info.isBlurred = false;
                    info.isMotion = false;
                    info.intensity = 0f;
                    // Strictly save only wallpaper metadata; NEVER invoke Theme.saveCurrentTheme(),
                    // which would rewrite outgoing bubble colors and theme accents!
                    theme.setOverrideWallpaper(info);
                    TswanAppearanceConfig.selectChatWallpaperPreset(preset.id);
                    Theme.reloadWallpaper(true);
                    TswanAppearanceConfig.applyGlobalPalette(false);
                    Toast.makeText(currentActivity, "Обои «" + preset.title + "» применены", Toast.LENGTH_SHORT).show();
                } catch (Throwable error) {
                    showFailure(currentActivity);
                }
            });
        });
    }

    private static void applyMotionPreset(Activity activity, Theme.ThemeInfo theme, Preset preset) {
        try {
            Theme.OverrideWallpaperInfo info = new Theme.OverrideWallpaperInfo();
            info.slug = "tswanfine_gradient_" + preset.id;
            info.color = preset.top;
            info.gradientColor1 = preset.gradient1;
            info.gradientColor2 = preset.gradient2;
            info.gradientColor3 = preset.gradient3;
            info.rotation = 45;
            info.isBlurred = false;
            info.isMotion = true;
            info.intensity = 0f;
            theme.setOverrideWallpaper(info);
            TswanAppearanceConfig.selectChatWallpaperPreset(preset.id);
            Theme.reloadWallpaper(true);
            TswanAppearanceConfig.applyGlobalPalette(false);
            Toast.makeText(activity, "Обои «" + preset.title + "» применены", Toast.LENGTH_SHORT).show();
        } catch (Throwable error) {
            showFailure(activity);
        }
    }

    private static Bitmap getPreview(int index) {
        synchronized (PREVIEWS) {
            if (PREVIEWS[index] == null) {
                final Preset preset = PRESETS[index];
                if (preset.motionPattern) {
                    Bitmap preview = Bitmap.createBitmap(150, 210, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(preview);
                    Paint background = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
                    background.setShader(new LinearGradient(0, 0, 150, 210,
                            new int[]{preset.top, preset.gradient1, preset.gradient2, preset.gradient3},
                            new float[]{0f, 0.34f, 0.68f, 1f}, Shader.TileMode.CLAMP));
                    canvas.drawRect(0, 0, 150, 210, background);
                    Paint bloom = new Paint(Paint.ANTI_ALIAS_FLAG);
                    bloom.setShader(new RadialGradient(115, 58, 95,
                            new int[]{ColorUtils.setAlphaComponent(preset.gradient3, preset.isLight ? 90 : 120), Color.TRANSPARENT},
                            null, Shader.TileMode.CLAMP));
                    canvas.drawRect(0, 0, 150, 210, bloom);
                    PREVIEWS[index] = preview;
                } else {
                    PREVIEWS[index] = renderWallpaper(index, 180, 260, true);
                }
            }
            return PREVIEWS[index];
        }
    }

    private static Bitmap getOrCreatePreviewDoodleMask() {
        if (cachedPreviewDoodleMask == null || cachedPreviewDoodleMask.isRecycled()) {
            cachedPreviewDoodleMask = SvgHelper.getBitmap(
                    R.raw.default_pattern, 240, 493, Color.WHITE, 1f, SvgHelper.ScaleMode.ByWidth);
        }
        return cachedPreviewDoodleMask;
    }

    private static Bitmap renderWallpaper(int index, int w, int h, boolean previewMode) {
        final Preset preset = PRESETS[index];
        final Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        final float s = Math.min(w, h) / 1080f;

        Paint background = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        background.setShader(new LinearGradient(
                0f, 0f, w * 0.65f, h,
                new int[]{preset.top, preset.mid, preset.bottom},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0, 0, w, h, background);

        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        glowPaint.setShader(new RadialGradient(
                w * 0.82f, h * 0.22f, Math.max(w, h) * 0.52f,
                new int[]{ColorUtils.setAlphaComponent(preset.accentGlow, preset.isLight ? 44 : 76), Color.TRANSPARENT},
                null, Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0, 0, w, h, glowPaint);

        glowPaint.setShader(new RadialGradient(
                w * 0.16f, h * 0.78f, Math.max(w, h) * 0.58f,
                new int[]{ColorUtils.setAlphaComponent(preset.patternColor, preset.isLight ? 36 : 54), Color.TRANSPARENT},
                null, Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0, 0, w, h, glowPaint);

        drawProceduralComposition(canvas, preset, w, h, Math.max(0.14f, s), previewMode);
        return bitmap;
    }

    private static void drawProceduralComposition(Canvas canvas, Preset preset, int w, int h, float scale, boolean previewMode) {
        if (preset.style == STYLE_TG_DOODLE) {
            drawTelegramDoodlePattern(canvas, preset, w, h, scale, previewMode);
            return;
        }

        final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);

        final int alphaBase = preset.isLight ? 48 : 54;
        final int pc = preset.patternColor;

        switch (preset.style) {
            case STYLE_WAVES:
            case STYLE_SILK: {
                final int ribbons = 7;
                for (int r = 0; r < ribbons; r++) {
                    float t = r / (float) (ribbons - 1);
                    float baseY = h * (0.14f + t * 0.74f);
                    float amp = h * (0.045f + (r % 3) * 0.015f);
                    Path wave = new Path();
                    wave.moveTo(-w * 0.1f, baseY);
                    wave.cubicTo(w * 0.26f, baseY - amp, w * 0.52f, baseY + amp, w * 1.1f, baseY - amp * 0.4f);

                    Path ribbon = new Path(wave);
                    ribbon.lineTo(w * 1.1f, baseY + h * 0.14f);
                    ribbon.cubicTo(w * 0.55f, baseY + h * 0.14f + amp, w * 0.28f, baseY + h * 0.14f - amp, -w * 0.1f, baseY + h * 0.14f);
                    ribbon.close();

                    fillPaint.setColor(ColorUtils.setAlphaComponent(pc, preset.isLight ? 16 : 22));
                    canvas.drawPath(ribbon, fillPaint);

                    linePaint.setStrokeWidth((1.8f + (r % 2) * 1.2f) * scale);
                    linePaint.setColor(ColorUtils.setAlphaComponent(pc, alphaBase + r * 6));
                    canvas.drawPath(wave, linePaint);
                }
                break;
            }
            case STYLE_COSMOS:
            case STYLE_ORBITS: {
                float cx = w * 0.54f;
                float cy = h * 0.42f;
                for (int ring = 1; ring <= 6; ring++) {
                    float rad = Math.min(w, h) * (0.16f + ring * 0.14f);
                    linePaint.setStrokeWidth((ring % 2 == 0 ? 2.2f : 1.3f) * scale);
                    linePaint.setColor(ColorUtils.setAlphaComponent(pc, Math.max(22, alphaBase + 18 - ring * 5)));
                    canvas.drawCircle(cx, cy, rad, linePaint);
                }
                linePaint.setStrokeWidth(2.4f * scale);
                linePaint.setColor(ColorUtils.setAlphaComponent(preset.accentGlow, alphaBase + 22));
                RectF orbitRect = new RectF(-w * 0.2f, h * 0.22f, w * 1.2f, h * 0.68f);
                canvas.save();
                canvas.rotate(-24f, cx, cy);
                canvas.drawOval(orbitRect, linePaint);
                canvas.restore();

                for (int i = 0; i < 42; i++) {
                    float px = w * (((i * 73 + 19) % 97) / 100f);
                    float py = h * (((i * 137 + 41) % 97) / 100f);
                    float r = (1.6f + (i % 4) * 1.3f) * scale;
                    fillPaint.setColor(ColorUtils.setAlphaComponent(i % 3 == 0 ? preset.accentGlow : pc,
                            45 + (i % 5) * 16));
                    canvas.drawCircle(px, py, r, fillPaint);
                    if (i % 6 == 0) {
                        float arm = 9f * scale;
                        linePaint.setStrokeWidth(1.5f * scale);
                        linePaint.setColor(ColorUtils.setAlphaComponent(pc, 95));
                        canvas.drawLine(px - arm, py, px + arm, py, linePaint);
                        canvas.drawLine(px, py - arm, px, py + arm, linePaint);
                    }
                }
                break;
            }
            case STYLE_HEX: {
                float hexR = 68f * scale;
                float dx = hexR * 1.5f;
                float dy = (float) (hexR * Math.sqrt(3.0));
                int cols = (int) Math.ceil(w / dx) + 2;
                int rows = (int) Math.ceil(h / dy) + 2;
                Path hex = new Path();
                linePaint.setStrokeWidth(1.7f * scale);
                for (int c = -1; c <= cols; c++) {
                    for (int r = -1; r <= rows; r++) {
                        float hx = c * dx;
                        float hy = r * dy + ((c & 1) != 0 ? dy * 0.5f : 0f);
                        float distNorm = (float) Math.hypot((hx - w * 0.72f) / w, (hy - h * 0.35f) / h);
                        int a = Math.max(14, (int) ((1.0f - Math.min(1f, distNorm * 0.9f)) * 78));
                        linePaint.setColor(ColorUtils.setAlphaComponent(pc, a));
                        hex.reset();
                        for (int k = 0; k < 6; k++) {
                            double ang = Math.PI / 3.0 * k;
                            float px = hx + (float) (hexR * 0.92f * Math.cos(ang));
                            float py = hy + (float) (hexR * 0.92f * Math.sin(ang));
                            if (k == 0) hex.moveTo(px, py);
                            else hex.lineTo(px, py);
                        }
                        hex.close();
                        if ((c + r) % 7 == 0) {
                            fillPaint.setColor(ColorUtils.setAlphaComponent(preset.accentGlow, a / 2));
                            canvas.drawPath(hex, fillPaint);
                        }
                        canvas.drawPath(hex, linePaint);
                    }
                }
                break;
            }
            case STYLE_TOPO:
            default: {
                float cx1 = w * 0.22f, cy1 = h * 0.28f;
                float cx2 = w * 0.80f, cy2 = h * 0.72f;
                for (int i = 1; i <= 11; i++) {
                    float rx = w * (0.14f + i * 0.085f);
                    float ry = h * (0.09f + i * 0.055f);
                    linePaint.setStrokeWidth((i % 3 == 0 ? 2.1f : 1.2f) * scale);
                    linePaint.setColor(ColorUtils.setAlphaComponent(pc, i % 3 == 0 ? 64 : 32));
                    RectF oval1 = new RectF(cx1 - rx, cy1 - ry, cx1 + rx, cy1 + ry);
                    canvas.save();
                    canvas.rotate(18f, cx1, cy1);
                    canvas.drawOval(oval1, linePaint);
                    canvas.restore();

                    RectF oval2 = new RectF(cx2 - rx * 0.9f, cy2 - ry * 0.9f, cx2 + rx * 0.9f, cy2 + ry * 0.9f);
                    canvas.save();
                    canvas.rotate(-22f, cx2, cy2);
                    canvas.drawOval(oval2, linePaint);
                    canvas.restore();
                }
                break;
            }
        }
    }

    private static void drawTelegramDoodlePattern(Canvas canvas, Preset preset, int w, int h, float scale, boolean previewMode) {
        final Bitmap doodleBitmap = previewMode
                ? getOrCreatePreviewDoodleMask()
                : SvgHelper.getBitmap(R.raw.default_pattern, w, h, Color.WHITE, 1f, SvgHelper.ScaleMode.ByWidth);

        if (doodleBitmap != null && !doodleBitmap.isRecycled()) {
            Paint patPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            patPaint.setColorFilter(new PorterDuffColorFilter(preset.patternColor, PorterDuff.Mode.SRC_IN));
            patPaint.setAlpha(previewMode ? Math.min(255, preset.patternAlpha + 20) : preset.patternAlpha);
            Rect src = new Rect(0, 0, doodleBitmap.getWidth(), doodleBitmap.getHeight());
            Rect dst = new Rect(0, 0, w, h);
            canvas.drawBitmap(doodleBitmap, src, dst, patPaint);
            if (!previewMode) {
                doodleBitmap.recycle();
            }
            return;
        }

        // Vector fallback tile pattern in case SVG parsing is unavailable
        Paint fallback = new Paint(Paint.ANTI_ALIAS_FLAG);
        fallback.setStyle(Paint.Style.STROKE);
        fallback.setStrokeWidth(2.4f * scale);
        fallback.setStrokeCap(Paint.Cap.ROUND);
        fallback.setStrokeJoin(Paint.Join.ROUND);
        fallback.setColor(ColorUtils.setAlphaComponent(preset.patternColor, preset.patternAlpha));
        float cell = 116f * scale;
        int cols = (int) Math.ceil(w / cell) + 1;
        int rows = (int) Math.ceil(h / cell) + 1;
        Path p = new Path();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                float cx = (c + 0.5f) * cell + ((r & 1) != 0 ? cell * 0.35f : 0f);
                float cy = (r + 0.5f) * cell;
                float rSize = 18f * scale;
                canvas.save();
                canvas.rotate(((c * 31 + r * 47) % 60) - 30f, cx, cy);
                int kind = (c + r * 3) % 4;
                if (kind == 0) {
                    // Paper plane motif
                    p.reset();
                    p.moveTo(cx - rSize, cy);
                    p.lineTo(cx + rSize, cy - rSize * 0.7f);
                    p.lineTo(cx + rSize * 0.2f, cy + rSize);
                    p.lineTo(cx - rSize * 0.1f, cy + rSize * 0.25f);
                    p.close();
                    canvas.drawPath(p, fallback);
                } else if (kind == 1) {
                    canvas.drawCircle(cx, cy, rSize * 0.65f, fallback);
                } else if (kind == 2) {
                    // Star sparkle motif
                    canvas.drawLine(cx - rSize * 0.7f, cy, cx + rSize * 0.7f, cy, fallback);
                    canvas.drawLine(cx, cy - rSize * 0.7f, cx, cy + rSize * 0.7f, fallback);
                } else {
                    canvas.drawRoundRect(new RectF(cx - rSize * 0.75f, cy - rSize * 0.55f, cx + rSize * 0.75f, cy + rSize * 0.55f),
                            6f * scale, 6f * scale, fallback);
                }
                canvas.restore();
            }
        }
    }

    private static void showFailure(Activity activity) {
        if (activity != null) {
            Toast.makeText(activity, "Не удалось применить обои", Toast.LENGTH_SHORT).show();
        }
    }
}
