package com.th3nekit.finegram.newyear;

import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.View;

import com.th3nekit.finegram.tswan.TswanGarlandRenderer;

import org.telegram.messenger.AndroidUtilities;

import java.util.Arrays;

/** Interaction state for the second strand. The host owns the single animation clock. */
public final class FGGarland {
    private static final int MAX_BULBS = 64;

    private final View host;
    private final TswanGarlandRenderer renderer;
    private final float[] bulbX = new float[MAX_BULBS];
    private final float[] bulbY = new float[MAX_BULBS];
    private final float[] flashBoosts = new float[MAX_BULBS];
    private final long[] flashAt = new long[MAX_BULBS];
    private int bulbCount;
    private long lastSwayMs;
    private float swayAngleDeg;
    private float swayVel;
    private boolean interacting;

    public FGGarland(View host, TswanGarlandRenderer renderer) {
        this.host = host;
        this.renderer = renderer;
    }

    public void reset() {
        bulbCount = 0;
        lastSwayMs = 0L;
        swayAngleDeg = swayVel = 0f;
        interacting = false;
        Arrays.fill(flashAt, 0L);
        Arrays.fill(flashBoosts, 0f);
    }

    public boolean draw(Canvas canvas, float left, float right, float top, long now, boolean motionOn) {
        if (right - left < AndroidUtilities.dp(80)) {
            if (bulbCount != 0 || interacting) reset();
            return false;
        }
        if (interacting) {
            if (motionOn) {
                interacting = stepInteraction(now);
            } else {
                reset();
            }
        }
        bulbCount = renderer.drawSecondary(canvas, left, right, top, now, motionOn,
                swayAngleDeg, flashBoosts, bulbX, bulbY);
        return interacting;
    }

    private boolean stepInteraction(long now) {
        final float dt = lastSwayMs == 0L ? 0.016f : Math.min(0.05f, Math.max(0.001f, (now - lastSwayMs) / 1000f));
        lastSwayMs = now;
        swayVel += (-42f * swayAngleDeg - 5.2f * swayVel) * dt;
        swayAngleDeg += swayVel * dt;
        boolean active = Math.abs(swayAngleDeg) > 0.05f || Math.abs(swayVel) > 0.05f;
        if (!active) {
            swayAngleDeg = swayVel = 0f;
            lastSwayMs = 0L;
        }
        for (int i = 0; i < MAX_BULBS; i++) {
            if (flashAt[i] == 0L) continue;
            long elapsed = now - flashAt[i];
            if (elapsed < 900L) {
                float k = elapsed < 0L ? 0f : 1f - elapsed / 900f;
                flashBoosts[i] = 0.62f * k * k;
                active = true;
            } else {
                flashAt[i] = 0L;
                flashBoosts[i] = 0f;
            }
        }
        return active;
    }

    public boolean touch(float x, float y) {
        final float radius = AndroidUtilities.dp(16);
        float best = radius * radius;
        int hit = -1;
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
        long now = SystemClock.uptimeMillis();
        for (int i = Math.max(0, hit - 2); i <= Math.min(bulbCount - 1, hit + 2); i++) {
            flashAt[i] = now + Math.abs(i - hit) * 70L;
        }
        swayVel = Math.max(-65f, Math.min(65f, swayVel + (hit % 2 == 0 ? 34f : -34f)));
        interacting = true;
        host.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        host.invalidate();
        return true;
    }
}
