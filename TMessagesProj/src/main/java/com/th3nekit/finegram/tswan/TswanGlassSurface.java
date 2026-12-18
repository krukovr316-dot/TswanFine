package com.th3nekit.finegram.tswan;

import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import androidx.core.graphics.ColorUtils;

import com.th3nekit.finegram.tswan.TswanAppearanceConfig.Palette;

/**
 * Normalized glass layers shared by the chat list, folders and floating dock.
 * Shaders have fixed coordinates. Scrolling and changing badge widths only transform the canvas.
 */
public final class TswanGlassSurface {
    private static final Shader SHEEN = new LinearGradient(0, 0, .45f, 1,
            new int[]{0x4cffffff, 0x07ffffff, 0x00000000, 0x33112240},
            new float[]{0, .35f, .53f, 1}, Shader.TileMode.CLAMP);
    private static final Shader REFLECTION = new LinearGradient(0, 0, 1, 0,
            new int[]{0x00ffffff, 0xbfffffff, 0x16ffffff, 0x60ffffff, 0x00ffffff},
            new float[]{0, .19f, .58f, .89f, 1}, Shader.TileMode.CLAMP);
    private static final Shader CAPSULE = new LinearGradient(0, 0, 1, .7f,
            new int[]{0x42c8efff, 0x037890ff, 0x48180254}, null, Shader.TileMode.CLAMP);

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int badgeBase, badgeText, badgeColor;
    private long lastFrame;

    /** A blur capture may draw the same cell twice during one display frame. */
    public float step(long now) {
        long dt = now - lastFrame;
        lastFrame = now;
        if (now == 0 || dt < 0 || dt > 64) {
            return Math.max(6f, Math.min(32f, org.telegram.messenger.AndroidUtilities.screenRefreshTime));
        }
        return dt;
    }

    public TswanGlassSurface() {
        stroke.setStyle(Paint.Style.STROKE);
    }

    private void solid(Canvas canvas, RectF b, float radius, int color) {
        fill.setColor(color);
        canvas.drawRoundRect(b, radius, radius, fill);
    }

    private void rim(Canvas canvas, RectF b, float radius, float width, int color) {
        stroke.setColor(color);
        stroke.setStrokeWidth(dpf2(width));
        canvas.drawRoundRect(b, radius, radius, stroke);
    }

    private void layer(Canvas canvas, float x, float y, float w, float h, float radius, Shader shader, int alpha) {
        if (w <= 0 || h <= 0 || alpha <= 0) return;
        int token = canvas.save();
        canvas.translate(x, y);
        canvas.scale(w, h);
        fill.setShader(shader);
        fill.setAlpha(Math.min(alpha, 255));
        canvas.drawRoundRect(0, 0, 1, 1, radius / w, radius / h, fill);
        fill.setShader(null);
        canvas.restoreToCount(token);
    }

    private void gleam(Canvas c, RectF b, float r, int alpha) {
        layer(c, b.left + r, b.top + dpf2(.6f), b.width() - 2 * r, dpf2(1.2f), 0, REFLECTION, alpha);
    }

    public void surface(Canvas c, RectF b, Palette palette, boolean pinned, boolean dock, boolean rtl) {
        if (b.isEmpty()) return;
        final boolean lite = TswanPerformance.lite();
        final boolean dark = palette.getHubDark();
        final int bg = dock ? palette.getBottomPillBg() : pinned ? palette.getPinnedCardBg() : palette.getChatCardBg();
        final int border = dock ? palette.getBottomPillStroke() : pinned ? palette.getPinnedCardStroke() : palette.getChatCardStroke();
        final float r = dock ? b.height() / 2f : dpf2(19);
        if (!lite) {
            // Two feathered contact edges, no offscreen layer or software shadow.
            final float dy = dpf2(dock ? 1.65f : 1.1f);
            int save = c.save();
            c.translate(0, dy);
            rim(c, b, r, 3.2f, dark ? 0x26000000 : 0x0b16284a);
            rim(c, b, r, 1.6f, dark ? 0x3d000000 : 0x1016284a);
            c.restoreToCount(save);
            if ((pinned || dock) && TswanAppearanceConfig.getNeonGlowEnabled()) {
                rim(c, b, r, 4, ColorUtils.setAlphaComponent(palette.getAccent(), dark ? 49 : 29));
            }
        }
        // Let Telegram's frosted backdrop remain visible under the dock.
        solid(c, b, r, dock && !lite ? ColorUtils.setAlphaComponent(bg, dark ? 192 : 209) : bg);
        if (!lite && TswanAppearanceConfig.getGlassSpecularEnabled()) {
            layer(c, b.left, b.top, b.width(), b.height(), r, SHEEN, dark ? (dock ? 120 : 65) : 125);
            gleam(c, b, r, dark ? 95 : 215);
        }
        rim(c, b, r, pinned ? 1 + .6f * palette.getPinnedRatio() : .85f, border);
        if (pinned) {
            float x = rtl ? b.right - dpf2(5.5f) : b.left + dpf2(5.5f);
            float h = Math.min(dpf2(21), b.height() * .28f);
            float width = dpf2(1.65f);
            fill.setColor(palette.getPinnedStripe());
            c.drawRoundRect(x - width, b.centerY() - h, x + width, b.centerY() + h, width, width, fill);
            if (!lite) layer(c, x - width, b.centerY() - h, 2 * width, 2 * h, width, CAPSULE, 255);
        }
    }

    /** Keep the existing digits and transitions, adjusting only the local backing color. */
    public void unread(Canvas c, RectF rect, Paint source, Paint digits) {
        int base = source.getColor() | 0xff000000;
        int text = digits.getColor() | 0xff000000;
        if (badgeBase != base || badgeText != text) {
            badgeBase = base;
            badgeText = text;
            int pole = ColorUtils.calculateLuminance(text) > .18 ? Color.BLACK : Color.WHITE;
            badgeColor = base;
            for (int i = 1; i <= 8 && ColorUtils.calculateContrast(text, badgeColor) < 5.3; i++) {
                badgeColor = ColorUtils.blendARGB(base, pole, i / 8f);
            }
        }
        int alpha = source.getAlpha();
        float r = rect.height() / 2f;
        solid(c, rect, r, ColorUtils.setAlphaComponent(badgeColor, alpha));
        layer(c, rect.left, rect.top, rect.width(), rect.height(), r, CAPSULE, alpha * 2 / 3);
    }

    public void folder(Canvas c, float left, float top, float right, float height, float travel, float progress,
                       float alpha, int color, boolean outline) {
        if (right <= left || alpha <= 0 || height <= 0) return;
        boolean lite = TswanPerformance.lite();
        float wave = lite ? 0 : Math.max(0, 4 * progress * (1 - progress));
        float extension = Math.min(dpf2(10), Math.abs(travel) * .095f) * wave;
        float center = top + height * .5f;
        float r = height * (.5f - wave * .025f);
        left -= extension;
        right += extension;
        fill.setColor(ColorUtils.setAlphaComponent(color, (int) (alpha * (outline ? 174 : 202))));
        c.drawRoundRect(left, center - r, right, center + r, r, r, fill);
        if (!lite) layer(c, left, center - r, right - left, 2 * r, r, SHEEN, (int) (alpha * 140));
        stroke.setColor(ColorUtils.setAlphaComponent(color, (int) (alpha * 225)));
        stroke.setStrokeWidth(dpf2(outline ? 1.4f : .85f));
        c.drawRoundRect(left, center - r, right, center + r, r, r, stroke);
    }

    public void tab(Canvas c, RectF b, int color, float alpha, float progress) {
        float r = Math.min(b.width(), b.height()) / 2f;
        float wave = 4 * progress * (1 - progress);
        float scale = .68f + .32f * progress;
        int save = c.save();
        c.scale(scale + .105f * wave, scale - .06f * wave, b.centerX(), b.centerY());
        solid(c, b, r, ColorUtils.setAlphaComponent(color, (int) (alpha * 39)));
        if (!TswanPerformance.lite()) {
            rim(c, b, r, .8f, ColorUtils.setAlphaComponent(color, (int) (alpha * 70)));
            gleam(c, b, r, (int) (alpha * 150));
        }
        c.restoreToCount(save);
    }

    public void header(Canvas c, float x, float bottom, float width, float strength) {
        if (strength > 0) layer(c, x, bottom - dpf2(1), width, dpf2(1), 0, REFLECTION, (int) (strength * 195));
    }
}
