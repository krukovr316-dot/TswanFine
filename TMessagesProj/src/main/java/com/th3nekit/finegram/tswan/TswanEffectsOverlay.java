package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.PowerManager;

import androidx.core.content.ContextCompat;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.LaunchActivity;

import java.util.Random;

public class TswanEffectsOverlay extends View {

    private static final int SNOW_COUNT = 46;
    private static final int SPARK_COUNT = 38;
    private static final int FESTIVE_COUNT = 40;

    private static final int[] GARLAND_COLORS = {
            0xFFFF4D6D, 0xFFFFC857, 0xFF2EE59D, 0xFF4CC9F0, 0xFFB5179E
    };

    private static final int[] CONFETTI_COLORS = {
            0xFFFF4D6D, 0xFFFFC857, 0xFF2EE59D, 0xFF4CC9F0, 0xFFA855F7, 0xFFFB7185
    };

    private static final int[] TREE_LIGHT_COLORS = {
            0xFFFF4D6D, 0xFFFFD166, 0xFF38BDF8, 0xFFA855F7, 0xFF34D399, 0xFFFF7EB6
    };

    private static final class Flake {
        float x, y, r, vy, phase, drift;
        int alpha;
    }

    private static final class Spark {
        float x, y, r, vy, vx, phase;
        int alpha;
        boolean warm;
    }

    private static final class FestiveParticle {
        float x, y, vx, vy, size, angle, spin, phase;
        int colorIdx;
        int alpha;
    }

    private Flake[] flakes;
    private Spark[] sparks;
    private FestiveParticle[] festive;

    private final Paint snowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wirePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bulbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint auroraPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint sparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frostPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint frostStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint festivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private Path wirePath;
    private final Path auroraPath = new Path();
    private RadialGradient[] bulbGlows;
    private RadialGradient[] cornerFrostGlows;
    private LinearGradient auroraShader1;
    private LinearGradient auroraShader2;
    private int auroraCachedW;
    private int auroraCachedAccent;
    private int frostCachedW;
    private int frostCachedH;

    private final Random random = new Random(0x5453574E);

    private int lastW;
    private int lastH;
    private long lastFrameMs;

    private boolean snowEnabled;
    private boolean garlandEnabled;
    private boolean auroraEnabled;
    private boolean neonSparksEnabled;
    private boolean frostCrystalsEnabled;
    private int festiveStyle;
    private float intensityScale = 0.7f;
    private int cachedAccentColor = 0xFF3B82F6;
    private boolean appPaused = false;
    private long runningTime;
    private final BroadcastReceiver power = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            TswanPerformance.applyWindow(AndroidUtilities.findActivity(getContext()));
            lastFrameMs = 0;
            invalidate();
        }
    };

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ContextCompat.registerReceiver(getContext(), power, new IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override protected void onDetachedFromWindow() {
        getContext().unregisterReceiver(power);
        lastFrameMs = 0;
        super.onDetachedFromWindow();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        lastFrameMs = 0;
        if (focused && isAnyActive()) invalidate();
    }

    // Only decorate the visible main surfaces. A sheet or a secondary fragment suspends the loop.
    private boolean canDrawEffects() {
        BaseFragment top = LaunchActivity.getLastFragment();
        return top != null && !top.isPaused() && (top instanceof org.telegram.ui.MainTabsActivity
                || top instanceof org.telegram.ui.DialogsActivity || top instanceof org.telegram.ui.ChatActivity
                || top instanceof org.telegram.ui.ProfileActivity || top instanceof TswanFineSettingsHubActivity);
    }

    public TswanEffectsOverlay(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setFocusableInTouchMode(false);
        setWillNotDraw(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        wirePaint.setStyle(Paint.Style.STROKE);
        wirePaint.setStrokeCap(Paint.Cap.ROUND);
        wirePaint.setStrokeWidth(AndroidUtilities.dpf2(1.25f));

        frostStrokePaint.setStyle(Paint.Style.STROKE);
        frostStrokePaint.setStrokeCap(Paint.Cap.ROUND);

        refreshState();
    }

    public void setPaused(boolean paused) {
        if (this.appPaused == paused) {
            return;
        }
        this.appPaused = paused;
        lastFrameMs = 0L;
        if (!paused && isAnyActive() && isAttachedToWindow() && getWindowVisibility() == VISIBLE) {
            postInvalidateOnAnimation();
        }
    }

    private boolean isAnyActive() {
        return snowEnabled || garlandEnabled || auroraEnabled || neonSparksEnabled || frostCrystalsEnabled || festiveStyle != 0;
    }

    public void refreshState() {
        snowEnabled = TswanAppearanceConfig.getFallingSnowEnabled();
        garlandEnabled = TswanAppearanceConfig.getGarlandEnabled();
        auroraEnabled = TswanAppearanceConfig.getAuroraEffectEnabled();
        neonSparksEnabled = TswanAppearanceConfig.getNeonSparksEnabled();
        frostCrystalsEnabled = TswanAppearanceConfig.getFrostCrystalsEnabled();
        festiveStyle = TswanAppearanceConfig.getFestiveParticlesStyle();
        intensityScale = Math.max(0.15f, Math.min(1f, TswanAppearanceConfig.getEffectsIntensity() / 100f));
        cachedAccentColor = TswanAppearanceConfig.resolvePalette(null).getAccent();

        final boolean enabled = isAnyActive();
        if (snowEnabled) ensureSnowInitialized();
        if (garlandEnabled) ensureGarlandInitialized();
        if (neonSparksEnabled) ensureSparksInitialized();
        if (festiveStyle != 0) ensureFestiveInitialized();
        prepareShaders(lastW, lastH);
        setVisibility(enabled ? VISIBLE : GONE);
        lastFrameMs = 0L;
        if (enabled && !appPaused && isAttachedToWindow() && getWindowVisibility() == VISIBLE) {
            postInvalidateOnAnimation();
        }
    }

    private void ensureSnowInitialized() {
        if (flakes == null) {
            flakes = new Flake[SNOW_COUNT];
            for (int i = 0; i < SNOW_COUNT; i++) {
                flakes[i] = new Flake();
            }
            if (lastW > 0 && lastH > 0) seedFlakes(lastW, lastH);
        }
    }

    private void ensureGarlandInitialized() {
        if (wirePath == null) {
            wirePath = new Path();
        }
        if (bulbGlows == null) {
            bulbGlows = new RadialGradient[GARLAND_COLORS.length];
            final float glowR = AndroidUtilities.dpf2(10f);
            for (int i = 0; i < GARLAND_COLORS.length; i++) {
                bulbGlows[i] = new RadialGradient(
                        0f, 0f, glowR,
                        new int[]{
                                ColorUtils.setAlphaComponent(GARLAND_COLORS[i], 150),
                                ColorUtils.setAlphaComponent(GARLAND_COLORS[i], 0)
                        },
                        null, Shader.TileMode.CLAMP
                );
            }
        }
    }

    private void ensureSparksInitialized() {
        if (sparks == null) {
            sparks = new Spark[SPARK_COUNT];
            for (int i = 0; i < SPARK_COUNT; i++) {
                sparks[i] = new Spark();
            }
            if (lastW > 0 && lastH > 0) seedSparks(lastW, lastH);
        }
    }

    private void ensureFestiveInitialized() {
        if (festive == null) {
            festive = new FestiveParticle[FESTIVE_COUNT];
            for (int i = 0; i < FESTIVE_COUNT; i++) {
                festive[i] = new FestiveParticle();
            }
            if (lastW > 0 && lastH > 0) seedFestive(lastW, lastH);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        lastW = w;
        lastH = h;
        prepareShaders(w, h);
        if (snowEnabled) seedFlakes(w, h);
        if (neonSparksEnabled) seedSparks(w, h);
        if (festiveStyle != 0) seedFestive(w, h);
    }

    private void seedFlakes(int w, int h) {
        if (flakes == null) return;
        for (int i = 0; i < SNOW_COUNT; i++) {
            Flake f = flakes[i];
            f.x = random.nextFloat() * w;
            f.y = random.nextFloat() * h;
            f.r = AndroidUtilities.dpf2(1.4f + random.nextFloat() * 2.5f);
            f.vy = AndroidUtilities.dpf2(26f + random.nextFloat() * 44f);
            f.phase = random.nextFloat() * 6.283f;
            f.drift = AndroidUtilities.dpf2(8f + random.nextFloat() * 14f);
            f.alpha = 95 + random.nextInt(115);
        }
    }

    private void seedSparks(int w, int h) {
        if (sparks == null) return;
        for (int i = 0; i < SPARK_COUNT; i++) {
            Spark s = sparks[i];
            s.x = random.nextFloat() * w;
            s.y = random.nextFloat() * h;
            s.r = AndroidUtilities.dpf2(1.5f + random.nextFloat() * 2.4f);
            s.vy = -AndroidUtilities.dpf2(14f + random.nextFloat() * 28f);
            s.vx = AndroidUtilities.dpf2((random.nextFloat() - 0.5f) * 14f);
            s.phase = random.nextFloat() * 6.283f;
            s.alpha = 110 + random.nextInt(125);
            s.warm = (i % 3 == 0);
        }
    }

    private void seedFestive(int w, int h) {
        if (festive == null) return;
        for (int i = 0; i < FESTIVE_COUNT; i++) {
            FestiveParticle p = festive[i];
            p.x = random.nextFloat() * w;
            p.y = random.nextFloat() * h;
            p.size = AndroidUtilities.dpf2(3.5f + random.nextFloat() * 4.5f);
            p.vy = AndroidUtilities.dpf2(48f + random.nextFloat() * 75f);
            p.vx = AndroidUtilities.dpf2(-14f + random.nextFloat() * 28f);
            p.angle = random.nextFloat() * 360f;
            p.spin = (random.nextFloat() - 0.5f) * 140f;
            p.phase = random.nextFloat() * 6.283f;
            p.colorIdx = i % CONFETTI_COLORS.length;
            p.alpha = 155 + random.nextInt(95);
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        lastFrameMs = 0L;
        if (visibility == VISIBLE && !appPaused && isAnyActive()) {
            postInvalidateOnAnimation();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!isAnyActive() || appPaused || !canDrawEffects()) return;
        final int w = getWidth();
        final int h = getHeight();
        if (w <= 0 || h <= 0) return;

        final int cadence = TswanPerformance.frameMillis();
        final boolean animationsOn = cadence > 0 && hasWindowFocus();
        final long now = SystemClock.uptimeMillis();
        final float dt = (!animationsOn || lastFrameMs == 0L)
                ? 0f
                : Math.min(0.05f, Math.max(0f, (now - lastFrameMs) / 1000f));
        lastFrameMs = now;
        runningTime += (long) (dt * 1000 + .5f);
        final float t = runningTime / 1000f;

        if (frostCrystalsEnabled) {
            drawFrostCrystals(canvas, w, h, t);
        }

        if (auroraEnabled) {
            drawAurora(canvas, w, t);
        }

        if (garlandEnabled) {
            final float top = Math.max(AndroidUtilities.dp(4), AndroidUtilities.statusBarHeight * 0.42f);
            drawGarlandStrip(canvas, AndroidUtilities.dp(8), w - AndroidUtilities.dp(8), top, runningTime,
                    wirePaint, glowPaint, bulbPaint, wirePath, bulbGlows, AndroidUtilities.dpf2(7f));
        }

        if (neonSparksEnabled) {
            drawSparks(canvas, w, h, t, dt);
        }

        if (snowEnabled) {
            drawSnow(canvas, w, h, t, dt);
        }

        if (festiveStyle != 0) {
            drawFestiveParticles(canvas, w, h, t, dt);
        }

        if (animationsOn) TswanPerformance.nextFrame(this, cadence);
    }

    private void prepareShaders(int w, int h) {
        if (w <= 0 || h <= 0) return;
        final float bandH = AndroidUtilities.statusBarHeight + AndroidUtilities.dp(118);
        if (auroraEnabled && (auroraShader1 == null || auroraCachedW != w || auroraCachedAccent != cachedAccentColor)) {
            auroraCachedW = w;
            auroraCachedAccent = cachedAccentColor;
            auroraShader1 = new LinearGradient(0, 0, w, bandH,
                    new int[]{0xFF2DD4BF, cachedAccentColor, 0xFFA855F7, 0xFF38BDF8},
                    new float[]{0f, 0.35f, 0.72f, 1f}, Shader.TileMode.CLAMP);
            auroraShader2 = new LinearGradient(w, 0, 0, bandH,
                    new int[]{0xFF38BDF8, 0xFF34D399, cachedAccentColor},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
        }

        final float rCorner = AndroidUtilities.dp(130);
        if (frostCrystalsEnabled && (cornerFrostGlows == null || frostCachedW != w || frostCachedH != h)) {
            frostCachedW = w;
            frostCachedH = h;
            cornerFrostGlows = new RadialGradient[]{
                    new RadialGradient(0, 0, rCorner, 0x32CBEFFF, 0x00CBEFFF, Shader.TileMode.CLAMP),
                    new RadialGradient(w, 0, rCorner, 0x32CBEFFF, 0x00CBEFFF, Shader.TileMode.CLAMP),
                    new RadialGradient(0, h, rCorner, 0x2ACBEFFF, 0x00CBEFFF, Shader.TileMode.CLAMP),
                    new RadialGradient(w, h, rCorner, 0x2ACBEFFF, 0x00CBEFFF, Shader.TileMode.CLAMP)
            };
        }
    }

    private void drawAurora(Canvas canvas, int w, float t) {
        final float amp = AndroidUtilities.dp(22);
        final float yBase1 = AndroidUtilities.statusBarHeight + AndroidUtilities.dp(46);
        auroraPath.rewind();
        auroraPath.moveTo(0, 0);
        auroraPath.lineTo(w, 0);
        auroraPath.lineTo(w, yBase1 + (float) Math.sin(t * 0.9f + 2.2f) * amp);
        auroraPath.cubicTo(
                w * 0.68f, yBase1 + (float) Math.cos(t * 0.75f) * amp * 1.3f,
                w * 0.32f, yBase1 + (float) Math.sin(t * 0.85f) * amp * 1.4f,
                0, yBase1 + (float) Math.sin(t * 0.6f) * amp
        );
        auroraPath.close();

        auroraPaint.setShader(auroraShader1);
        auroraPaint.setAlpha((int) (58 * intensityScale));
        canvas.drawPath(auroraPath, auroraPaint);

        final float yBase2 = AndroidUtilities.statusBarHeight + AndroidUtilities.dp(28);
        auroraPath.rewind();
        auroraPath.moveTo(0, 0);
        auroraPath.lineTo(w, 0);
        auroraPath.lineTo(w, yBase2 + (float) Math.cos(t * 1.1f) * amp * 0.9f);
        auroraPath.cubicTo(
                w * 0.72f, yBase2 + (float) Math.sin(t * 0.95f + 1f) * amp,
                w * 0.28f, yBase2 + (float) Math.cos(t * 0.8f + 1.5f) * amp,
                0, yBase2 + (float) Math.cos(t * 0.7f) * amp * 0.9f
        );
        auroraPath.close();

        auroraPaint.setShader(auroraShader2);
        auroraPaint.setAlpha((int) (42 * intensityScale));
        canvas.drawPath(auroraPath, auroraPaint);
        auroraPaint.setShader(null);
    }

    private void drawFrostCrystals(Canvas canvas, int w, int h, float t) {
        final float rCorner = AndroidUtilities.dpf2(130);
        final float shimmer = 0.82f + 0.18f * (float) Math.sin(t * 1.4f);
        final int radialAlpha = (int) (210 * intensityScale * shimmer);
        frostPaint.setAlpha(radialAlpha);

        frostPaint.setShader(cornerFrostGlows[0]);
        canvas.drawCircle(0, 0, rCorner, frostPaint);
        frostPaint.setShader(cornerFrostGlows[1]);
        canvas.drawCircle(w, 0, rCorner, frostPaint);
        frostPaint.setShader(cornerFrostGlows[2]);
        canvas.drawCircle(0, h, rCorner, frostPaint);
        frostPaint.setShader(cornerFrostGlows[3]);
        canvas.drawCircle(w, h, rCorner, frostPaint);
        frostPaint.setShader(null);

        // Crisp geometric frost crystal branches at the four corners
        frostStrokePaint.setColor(0xFFDFF6FF);
        frostStrokePaint.setAlpha((int) (135 * intensityScale * shimmer));
        frostStrokePaint.setStrokeWidth(AndroidUtilities.dpf2(1.2f));
        final float branchLen = AndroidUtilities.dp(34);
        drawCornerCrystalSprig(canvas, AndroidUtilities.dp(10), AndroidUtilities.statusBarHeight + AndroidUtilities.dp(12), branchLen, 45f);
        drawCornerCrystalSprig(canvas, w - AndroidUtilities.dp(10), AndroidUtilities.statusBarHeight + AndroidUtilities.dp(12), branchLen, 135f);
        drawCornerCrystalSprig(canvas, AndroidUtilities.dp(10), h - AndroidUtilities.navigationBarHeight - AndroidUtilities.dp(14), branchLen * 0.85f, -45f);
        drawCornerCrystalSprig(canvas, w - AndroidUtilities.dp(10), h - AndroidUtilities.navigationBarHeight - AndroidUtilities.dp(14), branchLen * 0.85f, -135f);
    }

    private void drawCornerCrystalSprig(Canvas canvas, float sx, float sy, float len, float deg) {
        canvas.save();
        canvas.translate(sx, sy);
        canvas.rotate(deg);
        canvas.drawLine(0, 0, len, 0, frostStrokePaint);
        float s1 = len * 0.42f;
        float b1 = len * 0.30f;
        canvas.drawLine(s1, 0, s1 + b1 * 0.65f, -b1, frostStrokePaint);
        canvas.drawLine(s1, 0, s1 + b1 * 0.65f, b1, frostStrokePaint);
        float s2 = len * 0.72f;
        float b2 = len * 0.20f;
        canvas.drawLine(s2, 0, s2 + b2 * 0.65f, -b2, frostStrokePaint);
        canvas.drawLine(s2, 0, s2 + b2 * 0.65f, b2, frostStrokePaint);
        canvas.restore();
    }

    private void drawSparks(Canvas canvas, int w, int h, float t, float dt) {
        final int activeCount = Math.max(8, Math.round(SPARK_COUNT * intensityScale * (TswanPerformance.lite() ? .45f : 1f)));
        for (int i = 0; i < activeCount; i++) {
            Spark s = sparks[i];
            s.x += (s.vx + (float) Math.sin(t * 1.4f + s.phase) * AndroidUtilities.dpf2(8f)) * dt;
            s.y += s.vy * dt;
            if (s.y < -s.r * 3f) {
                s.y = h + s.r * 2f;
                s.x = random.nextFloat() * w;
            }
            if (s.x < -s.r) s.x += w;
            else if (s.x > w + s.r) s.x -= w;

            float pulse = 0.55f + 0.45f * (float) Math.sin(t * 3.1f + s.phase);
            int baseColor = s.warm ? 0xFFFDE68A : cachedAccentColor;
            int aOuter = (int) (s.alpha * 0.35f * pulse * intensityScale);
            sparkPaint.setColor(ColorUtils.setAlphaComponent(baseColor, aOuter));
            canvas.drawCircle(s.x, s.y, s.r * 2.2f, sparkPaint);

            int aCore = (int) (Math.min(255, s.alpha * pulse) * Math.max(0.55f, intensityScale));
            sparkPaint.setColor(ColorUtils.setAlphaComponent(Color.WHITE, aCore));
            canvas.drawCircle(s.x, s.y, s.r * 0.8f, sparkPaint);
        }
    }

    private void drawSnow(Canvas canvas, int w, int h, float t, float dt) {
        final int activeCount = Math.max(10, Math.round(SNOW_COUNT * intensityScale * (TswanPerformance.lite() ? .45f : 1f)));
        for (int i = 0; i < activeCount; i++) {
            Flake f = flakes[i];
            f.y += f.vy * dt;
            float drawX = f.x + (float) Math.sin(t * 1.15f + f.phase) * f.drift;
            if (f.y > h + f.r * 2f) {
                f.y = -f.r * 2f;
                f.x = random.nextFloat() * w;
                drawX = f.x;
            }
            if (drawX < -f.r) drawX += w;
            else if (drawX > w + f.r) drawX -= w;

            snowPaint.setColor(Color.argb((int) (f.alpha * Math.max(0.45f, intensityScale)), 232, 244, 255));
            canvas.drawCircle(drawX, f.y, f.r, snowPaint);
        }
    }

    private void drawFestiveParticles(Canvas canvas, int w, int h, float t, float dt) {
        final int activeCount = Math.max(8, Math.round(FESTIVE_COUNT * intensityScale * (TswanPerformance.lite() ? .45f : 1f)));
        for (int i = 0; i < activeCount; i++) {
            FestiveParticle p = festive[i];
            if (festiveStyle == 1) {
                // Shooting stars (diagonal trajectories)
                float starVy = p.vy * 3.1f;
                float starVx = -p.vy * 1.9f;
                p.x += starVx * dt;
                p.y += starVy * dt;
                if (p.y > h + AndroidUtilities.dp(40) || p.x < -AndroidUtilities.dp(40)) {
                    p.x = random.nextFloat() * (w * 1.3f);
                    p.y = -AndroidUtilities.dp(18) - random.nextFloat() * (h * 0.25f);
                }
                if (i >= Math.max(4, activeCount / 3)) continue; // keep shooting stars classy & sparse
                float tailLen = p.size * 5.2f;
                festivePaint.setStyle(Paint.Style.STROKE);
                festivePaint.setStrokeCap(Paint.Cap.ROUND);
                festivePaint.setStrokeWidth(p.size * 0.35f);
                festivePaint.setColor(ColorUtils.setAlphaComponent(0xFF93C5FD, (int) (p.alpha * 0.45f * intensityScale)));
                canvas.drawLine(p.x, p.y, p.x + tailLen * 0.55f, p.y - tailLen * 0.90f, festivePaint);
                festivePaint.setStyle(Paint.Style.FILL);
                festivePaint.setColor(ColorUtils.setAlphaComponent(0xFFE0F2FE, (int) Math.min(255, p.alpha * intensityScale)));
                canvas.drawCircle(p.x, p.y, p.size * 0.38f, festivePaint);
            } else if (festiveStyle == 2) {
                // Floating sakura / flower petals
                p.y += p.vy * 0.68f * dt;
                p.x += (p.vx * 0.7f + (float) Math.sin(t * 1.9f + p.phase) * AndroidUtilities.dpf2(22f)) * dt;
                p.angle += p.spin * 0.55f * dt;
                if (p.y > h + p.size * 2f) {
                    p.y = -p.size * 2f;
                    p.x = random.nextFloat() * w;
                }
                if (p.x < -p.size * 2f) p.x += w;
                else if (p.x > w + p.size * 2f) p.x -= w;
                int petalColor = (i % 3 == 0) ? 0xFFFBCFE8 : (i % 3 == 1 ? 0xFFF9A8D4 : 0xFFFDA4AF);
                festivePaint.setStyle(Paint.Style.FILL);
                festivePaint.setColor(ColorUtils.setAlphaComponent(petalColor, (int) (p.alpha * Math.max(0.55f, intensityScale))));
                canvas.save();
                canvas.translate(p.x, p.y);
                canvas.rotate(p.angle);
                float sx = p.size * 1.15f;
                float sy = p.size * 0.65f;
                canvas.drawOval(-sx, -sy, sx, sy, festivePaint);
                canvas.restore();
            } else if (festiveStyle == 3) {
                // Tumbling festive confetti
                p.y += p.vy * 0.95f * dt;
                p.x += (p.vx + (float) Math.sin(t * 2.2f + p.phase) * AndroidUtilities.dpf2(16f)) * dt;
                p.angle += p.spin * dt;
                if (p.y > h + p.size * 2f) {
                    p.y = -p.size * 2f;
                    p.x = random.nextFloat() * w;
                }
                if (p.x < -p.size) p.x += w;
                else if (p.x > w + p.size) p.x -= w;
                float flip = 0.25f + 0.75f * Math.abs((float) Math.cos(t * 4.5f + p.phase));
                festivePaint.setStyle(Paint.Style.FILL);
                festivePaint.setColor(ColorUtils.setAlphaComponent(CONFETTI_COLORS[p.colorIdx],
                        (int) (p.alpha * Math.max(0.55f, intensityScale))));
                canvas.save();
                canvas.translate(p.x, p.y);
                canvas.rotate(p.angle);
                float hw = p.size * 0.85f;
                float hh = p.size * 0.45f * flip;
                canvas.drawRoundRect(-hw, -hh, hw, hh, 2f, 2f, festivePaint);
                canvas.restore();
            }
        }
    }

    /**
     * Reusable 60 FPS minimalist/neon evergreen tree renderer for drawer header and corner decor.
     */
    public static void drawNeonChristmasTree(
            Canvas canvas,
            float cx,
            float bottomY,
            float height,
            long nowMs,
            Paint fillPaint,
            Paint outlinePaint,
            Paint lightPaint,
            Path treePath
    ) {
        if (height <= 4f) return;
        final float time = nowMs / 1000f;
        final float topY = bottomY - height;
        final float trunkH = height * 0.12f;
        final float trunkW = height * 0.10f;
        final float crownBottom = bottomY - trunkH;
        final float starY = topY + height * 0.08f;
        final float apexY = starY + height * 0.07f;

        // Warm neon trunk
        fillPaint.setShader(null);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(0xCC9A5B25);
        canvas.drawRoundRect(cx - trunkW * 0.5f, crownBottom - 1f, cx + trunkW * 0.5f, bottomY, 2f, 2f, fillPaint);

        // Layered 3-tier stylized silhouette
        treePath.rewind();
        treePath.moveTo(cx, apexY);
        float w1 = height * 0.21f;
        float y1 = apexY + (crownBottom - apexY) * 0.34f;
        float w2 = height * 0.30f;
        float y2 = apexY + (crownBottom - apexY) * 0.67f;
        float w3 = height * 0.39f;

        treePath.lineTo(cx + w1, y1);
        treePath.lineTo(cx + w1 * 0.55f, y1);
        treePath.lineTo(cx + w2, y2);
        treePath.lineTo(cx + w2 * 0.58f, y2);
        treePath.lineTo(cx + w3, crownBottom);
        treePath.lineTo(cx - w3, crownBottom);
        treePath.lineTo(cx - w2 * 0.58f, y2);
        treePath.lineTo(cx - w2, y2);
        treePath.lineTo(cx - w1 * 0.55f, y1);
        treePath.lineTo(cx - w1, y1);
        treePath.close();

        fillPaint.setColor(0x5510B981);
        canvas.drawPath(treePath, fillPaint);

        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeCap(Paint.Cap.ROUND);
        outlinePaint.setStrokeJoin(Paint.Join.ROUND);
        outlinePaint.setStrokeWidth(Math.max(1.5f, height * 0.045f));
        outlinePaint.setColor(0xDD34D399);
        canvas.drawPath(treePath, outlinePaint);

        // Twinkling ornaments along the tree tiers
        final float dotR = Math.max(1.6f, height * 0.048f);
        for (int i = 0; i < 6; i++) {
            float tierU = (i + 1) / 7.2f;
            float ly = apexY + (crownBottom - apexY) * tierU;
            float span = height * 0.28f * tierU;
            float lx = cx + ((i % 2 == 0) ? -span : span) * 0.65f;
            float pulse = 0.52f + 0.48f * (float) Math.sin(time * 2.8f + i * 1.15f);
            int c = TREE_LIGHT_COLORS[i % TREE_LIGHT_COLORS.length];

            lightPaint.setColor(ColorUtils.setAlphaComponent(c, (int) (95 * pulse)));
            canvas.drawCircle(lx, ly, dotR * 2.1f, lightPaint);
            lightPaint.setColor(ColorUtils.setAlphaComponent(c, (int) (190 + 65 * pulse)));
            canvas.drawCircle(lx, ly, dotR, lightPaint);
        }

        // Animated 4-point glowing star at apex
        float starPulse = 0.72f + 0.28f * (float) Math.sin(time * 3.4f);
        float starR = Math.max(3.2f, height * 0.11f) * (0.95f + 0.12f * starPulse);
        lightPaint.setColor(ColorUtils.setAlphaComponent(0xFFFDE047, (int) (85 * starPulse)));
        canvas.drawCircle(cx, starY, starR * 1.7f, lightPaint);
        lightPaint.setColor(ColorUtils.setAlphaComponent(0xFFFEF08A, (int) (220 + 35 * starPulse)));
        canvas.drawLine(cx - starR, starY, cx + starR, starY, outlinePaint);
        outlinePaint.setStrokeWidth(Math.max(1.4f, height * 0.036f));
        outlinePaint.setColor(ColorUtils.setAlphaComponent(0xFFFACC15, (int) (210 + 45 * starPulse)));
        canvas.drawLine(cx - starR * 0.85f, starY, cx + starR * 0.85f, starY, outlinePaint);
        canvas.drawLine(cx, starY - starR * 0.85f, cx, starY + starR * 0.85f, outlinePaint);
        canvas.drawCircle(cx, starY, starR * 0.34f, lightPaint);
    }

    public static void drawGarlandStrip(
            Canvas canvas,
            float left,
            float right,
            float top,
            long nowMs,
            Paint wirePaint,
            Paint glowPaint,
            Paint bulbPaint,
            Path wirePath,
            RadialGradient[] glows,
            float sagPx
    ) {
        final float width = right - left;
        if (width < AndroidUtilities.dp(60)) return;
        final int spans = Math.max(2, Math.round(width / AndroidUtilities.dp(88)));
        final float spanW = width / spans;
        final int bulbsPerSpan = 5;
        final float time = nowMs / 1000f;

        wirePaint.setColor(0xBB3B4E42);
        wirePath.rewind();
        wirePath.moveTo(left, top);
        for (int s = 0; s < spans; s++) {
            float x0 = left + spanW * s;
            wirePath.quadTo(x0 + spanW * 0.5f, top + sagPx * 2f, x0 + spanW, top);
        }
        canvas.drawPath(wirePath, wirePaint);

        int idx = 0;
        final float glowR = AndroidUtilities.dpf2(10f);
        final float bulbR = AndroidUtilities.dpf2(2.7f);
        for (int s = 0; s < spans; s++) {
            float x0 = left + spanW * s;
            for (int k = 0; k < bulbsPerSpan; k++) {
                float u = (k + 0.5f) / bulbsPerSpan;
                float bx = x0 + spanW * u;
                float by = top + sagPx * 4f * u * (1f - u) + AndroidUtilities.dpf2(2.4f);
                int cIdx = idx % GARLAND_COLORS.length;
                float pulse = 0.62f + 0.38f * (float) Math.sin(time * 2.6f + idx * 0.85f);

                canvas.save();
                canvas.translate(bx, by);
                if (glows != null && glows[cIdx] != null) {
                    glowPaint.setShader(glows[cIdx]);
                    glowPaint.setAlpha((int) (210 * pulse));
                    canvas.drawCircle(0f, 0f, glowR, glowPaint);
                }
                bulbPaint.setColor(GARLAND_COLORS[cIdx]);
                bulbPaint.setAlpha((int) (185 + 70 * pulse));
                canvas.drawCircle(0f, 0f, bulbR, bulbPaint);
                bulbPaint.setColor(Color.argb((int) (180 * pulse), 255, 255, 255));
                canvas.drawCircle(-bulbR * 0.25f, -bulbR * 0.25f, bulbR * 0.36f, bulbPaint);
                canvas.restore();
                idx++;
            }
        }
    }
}
