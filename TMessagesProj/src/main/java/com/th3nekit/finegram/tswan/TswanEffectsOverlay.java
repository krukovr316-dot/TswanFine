package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import androidx.core.graphics.ColorUtils;

import com.th3nekit.finegram.newyear.FGGarland;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.Utilities;

import java.util.Random;

public class TswanEffectsOverlay extends FrameLayout {

    // Preserve the two persisted values from earlier builds.
    public static final int GARLAND_STYLE_NEON = 0;
    public static final int GARLAND_STYLE_CLASSIC_BULBS = 1;
    public static final int GARLAND_STYLE_ICICLES = 2;
    public static final int GARLAND_STYLE_FAIRY = 3;
    public static final int GARLAND_STYLE_RGB = 4;

    private static final String PREFS_NAME = "mainconfig";
    private static final String PREF_GARLAND_STYLE = "TSWAN_GarlandStyle";
    private static final int SKY = 0, FROST_FOOTER = 1, GARLAND = 2, PARTICLES = 3;

    private static final int SNOW_COUNT = 46;
    private static final int SPARK_COUNT = 38;
    private static final int FESTIVE_COUNT = 40;

    private static volatile int cachedGarlandStyle = -1;

    private static final int[] CONFETTI_COLORS = {
            0xFFFF4D6D, 0xFFFFC857, 0xFF2EE59D, 0xFF4CC9F0, 0xFFA855F7, 0xFFFB7185
    };

    private static final int[] TREE_LIGHT_COLORS = {
            0xFFFF4D6D, 0xFFFFD166, 0xFF38BDF8, 0xFFA855F7, 0xFF34D399, 0xFFFF7EB6
    };

    private static int validStyle(int style) {
        return style >= GARLAND_STYLE_NEON && style <= GARLAND_STYLE_RGB
                ? style : GARLAND_STYLE_CLASSIC_BULBS;
    }

    public static int getGarlandStyle() {
        int style = cachedGarlandStyle;
        if (style >= 0) return style;
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return GARLAND_STYLE_CLASSIC_BULBS;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            style = validStyle(prefs.getInt(PREF_GARLAND_STYLE, GARLAND_STYLE_CLASSIC_BULBS));
        } catch (ClassCastException ignored) {
            style = GARLAND_STYLE_CLASSIC_BULBS;
        }
        cachedGarlandStyle = style;
        return style;
    }

    public static void setGarlandStyle(int style) {
        final int next = validStyle(style);
        if (cachedGarlandStyle == next) return;
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx != null) {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putInt(PREF_GARLAND_STYLE, next).apply();
        }
        cachedGarlandStyle = next;
        TswanAppearanceConfig.notifyGarlandChanged();
    }

    public static boolean isScreenInteractiveSafe(Context context) {
        if (context == null) return true;
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            return pm == null || pm.isInteractive();
        } catch (RuntimeException ignored) {
            return true;
        }
    }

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
    private final Paint auroraPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint sparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frostPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint frostStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint festivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path auroraPath = new Path();
    private final RadialGradient frostTop = new RadialGradient(
            0, 0, 1, 0x32CBEFFF, 0x00CBEFFF, Shader.TileMode.CLAMP);
    private final RadialGradient frostBottom = new RadialGradient(
            0, 0, 1, 0x2ACBEFFF, 0x00CBEFFF, Shader.TileMode.CLAMP);
    private LinearGradient auroraShader1;
    private LinearGradient auroraShader2;
    private int auroraCachedW, auroraCachedAccent, auroraCachedHeight;

    private final Random random = new Random(0x5453574E);
    private int lastW, lastH;
    private long lastFrameMs;
    private boolean snowEnabled, cornerDecorEnabled, auroraEnabled, neonSparksEnabled, frostCrystalsEnabled;
    private int festiveStyle;
    private float intensityScale = .7f;
    private int cachedAccentColor = 0xFF3B82F6;
    private boolean appPaused, suppressed, screenInteractive, animationsAllowed;

    private final TswanGarlandRenderer garland = new TswanGarlandRenderer();
    private final EffectBand sky, footer, lights, particles;
    private final FGGarland secondStrand;
    private final Runnable appearanceListener = this::refreshState;
    private final Runnable garlandListener = this::refreshGarland;
    private final Utilities.Callback<Boolean> powerListener = applied -> updateMotion();

    public TswanEffectsOverlay(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setFocusableInTouchMode(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        frostStrokePaint.setStyle(Paint.Style.STROKE);
        frostStrokePaint.setStrokeCap(Paint.Cap.ROUND);

        // A dirty rect on a full-screen View can be ignored by hardware rendering.
        // Keep the animated regions in separate, physically bounded display lists.
        sky = new EffectBand(context, SKY);
        footer = new EffectBand(context, FROST_FOOTER);
        lights = new EffectBand(context, GARLAND);
        particles = new EffectBand(context, PARTICLES);
        secondStrand = new FGGarland(lights, garland);
        addView(sky, new LayoutParams(LayoutParams.MATCH_PARENT, 0, Gravity.TOP));
        addView(footer, new LayoutParams(LayoutParams.MATCH_PARENT, AndroidUtilities.dp(130), Gravity.BOTTOM));
        addView(lights, new LayoutParams(LayoutParams.MATCH_PARENT, 0, Gravity.TOP));
        addView(particles, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        refreshState();
    }

    private int skyHeight() {
        return Math.max(frostCrystalsEnabled ? AndroidUtilities.dp(130) : 0,
                AndroidUtilities.statusBarHeight + AndroidUtilities.dp(auroraEnabled ? 86 : 32));
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        sky.getLayoutParams().height = skyHeight();
        lights.getLayoutParams().height = AndroidUtilities.statusBarHeight + AndroidUtilities.dp(38);
        super.onMeasure(widthSpec, heightSpec);
        prepareAurora(getMeasuredWidth());
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && garland.isDouble()
                && event.getY() <= AndroidUtilities.statusBarHeight + AndroidUtilities.dp(12) && canAnimateEffects()) {
            secondStrand.touch(event.getX() - lights.getLeft(), event.getY() - lights.getTop());
        }
        // Decorations may react, but all events still go to the controls below.
        return false;
    }

    public void setPaused(boolean paused) {
        if (appPaused == paused) return;
        appPaused = paused;
        updateMotion();
    }

    public void setSuppressed(boolean value) {
        if (suppressed == value) return;
        suppressed = value;
        if (value) {
            stopFrames();
            setVisibility(GONE);
        } else {
            refreshState();
        }
    }

    private void refreshGarland() {
        garland.refresh();
        secondStrand.reset();
        lights.cancel();
        lights.setVisibility(garland.isEnabled() ? VISIBLE : GONE);
        boolean active = garland.isEnabled() || sky.getVisibility() == VISIBLE || particles.getVisibility() == VISIBLE;
        setVisibility(!suppressed && active ? VISIBLE : GONE);
        if (garland.isEnabled() && !appPaused && screenInteractive && isShown()) lights.invalidate();
    }

    public void refreshState() {
        snowEnabled = TswanAppearanceConfig.getFallingSnowEnabled();
        cornerDecorEnabled = TswanAppearanceConfig.getCornerDecorEnabled();
        auroraEnabled = TswanAppearanceConfig.getAuroraEffectEnabled();
        neonSparksEnabled = TswanAppearanceConfig.getNeonSparksEnabled();
        frostCrystalsEnabled = TswanAppearanceConfig.getFrostCrystalsEnabled();
        festiveStyle = TswanAppearanceConfig.getFestiveParticlesStyle();
        intensityScale = Math.max(.15f, Math.min(1f, TswanAppearanceConfig.getEffectsIntensity() / 100f));
        if (auroraEnabled || neonSparksEnabled) {
            cachedAccentColor = TswanAppearanceConfig.resolvePalette(null).getAccent();
        }
        if (snowEnabled) ensureSnowInitialized();
        if (neonSparksEnabled) ensureSparksInitialized();
        if (festiveStyle != 0) ensureFestiveInitialized();
        prepareAurora(getWidth());

        boolean showSky = cornerDecorEnabled || auroraEnabled || frostCrystalsEnabled;
        boolean showParticles = snowEnabled || neonSparksEnabled || festiveStyle != 0;
        sky.setVisibility(showSky ? VISIBLE : GONE);
        footer.setVisibility(frostCrystalsEnabled ? VISIBLE : GONE);
        particles.setVisibility(showParticles ? VISIBLE : GONE);
        refreshGarland();
        if ((showSky && sky.getLayoutParams().height != skyHeight())
                || (garland.isEnabled() && lights.getLayoutParams().height != AndroidUtilities.statusBarHeight + AndroidUtilities.dp(38))) {
            requestLayout();
        }
        updateMotion();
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
        prepareAurora(w);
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
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        screenInteractive = isScreenInteractiveSafe(getContext());
        TswanAppearanceConfig.addListener(appearanceListener);
        TswanAppearanceConfig.addGarlandListener(garlandListener);
        LiteMode.addOnPowerSaverAppliedListener(powerListener);
        refreshState();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopFrames();
        TswanAppearanceConfig.removeListener(appearanceListener);
        TswanAppearanceConfig.removeGarlandListener(garlandListener);
        LiteMode.removeOnPowerSaverAppliedListener(powerListener);
        super.onDetachedFromWindow();
    }

    @Override
    public void onScreenStateChanged(int screenState) {
        super.onScreenStateChanged(screenState);
        screenInteractive = screenState == SCREEN_STATE_ON;
        updateMotion();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (secondStrand != null) updateMotion();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) screenInteractive = isScreenInteractiveSafe(getContext());
        if (secondStrand != null) updateMotion();
    }

    private boolean canAnimateEffects() {
        return animationsAllowed && !suppressed && !appPaused && screenInteractive
                && !ApplicationLoader.mainInterfacePaused && getWindowVisibility() == VISIBLE
                && getAlpha() > 0f && isAttachedToWindow() && isShown();
    }

    private void stopFrames() {
        lastFrameMs = 0;
        secondStrand.reset();
        sky.cancel();
        footer.cancel();
        lights.cancel();
        particles.cancel();
    }

    private void updateMotion() {
        stopFrames();
        if (suppressed || appPaused || !screenInteractive || !isAttachedToWindow()
                || getWindowVisibility() != VISIBLE || !isShown()) return;
        animationsAllowed = SharedConfig.animationsEnabled() && !LiteMode.isPowerSaverApplied();
        if (sky.getVisibility() == VISIBLE) sky.invalidate();
        if (footer.getVisibility() == VISIBLE) footer.invalidate();
        if (lights.getVisibility() == VISIBLE) lights.invalidate();
        if (particles.getVisibility() == VISIBLE) particles.invalidate();
    }

    private final class EffectBand extends View implements Runnable {
        private final int kind;
        private boolean pending, fastPending;

        EffectBand(Context context, int kind) {
            super(context);
            this.kind = kind;
            setClickable(false);
            setFocusable(false);
        }

        void cancel() {
            if (pending) {
                removeCallbacks(this);
                pending = false;
            }
        }

        @Override
        public void run() {
            pending = false;
            if (canAnimateEffects() && getVisibility() == VISIBLE) invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0 || suppressed) return;
            final boolean motion = canAnimateEffects();
            final long now = SystemClock.uptimeMillis();
            final float t = motion ? now / 1000f : 0;
            boolean again;
            boolean fast = false;
            switch (kind) {
                case SKY:
                    if (frostCrystalsEnabled) drawFrostCrystals(canvas, w, 0, t, false);
                    if (auroraEnabled) drawAurora(canvas, w, t);
                    if (cornerDecorEnabled) drawCornerDecor(canvas, w);
                    again = frostCrystalsEnabled || auroraEnabled;
                    break;
                case FROST_FOOTER:
                    drawFrostCrystals(canvas, w, h, t, true);
                    again = true;
                    break;
                case GARLAND:
                    garland.drawPrimary(canvas, w, now, motion);
                    if (garland.isDouble()) {
                        float inset = AndroidUtilities.dp(6);
                        fast = secondStrand.draw(canvas, inset, w - inset, garland.secondaryTop(), now, motion);
                    }
                    again = fast || garland.isAnimated();
                    break;
                default:
                    float dt = !motion || lastFrameMs == 0 ? 0 : Math.min(.05f, (now - lastFrameMs) / 1000f);
                    lastFrameMs = motion ? now : 0;
                    if (neonSparksEnabled) drawSparks(canvas, w, h, t, dt);
                    if (snowEnabled) drawSnow(canvas, w, h, t, dt);
                    if (festiveStyle != 0) drawFestiveParticles(canvas, w, h, t, dt);
                    again = fast = true;
            }
            if (motion && again) {
                if (pending && fast && !fastPending) cancel();
                if (!pending) {
                    pending = true;
                    fastPending = fast;
                    if (fast) postOnAnimation(this);
                    else postOnAnimationDelayed(this, 22);
                }
            } else {
                cancel();
            }
        }
    }

    private void prepareAurora(int w) {
        if (!auroraEnabled || w <= 0) return;
        final int bandH = AndroidUtilities.statusBarHeight + AndroidUtilities.dp(118);
        if (auroraShader1 == null || auroraCachedW != w || auroraCachedAccent != cachedAccentColor
                || auroraCachedHeight != bandH) {
            auroraCachedHeight = bandH;
            auroraCachedW = w;
            auroraCachedAccent = cachedAccentColor;
            auroraShader1 = new LinearGradient(0, 0, w, bandH,
                    new int[]{0xFF2DD4BF, cachedAccentColor, 0xFFA855F7, 0xFF38BDF8},
                    new float[]{0f, 0.35f, 0.72f, 1f}, Shader.TileMode.CLAMP);
            auroraShader2 = new LinearGradient(w, 0, 0, bandH,
                    new int[]{0xFF38BDF8, 0xFF34D399, cachedAccentColor},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
        }
    }

    private void drawAurora(Canvas canvas, int w, float t) {
        if (auroraShader1 == null) return;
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

    private void drawFrostCrystals(Canvas canvas, int w, int y, float t, boolean bottom) {
        final float shimmer = .82f + .18f * (float) Math.sin(t * 1.4f);
        final float r = AndroidUtilities.dp(130);
        frostPaint.setAlpha((int) (210 * intensityScale * shimmer));
        frostPaint.setShader(bottom ? frostBottom : frostTop);
        for (int side = 0; side < 2; side++) {
            canvas.save();
            canvas.translate(side * w, y);
            canvas.scale(r, r);
            canvas.drawCircle(0, 0, 1f, frostPaint);
            canvas.restore();
        }
        frostPaint.setShader(null);

        frostStrokePaint.setColor(0xFFDFF6FF);
        frostStrokePaint.setAlpha((int) (125 * intensityScale * shimmer * (bottom ? .75f : 1f)));
        frostStrokePaint.setStrokeWidth(AndroidUtilities.dpf2(1.1f));
        final float branchLen = AndroidUtilities.dp(22) * (bottom ? .65f : 1f);
        final float inset = AndroidUtilities.dp(bottom ? 4 : 2);
        final float anchor = bottom ? y - inset : Math.max(inset, AndroidUtilities.statusBarHeight) + inset;
        drawCornerCrystalSprig(canvas, inset, anchor, branchLen, bottom ? -45f : 36f);
        drawCornerCrystalSprig(canvas, w - inset, anchor, branchLen, bottom ? -135f : 144f);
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
        final int activeCount = Math.max(8, Math.round(SPARK_COUNT * intensityScale));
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
        final int activeCount = Math.max(10, Math.round(SNOW_COUNT * intensityScale));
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
        final int activeCount = Math.max(8, Math.round(FESTIVE_COUNT * intensityScale));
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
        final float starPulse = 0.72f + 0.28f * (float) Math.sin(time * 3.4f);
        float starR = Math.max(3.2f, height * 0.11f) * (0.95f + 0.12f * starPulse);
        lightPaint.setColor(ColorUtils.setAlphaComponent(0xFFFDE047, (int) (85 * starPulse)));
        canvas.drawCircle(cx, starY, starR * 1.7f, lightPaint);
        lightPaint.setColor(ColorUtils.setAlphaComponent(0xFFFEF08A, (int) (220 + 35 * starPulse)));
        outlinePaint.setStrokeWidth(Math.max(1.4f, height * 0.036f));
        outlinePaint.setColor(ColorUtils.setAlphaComponent(0xFFFACC15, (int) (210 + 45 * starPulse)));
        canvas.drawLine(cx - starR * 0.85f, starY, cx + starR * 0.85f, starY, outlinePaint);
        canvas.drawLine(cx, starY - starR * 0.85f, cx, starY + starR * 0.85f, outlinePaint);
        canvas.drawCircle(cx, starY, starR * 0.34f, lightPaint);
    }

    private void drawCornerDecor(Canvas canvas, int w) {
        // Subtle pine & frost sprigs strictly tucked in extreme top corners so they never cover menu or action buttons
        final float baseY = Math.max(AndroidUtilities.dp(2), AndroidUtilities.statusBarHeight);
        final float len = AndroidUtilities.dp(20);
        frostStrokePaint.setStrokeCap(Paint.Cap.ROUND);

        // Soft pine needle accent in extreme upper corners
        frostStrokePaint.setColor(0xFF1F6F54);
        frostStrokePaint.setAlpha((int) (170 * intensityScale));
        frostStrokePaint.setStrokeWidth(AndroidUtilities.dpf2(1.4f));
        drawCornerCrystalSprig(canvas, AndroidUtilities.dp(2), baseY + AndroidUtilities.dp(2), len, 26f);
        drawCornerCrystalSprig(canvas, w - AndroidUtilities.dp(2), baseY + AndroidUtilities.dp(2), len, 154f);

        // Delicate frost glint along the very top corners
        frostStrokePaint.setColor(0xFFDFF6FF);
        frostStrokePaint.setAlpha((int) (125 * intensityScale));
        frostStrokePaint.setStrokeWidth(AndroidUtilities.dpf2(1.0f));
        drawCornerCrystalSprig(canvas, AndroidUtilities.dp(1), baseY + AndroidUtilities.dp(1), len * 0.72f, 52f);
        drawCornerCrystalSprig(canvas, w - AndroidUtilities.dp(1), baseY + AndroidUtilities.dp(1), len * 0.72f, 128f);
    }
}
