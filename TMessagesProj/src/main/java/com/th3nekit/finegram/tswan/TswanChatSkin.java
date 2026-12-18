package com.th3nekit.finegram.tswan;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

import androidx.core.graphics.ColorUtils;

import static org.telegram.messenger.AndroidUtilities.dpf2;

/** Visual treatments only. Geometry, media, selection, grouped messages and touch stay with Telegram. */
public final class TswanChatSkin {
    private static final int GLASS = 0, SOFT = 1, FLAT = 2, NEON = 3, PRO = 4;
    private TswanChatSkin() {}

    public static int radius() {
        return TswanUiConfig.radius();
    }

    private static int mode() {
        int value = TswanUiConfig.bubbles();
        return value == GLASS && !TswanAppearanceConfig.getChatGlassBubblesEnabled() ? PRO : value;
    }

    /** Local gradients follow the message, including during item translations and edits. */
    public static void fit(Matrix matrix, Rect bounds) {
        matrix.setScale(Math.max(1, bounds.width()), Math.max(1, bounds.height()));
        matrix.postTranslate(bounds.left, bounds.top);
    }

    /** Preserve Telegram's own animated themes and only remap the legacy Tswan two-color encoding. */
    public static boolean localGradient(int base, int c1, int c2, int c3) {
        return base != 0 && c1 == base && c2 == base && c3 != 0 && c3 != base;
    }

    public static LinearGradient outgoing(int start, int end) {
        return new LinearGradient(0, 0, .80f, .43f, start, end, Shader.TileMode.CLAMP);
    }

    /** One per reused MessageDrawable. No per-message paints, layers, filters or shadow bitmaps. */
    public static final class Bubble {
        private final boolean out;
        private final Matrix transform = new Matrix();
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private final LinearGradient gloss;
        private final LinearGradient soft;
        private final LinearGradient edge;
        private String legacyId;
        private int legacyBorder;
        private float legacyWidth;
        private int style;
        private boolean lite;

        public Bubble(boolean out) {
            this.out = out;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            gloss = new LinearGradient(0, 0, .22f, .88f,
                    new int[] {0x36ffffff, 0x11ffffff, 0x00ffffff, 0x09000000, 0x0bffffff},
                    new float[] {0, .22f, .39f, .82f, 1}, Shader.TileMode.CLAMP);
            soft = new LinearGradient(0, 0, .62f, .55f, 0x1bffffff, 0x13000000, Shader.TileMode.CLAMP);
            edge = new LinearGradient(0, 0, .1f, 1,
                    new int[] {0x8cffffff, 0x1dffffff, 0x26ffffff, 0x42ffffff},
                    new float[] {0, .27f, .70f, 1}, Shader.TileMode.CLAMP);
        }

        /** Called before the ordinary NinePatch fast path, never during its offscreen generation. */
        public boolean prepare() {
            if (out) {
                String id = TswanAppearanceConfig.getBubbleStyleId();
                if (legacyId == null || !legacyId.equals(id)) {
                    legacyId = id;
                    legacyBorder = 0;
                    for (int i = 0; i < TswanAppearanceConfig.BUBBLE_STYLES.size(); i++) {
                        TswanAppearanceConfig.BubbleStyleOption opt = TswanAppearanceConfig.BUBBLE_STYLES.get(i);
                        if (opt.getId().equals(id)) {
                            legacyBorder = opt.getBorderColor();
                            legacyWidth = opt.getBorderWidthDp();
                            break;
                        }
                    }
                }
            }
            lite = TswanPerformance.lite();
            style = mode();
            return legacyBorder != 0 || style == NEON || (!lite && style != FLAT);
        }

        public boolean translucent() {
            return !lite && style == GLASS && legacyBorder == 0;
        }

        public void finish(Canvas canvas, Path path, Rect bounds, int alpha, int accent, boolean dark, boolean selected) {
            if (alpha <= 0 || bounds.isEmpty()) return;
            final boolean bordered = legacyBorder != 0;
            final boolean neon = style == NEON;
            if (!lite && (style == GLASS || style == SOFT)) {
                fit(transform, bounds);
                LinearGradient shader = style == GLASS ? gloss : soft;
                shader.setLocalMatrix(transform);
                sheen.setShader(shader);
                sheen.setAlpha(alpha * (out || dark ? 100 : 61) / 100);
                canvas.drawPath(path, sheen);
                if (style == GLASS && !bordered) {
                    edge.setLocalMatrix(transform);
                    stroke.setShader(edge);
                    stroke.setAlpha(alpha);
                    stroke.setStrokeWidth(Math.max(1f, dpf2(.85f)));
                    canvas.drawPath(path, stroke);
                    stroke.setShader(null);
                }
            }
            if (bordered || neon) {
                int color = bordered ? legacyBorder :
                        ColorUtils.blendARGB(accent, dark || out ? Color.WHITE : Color.BLACK, out ? .46f : .16f);
                if (selected) color = ColorUtils.blendARGB(color, Color.WHITE, .24f);
                float width = dpf2(bordered ? legacyWidth : 1.24f);
                if (neon && !lite && TswanAppearanceConfig.getNeonGlowEnabled()) {
                    // Two translucent keylines avoid a blur pass over the whole conversation.
                    stroke.setStrokeWidth(width + dpf2(3.2f));
                    stroke.setColor(ColorUtils.setAlphaComponent(color, alpha * 23 / 255));
                    canvas.drawPath(path, stroke);
                    stroke.setStrokeWidth(width + dpf2(1.48f));
                    stroke.setAlpha(alpha * 42 / 255);
                    canvas.drawPath(path, stroke);
                }
                stroke.setStrokeWidth(width);
                stroke.setColor(ColorUtils.setAlphaComponent(color, alpha * Color.alpha(color) / 255));
                canvas.drawPath(path, stroke);
            } else if (style == PRO && !lite) {
                stroke.setStrokeWidth(Math.max(1f, dpf2(.65f)));
                stroke.setColor(ColorUtils.setAlphaComponent(dark || out ? Color.WHITE : Color.BLACK, alpha * 27 / 255));
                canvas.drawPath(path, stroke);
            }
        }
    }

    /** Drawn on Telegram's already blurred island, below the input, dictation and voice controls. */
    public static final class Composer {
        private final Matrix transform = new Matrix();
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private final LinearGradient light = new LinearGradient(0, 0, .12f, .93f,
                new int[] {0x28ffffff, 0x07ffffff, 0x00000000, 0x07000000},
                new float[] {0, .25f, .62f, 1}, Shader.TileMode.CLAMP);
        private final LinearGradient contour = new LinearGradient(0, 0, .35f, .76f,
                new int[] {0x9fffffff, 0x3cffffff, 0x0affffff, 0x4effffff},
                new float[] {0, .21f, .65f, 1}, Shader.TileMode.CLAMP);

        public Composer() {
            fill.setShader(light);
            rim.setShader(contour);
            rim.setStyle(Paint.Style.STROKE);
        }

        public void draw(Canvas canvas, Rect bounds, float radius, int alpha) {
            if (bounds.isEmpty() || alpha <= 0 || TswanPerformance.lite()) return;
            fit(transform, bounds);
            light.setLocalMatrix(transform);
            contour.setLocalMatrix(transform);
            fill.setAlpha(alpha);
            rim.setAlpha(alpha);
            rim.setStrokeWidth(Math.max(1, dpf2(.94f)));
            float r = Math.min(radius, bounds.height() * .5f);
            canvas.drawRoundRect(bounds.left, bounds.top, bounds.right, bounds.bottom, r, r, fill);
            canvas.drawRoundRect(bounds.left, bounds.top, bounds.right, bounds.bottom, r, r, rim);
        }
    }

    public static float replyCorner() {
        return Math.max(4f, Math.min(9f, radius() * .44f));
    }

    /** Compact colored pill for common one-color quotes. Telegram handles multicolor and loading. */
    public static void accent(Canvas canvas, RectF b, Paint paint) {
        float width = dpf2(mode() == NEON ? 3.4f : 2.85f);
        float inset = Math.min(dpf2(3.3f), b.height() * .14f);
        float x = b.left + dpf2(1.45f);
        canvas.drawRoundRect(x, b.top + inset, x + width, b.bottom - inset, width / 2, width / 2, paint);
    }

    public static void replyRim(Canvas canvas, RectF rect, Path path, Paint p, int accent, float alpha, float radius) {
        if (TswanPerformance.lite() || mode() == FLAT) return;
        int original = p.getColor();
        float stroke = p.getStrokeWidth();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, dpf2(.8f)));
        int opacity = (int) (Math.max(0, Math.min(1, alpha)) * (mode() == NEON ? 100 : 48));
        p.setColor(ColorUtils.setAlphaComponent(accent, opacity));
        if (path == null) canvas.drawRoundRect(rect, radius, radius, p);
        else canvas.drawPath(path, p);
        p.setColor(original);
        p.setStyle(Paint.Style.FILL);
        p.setStrokeWidth(stroke);
    }
}
