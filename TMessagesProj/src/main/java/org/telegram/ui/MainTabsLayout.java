package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.lerp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewConfiguration;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.FloatPropertyCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import android.util.Log;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AnimatedLinearLayout;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;
import org.telegram.ui.Components.glass.GlassTabView;


import me.vkryl.android.animator.BoolAnimator;
import me.vkryl.android.animator.ListAnimator;

import com.th3nekit.finegram.core.configs.FinegramAppearanceConfig;
import java.util.HashMap;

@SuppressLint("ViewConstructor")

public class MainTabsLayout extends AnimatedLinearLayout implements ItemOptions.ScrimOccluder {

    @Override
    public void getScrimOcclusions(Utilities.Callback<Path> shapes) {
        if (getBackground() instanceof BlurredBackgroundDrawable) shapes.run(((BlurredBackgroundDrawable) getBackground()).getPath());
    }


    private final Theme.ResourcesProvider resourcesProvider;
    private Runnable onSwipeUpListener;
    private final Paint tswanBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tswanBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tswanGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tswanSpecularPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private android.graphics.LinearGradient tswanBorderShader;
    private android.graphics.LinearGradient tswanSpecularShader;
    private float tswanShaderWidth;
    private float tswanSpecularWidth;
    private int tswanShaderAccent, tswanShaderStroke, tswanSpecularColor;
    private final android.graphics.RectF tswanSpecularRect = new android.graphics.RectF();
    private final Paint tswanGarlandWirePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tswanGarlandGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tswanGarlandBulbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tswanGarlandPath = new Path();
    private final Path tswanGarlandBulbPath = new Path();
    private final android.graphics.RectF tswanGarlandRect = new android.graphics.RectF();
    private final android.graphics.RectF tswanPillRect = new android.graphics.RectF();

    private boolean tswanGarlandEnabled;
    private int tswanGarlandStyle;
    private int tswanGarlandDensity = 1;
    private int tswanGarlandBrightness = 65;
    private int tswanGarlandAnimMode = 1;
    private int[] tswanGarlandColors;
    private android.graphics.RadialGradient[] tswanGarlandGlows;
    private float tswanGarlandGlowRadius;
    private String tswanGarlandPaletteId;
    private int tswanGarlandAccent;
    private boolean tswanScreenInteractive = true;
    private boolean tswanGarlandTickScheduled = false;

    private final Runnable tswanAppearanceListener = () -> {
        refreshTswanGarlandState();
        if (isAttachedToWindow()) {
            invalidate();
        }
    };

    private final Runnable tswanGarlandTickRunnable = () -> {
        tswanGarlandTickScheduled = false;
        if (tswanGarlandEnabled
                && tswanGarlandAnimMode != 0
                && tswanScreenInteractive
                && !org.telegram.messenger.ApplicationLoader.mainInterfacePaused
                && isAttachedToWindow()
                && getWindowVisibility() == VISIBLE
                && isShown()
                && org.telegram.messenger.SharedConfig.animationsEnabled()
                && !org.telegram.messenger.LiteMode.isPowerSaverApplied()) {
            invalidate();
        }
    };

    public MainTabsLayout(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        tswanBorderPaint.setStyle(Paint.Style.STROKE);
        tswanBorderPaint.setStrokeWidth(AndroidUtilities.dpf2(1.1f));
        tswanGlowPaint.setStyle(Paint.Style.STROKE);
        tswanGlowPaint.setStrokeWidth(AndroidUtilities.dpf2(3.4f));
        tswanSpecularPaint.setStyle(Paint.Style.STROKE);
        tswanSpecularPaint.setStrokeWidth(AndroidUtilities.dpf2(1.05f));
        tswanGarlandWirePaint.setStyle(Paint.Style.STROKE);
        tswanGarlandWirePaint.setStrokeCap(Paint.Cap.ROUND);
        tswanGarlandWirePaint.setStrokeJoin(Paint.Join.ROUND);
        tswanGarlandWirePaint.setStrokeWidth(AndroidUtilities.dpf2(1.15f));
        com.th3nekit.finegram.tswan.TswanEffectsOverlay.buildClassicBulbPath(tswanGarlandBulbPath);
        tswanGarlandGlowRadius = AndroidUtilities.dpf2(com.th3nekit.finegram.tswan.TswanEffectsOverlay.GARLAND_GLOW_SHADER_RADIUS_DP);
        refreshTswanGarlandState();
    }

    private void cancelTswanGarlandTick() {
        if (tswanGarlandTickScheduled) {
            removeCallbacks(tswanGarlandTickRunnable);
            tswanGarlandTickScheduled = false;
        }
    }

    private void refreshTswanGarlandState() {
        try {
            tswanGarlandEnabled = com.th3nekit.finegram.tswan.TswanAppearanceConfig.getGarlandEnabled();
            tswanGarlandStyle = com.th3nekit.finegram.tswan.TswanEffectsOverlay.getGarlandStyle();
            tswanGarlandDensity = Math.max(0, Math.min(2, com.th3nekit.finegram.tswan.TswanAppearanceConfig.getGarlandDensity()));
            tswanGarlandBrightness = Math.max(25, Math.min(100, com.th3nekit.finegram.tswan.TswanAppearanceConfig.getGarlandGlowBrightness()));
            tswanGarlandAnimMode = Math.max(0, Math.min(2, com.th3nekit.finegram.tswan.TswanAppearanceConfig.getGarlandAnimationMode()));
            final String palId = com.th3nekit.finegram.tswan.TswanAppearanceConfig.getGarlandPaletteId();
            final int accent = com.th3nekit.finegram.tswan.TswanAppearanceConfig.resolvePalette(resourcesProvider).getAccent();
            final float desiredR = AndroidUtilities.dpf2(com.th3nekit.finegram.tswan.TswanEffectsOverlay.GARLAND_GLOW_SHADER_RADIUS_DP);
            final boolean needRebuild = tswanGarlandGlows == null
                    || tswanGarlandColors == null
                    || Math.abs(tswanGarlandGlowRadius - desiredR) > 0.5f
                    || !palId.equals(tswanGarlandPaletteId)
                    || ("theme_accent".equals(palId) && tswanGarlandAccent != accent);
            tswanGarlandPaletteId = palId;
            tswanGarlandAccent = accent;
            if (needRebuild) {
                tswanGarlandGlowRadius = desiredR;
                tswanGarlandColors = com.th3nekit.finegram.tswan.TswanAppearanceConfig.resolveGarlandColors(accent);
                tswanGarlandGlows = com.th3nekit.finegram.tswan.TswanEffectsOverlay.buildGarlandGlows(tswanGarlandColors, tswanGarlandGlowRadius);
            }
            if (!tswanGarlandEnabled || tswanGarlandAnimMode == 0) {
                cancelTswanGarlandTick();
            }
        } catch (Throwable ignored) {
            tswanGarlandEnabled = false;
            cancelTswanGarlandTick();
        }
    }

    public void setOnSwipeUpListener(@Nullable Runnable listener) {
        this.onSwipeUpListener = listener;
    }

    private static final float[] PASS_TEXT_SIZES_DP = {12f, 12f, 10f};
    private static final int[] PASS_PADDINGS_DP = {16, 8, 4};

    private int maxWidthPx;

    public void setMaxWidth(int maxWidthPx) {
        if (this.maxWidthPx != maxWidthPx) {
            this.maxWidthPx = maxWidthPx;
            requestLayout();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        final int height = MeasureSpec.getSize(heightMeasureSpec);
        final int tabHeight = height - getPaddingTop() - getPaddingBottom();
        final int tabWidth = dp(FinegramAppearanceConfig.INSTANCE.getShowMainTabsTitle() ? 24 : 12);

        if (maxWidthPx > 0 && width > maxWidthPx) {
            width = maxWidthPx;
        }

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int searchOffset = dp(DialogsActivity.MAIN_TABS_HEIGHT_WITH_MARGINS);
        int absoluteMaxLimit = screenWidth - searchOffset - dp(DialogsActivity.MAIN_TABS_MARGIN * 2);

        final int maxTotalWidthForTabs = Math.max(width, absoluteMaxLimit) - getPaddingLeft() - getPaddingRight();
        final int minTotalWidthForTabs = Math.min(dp(320) / 2, maxTotalWidthForTabs);

        int chosenPass = PASS_TEXT_SIZES_DP.length - 1;
        float lastMeasuredTextSize = -1;
        for (int pass = 0; pass < PASS_TEXT_SIZES_DP.length; pass++) {
            if (PASS_TEXT_SIZES_DP[pass] != lastMeasuredTextSize) {
                measureTabTexts(PASS_TEXT_SIZES_DP[pass]);
                lastMeasuredTextSize = PASS_TEXT_SIZES_DP[pass];
            }
            final int padding = dp(PASS_PADDINGS_DP[pass]);
            float total = 0;
            for (int a = 0, N = getChildCount(); a < N; a++) {
                if (!isViewVisible(getChildAt(a))) continue;
                final float withMargin = tabsTextWidth[a] + padding * 2;
                total += withMargin;
            }
            final boolean fits = total <= maxTotalWidthForTabs;
            if (fits || pass == PASS_TEXT_SIZES_DP.length - 1) {
                chosenPass = pass;
                break;
            }
        }

        applyPassTextSize(chosenPass);

        final int tabPadding = dp(PASS_PADDINGS_DP[chosenPass]);
        final int maxTabTextWidthIfEq = (maxTotalWidthForTabs / Math.max(1, visibleChildCount)) - tabPadding * 2;

        float totalWidth = 0;
        int totalWeight = 0;
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (!isViewVisible(child)) {
                tabsTextWidth[a] = tabsTextWidthWithMargin[a] = 0;
                tabsWeight[a] = 0;
                continue;
            }

            float baseTabWidth = tabWidth + dp(12) * 2;
            final float w = Math.max(tabsTextWidth[a], baseTabWidth);

            if (w > maxTabTextWidthIfEq) {
                tabsTextWidthWithMargin[a] = w + dp(13) * 2;
            } else {
                tabsTextWidthWithMargin[a] = w + dp(16) * 2;
            }

            tabsWeight[a] = 1;
            totalWidth += tabsTextWidthWithMargin[a];
            totalWeight += tabsWeight[a];
        }

        if (totalWeight == 0) {
            for (int a = 0, N = getChildCount(); a < N; a++) {
                tabsWeight[a] = isViewVisible(getChildAt(a)) ? 1 : 0;
            }
            totalWeight = visibleChildCount;
        }

        if (totalWidth > maxTotalWidthForTabs) {
            final float m = maxTotalWidthForTabs / totalWidth;
            for (int a = 0, N = getChildCount(); a < N; a++) {
                tabsTextWidthWithMargin[a] *= m;
            }
        } else if (totalWidth < minTotalWidthForTabs) {

            float targetWidth;

            if (visibleChildCount == 1) {
                targetWidth = totalWidth + tabWidth;
                targetWidth = Math.min(targetWidth, maxTotalWidthForTabs * 0.5f);
            } else {
                targetWidth = minTotalWidthForTabs;
            }

            final float growW = targetWidth - totalWidth;
            final float growP = growW / totalWeight;

            for (int a = 0, N = getChildCount(); a < N; a++) {
                tabsTextWidthWithMargin[a] += growP * tabsWeight[a];
            }
        }

        int l = 0;
        for (int a = 0, N = getChildCount(); a < N; a++) {
            if (!isViewVisible(getChildAt(a))) {
                continue;
            }

            tabsWidth[a] = Math.round(tabsTextWidthWithMargin[a]);
            tabsLeftPos[a] = l;
            l += tabsWidth[a];
        }
        setMeasuredDimension(l + getPaddingLeft() + getPaddingRight(), height);
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            child.measure(
                MeasureSpec.makeMeasureSpec(tabsWidth[a], MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(tabHeight, MeasureSpec.EXACTLY));
        }

        calculateTotalSizesAfterMeasure();
    }

    public interface Tab {
        float measureTextWidth();
        default float measureTextWidth(float textSizeDp) { return measureTextWidth(); }
        default void setTextSizeDp(float textSizeDp) {}
    }


    private float[] tabsTextWidth;
    private float[] tabsTextWidthWithMargin;
    private int[] tabsWeight;
    private int[] tabsWidth;

    private int[] tabsLeftPos;


    private int visibleChildCount;
    private int biggestTabTextWidth;

    private void measureTabTexts(float textSizeDp) {
        final int childCount = getChildCount();
        if (tabsTextWidth == null || tabsTextWidth.length < childCount) {
            tabsTextWidth = new float[childCount];
            tabsTextWidthWithMargin = new float[childCount];
            tabsWeight = new int[childCount];
            tabsLeftPos = new int[childCount];
            tabsWidth = new int[childCount];
        }

        float maxTabWidthF = 0;
        int index = 0;

        for (int a = 0; a < childCount; a++) {
            final View child = getChildAt(a);
            if (!isViewVisible(child)) {
                tabsTextWidth[a] = -1;
                continue;
            }

            final float tabWidth;
            if (child instanceof MainTabsLayout.Tab) {
                tabWidth = ((MainTabsLayout.Tab) child).measureTextWidth(textSizeDp);
            } else {
                tabWidth = 0;
            }

            tabsTextWidth[a] = tabWidth;
            maxTabWidthF = Math.max(maxTabWidthF, tabWidth);
            index++;
        }

        biggestTabTextWidth = (int) Math.ceil(maxTabWidthF);
        visibleChildCount = index;
    }

    private void applyPassTextSize(int pass) {
        final float textSizeDp = PASS_TEXT_SIZES_DP[pass];
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (child instanceof MainTabsLayout.Tab) {
                ((MainTabsLayout.Tab) child).setTextSizeDp(textSizeDp);
            }
        }
    }

    @Override
    protected void setChildVisibilityFactor(View view, float factor) {
        final float s = lerp(0.7f, 1f, factor);
        view.setAlpha(factor);
        view.setScaleX(s);
        view.setScaleY(s);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        checkVisualWidth();
    }

    @Override
    protected void onItemsChanged() {
        super.onItemsChanged();
        checkVisualWidth();
    }

    private void checkVisualWidth() {
        for (int a = 0, N = getEntriesCount(); a < N; a++) {
            final ListAnimator.Entry<Holder> entry = getEntry(a);
            final float width = entry.getRectF().width();
            ((GlassTabView) entry.item.view).setVisualWidth(width);
        }
    }


    public void setTabSelected(View tab, boolean animated) {
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (child instanceof GlassTabView) {
                ((GlassTabView) child).setSelected(child == tab, animated);
            }
        }
    }

    private View findSelectedTab() {
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (child.getVisibility() != View.VISIBLE) {
                continue;
            }

            if (child instanceof GlassTabView) {
                if (((GlassTabView) child).isTabSelected()) {
                    return child;
                }
            }
        }
        return null;
    }

    private final Runnable restoreDrawSelector = () -> setSkipDrawSelector(false);

    private boolean drawCustomSelector;
    private void setSkipDrawSelector(boolean skipDrawSelector) {
        drawCustomSelector = skipDrawSelector;
        if (drawCustomSelector) {
            selectorPaint.setColor(Theme.multAlpha(Theme.getColor(Theme.key_glass_tabSelected, resourcesProvider), 0.09f));
        }
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (child.getVisibility() != View.VISIBLE) {
                continue;
            }

            if (child instanceof GlassTabView) {
                ((GlassTabView) child).setSkipDrawSelector(skipDrawSelector);
            }
        }
        invalidate();
    }


    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        final com.th3nekit.finegram.tswan.TswanAppearanceConfig.Palette tswanPalette =
                com.th3nekit.finegram.tswan.TswanAppearanceConfig.resolvePalette(resourcesProvider);
        tswanPillRect.set(dp(6), dp(5), getWidth() - dp(6), getHeight() - dp(5));
        final float pillRadius = tswanPillRect.height() / 2f;
        final boolean neonGlow = com.th3nekit.finegram.tswan.TswanAppearanceConfig.getNeonGlowEnabled();
        final boolean glassSpecular = com.th3nekit.finegram.tswan.TswanAppearanceConfig.getGlassSpecularEnabled();
        if (neonGlow) {
            tswanGlowPaint.setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(tswanPalette.getAccent(), 38));
            canvas.drawRoundRect(tswanPillRect, pillRadius, pillRadius, tswanGlowPaint);
        }
        tswanBgPaint.setColor(tswanPalette.getBottomPillBg());
        canvas.drawRoundRect(tswanPillRect, pillRadius, pillRadius, tswanBgPaint);

        if (drawCustomSelector) {
            final float x = animatedLongSelectedViewCenterX + animatedLongSelectedViewOffsetX;
            final float sWidth = getInterpolatedWidthByX(x, this);
            final float sHeight = getHeight() - getPaddingTop() - getPaddingBottom();

            selectorPaint.setColor(tswanPalette.getBottomActiveChip());
            canvas.drawRoundRect(
                    x - sWidth / 2f, (getHeight() - sHeight) / 2f,
                    x + sWidth / 2f, (getHeight() + sHeight) / 2f,
                    sHeight / 2f, sHeight / 2f, selectorPaint);
        }

        super.dispatchDraw(canvas);

        if (glassSpecular && tswanPillRect.width() > 0f) {
            final int specColor = androidx.core.graphics.ColorUtils.setAlphaComponent(
                    androidx.core.graphics.ColorUtils.blendARGB(android.graphics.Color.WHITE, tswanPalette.getAccent(), 0.20f),
                    Theme.isCurrentThemeDark() ? 68 : 140
            );
            if (tswanSpecularShader == null || Math.abs(tswanSpecularWidth - tswanPillRect.width()) > 0.5f || tswanSpecularColor != specColor) {
                tswanSpecularWidth = tswanPillRect.width();
                tswanSpecularColor = specColor;
                tswanSpecularShader = new android.graphics.LinearGradient(
                        tswanPillRect.left, 0f, tswanPillRect.right, 0f,
                        new int[]{android.graphics.Color.TRANSPARENT, specColor, android.graphics.Color.TRANSPARENT},
                        new float[]{0.08f, 0.50f, 0.92f},
                        android.graphics.Shader.TileMode.CLAMP
                );
            }
            tswanSpecularPaint.setShader(tswanSpecularShader);
            final float inset = AndroidUtilities.dpf2(1.1f);
            tswanSpecularRect.set(tswanPillRect.left + inset, tswanPillRect.top + inset, tswanPillRect.right - inset, tswanPillRect.bottom - inset);
            canvas.drawRoundRect(tswanSpecularRect, Math.max(2f, pillRadius - inset), Math.max(2f, pillRadius - inset), tswanSpecularPaint);
        }

        if (neonGlow && tswanPillRect.width() > 0f) {
            final int acc = tswanPalette.getAccent();
            final int stroke = tswanPalette.getBottomPillStroke();
            if (tswanBorderShader == null || Math.abs(tswanShaderWidth - tswanPillRect.width()) > 0.5f
                    || tswanShaderAccent != acc || tswanShaderStroke != stroke) {
                tswanShaderWidth = tswanPillRect.width();
                tswanShaderAccent = acc;
                tswanShaderStroke = stroke;
                tswanBorderShader = new android.graphics.LinearGradient(
                        tswanPillRect.left, tswanPillRect.top, tswanPillRect.right, tswanPillRect.bottom,
                        new int[]{
                                androidx.core.graphics.ColorUtils.setAlphaComponent(acc, 180),
                                stroke,
                                androidx.core.graphics.ColorUtils.setAlphaComponent(acc, 145)
                        },
                        new float[]{0f, 0.5f, 1f},
                        android.graphics.Shader.TileMode.CLAMP
                );
            }
            tswanBorderPaint.setShader(tswanBorderShader);
        } else {
            tswanBorderPaint.setShader(null);
            tswanBorderPaint.setColor(tswanPalette.getBottomPillStroke());
        }
        canvas.drawRoundRect(tswanPillRect, pillRadius, pillRadius, tswanBorderPaint);
        tswanBorderPaint.setShader(null);

        if (tswanGarlandEnabled) {
            final float cornerInset = Math.max(dp(18), pillRadius * 0.80f);
            final float garlandLeft = tswanPillRect.left + cornerInset;
            final float garlandRight = tswanPillRect.right - cornerInset;
            final boolean animate = tswanGarlandAnimMode != 0
                    && tswanScreenInteractive
                    && !org.telegram.messenger.ApplicationLoader.mainInterfacePaused
                    && isAttachedToWindow()
                    && getWindowVisibility() == VISIBLE
                    && isShown()
                    && org.telegram.messenger.SharedConfig.animationsEnabled()
                    && !org.telegram.messenger.LiteMode.isPowerSaverApplied();
            if (garlandRight - garlandLeft >= dp(52)) {
                final int bulbsPerSpan = tswanGarlandDensity == 0 ? 3 : (tswanGarlandDensity == 2 ? 5 : 4);
                final float bulbScale = tswanGarlandStyle == com.th3nekit.finegram.tswan.TswanEffectsOverlay.GARLAND_STYLE_CLASSIC_BULBS
                        ? 0.66f
                        : 0.72f;
                com.th3nekit.finegram.tswan.TswanEffectsOverlay.drawGarlandStripUnified(
                        canvas,
                        garlandLeft,
                        garlandRight,
                        tswanPillRect.top + AndroidUtilities.dpf2(0.75f),
                        SystemClock.uptimeMillis(),
                        tswanGarlandWirePaint,
                        tswanGarlandGlowPaint,
                        tswanGarlandBulbPaint,
                        tswanGarlandPath,
                        tswanGarlandBulbPath,
                        tswanGarlandRect,
                        tswanGarlandGlows,
                        tswanGarlandGlowRadius,
                        tswanGarlandColors,
                        tswanGarlandStyle,
                        tswanGarlandDensity,
                        tswanGarlandBrightness / 100f,
                        animate ? tswanGarlandAnimMode : 0,
                        AndroidUtilities.dpf2(2.7f),
                        bulbScale,
                        68,
                        bulbsPerSpan,
                        1,
                        0.65f,
                        0f,
                        null,
                        null,
                        null,
                        null
                );
            }
            if (animate) {
                if (!tswanGarlandTickScheduled) {
                    tswanGarlandTickScheduled = true;
                    postOnAnimationDelayed(tswanGarlandTickRunnable, 32);
                }
            } else {
                cancelTswanGarlandTick();
            }
        } else {
            cancelTswanGarlandTick();
        }
    }


    final Paint selectorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final SpringAnimation scaleX = new SpringAnimation(this, DynamicAnimation.SCALE_X, 1f);
    final SpringAnimation scaleY = new SpringAnimation(this, DynamicAnimation.SCALE_Y, 1f);

    final SpringAnimation selectedTabPositionOffsetX = new SpringAnimation(this, new FloatPropertyCompat<MainTabsLayout>("selectedTabPositionOffsetX") {
        @Override
        public float getValue(MainTabsLayout object) {
            return object.animatedLongSelectedViewOffsetX;
        }

        @Override
        public void setValue(MainTabsLayout object, float value) {
            object.animatedLongSelectedViewOffsetX = value;
            object.invalidate();
        }
    });
    final SpringAnimation selectedTabPositionX = new SpringAnimation(this, new FloatPropertyCompat<MainTabsLayout>("selectedTabPositionX") {
        @Override
        public float getValue(MainTabsLayout object) {
            return object.animatedLongSelectedViewCenterX;
        }

        @Override
        public void setValue(MainTabsLayout object, float value) {
            object.animatedLongSelectedViewCenterX = value;
            object.invalidate();
        }
    });

    {
        selectedTabPositionOffsetX.setSpring(new SpringForce(1)
            .setStiffness(SpringForce.STIFFNESS_MEDIUM)
            .setDampingRatio(SpringForce.DAMPING_RATIO_LOW_BOUNCY));
        scaleX.setSpring(new SpringForce(1f)
            .setStiffness(250)
            .setDampingRatio(0.25f));
        scaleY.setSpring(new SpringForce(1f)
            .setStiffness(250)
            .setDampingRatio(0.25f));
        selectedTabPositionX.setSpring(new SpringForce(1f)
            .setStiffness(SpringForce.STIFFNESS_MEDIUM)
            .setDampingRatio(SpringForce.DAMPING_RATIO_LOW_BOUNCY));
    }

    private float animatedLongSelectedViewCenterX;
    private float animatedLongSelectedViewOffsetX;

    private boolean isInLongPress;
    private View lastLongSelectedView;


    public static View findChildUnder(ViewGroup parent, float x, float y) {
        for (int i = parent.getChildCount() - 1; i >= 0; i--) {
            View child = parent.getChildAt(i);

            if (child.getVisibility() != View.VISIBLE || !child.isEnabled()) continue;

            if (x >= child.getLeft() && x <= child.getRight()
                    && y >= child.getTop() && y <= child.getBottom()) {
                return child;
            }
        }
        return null;
    }

    private void checkLongMove(float x_, float y, boolean start, boolean end) {
        final float x = clampXToChildrenCenters(x_, this);
        final View found = findNearestVisibleChildByX(x, this);
        if (start) {
            selectedTabPositionOffsetX.cancel();
            animatedLongSelectedViewOffsetX = 0;
            View selected = findSelectedTab();
            if (selected != null) {
                animatedLongSelectedViewCenterX = selected.getX() + selected.getWidth() / 2f;
                animatedLongSelectedViewOffsetX = animatedLongSelectedViewCenterX - x;
                selectedTabPositionOffsetX.animateToFinalPosition(0);
            }
            selectedTabPositionX.cancel();
        }

        if (!end) {
            animatedLongSelectedViewCenterX = x;
            invalidate();
        }

        if (found != null) {
            lastLongSelectedView = found;
        }
    }

    public void addTabToIgnoreClick(View v) {
    }

    private final BoolAnimator animatorIsScaled = new BoolAnimator(0, (a, factor, c, g) -> {
        setScaleX(lerp(1, 1.019f, factor));
        setScaleY(lerp(1, 1.019f, factor));
    }, CubicBezierInterpolator.EASE_OUT_QUINT, 380);

    private float touchDownX;
    private float touchDownY;
    private int activePointerId = MotionEvent.INVALID_POINTER_ID;
    private boolean dragCandidate;
    private boolean dragMoved;
    private boolean consumeUntilUp;
    private long touchDownTime;
    private float holdX;
    private float holdY;
    private final HashMap<View, View.OnLongClickListener> tabLongActions = new HashMap<>();
    private final Runnable openHeldMenu = () -> {
        View tab = lastLongSelectedView;
        View.OnLongClickListener action = tabLongActions.get(tab);
        if (!isInLongPress || action == null || tab.getParent() != this || tab.getVisibility() != View.VISIBLE || !tab.isEnabled()) return;
        finishDrag(holdX, holdY, true);
        consumeUntilUp = true;
        action.onLongClick(tab);
    };

    public void setTabLongClickListener(View tab, View.OnLongClickListener action) {
        if (action == null) tabLongActions.remove(tab);
        else tabLongActions.put(tab, action);
        tab.setOnLongClickListener(v -> {
            if (!isEnabled() || v.getParent() != this || !v.isEnabled()) return false;
            if (!dragCandidate) return action != null && action.onLongClick(v);
            startDrag(touchDownX, touchDownY);
            scheduleHeldMenu(touchDownX, touchDownY, Math.max(1, 1000 - (SystemClock.uptimeMillis() - touchDownTime)));
            return true;
        });
    }

    private void scheduleHeldMenu(float x, float y, long delay) {
        AndroidUtilities.cancelRunOnUIThread(openHeldMenu);
        holdX = x;
        holdY = y;
        if (tabLongActions.containsKey(lastLongSelectedView)) AndroidUtilities.runOnUIThread(openHeldMenu, delay);
    }

    @Override
    public void onViewRemoved(View child) {
        tabLongActions.remove(child);
        if (dragCandidate || isInLongPress || consumeUntilUp || drawCustomSelector) cancelTabGesture();
        child.cancelLongPress();
        child.setPressed(false);
        super.onViewRemoved(child);
    }

    @Override
    public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        if (isInLongPress || consumeUntilUp) {
            super.requestDisallowInterceptTouchEvent(false);
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        } else {
            super.requestDisallowInterceptTouchEvent(disallowIntercept);
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) cancelTabGesture();
        if (!isEnabled()) return true;
        if (isInLongPress || consumeUntilUp) {
            onTouchEvent(event);
            return true;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                activePointerId = event.getPointerId(0);
                touchDownX = event.getX(0);
                touchDownY = event.getY(0);
                touchDownTime = SystemClock.uptimeMillis();
                dragCandidate = findChildUnder(this, touchDownX, touchDownY) != null;
                dragMoved = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (dragCandidate && event.getPointerCount() == 1) {
                    int pointerIndex = event.findPointerIndex(activePointerId);
                    if (pointerIndex < 0) {
                        cancelTabGesture();
                        return true;
                    }
                    float x = event.getX(pointerIndex);
                    float y = event.getY(pointerIndex);
                    float rawDy = y - touchDownY;
                    float dx = Math.abs(x - touchDownX);
                    float dy = Math.abs(rawDy);
                    int slop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
                    if (rawDy < -dp(24) && dy > dx * 1.15f && onSwipeUpListener != null) {
                        dragCandidate = false;
                        consumeUntilUp = true;
                        for (int i = 0; i < getChildCount(); i++) getChildAt(i).cancelLongPress();
                        performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                        onSwipeUpListener.run();
                        return true;
                    }
                    if (dx > slop && dx > dy) {
                        dragMoved = true;
                        startDrag(x, y);
                        return true;
                    }
                    if (dy > slop) {
                        dragCandidate = false;
                        for (int i = 0; i < getChildCount(); i++) getChildAt(i).cancelLongPress();
                    }
                }
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                if (dragCandidate || isInLongPress) {
                    cancelGestureForMultitouch(event);
                    return true;
                }
                break;
            case MotionEvent.ACTION_POINTER_UP:
                if (dragCandidate || isInLongPress) {
                    cancelGestureForMultitouch(event);
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                dragCandidate = false;
                break;
        }
        return isInLongPress || super.onInterceptTouchEvent(event);
    }

    private void cancelGestureForMultitouch(MotionEvent event) {
        int pointerIndex = activePointerId == MotionEvent.INVALID_POINTER_ID
                ? -1 : event.findPointerIndex(activePointerId);
        if (pointerIndex < 0) {
            pointerIndex = Math.min(event.getActionIndex(), event.getPointerCount() - 1);
        }
        float x = pointerIndex >= 0 ? event.getX(pointerIndex) : touchDownX;
        float y = pointerIndex >= 0 ? event.getY(pointerIndex) : touchDownY;
        if (isInLongPress) {
            finishDrag(x, y, true);
        } else {
            dragCandidate = false;
            dragMoved = false;
            AndroidUtilities.cancelRunOnUIThread(openHeldMenu);
            activePointerId = MotionEvent.INVALID_POINTER_ID;
        }
        consumeUntilUp = true;
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).cancelLongPress();
        }
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
    }

    private void startDrag(float x, float y) {
        isInLongPress = true;
        lastLongSelectedView = null;
        checkPivot(this, x, y);
        AndroidUtilities.cancelRunOnUIThread(restoreDrawSelector);
        setSkipDrawSelector(true);
        checkLongMove(x, y, true, false);
        scheduleHeldMenu(x, y, 1000);
        animatorIsScaled.setValue(true, true);
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        invalidate();
    }

    private void finishDrag(float x, float y, boolean cancelled) {
        checkPivot(this, x, y);
        checkLongMove(x, y, false, true);
        View target = lastLongSelectedView;
        final boolean moved = dragMoved;
        AndroidUtilities.cancelRunOnUIThread(openHeldMenu);
        isInLongPress = false;
        dragCandidate = false;
        dragMoved = false;
        lastLongSelectedView = null;
        if (!cancelled && moved && target != null && target != findSelectedTab()
                && target.getParent() == this && target.getVisibility() == View.VISIBLE && target.isEnabled()) {
            target.performClick();
        }
        selectedTabPositionX.cancel();
        selectedTabPositionOffsetX.cancel();
        animatedLongSelectedViewOffsetX = 0;
        View selected = findSelectedTab();
        activePointerId = MotionEvent.INVALID_POINTER_ID;
        if (drawCustomSelector && selected != null) {
            selectedTabPositionX.animateToFinalPosition(selected.getX() + selected.getWidth() / 2f);
            AndroidUtilities.cancelRunOnUIThread(restoreDrawSelector);
            AndroidUtilities.runOnUIThread(restoreDrawSelector, cancelled ? 300 : 380);
        } else {
            AndroidUtilities.cancelRunOnUIThread(restoreDrawSelector);
            setSkipDrawSelector(false);
        }
        animatorIsScaled.setValue(false, true);
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return true;
        if (consumeUntilUp) {
            if (event.getActionMasked() == MotionEvent.ACTION_UP || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                consumeUntilUp = false;
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
            }
            return true;
        }
        if (!isInLongPress) return super.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                int pointerIndex = event.findPointerIndex(activePointerId);
                if (pointerIndex < 0) {
                    finishDrag(touchDownX, touchDownY, true);
                    consumeUntilUp = true;
                    break;
                }
                float x = event.getX(pointerIndex);
                float y = event.getY(pointerIndex);
                float dx = Math.abs(x - touchDownX);
                float dy = Math.abs(y - touchDownY);
                int slop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
                if (dy > slop && dy > dx) {
                    finishDrag(x, y, true);
                    consumeUntilUp = true;
                    break;
                }
                if (dx > slop) dragMoved = true;
                View previousTarget = lastLongSelectedView;
                checkPivot(this, x, y);
                checkLongMove(x, y, false, false);
                if (previousTarget != lastLongSelectedView || Math.abs(x - holdX) > slop || Math.abs(y - holdY) > slop) {
                    scheduleHeldMenu(x, y, 1000);
                }
                break;
            case MotionEvent.ACTION_UP: {
                int upIndex = activePointerId == MotionEvent.INVALID_POINTER_ID ? event.getActionIndex() : event.findPointerIndex(activePointerId);
                if (upIndex < 0) upIndex = event.getActionIndex();
                finishDrag(event.getX(upIndex), event.getY(upIndex), false);
                consumeUntilUp = false;
                break;
            }
            case MotionEvent.ACTION_CANCEL: {
                float cancelX = event.getPointerCount() > 0 ? event.getX(0) : touchDownX;
                float cancelY = event.getPointerCount() > 0 ? event.getY(0) : touchDownY;
                finishDrag(cancelX, cancelY, true);
                consumeUntilUp = false;
                break;
            }
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_POINTER_UP:
                cancelGestureForMultitouch(event);
                break;
        }
        return true;
    }

    @Override
    public void setScaleY(float scaleY) {
        super.setScaleY(scaleY);
        checkLayerType();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        tswanScreenInteractive = com.th3nekit.finegram.tswan.TswanEffectsOverlay.isScreenInteractiveSafe(getContext());
        com.th3nekit.finegram.tswan.TswanAppearanceConfig.addListener(tswanAppearanceListener);
        refreshTswanGarlandState();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelTswanGarlandTick();
        com.th3nekit.finegram.tswan.TswanAppearanceConfig.removeListener(tswanAppearanceListener);
        cancelTabGesture();
        super.onDetachedFromWindow();
    }

    @Override
    public void onScreenStateChanged(int screenState) {
        super.onScreenStateChanged(screenState);
        tswanScreenInteractive = (screenState == SCREEN_STATE_ON);
        if (!tswanScreenInteractive) {
            cancelTswanGarlandTick();
        } else if (tswanGarlandEnabled && tswanGarlandAnimMode != 0 && getWindowVisibility() == VISIBLE) {
            invalidate();
        }
    }

    @Override
    protected void onVisibilityChanged(@NonNull View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility != VISIBLE) {
            cancelTswanGarlandTick();
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) {
            tswanScreenInteractive = com.th3nekit.finegram.tswan.TswanEffectsOverlay.isScreenInteractiveSafe(getContext());
            if (tswanGarlandEnabled && tswanGarlandAnimMode != 0) {
                invalidate();
            }
        } else {
            cancelTswanGarlandTick();
        }
    }

    public void cancelTabGesture() {
        AndroidUtilities.cancelRunOnUIThread(restoreDrawSelector);
        AndroidUtilities.cancelRunOnUIThread(openHeldMenu);
        selectedTabPositionX.cancel();
        selectedTabPositionOffsetX.cancel();
        animatedLongSelectedViewOffsetX = 0;
        isInLongPress = false;
        dragCandidate = false;
        dragMoved = false;
        lastLongSelectedView = null;
        consumeUntilUp = false;
        activePointerId = MotionEvent.INVALID_POINTER_ID;
        setSkipDrawSelector(false);
        animatorIsScaled.setValue(false, false);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).cancelLongPress();
            getChildAt(i).setPressed(false);
        }
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
    }

    @Override
    public void setScaleX(float scaleX) {
        super.setScaleX(scaleX);
        checkLayerType();
    }

    private void checkLayerType() {
        final int layerType = Math.abs(getScaleX() - 1f) < 0.0001f && Math.abs(getScaleY() - 1f) < 0.0001f ?
            View.LAYER_TYPE_NONE : View.LAYER_TYPE_HARDWARE;

        if (getLayerType() != layerType) {
            setLayerType(layerType, null);
            invalidate();
        }
    }


    private void checkPivot(View view, float x, float y) {
        float w = view.getWidth();
        float h = view.getHeight();

        if (w <= 0f || h <= 0f) {
            return;
        }

        float cx = w * 0.5f;
        float cy = h * 0.5f;

        float dx = x - cx;
        float dy = y - cy;

        float halfW = w * 0.5f;
        float halfH = h * 0.5f;

        float nx = dx / halfW;
        float ny = dy / halfH;

        float r = (float) Math.sqrt(nx * nx + ny * ny);

        float pivotX;
        float pivotY;

        if (r > 1e-4f) {
            float mappedR = 1.5f * r / (r + 0.5f);

            float scale = mappedR / r;
            pivotX = cx + dx * scale;
            pivotY = cy + dy * scale;
        } else {
            pivotX = cx;
            pivotY = cy;
        }

        pivotX = lerp(cx, pivotX, 1f);
        pivotY = lerp(cy, pivotY, 3f);

        view.setPivotX(pivotX);
        view.setPivotY(pivotY);
    }

    private static float clampXToChildrenCenters(float x, ViewGroup parent) {
        if (parent == null || parent.getChildCount() == 0) {
            return x;
        }

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        boolean found = false;

        for (int i = 0; i < parent.getChildCount(); i++) {
            View view = parent.getChildAt(i);
            if (view == null || view.getVisibility() != View.VISIBLE || !view.isEnabled()) {
                continue;
            }

            float centerX = view.getX() + view.getWidth() * 0.5f;

            if (centerX < min) min = centerX;
            if (centerX > max) max = centerX;

            found = true;
        }

        if (!found) {
            return x;
        }

        if (x < min) return min;
        if (x > max) return max;
        return x;
    }

    @Nullable
    private static View findNearestVisibleChildByX(float x, ViewGroup parent) {
        if (parent == null || parent.getChildCount() == 0) {
            return null;
        }

        View nearest = null;
        float nearestDistance = Float.MAX_VALUE;

        for (int i = 0; i < parent.getChildCount(); i++) {
            View view = parent.getChildAt(i);
            if (view == null || view.getVisibility() != View.VISIBLE || !view.isEnabled()) {
                continue;
            }

            float centerX = view.getX() + view.getWidth() * 0.5f;
            float distance = Math.abs(centerX - x);

            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = view;
            }
        }

        return nearest;
    }

    private static float getInterpolatedWidthByX(float x, ViewGroup parent) {
        if (parent == null || parent.getChildCount() == 0) {
            return 0f;
        }

        View left = null;
        View right = null;

        for (int i = 0; i < parent.getChildCount(); i++) {
            View view = parent.getChildAt(i);
            if (view == null || view.getVisibility() != View.VISIBLE) {
                continue;
            }

            float centerX = view.getX() + view.getWidth() * 0.5f;

            if (centerX <= x && (left == null || centerX > getCenterX(left))) {
                left = view;
            }

            if (centerX >= x && (right == null || centerX < getCenterX(right))) {
                right = view;
            }
        }

        if (left == null && right == null) {
            return 0f;
        }

        if (left == null) {
            return right.getWidth();
        }

        if (right == null) {
            return left.getWidth();
        }

        float leftX = getCenterX(left);
        float rightX = getCenterX(right);

        if (left == right || leftX == rightX) {
            return left.getWidth();
        }

        float ratio = (x - leftX) / (rightX - leftX);
        return lerp(left.getWidth(), right.getWidth(), ratio);
    }

    private static float getCenterX(View v) {
        return v.getX() + v.getWidth() * 0.5f;
    }
}
