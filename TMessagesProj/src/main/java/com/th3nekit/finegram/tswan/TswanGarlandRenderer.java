package com.th3nekit.finegram.tswan;

import static com.th3nekit.finegram.tswan.TswanEffectsOverlay.GARLAND_STYLE_CLASSIC_BULBS;
import static com.th3nekit.finegram.tswan.TswanEffectsOverlay.GARLAND_STYLE_FAIRY;
import static com.th3nekit.finegram.tswan.TswanEffectsOverlay.GARLAND_STYLE_ICICLES;
import static com.th3nekit.finegram.tswan.TswanEffectsOverlay.GARLAND_STYLE_NEON;
import static com.th3nekit.finegram.tswan.TswanEffectsOverlay.GARLAND_STYLE_RGB;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;

/**
 * One style and one set of drawing resources per surface. Geometry is in dp.
 * Only refresh() reads settings or creates shaders. No Activity or View is held here.
 */
public final class TswanGarlandRenderer {
    private static final int[] ICE = {0xFF83D4FF, 0xFFCBF4FF, 0xFF9BBEFF};
    private static final int[] PEARLS = {0xFFFFD074, 0xFFFFFAEC, 0xFFFFB845, 0xFFFFEABB};
    private static final int[] SPECTRUM = {
            0xFF17F6FF, 0xFF6176FF, 0xFFF247FF, 0xFFFF4780, 0xFFFFBC49, 0xFF24FFC6, 0xFF17F6FF
    };
    private static final float[] HALO_STOPS = {0f, .42f, 1f};
    private static final float[] ORB_STOPS = {0f, .36f, .77f, 1f};

    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Path wire = new Path();
    private final Path bulb = new Path();
    private final Path star = new Path();
    private final Path glint = new Path();
    private final Path crystal = new Path();
    private final Path facet = new Path();
    private float rgbPeriod = 166f;
    private LinearGradient spectrum;
    private final LinearGradient iceGlass = new LinearGradient(
            -1.9f, 0, 1.9f, 0,
            new int[]{0xB877BFFF, 0xF6ECFFFF, 0x8F549EE8, 0xE2BAF3FF},
            new float[]{0f, .29f, .63f, 1f}, Shader.TileMode.CLAMP);

    private RadialGradient[] halos;
    private RadialGradient[] orbs;
    private int[] colors;
    private String paletteKey;
    private int accentColor;
    private int style = -1;
    private int density;
    private float brightness;
    private int animation;
    private boolean enabled;
    private boolean doubleStrand;

    public TswanGarlandRenderer() {
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);

        // Original blown glass silhouette, anchored at the socket.
        bulb.moveTo(-1.28f, 1.95f);
        bulb.cubicTo(-2.25f, 3.15f, -3.20f, 5.90f, -1.30f, 8.15f);
        bulb.quadTo(0f, 9.15f, 1.30f, 8.15f);
        bulb.cubicTo(3.20f, 5.90f, 2.25f, 3.15f, 1.28f, 1.95f);
        bulb.close();

        for (int k = 0; k < 10; k++) {
            double a = k * Math.PI / 5 - Math.PI * .5;
            float radius = (k & 1) == 0 ? 1f : .46f;
            float x = (float) Math.cos(a) * radius;
            float y = (float) Math.sin(a) * radius;
            if (k == 0) star.moveTo(x, y);
            else star.lineTo(x, y);
        }
        star.close();

        glint.moveTo(0, -1);
        glint.quadTo(.09f, -.12f, .82f, 0);
        glint.quadTo(.09f, .12f, 0, 1);
        glint.quadTo(-.09f, .12f, -.82f, 0);
        glint.quadTo(-.09f, -.12f, 0, -1);
        glint.close();

        crystal.moveTo(-1.4f, 0);
        crystal.lineTo(1.32f, 0);
        crystal.lineTo(1.92f, 2.1f);
        crystal.lineTo(.1f, 12f);
        crystal.lineTo(-1.93f, 1.96f);
        crystal.close();
        facet.moveTo(-1.93f, 1.96f);
        facet.lineTo(-.42f, 2.5f);
        facet.lineTo(.1f, 12f);
        facet.close();
    }

    /** A static sample, independent of the master switch, with no callbacks or timers. */
    public static TswanGarlandRenderer forPreview(int style) {
        TswanGarlandRenderer sample = new TswanGarlandRenderer();
        sample.enabled = true;
        sample.brightness = .84f;
        sample.rgbPeriod = 68f;
        sample.prepareStyle(style);
        return sample;
    }

    public void drawPreview(Canvas canvas, int width, int height) {
        if (width <= 0 || height <= 0) return;
        float unit = AndroidUtilities.dpf2(1);
        float fit = Math.min(width / (80f * unit), height / (40f * unit));
        canvas.save();
        canvas.translate(width * .5f, height * .5f);
        canvas.scale(fit, fit);
        draw(canvas, -34f * unit, 34f * unit, -5.5f * unit, 0, false, true, 4.5f, .92f,
                0, 0f, 0f, null, null, null);
        canvas.restore();
    }

    public void refresh() {
        enabled = TswanAppearanceConfig.getGarlandEnabled();
        doubleStrand = TswanAppearanceConfig.getGarlandDoubleMode();
        if (!enabled) return;

        density = Math.max(0, Math.min(2, TswanAppearanceConfig.getGarlandDensity()));
        brightness = Math.max(.25f, Math.min(1f, TswanAppearanceConfig.getGarlandGlowBrightness() / 100f));
        animation = Math.max(0, Math.min(2, TswanAppearanceConfig.getGarlandAnimationMode()));
        prepareStyle(TswanEffectsOverlay.getGarlandStyle());
    }

    private void prepareStyle(int selected) {
        String key = TswanAppearanceConfig.getGarlandPaletteId();
        int accent = "theme_accent".equals(key) ? TswanAppearanceConfig.resolvePalette(null).getAccent() : 0;
        if (selected == style && accentColor == accent && key.equals(paletteKey)) return;

        style = selected;
        paletteKey = key;
        accentColor = accent;
        switch (style) {
            case GARLAND_STYLE_ICICLES: colors = ICE; break;
            case GARLAND_STYLE_FAIRY: colors = PEARLS; break;
            case GARLAND_STYLE_RGB:
                colors = SPECTRUM;
                if (spectrum == null) {
                    spectrum = new LinearGradient(0, 0, rgbPeriod, 0, SPECTRUM, null, Shader.TileMode.REPEAT);
                }
                break;
            default: colors = TswanAppearanceConfig.resolveGarlandColors(accent);
        }
        halos = new RadialGradient[colors.length];
        orbs = style == GARLAND_STYLE_NEON ? new RadialGradient[colors.length] : null;
        for (int i = 0; i < colors.length; i++) {
            int c = colors[i];
            halos[i] = new RadialGradient(0, 0, 1f, new int[]{
                    alpha(c, 220), alpha(c, 92), alpha(c, 0)
            }, HALO_STOPS, Shader.TileMode.CLAMP);
            if (orbs != null) {
                orbs[i] = new RadialGradient(-.14f, -.17f, 1.22f, new int[]{
                        Color.WHITE, ColorUtils.blendARGB(c, Color.WHITE, .55f), c, alpha(c, 108)
                }, ORB_STOPS, Shader.TileMode.CLAMP);
            }
        }
    }

    public boolean isEnabled() { return enabled; }
    public boolean isDouble() { return enabled && doubleStrand; }
    public boolean isAnimated() { return enabled && animation != 0; }

    // Leave the title and touch targets clear even without a status bar in landscape.
    private float fit() {
        float available = AndroidUtilities.statusBarHeight / AndroidUtilities.dpf2(1) + 12f;
        return Math.min(1f, available / (doubleStrand ? 35f : 17f));
    }

    public float secondaryTop() {
        float unit = AndroidUtilities.dpf2(1);
        return Math.max(0, AndroidUtilities.statusBarHeight + (12f - 16.5f * fit()) * unit);
    }

    public void drawPrimary(Canvas canvas, int width, long now, boolean motionOn) {
        float fit = fit();
        float unit = AndroidUtilities.dpf2(1);
        float side = AndroidUtilities.dp(doubleStrand ? 8 : 12);
        float top = doubleStrand
                ? Math.min(AndroidUtilities.statusBarHeight * .42f, secondaryTop() - 17.8f * fit * unit)
                : Math.min(AndroidUtilities.statusBarHeight + unit, secondaryTop());
        draw(canvas, side, width - side, Math.max(0, top), now, motionOn, false,
                (doubleStrand ? 6.2f : 4.6f) * fit, (doubleStrand ? .96f : 1f) * fit,
                0, 0f, 0f, null, null, null);
    }

    public int drawSecondary(Canvas canvas, float left, float right, float top, long now, boolean motionOn,
                             float swayDegrees, float[] boosts, float[] outX, float[] outY) {
        if (!isDouble()) return 0;
        float fit = fit();
        return draw(canvas, left, right, top, now, motionOn, false,
                5.3f * fit, .96f * fit, 2, 1.45f, swayDegrees, boosts, outX, outY);
    }

    public void drawNavigation(Canvas canvas, float left, float right, float top, long now, boolean motionOn) {
        draw(canvas, left, right, top, now, motionOn, true, 2.7f,
                style == GARLAND_STYLE_CLASSIC_BULBS ? .66f : .70f, 1, .65f, 0, null, null, null);
    }

    private int draw(Canvas canvas, float left, float right, float top, long now, boolean motionOn, boolean compact,
                     float sag, float scale, int colorOffset, float phase, float swayDegrees,
                     float[] boosts, float[] outX, float[] outY) {
        final float unit = AndroidUtilities.dpf2(1);
        final float width = (right - left) / unit;
        if (!enabled || width < 52f) return 0;
        final int spanDp = compact ? 68 : (density == 0 ? 112 : density == 2 ? 82 : 94);
        final int spans = Math.max(2, Math.round(width / spanDp));
        final float step = width / spans;
        final int perSpan = 3 + density + (style == GARLAND_STYLE_FAIRY ? 2 : 0);
        final int maxOut = outX != null && outY != null ? Math.min(outX.length, outY.length) : 0;
        final boolean animate = motionOn && animation != 0;
        final double time = animate ? now * .001 : 0.0;

        canvas.save();
        canvas.translate(left, top);
        canvas.scale(unit, unit);
        if (style == GARLAND_STYLE_RGB) {
            int count = drawWave(canvas, spans, step, sag, scale, time, phase, boosts, outX, outY, maxOut, left, top, unit);
            canvas.restore();
            return count;
        }

        makeWire(spans, step, sag, 0);
        switch (style) {
            case GARLAND_STYLE_CLASSIC_BULBS:
                stroke.setColor(0xBD22332C);
                stroke.setStrokeWidth(1.25f * Math.max(.78f, scale));
                break;
            case GARLAND_STYLE_ICICLES:
                stroke.setColor(0xB3C6EAFF);
                stroke.setStrokeWidth(1.1f * scale);
                break;
            case GARLAND_STYLE_FAIRY:
                stroke.setColor(0xBCE6B768);
                stroke.setStrokeWidth(.66f * scale);
                break;
            default:
                stroke.setColor(0x88273143);
                stroke.setStrokeWidth(.92f * scale);
        }
        canvas.drawPath(wire, stroke);

        int index = 0;
        final int shift = animate && animation == 2 ? (int) ((long) (time * 1.4) % colors.length) : 0;
        for (int span = 0; span < spans; span++) {
            for (int k = 0; k < perSpan; k++, index++) {
                float u = (k + .5f) / perSpan;
                float x = (span + u) * step;
                float y = sag * 4f * u * (1f - u);
                int c = (index + colorOffset + shift) % colors.length;
                float flash = boosts != null && index < boosts.length ? Math.min(.65f, boosts[index]) : 0f;
                float pulse = .94f;
                if (animate && animation == 2) {
                    pulse = .75f + .25f * sin(time * 3.8 - index * .85 + phase);
                } else if (animate) {
                    pulse = .81f + .14f * sin(time * 2.15 + index * .92 + phase)
                            + .05f * sin(time * 4.7 + index * 2.17 + phase * 1.3);
                }
                pulse = Math.min(1.45f, pulse + flash);
                canvas.save();
                canvas.translate(x, y);
                canvas.scale(scale, scale);
                float center;
                switch (style) {
                    case GARLAND_STYLE_CLASSIC_BULBS:
                        float slope = sag * 4f * (1f - 2f * u) / step;
                        float tilt = (float) Math.toDegrees(Math.atan(slope)) * .36f
                                + swayDegrees * ((index & 1) == 0 ? 1f : -.85f);
                        if (Math.abs(tilt) > .1f) canvas.rotate(tilt);
                        drawBulb(canvas, c, pulse, flash, scale);
                        center = 5.5f;
                        break;
                    case GARLAND_STYLE_ICICLES:
                        center = drawIce(canvas, c, index, time, phase, pulse, flash);
                        break;
                    case GARLAND_STYLE_FAIRY:
                        center = drawStar(canvas, c, index, time, phase, animate, flash);
                        break;
                    default:
                        center = drawOrb(canvas, c, index, pulse, flash);
                }
                canvas.restore();
                if (index < maxOut) {
                    outX[index] = left + x * unit;
                    outY[index] = top + (y + center * scale) * unit;
                }
            }
        }
        canvas.restore();
        return Math.min(index, maxOut);
    }

    private void makeWire(int spans, float step, float sag, float offset) {
        wire.rewind();
        wire.moveTo(-offset, 0);
        for (int i = 0; i < spans; i++) {
            wire.quadTo((i + .5f) * step - offset, sag * 2f, (i + 1) * step - offset, 0);
        }
    }

    private static int alpha(int color, float value) {
        return (color & 0x00ffffff) | (Math.max(0, Math.min(255, (int) value)) << 24);
    }

    private static float sin(double angle) {
        return (float) Math.sin(angle);
    }

    private void disc(Canvas canvas, RadialGradient shader, float x, float y, float r, float opacity) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(r, r);
        light.setShader(shader);
        light.setAlpha(Math.min(255, (int) opacity));
        canvas.drawCircle(0, 0, 1f, light);
        canvas.restore();
    }

    private void drawBulb(Canvas canvas, int c, float pulse, float flash, float scale) {
        int color = colors[c];
        float p = Math.min(1, pulse);
        float radius = (9.8f + 5.4f * brightness) * (.86f + .20f * p + flash * .28f);
        disc(canvas, halos[c], 0, 5.7f, radius, (185 + 70 * p) * brightness + flash * 90f);

        int glass = ColorUtils.blendARGB(color, 0xFF1A1424, .14f * (1f - p));
        if (pulse > .72f) {
            glass = ColorUtils.blendARGB(glass, 0xFFFFF8E6, Math.min(.45f, (pulse - .72f) * .58f));
        }
        fill.setColor(alpha(glass, (218 + 37 * p) * Math.max(.75f, brightness + .15f)));
        canvas.drawPath(bulb, fill);
        fill.setColor(alpha(ColorUtils.blendARGB(color, 0xFFFFF9EA, .62f + flash * .25f),
                (140 + 115 * p) * Math.max(.65f, brightness + .1f)));
        canvas.drawOval(-1.78f, 3.95f, 1.78f, 7.65f, fill);

        // Tungsten filament, rim and reflected glint.
        stroke.setStrokeWidth(.75f);
        stroke.setColor(alpha(0xFFFFFBEB, (165 + 90 * p) * Math.max(.6f, brightness + .1f)));
        canvas.drawLine(-.62f, 2.75f, 0, 5.15f, stroke);
        canvas.drawLine(0, 5.15f, .62f, 2.75f, stroke);
        if (scale >= .72f) {
            stroke.setStrokeWidth(.45f);
            stroke.setColor(alpha(ColorUtils.blendARGB(color, Color.WHITE, .52f),
                    85 * Math.max(.6f, p) * Math.max(.65f, brightness)));
            canvas.drawPath(bulb, stroke);
        }
        canvas.save();
        canvas.translate(-1.18f, 4.95f);
        canvas.rotate(14f);
        fill.setColor(alpha(Color.WHITE, 165 + 75 * p));
        canvas.drawOval(-.44f, -1.18f, .44f, 1.18f, fill);
        canvas.restore();
        fill.setColor(alpha(Color.WHITE, 145 + 75 * p));
        canvas.drawCircle(-1.05f, 6.95f, .40f, fill);

        // Metal collar and cap.
        fill.setColor(0xF8202926);
        canvas.drawRoundRect(-.88f, -.85f, .88f, .15f, .455f, .455f, fill);
        canvas.drawRoundRect(-1.62f, -.45f, 1.62f, 2.25f, .65f, .65f, fill);
        stroke.setStrokeWidth(.55f);
        stroke.setColor(0x90CFE0D8);
        canvas.drawLine(-1.215f, 1.42f, 1.215f, 1.42f, stroke);
    }

    private float drawOrb(Canvas canvas, int c, int index, float pulse, float flash) {
        float size = 1f + .12f * sin(index * 2.62);
        float y = 2.9f + .85f * sin(index * 2.03);
        float r = (density == 2 ? 3.2f : 3.7f) * size * (.63f + .44f * pulse);
        stroke.setColor(0xA1263546);
        stroke.setStrokeWidth(.94f);
        canvas.drawLine(0, 0, 0, y, stroke);
        disc(canvas, halos[c], 0, y, r * (2.8f + 1.62f * brightness),
                (112 + 151 * pulse) * brightness + flash * 74);
        disc(canvas, halos[c], 0, y, r * 1.92f, (166 + 75 * pulse) * brightness);
        disc(canvas, orbs[c], 0, y, r, (163 + 92 * pulse) * Math.max(.77f, brightness + .15f));
        return y;
    }

    private float drawIce(Canvas canvas, int c, int index, double time, float phase, float pulse, float flash) {
        float length = 7.6f + 2.5f * sin(index * 2.52 + 1) + 1.3f * sin(index * 1.82 + phase);
        float progress = (float) ((time * .53 + index * .827 + phase) % 1);
        float ray = Math.max(0, 1f - Math.abs(progress - .70f) * 6f);
        float glimmer = Math.min(1f, ray * ray + flash);
        disc(canvas, halos[c], 0, length * .63f, 6.8f + glimmer * 2.5f,
                (125 * pulse + 116 * glimmer) * brightness);

        canvas.save();
        canvas.scale(.88f + .15f * sin(index * 2.94), length / 12f);
        light.setShader(iceGlass);
        light.setAlpha((int) (172 + Math.min(1f, pulse) * 70));
        canvas.drawPath(crystal, light);
        fill.setColor(0xABDBFAFF);
        canvas.drawPath(facet, fill);
        stroke.setColor(0xCAEEFFFF);
        stroke.setStrokeWidth(.48f);
        canvas.drawLine(-1.7f, 1.87f, -.38f, 2.43f, stroke);
        canvas.drawLine(-.38f, 2.43f, 1.67f, 1.82f, stroke);

        // The moving diagonal highlight shrinks towards each individual tip.
        float y = 2.3f + 9.2f * progress;
        float half = (12f - y) * .16f;
        stroke.setStrokeWidth(.86f);
        stroke.setColor(alpha(Color.WHITE, (110 + 130 * pulse) * sin(Math.PI * progress)));
        canvas.drawLine(-half, y + half * .48f, half, y - half * .48f, stroke);
        canvas.restore();

        if (glimmer > .05f) {
            sparkle(canvas, .1f, length, 1.1f + 1.8f * glimmer, alpha(Color.WHITE, 255 * glimmer));
        }
        return length * .6f;
    }

    private float drawStar(Canvas canvas, int c, int index, double time, float phase, boolean animate, float flash) {
        float drop = 3.6f + 2.05f * sin(index * 2.46 + phase);
        float twinkle = animate
                ? .58f + .26f * sin(time * (2.1 + .33 * (index % 5)) + index * 3.12 + phase)
                        + .16f * sin(time * 5.17 + index * 1.77)
                : .85f;
        twinkle = Math.min(1.38f, twinkle + flash);
        float radius = (2.72f + .84f * sin(index * 4.12)) * (.63f + .49f * twinkle);
        stroke.setStrokeWidth(.47f);
        stroke.setColor(0xCAE8BD78);
        canvas.drawLine(0, 0, 0, drop, stroke);
        disc(canvas, halos[c], 0, drop, radius * 2.95f, (86 + 174 * twinkle) * brightness);
        canvas.save();
        canvas.translate(0, drop);
        canvas.rotate(17f * sin(index * 2.88 + phase));
        canvas.scale(radius, radius);
        fill.setColor(alpha(colors[c], 136 + 119 * twinkle));
        canvas.drawPath((index % 3) == 0 ? glint : star, fill);
        canvas.restore();
        fill.setColor(alpha(0xFFFFFCEF, 100 + 155 * twinkle));
        canvas.drawCircle(0, drop, .48f + .39f * twinkle, fill);
        return drop;
    }

    private void sparkle(Canvas canvas, float x, float y, float radius, int color) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(radius, radius);
        fill.setColor(color);
        canvas.drawPath(glint, fill);
        canvas.restore();
    }

    private int drawWave(Canvas canvas, int spans, float step, float sag, float scale, double time, float phase,
                         float[] boosts, float[] outX, float[] outY, int maxOut, float left, float top, float unit) {
        // Move the canvas underneath a fixed repeating shader. Rewind the same path with
        // the opposite offset so that the arc stays put without changing the shader matrix.
        float offset = (float) ((time * 29 + phase * 18) % rgbPeriod);
        makeWire(spans, step, sag, offset);
        canvas.save();
        canvas.translate(offset, 0);
        stroke.setShader(spectrum);
        stroke.setStrokeWidth(11f * scale);
        stroke.setAlpha((int) (33 * brightness));
        canvas.drawPath(wire, stroke);
        stroke.setStrokeWidth(6.8f * scale);
        stroke.setAlpha((int) (60 * brightness));
        canvas.drawPath(wire, stroke);
        stroke.setStrokeWidth(3.5f * scale);
        stroke.setAlpha((int) (116 * brightness));
        canvas.drawPath(wire, stroke);
        stroke.setStrokeWidth(1.65f * scale);
        stroke.setAlpha((int) (165 + 90 * brightness));
        canvas.drawPath(wire, stroke);
        stroke.setShader(null);
        stroke.setStrokeWidth(.55f * scale);
        stroke.setColor(0xACE7FFFF);
        canvas.drawPath(wire, stroke);
        canvas.restore();

        float width = spans * step;
        int points = spans + 1;
        for (int i = 0; i < points; i++) {
            float x = (float) (((i + .25) * width / points + time * 48 + phase * 17) % width);
            float u = (x / step) % 1f;
            float y = sag * 4f * u * (1f - u);
            float progress = (x - offset + rgbPeriod) % rgbPeriod;
            int c = (int) (progress * (SPECTRUM.length - 1) / rgbPeriod + .5f);
            float flash = boosts != null && i < boosts.length ? boosts[i] : 0;
            float pulse = .8f + .2f * sin(time * 4.2 + i * 1.62) + flash;
            float fade = Math.min(1, Math.min(x, width - x) * .12f);
            float r = scale * (1.2f + 1.24f * pulse);
            disc(canvas, halos[c], x, y, 4.2f * r, 253 * brightness * fade);
            fill.setColor(alpha(colors[c], 226 * fade));
            canvas.drawCircle(x, y, r * 1.12f, fill);
            fill.setColor(alpha(Color.WHITE, 255 * fade));
            canvas.drawCircle(x, y, r * .73f, fill);
            if (i < maxOut) {
                outX[i] = left + x * unit;
                outY[i] = top + y * unit;
            }
        }
        return Math.min(points, maxOut);
    }
}
