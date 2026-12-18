package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.SparseArray;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.PathParser;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.Components.ChatActivityEnterViewAnimatedIconView;
import org.telegram.ui.Components.glass.GlassTabView;

import java.util.WeakHashMap;

/** Shared 24-unit artwork, with isolated Paint, tint and alpha for every drawable. */
public final class TswanUiIcons {
    private TswanUiIcons() {}

    private static final SparseArray<Glyph> paths = new SparseArray<>();
    private static final WeakHashMap<Icon, Boolean> live = new WeakHashMap<>();

    public static void clearCache() {
        int style = TswanUiConfig.icons();
        synchronized (paths) {
            paths.clear();
            for (Icon icon : live.keySet()) {
                if (icon != null && icon.style != style) icon.configure(style);
            }
        }
    }

    public static void apply(ImageView view, int iconRes, int color) {
        if (view == null) return;
        bind(view, iconRes);
        if (!tint(view, color)) view.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
    }

    /** Direct color interpolation for the dock. A new filter per frame is unnecessary. */
    public static boolean tint(ImageView view, int color) {
        Drawable drawable = view.getDrawable();
        if (!(drawable instanceof Icon)) return false;
        if (view.getColorFilter() != null) view.clearColorFilter();
        Icon icon = (Icon) drawable;
        if (icon.color != color) {
            icon.color = color;
            icon.paint.setColor(color);
            icon.invalidateSelf();
        }
        return true;
    }

    /** Retain the host's theme filter, including transitions between day and night. */
    public static void bind(ImageView view, int iconRes) {
        if (view == null) return;
        if (iconRes == 0) {
            view.setImageDrawable(null);
            return;
        }
        Drawable current = view.getDrawable();
        if (current instanceof Icon && ((Icon) current).id == iconRes) return;
        view.setImageDrawable(drawable(view.getContext(), iconRes));
    }

    public static Drawable preview(int iconRes, int style, int color) {
        Glyph glyph = glyph(iconRes);
        if (glyph == null) glyph = glyph(R.drawable.msg_message);
        return new Icon(iconRes, glyph, style, color);
    }

    public static Drawable drawable(Context context, int iconRes) {
        Glyph glyph = glyph(iconRes);
        if (glyph != null) {
            Icon icon = new Icon(iconRes, glyph, TswanUiConfig.icons(), Color.WHITE);
            synchronized (paths) {
                live.put(icon, Boolean.TRUE);
            }
            return icon;
        }
        // Keep plugin icons, server-specific actions and unsupported stock assets intact.
        if (context != null && iconRes != 0) {
            try {
                Drawable fallback = ContextCompat.getDrawable(context, iconRes);
                if (fallback != null) return fallback.mutate();
            } catch (Resources.NotFoundException ignored) {
                // A plugin can disappear while a drawer row is being rebound.
            }
        }
        return new ColorDrawable(Color.TRANSPARENT);
    }

    public static boolean dock(ImageView view, GlassTabView.TabAnimation tab) {
        int id;
        switch (tab) {
            case CHATS: id = R.drawable.msg_message; break;
            case NEWS: id = R.drawable.tabs_news_24; break;
            case CONTACTS: id = R.drawable.msg_contacts; break;
            case CALLS: id = R.drawable.msg_calls; break;
            case SETTINGS: id = R.drawable.msg_settings; break;
            default: return false;
        }
        bind(view, id);
        return true;
    }

    public static boolean input(ChatActivityEnterViewAnimatedIconView view, ChatActivityEnterViewAnimatedIconView.State state) {
        if (state == null) return false;
        int id;
        switch (state) {
            case VOICE: id = R.drawable.input_mic; break;
            case VIDEO: id = R.drawable.input_video; break;
            case SMILE: id = R.drawable.msg_emoji_smiles; break;
            case KEYBOARD: id = R.drawable.input_keyboard; break;
            case STICKER: id = R.drawable.msg_sticker; break;
            case GIF: id = R.drawable.msg_gif; break;
            default: return false;
        }
        if (view.getAnimatedDrawable() != null) view.clearAnimationDrawable();
        bind(view, id);
        return true;
    }

    private static final class Icon extends Drawable {
        final int id, size;
        int color;
        final Glyph glyph;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int style, alpha = 255;
        private float width;

        Icon(int id, Glyph glyph, int style, int color) {
            this.id = id;
            this.glyph = glyph;
            size = AndroidUtilities.dp(24);
            this.color = color;
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            configure(style);
        }

        void configure(int value) {
            style = value >= 0 && value <= 3 ? value : 0;
            width = style == 1 ? 2.65f : style == 2 ? 1.28f : style == 3 ? 1.65f : 1.9f;
            invalidateSelf();
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        @Override public int getAlpha() { return alpha; }
        @Override public void setAlpha(int value) {
            if (alpha != value) {
                alpha = value;
                invalidateSelf();
            }
        }
        @Override public void setColorFilter(ColorFilter filter) {
            if (paint.getColorFilter() != filter) {
                paint.setColorFilter(filter);
                invalidateSelf();
            }
        }

        @Override public void draw(Canvas c) {
            Rect bounds = getBounds();
            if (bounds.isEmpty() || alpha == 0) return;
            final int a = Color.alpha(color) * alpha / 255;
            int save = c.save();
            c.translate(bounds.exactCenterX(), bounds.exactCenterY());
            float scale = Math.min(bounds.width(), bounds.height()) / 24f;
            c.scale(scale, scale);
            c.translate(-12, -12);
            if (style == 0 && glyph.fill != null) {
                paint.setStyle(Paint.Style.FILL);
                paint.setAlpha(a * 54 / 255);
                c.drawPath(glyph.fill, paint);
            }
            paint.setStyle(Paint.Style.STROKE);
            if (style == 3 && !TswanPerformance.lite()) {
                paint.setAlpha(a * 29 / 255);
                paint.setStrokeWidth(5.1f);
                c.drawPath(glyph.outline, paint);
                paint.setAlpha(a * 56 / 255);
                paint.setStrokeWidth(3.35f);
                c.drawPath(glyph.outline, paint);
            }
            paint.setStrokeWidth(width);
            paint.setAlpha(a);
            c.drawPath(glyph.outline, paint);
            if (glyph.detail != null) {
                if (style == 0) paint.setAlpha(a * 175 / 255);
                if (style == 1) paint.setStrokeWidth(2.3f);
                c.drawPath(glyph.detail, paint);
            }
            c.restoreToCount(save);
        }
    }

    static final class Glyph {
        final Path outline, detail, fill;
        Glyph(String edge, String inside, String tint) {
            outline = PathParser.createPathFromPathData(edge);
            detail = inside == null ? null : PathParser.createPathFromPathData(inside);
            fill = tint == null ? null : tint.equals(edge) ? outline : PathParser.createPathFromPathData(tint);
        }
    }

    private static Glyph glyph(int id) {
        synchronized (paths) {
            Glyph cached = paths.get(id);
            if (cached == null) {
                cached = TswanIconPaths.create(id);
                if (cached != null) paths.put(id, cached);
            }
            return cached;
        }
    }
}
