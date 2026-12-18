package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;

import java.util.Random;

/**
 * Lightweight non-interactive overlay rendering falling snow and glowing festive garland
 * across TswanFine without intercepting any touch events or allocations on draw frames.
 */
public class TswanEffectsOverlay extends View {

    private static final int SNOW_COUNT = 44;
    private static final int[] GARLAND_COLORS = {
            0xFFFF4D6D, 0xFFFFC857, 0xFF2EE59D, 0xFF4CC9F0, 0xFFB5179E
    };

    private static final class Flake {
        float x;
        float y;
        float r;
        float vy;
        float phase;
        float drift;
        int alpha;
    }

    private Flake[] flakes;
    private final Paint snowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wirePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bulbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Path wirePath;
    private RadialGradient[] bulbGlows;
    private final Random random = new Random(0x5453574E);

    private int lastW;
    private int lastH;
    private long lastFrameMs;
    private boolean snowEnabled;
    private boolean garlandEnabled;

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

        refreshState();
    }

    private void ensureSnowInitialized() {
        if (flakes == null) {
            flakes = new Flake[SNOW_COUNT];
            for (int i = 0; i < SNOW_COUNT; i++) {
                flakes[i] = new Flake();
            }
            if (lastW > 0 && lastH > 0) {
                seedFlakes(lastW, lastH);
            }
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
                        null,
                        Shader.TileMode.CLAMP
                );
            }
        }
    }

    public void refreshState() {
        snowEnabled = TswanAppearanceConfig.getFallingSnowEnabled();
        garlandEnabled = TswanAppearanceConfig.getGarlandEnabled();
        final boolean enabled = snowEnabled || garlandEnabled;
        if (snowEnabled) {
            ensureSnowInitialized();
        }
        if (garlandEnabled) {
            ensureGarlandInitialized();
        }
        setVisibility(enabled ? VISIBLE : GONE);
        lastFrameMs = 0L;
        if (enabled && isAttachedToWindow() && getWindowVisibility() == VISIBLE) {
            invalidate();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (snowEnabled || garlandEnabled) invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        lastFrameMs = 0L;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE && (snowEnabled || garlandEnabled)) {
            lastFrameMs = 0L;
            invalidate();
        }
    }

    private void seedFlakes(int w, int h) {
        if (flakes == null) {
            return;
        }
        for (int i = 0; i < SNOW_COUNT; i++) {
            Flake f = flakes[i];
            f.x = random.nextFloat() * w;
            f.y = random.nextFloat() * h;
            f.r = AndroidUtilities.dpf2(1.6f + random.nextFloat() * 2.6f);
            f.vy = AndroidUtilities.dpf2(26f + random.nextFloat() * 44f);
            f.phase = random.nextFloat() * 6.283f;
            f.drift = AndroidUtilities.dpf2(10f + random.nextFloat() * 14f);
            f.alpha = 95 + random.nextInt(125);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0 && (w != lastW || h != lastH)) {
            lastW = w;
            lastH = h;
            seedFlakes(w, h);
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        final boolean snow = snowEnabled;
        final boolean garland = garlandEnabled;
        if (!snow && !garland) {
            setVisibility(GONE);
            return;
        }

        final int w = getWidth();
        final int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        if (lastW != w || lastH != h) {
            lastW = w;
            lastH = h;
            seedFlakes(w, h);
        }

        final long now = SystemClock.uptimeMillis();
        final float dt = lastFrameMs == 0L ? 0.016f : Math.min(0.05f, Math.max(0.004f, (now - lastFrameMs) / 1000f));
        lastFrameMs = now;

        if (garland) {
            ensureGarlandInitialized();
            final float top = Math.max(AndroidUtilities.dp(6), AndroidUtilities.statusBarHeight + AndroidUtilities.dp(2));
            drawGarlandStrip(canvas, AndroidUtilities.dp(8), w - AndroidUtilities.dp(8), top, now,
                    wirePaint, glowPaint, bulbPaint, wirePath, bulbGlows, AndroidUtilities.dpf2(7f));
        }

        if (snow) {
            final float t = now / 1000f;
            for (int i = 0; i < SNOW_COUNT; i++) {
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

                snowPaint.setColor(Color.argb(f.alpha, 232, 244, 255));
                canvas.drawCircle(drawX, f.y, f.r, snowPaint);
            }
        }

        if (isAttachedToWindow() && getWindowVisibility() == VISIBLE && isShown()) {
            postInvalidateDelayed(33);
        }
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
