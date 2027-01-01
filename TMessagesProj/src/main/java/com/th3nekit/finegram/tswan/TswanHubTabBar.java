package com.th3nekit.finegram.tswan;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;

/** Selection is painted once behind three equal, independently accessible hit targets. */
final class TswanHubTabBar extends LinearLayout {
    private static final int STEPS = 64;
    private static final int[] ICONS = {
            R.drawable.msg_home, R.drawable.settings_palette_filled_solar, R.drawable.msg_archive
    };
    private static final String[] LABELS = {"Главная", "Дизайн", "Архив"};

    private final ImageView[] icons = new ImageView[TswanHubPager.COUNT];
    private final TextView[] labels = new TextView[TswanHubPager.COUNT];
    private final int[] lastStep = {-1, -1, -1};
    private final PorterDuffColorFilter[] tints = new PorterDuffColorFilter[STEPS + 1];
    private final ColorStateList[] ink = new ColorStateList[STEPS + 1];
    private final Paint pill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private final GradientDrawable surface = new GradientDrawable();
    private final ValueAnimator bounce = ValueAnimator.ofFloat(0.92f, 1.08f, 1f);
    private ImageView bouncing;
    private float position;
    private float stretch;
    private int fromColor;
    private int toColor;

    TswanHubTabBar(Context context, TswanHubPager pager) {
        super(context);
        setOrientation(HORIZONTAL);
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(dp(6), dp(6), dp(6), dp(6));
        setWillNotDraw(false);
        surface.setCornerRadius(dp(33));
        setBackground(surface);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(dp(1));

        for (int i = 0; i < TswanHubPager.COUNT; i++) {
            int tab = i;
            LinearLayout button = new LinearLayout(context);
            button.setOrientation(VERTICAL);
            button.setGravity(Gravity.CENTER);
            button.setFocusable(true);
            button.setContentDescription(LABELS[i]);
            button.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
            button.setOnClickListener(v -> pager.select(tab));

            ImageView icon = icons[i] = new ImageView(context);
            icon.setImageResource(ICONS[i]);
            icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            button.addView(icon, new LayoutParams(dp(21), dp(21)));

            TextView title = labels[i] = new TextView(context);
            title.setText(LABELS[i]);
            title.setTypeface(AndroidUtilities.bold());
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.5f);
            title.setSingleLine(true);
            title.setGravity(Gravity.CENTER);
            title.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            LayoutParams caption = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            caption.topMargin = dp(2);
            button.addView(title, caption);
            addView(button, new LayoutParams(0, LayoutParams.MATCH_PARENT, 1f));
        }
        bounce.setDuration(220L);
        bounce.setInterpolator(new AccelerateDecelerateInterpolator());
        bounce.addUpdateListener(animation -> {
            if (bouncing == null) return;
            float scale = (float) animation.getAnimatedValue();
            bouncing.setScaleX(scale);
            bouncing.setScaleY(scale);
        });
    }

    void setPalette(TswanAppearanceConfig.Palette palette) {
        surface.setColor(palette.getHubPillBg());
        surface.setStroke(dp(1.1f), palette.getHubPillStroke());
        pill.setColor(palette.getAccentChipTint());
        border.setColor(ColorUtils.setAlphaComponent(palette.getAccent(), 110));
        int base = ColorUtils.compositeColors(palette.getHubPillBg(), palette.getHubBg() | 0xff000000);
        int active = ColorUtils.compositeColors(palette.getAccentChipTint(), base);
        int from = readable(palette.getHubSubtitle(), base);
        int to = readable(palette.getAccent(), active);
        if (tints[0] == null || fromColor != from || toColor != to) {
            // Cache the color filters and text states outside the frame loop.
            fromColor = from;
            toColor = to;
            ArgbEvaluator evaluator = new ArgbEvaluator();
            for (int i = 0; i <= STEPS; i++) {
                int color = (int) evaluator.evaluate(i / (float) STEPS, from, to);
                tints[i] = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
                ink[i] = ColorStateList.valueOf(color);
            }
            for (int i = 0; i < lastStep.length; i++) {
                lastStep[i] = -1;
            }
        }
        for (TextView label : labels) label.setTypeface(AndroidUtilities.bold());
        follow(position, stretch);
    }

    private static int readable(int foreground, int background) {
        if (ColorUtils.calculateContrast(foreground, background) >= 4.5) return foreground;
        int target = ColorUtils.calculateContrast(Color.BLACK, background) >
                ColorUtils.calculateContrast(Color.WHITE, background) ? Color.BLACK : Color.WHITE;
        for (int i = 1; i < 20; i++) {
            int adjusted = ColorUtils.blendARGB(foreground, target, i * 0.05f);
            if (ColorUtils.calculateContrast(adjusted, background) >= 4.5) return adjusted;
        }
        return target;
    }

    void follow(float offset, float stretchAmount) {
        position = offset;
        stretch = stretchAmount;
        if (tints[0] == null) return;
        for (int tab = 0; tab < icons.length; tab++) {
            int step = Math.round(STEPS * Math.max(0f, 1f - Math.abs(position - tab)));
            if (lastStep[tab] != step) {
                icons[tab].setColorFilter(tints[step]);
                labels[tab].setTextColor(ink[step]);
                lastStep[tab] = step;
            }
        }
        invalidate();
    }

    void rest(int selected) {
        for (int i = 0; i < getChildCount(); i++) getChildAt(i).setSelected(i == selected);
        follow(selected, 0f);
    }

    void feedback(int selected, boolean animate) {
        stopBounce();
        getChildAt(selected).performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        if (animate) {
            bouncing = icons[selected];
            bounce.start();
        }
    }

    void stopBounce() {
        bounce.cancel();
        if (bouncing != null) {
            bouncing.setScaleX(1f);
            bouncing.setScaleY(1f);
            bouncing = null;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (tints[0] == null) return;
        float slot = (getWidth() - getPaddingLeft() - getPaddingRight()) / (float) TswanHubPager.COUNT;
        float cx = getPaddingLeft() + (position + 0.5f) * slot;
        float halfWidth = slot * 0.5f + Math.min(dp(8), slot * 0.065f) * stretch;
        float inset = dp(1) * stretch;
        bounds.set(cx - halfWidth, getPaddingTop() + inset,
                cx + halfWidth, getHeight() - getPaddingBottom() - inset);
        float radius = bounds.height() * 0.5f;
        canvas.drawRoundRect(bounds, radius, radius, pill);
        canvas.drawRoundRect(bounds, radius, radius, border);
    }

    @Override
    protected void onDetachedFromWindow() {
        stopBounce();
        super.onDetachedFromWindow();
    }
}
