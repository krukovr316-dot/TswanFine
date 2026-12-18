package com.th3nekit.finegram.tswan;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import androidx.core.graphics.ColorUtils;

import static org.telegram.messenger.AndroidUtilities.dpf2;

/** Profile header decorations. The native avatar, gallery and their hit targets remain untouched. */
public final class TswanProfileCard {
    private final Paint face = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint halo = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint glint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final LinearGradient sheen = new LinearGradient(0, 0, .54f, .8f,
            new int[]{0x38ffffff, 0x15ffffff, 0x04ffffff, 0x0d152658},
            new float[]{0f, .33f, .71f, 1f}, Shader.TileMode.CLAMP);
    private final LinearGradient reflection = new LinearGradient(0, 0, 1, 0,
            new int[]{0x00ffffff, 0x94ffffff, 0x12ffffff, 0x7affffff, 0x00ffffff},
            new float[]{0, .15f, .47f, .83f, 1}, Shader.TileMode.CLAMP);
    private int primary, secondary;
    private boolean dark;

    public TswanProfileCard() {
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(Math.max(1f, dpf2(.76f)));
        glint.setShader(reflection);
    }

    /** Called when the peer/theme changes, not when the list scrolls. */
    public void colors(int accent, int companion, boolean tinted, boolean night) {
        dark = night || tinted;
        int a = accent | Color.BLACK, b = companion | Color.BLACK;
        if (primary == a && secondary == b) return;
        primary = a;
        secondary = b;
        int inner = ColorUtils.blendARGB(a, Color.WHITE, tinted ? .52f : .27f);
        int outer = ColorUtils.blendARGB(b, a, .32f);
        halo.setShader(new RadialGradient(0, 0, 1,
                new int[]{inner, ColorUtils.setAlphaComponent(inner, 190),
                        ColorUtils.setAlphaComponent(outer, 92), ColorUtils.setAlphaComponent(outer, 0)},
                new float[]{0f, .34f, .61f, 1f}, Shader.TileMode.CLAMP));
    }

    public static int sectionRim(int accent, boolean tinted, boolean night) {
        if (TswanUiConfig.mode() == 2) return 0;
        if (tinted) return 0x29ffffff;
        return ColorUtils.setAlphaComponent(accent, night ? 53 : 33);
    }

    private static float smooth(float x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    public void draw(Canvas canvas, View avatar, int width, int height, float expanded,
                     float gallery, float visible, boolean modern) {
        if (avatar == null || avatar.getVisibility() != View.VISIBLE || width <= 0 || height <= 0) return;
        float amount = smooth((expanded - .10f) / .90f) * (1f - smooth(gallery * 3f))
                * Math.max(0f, Math.min(1f, avatar.getAlpha() * visible));
        if (amount < .01f) return;
        float size = avatar.getWidth() * avatar.getScaleX();
        if (size < dpf2(12)) return;
        float cx = avatar.getX() + size * .5f;
        float cy = avatar.getY() + size * .5f;
        boolean lite = TswanPerformance.lite();
        float collapse = 1f - smooth(expanded);
        float shift = lite ? 0f : dpf2(18) * collapse;
        float padding = dpf2(modern ? 16 : 12);
        float top = Math.max(dpf2(5), cy - size * .17f + shift);
        float bottom = height - dpf2(7);
        float w = width - 2 * padding;
        float h = bottom - top;
        if (h < dpf2(16) || w < dpf2(48)) return;
        float r = Math.min(dpf2(modern ? 23 : 19), .5f * Math.min(w, h));
        int save = canvas.save();
        canvas.clipRect(0, 0, width, height);

        // A separate depth plane lags behind the avatar. No timer, animation listener or bitmap capture.
        if (!lite && TswanAppearanceConfig.getNeonGlowEnabled()) {
            int light = canvas.save();
            canvas.translate(cx, cy + size * .07f + shift * .58f);
            float reach = Math.min(size * 1.16f, width * .49f);
            canvas.scale(reach, reach * .85f);
            halo.setAlpha((int) ((dark ? 159 : 115) * amount));
            canvas.drawCircle(0, 0, 1, halo);
            canvas.restoreToCount(light);
        }
        face.setShader(null);
        face.setColor(dark ? 0xff080d19 : Color.WHITE);
        face.setAlpha((int) ((dark ? 39 : 113) * amount));
        canvas.drawRoundRect(padding, top, padding + w, bottom, r, r, face);
        if (!lite && TswanAppearanceConfig.getGlassSpecularEnabled()) {
            int layer = canvas.save();
            canvas.translate(padding, top);
            canvas.scale(w, h);
            face.setShader(sheen);
            face.setAlpha((int) (amount * (dark ? 135 : 214)));
            canvas.drawRoundRect(0, 0, 1, 1, r / w, r / h, face);
            canvas.restoreToCount(layer);
            int glimmer = canvas.save();
            canvas.translate(padding + r, top);
            canvas.scale(Math.max(1f, w - 2 * r), dpf2(1.13f));
            glint.setAlpha((int) (amount * 213));
            canvas.drawRect(0, 0, 1, 1, glint);
            canvas.restoreToCount(glimmer);
        }
        edge.setColor(dark ? Color.WHITE : primary);
        edge.setAlpha((int) ((dark ? 46 : 38) * amount));
        canvas.drawRoundRect(padding, top, padding + w, bottom, r, r, edge);
        canvas.restoreToCount(save);
    }
}
