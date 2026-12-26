package com.th3nekit.finegram.newyear;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.os.SystemClock;
import android.text.TextPaint;
import android.view.HapticFeedbackConstants;
import android.view.View;

import com.th3nekit.finegram.tswan.TswanAppearanceConfig;
import com.th3nekit.finegram.tswan.TswanEffectsOverlay;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;

import java.util.Calendar;

public final class FGGarland {

    private static final int MAX_BULBS = 64;
    private static final int IDLE_FRAME_INTERVAL_MS = 32;
    private static final int ACTIVE_FRAME_INTERVAL_MS = 16;

    private final View host;
    private final Paint wire = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint signText = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path classicBulbPath = new Path();
    private final RectF rect = new RectF();
    private final float[] bulbX = new float[MAX_BULBS];
    private final float[] bulbY = new float[MAX_BULBS];
    private final float[] flashBoosts = new float[MAX_BULBS];
    private final long[] flashAt = new long[MAX_BULBS];
    private final int[] bulbCountOut = new int[1];

    private int[] colors;
    private RadialGradient[] glows;
    private float glowShaderRadius;
    private int cachedAccent;
    private String cachedPaletteId;
    private int cachedStyle = TswanEffectsOverlay.GARLAND_STYLE_NEON;
    private int cachedDensity = 1;
    private int cachedBrightness = 65;
    private int cachedAnimMode = 1;
    private boolean configDirty = true;

    private int bulbCount;
    private boolean firedCheck;
    private boolean tickScheduled;
    private boolean screenInteractive = true;
    private long lastSwayMs;
    private float swayAngleDeg;
    private float swayVel;
    private long eveCheckedAt = -1L;
    private boolean cachedIsEve;

    private final Runnable appearanceListener;
    private final Runnable tickRunnable;

    public FGGarland(View host) {
        this.host = host;
        this.appearanceListener = () -> {
            configDirty = true;
            refreshConfig(true);
            if (this.host.isAttachedToWindow() && this.host.getWindowVisibility() == View.VISIBLE) {
                this.host.invalidate();
            }
        };
        this.tickRunnable = () -> {
            tickScheduled = false;
            if (!ApplicationLoader.mainInterfacePaused
                    && screenInteractive
                    && this.host.isAttachedToWindow()
                    && this.host.getWindowVisibility() == View.VISIBLE
                    && this.host.isShown()) {
                this.host.invalidate();
            }
        };
        wire.setStyle(Paint.Style.STROKE);
        wire.setStrokeWidth(AndroidUtilities.dpf2(1.2f));
        wire.setStrokeCap(Paint.Cap.ROUND);
        wire.setStrokeJoin(Paint.Join.ROUND);
        signText.setTypeface(AndroidUtilities.bold());
        signText.setTextSize(AndroidUtilities.dp(11));
        signText.setTextAlign(Paint.Align.CENTER);
        TswanEffectsOverlay.buildClassicBulbPath(classicBulbPath);
        glowShaderRadius = AndroidUtilities.dpf2(TswanEffectsOverlay.GARLAND_GLOW_SHADER_RADIUS_DP);

        host.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                screenInteractive = TswanEffectsOverlay.isScreenInteractiveSafe(v.getContext());
                TswanAppearanceConfig.addListener(appearanceListener);
                configDirty = true;
                refreshConfig(true);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                cancelTick();
                TswanAppearanceConfig.removeListener(appearanceListener);
                lastSwayMs = 0L;
            }
        });
        if (host.isAttachedToWindow()) {
            screenInteractive = TswanEffectsOverlay.isScreenInteractiveSafe(host.getContext());
            TswanAppearanceConfig.addListener(appearanceListener);
        }
        refreshConfig(true);
    }

    private void cancelTick() {
        if (tickScheduled) {
            host.removeCallbacks(tickRunnable);
            tickScheduled = false;
        }
    }

    private void scheduleTick(int delayMs) {
        if (!tickScheduled) {
            tickScheduled = true;
            host.postOnAnimationDelayed(tickRunnable, delayMs);
        }
    }

    private void refreshConfig(boolean force) {
        final int accent = Theme.getColor(Theme.key_featuredStickers_addButton);
        final float desiredR = AndroidUtilities.dpf2(TswanEffectsOverlay.GARLAND_GLOW_SHADER_RADIUS_DP);
        if (!force && !configDirty && glows != null && accent == cachedAccent && Math.abs(glowShaderRadius - desiredR) <= 0.5f) {
            return;
        }
        configDirty = false;
        cachedStyle = TswanEffectsOverlay.getGarlandStyle();
        cachedDensity = Math.max(0, Math.min(2, TswanAppearanceConfig.getGarlandDensity()));
        cachedBrightness = Math.max(25, Math.min(100, TswanAppearanceConfig.getGarlandGlowBrightness()));
        cachedAnimMode = Math.max(0, Math.min(2, TswanAppearanceConfig.getGarlandAnimationMode()));
        final String palId = TswanAppearanceConfig.getGarlandPaletteId();
        final boolean needGlowRebuild = glows == null
                || colors == null
                || Math.abs(glowShaderRadius - desiredR) > 0.5f
                || !palId.equals(cachedPaletteId)
                || ("theme_accent".equals(palId) && cachedAccent != accent);
        cachedAccent = accent;
        cachedPaletteId = palId;
        if (needGlowRebuild) {
            glowShaderRadius = desiredR;
            colors = TswanAppearanceConfig.resolveGarlandColors(accent);
            glows = TswanEffectsOverlay.buildGarlandGlows(colors, glowShaderRadius);
        }
    }

    public void draw(Canvas canvas, float left, float right, float top, float alpha, boolean showGarland, boolean showCountdown) {
        if (alpha <= 0f || right - left < AndroidUtilities.dp(80)) {
            cancelTick();
            return;
        }
        if (showGarland) {
            refreshConfig(false);
        }
        final long now = SystemClock.uptimeMillis();
        final float sag = AndroidUtilities.dpf2(8.8f);
        boolean hasActiveInteraction = false;

        if (showGarland) {
            // Smooth damped pendulum sway after tap interactions
            if (Math.abs(swayAngleDeg) > 0.05f || Math.abs(swayVel) > 0.05f) {
                final float dt = lastSwayMs == 0L ? 0.016f : Math.min(0.05f, Math.max(0.001f, (now - lastSwayMs) / 1000f));
                final float accel = -42f * swayAngleDeg - 5.2f * swayVel;
                swayVel += accel * dt;
                swayAngleDeg += swayVel * dt;
                if (Math.abs(swayAngleDeg) <= 0.05f && Math.abs(swayVel) <= 0.05f) {
                    swayAngleDeg = 0f;
                    swayVel = 0f;
                } else {
                    hasActiveInteraction = true;
                }
            }
            lastSwayMs = now;

            // Update per-bulb tap-flash boost array with zero allocations
            for (int i = 0; i < MAX_BULBS; i++) {
                final long at = flashAt[i];
                if (at > 0L) {
                    final long since = now - at;
                    if (since < 0L) {
                        flashBoosts[i] = 0f;
                        hasActiveInteraction = true;
                    } else if (since < 900L) {
                        final float k = 1f - since / 900f;
                        flashBoosts[i] = 0.62f * k * k;
                        hasActiveInteraction = true;
                    } else {
                        flashAt[i] = 0L;
                        flashBoosts[i] = 0f;
                    }
                } else {
                    flashBoosts[i] = 0f;
                }
            }

            final boolean motionOn = NewYear.motion() && !ApplicationLoader.mainInterfacePaused && screenInteractive;
            final int activeAnim = motionOn ? cachedAnimMode : 0;

            final boolean needAlphaLayer = alpha < 0.995f;
            if (needAlphaLayer) {
                canvas.saveLayerAlpha(left - AndroidUtilities.dp(12), top - AndroidUtilities.dp(8),
                        right + AndroidUtilities.dp(12), top + sag * 2f + AndroidUtilities.dp(24),
                        (int) (255 * Math.max(0f, Math.min(1f, alpha))));
            }
            bulbCountOut[0] = 0;
            TswanEffectsOverlay.drawGarlandStripUnified(
                    canvas, left, right, top, now,
                    wire, glow, fill, path, classicBulbPath, rect,
                    glows, glowShaderRadius, colors,
                    cachedStyle, cachedDensity, cachedBrightness / 100f, activeAnim,
                    sag, 1.0f, 0, 0,
                    2, 1.45f, swayAngleDeg, flashBoosts,
                    bulbX, bulbY, bulbCountOut
            );
            bulbCount = bulbCountOut[0];
            if (needAlphaLayer) {
                canvas.restore();
            }

            if (motionOn && host.isAttachedToWindow() && host.getWindowVisibility() == View.VISIBLE && host.isShown()) {
                if (hasActiveInteraction) {
                    cancelTick();
                    scheduleTick(ACTIVE_FRAME_INTERVAL_MS);
                } else if (cachedAnimMode != 0) {
                    scheduleTick(IDLE_FRAME_INTERVAL_MS);
                } else {
                    cancelTick();
                }
            } else {
                cancelTick();
            }
        } else {
            bulbCount = 0;
            cancelTick();
        }

        if (showCountdown) {
            drawCountdown(canvas, (left + right) / 2f, top + (showGarland ? sag * 2f : 0), alpha);
        }
    }

    private void drawCountdown(Canvas canvas, float cx, float top, float alpha) {
        final long elapsed = SystemClock.elapsedRealtime();
        if (eveCheckedAt < 0L || elapsed - eveCheckedAt > 60_000L) {
            eveCheckedAt = elapsed;
            Calendar check = Calendar.getInstance();
            cachedIsEve = check.get(Calendar.MONTH) == Calendar.DECEMBER && check.get(Calendar.DAY_OF_MONTH) == 31;
        }
        if (!cachedIsEve) return;

        Calendar calendar = Calendar.getInstance();
        Calendar midnight = (Calendar) calendar.clone();
        midnight.add(Calendar.DAY_OF_MONTH, 1);
        midnight.set(Calendar.HOUR_OF_DAY, 0);
        midnight.set(Calendar.MINUTE, 0);
        midnight.set(Calendar.SECOND, 0);
        midnight.set(Calendar.MILLISECOND, 0);
        long left = midnight.getTimeInMillis() - calendar.getTimeInMillis();
        long seconds = Math.max(0, left / 1000);
        String text = String.format(java.util.Locale.US, "%02d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60);
        String label = LocaleController.getString(R.string.FG_NY_Countdown_Sign);
        float w = Math.max(signText.measureText(text), signText.measureText(label) * 0.82f) + AndroidUtilities.dp(18);
        float h = AndroidUtilities.dp(30);
        float y = top + AndroidUtilities.dp(10);
        wire.setColor(0xFF3E5B3E);
        wire.setAlpha((int) (200 * alpha));
        canvas.drawLine(cx - w / 4f, top, cx - w / 4f, y, wire);
        canvas.drawLine(cx + w / 4f, top, cx + w / 4f, y, wire);
        rect.set(cx - w / 2f, y, cx + w / 2f, y + h);
        fill.setShader(null);
        fill.setColor(0xFFB3261E);
        fill.setAlpha((int) (240 * alpha));
        canvas.drawRoundRect(rect, AndroidUtilities.dp(9), AndroidUtilities.dp(9), fill);
        signText.setColor(Color.WHITE);
        signText.setAlpha((int) (200 * alpha));
        float labelSize = signText.getTextSize();
        signText.setTextSize(AndroidUtilities.dp(8.5f));
        canvas.drawText(label, cx, y + AndroidUtilities.dp(11), signText);
        signText.setTextSize(labelSize);
        signText.setAlpha((int) (255 * alpha));
        canvas.drawText(text, cx, y + AndroidUtilities.dp(24), signText);
        if (left <= 1000 && !firedCheck) {
            firedCheck = true;
            AndroidUtilities.runOnUIThread(() -> {
                if (host.getContext() instanceof android.app.Activity && FGNewYearMoments.claimMidnight()) {
                    FGFireworksView.show((android.app.Activity) host.getContext());
                }
                firedCheck = false;
            }, Math.max(0, left));
        }
        host.postInvalidateDelayed(Math.max(16, 1000 - calendar.get(Calendar.MILLISECOND)));
    }

    public boolean touch(float x, float y) {
        final float radius = AndroidUtilities.dp(16);
        int hit = -1;
        float best = radius * radius;
        for (int i = 0; i < bulbCount; i++) {
            float dx = bulbX[i] - x;
            float dy = bulbY[i] - y;
            float d = dx * dx + dy * dy;
            if (d < best) {
                best = d;
                hit = i;
            }
        }
        if (hit < 0) return false;
        final long now = SystemClock.uptimeMillis();
        for (int i = 0; i < bulbCount; i++) {
            int distance = Math.abs(i - hit);
            if (distance <= 2) {
                flashAt[i] = now + distance * 70L;
            }
        }
        // Add subtle gentle sway impulse
        swayVel += (hit % 2 == 0 ? 1f : -1f) * 34f;
        try {
            host.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        } catch (Exception ignored) {
        }
        host.invalidate();
        return true;
    }
}
