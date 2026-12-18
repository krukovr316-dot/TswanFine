package com.th3nekit.finegram.tswan;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.widget.ImageView;
import android.widget.ScrollView;

import org.telegram.messenger.Utilities;

/** Only the header strip is sampled. The toolbar text and tap targets stay outside the blur layer. */
final class TswanHeaderBlur extends ImageView {
    private final ScrollView source;
    private Bitmap strip;
    private Canvas capture;
    private int tint;
    private boolean pending;
    private boolean failed;
    private final Runnable render = this::capture;

    TswanHeaderBlur(ScrollView source) {
        super(source.getContext());
        this.source = source;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setScaleType(ScaleType.FIT_XY);
        if (Build.VERSION.SDK_INT >= 31) {
            setRenderEffect(RenderEffect.createBlurEffect(dp(14), dp(14), Shader.TileMode.CLAMP));
        }
        source.setOnScrollChangeListener((v, x, y, oldX, oldY) -> {
            if (y <= 0 || Math.abs(y - oldY) > dp(28) || TswanPerformance.lite()) {
                setAlpha(0f);
            } else {
                schedule();
            }
        });
    }

    void reset(int color) {
        tint = color;
        setAlpha(0f);
        schedule();
    }

    private void schedule() {
        if (failed || pending || !isAttachedToWindow()) return;
        pending = true;
        postOnAnimationDelayed(render, 24);
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w == 0 || h == 0) return;
        strip = Bitmap.createBitmap(Math.max(1, w / 10), Math.max(1, h / 10), Bitmap.Config.ARGB_8888);
        capture = new Canvas(strip);
        setImageBitmap(strip);
    }

    private void capture() {
        pending = false;
        if (strip == null || failed || !isShown() || source.getScrollY() <= 0 || TswanPerformance.lite()) {
            setAlpha(0f);
            return;
        }
        strip.eraseColor(tint);
        int token = capture.save();
        try {
            capture.scale(strip.getWidth() / (float) getWidth(), strip.getHeight() / (float) getHeight());
            capture.translate(0, -source.getScrollY());
            source.draw(capture);
            if (Build.VERSION.SDK_INT < 31 && strip.getHeight() > 5) Utilities.blurBitmap(strip, 2);
            setAlpha(1f);
            invalidate();
        } catch (RuntimeException unsupportedBitmap) {
            // Software Canvas cannot sample some hardware-only image resources.
            failed = true;
            setAlpha(0f);
        } finally {
            capture.restoreToCount(token);
        }
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(render);
        pending = false;
        super.onDetachedFromWindow();
    }
}
