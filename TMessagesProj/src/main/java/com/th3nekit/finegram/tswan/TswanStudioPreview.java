package com.th3nekit.finegram.tswan;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import com.th3nekit.finegram.core.ui.FGAvatars;

import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.MessageDrawable;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.MotionBackgroundDrawable;
import org.telegram.ui.TswanWallpaperPresets;

import java.lang.ref.WeakReference;

/** Uses the same bubble paths and text styling as the active chat. No account data is sent. */
final class TswanStudioPreview extends FrameLayout {
    private final ImageView backdrop;
    private final BackupImageView avatar;
    private final TextView incoming, outgoing;

    TswanStudioPreview(Context c, int account, TswanAppearanceConfig.Palette p, androidx.core.util.Consumer<Integer> navigate) {
        super(c);
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(dp(23));
        surface.setColor(p.getHubCardBg() | Color.BLACK);
        setBackground(surface);
        setClipToOutline(true);

        backdrop = new ImageView(c);
        backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        backdrop.setContentDescription("Выбрать обои");
        backdrop.setOnClickListener(v -> navigate.accept(0));
        addView(backdrop, LayoutHelper.createFrame(-1, -1));
        refreshWallpaper();

        View veil = new View(c);
        veil.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x04000000, 0x21000000}));
        addView(veil, LayoutHelper.createFrame(-1, -1));

        avatar = new BackupImageView(c);
        TLRPC.User user = UserConfig.getInstance(account).getCurrentUser();
        if (user != null) {
            avatar.setForUserOrChat(user, new AvatarDrawable(user), true);
        } else {
            AvatarDrawable fallback = new AvatarDrawable();
            fallback.setInfo(1, "Т", "Ф");
            avatar.setImageDrawable(fallback);
        }
        avatar.setContentDescription("Настроить аватарку");
        avatar.setOnClickListener(v -> navigate.accept(2));
        addView(avatar, LayoutHelper.createFrame(42, 42, Gravity.LEFT | Gravity.TOP, 12, 16, 0, 0));

        incoming = message(c, false, "Как тебе новый стиль?");
        outgoing = message(c, true, "Оставим этот  ✓✓");
        incoming.setOnClickListener(v -> navigate.accept(1));
        incoming.setContentDescription("Настроить цвета");
        outgoing.setOnClickListener(v -> navigate.accept(4));
        outgoing.setContentDescription("Настроить пузыри и шрифт");
        addView(incoming, LayoutHelper.createFrame(-2, 45, Gravity.LEFT | Gravity.TOP, 56, 13, 14, 0));
        addView(outgoing, LayoutHelper.createFrame(-2, 45, Gravity.RIGHT | Gravity.BOTTOM, 28, 0, 12, 12));
        refreshGeometry();
        GradientDrawable rim = new GradientDrawable();
        rim.setCornerRadius(dp(23));
        rim.setStroke(dp(1), ColorUtils.setAlphaComponent(p.getHubTitle(), 40));
        setForeground(rim);
    }

    private TextView message(Context c, boolean out, String text) {
        TextView tv = new TextView(c);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        tv.setTypeface(TswanFonts.getPreviewTypeface(TswanAppearanceConfig.getUiFontId(), 500));
        tv.setTextColor(Theme.getColor(out ? Theme.key_chat_messageTextOut : Theme.key_chat_messageTextIn));
        tv.setText(text);
        MessageDrawable bubble = new MessageDrawable(MessageDrawable.TYPE_TEXT, out, false);
        tv.setBackground(bubble);
        tv.setPadding(dp(out ? 15 : 19), 0, dp(out ? 19 : 15), 0);
        tv.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r > l && b > t) bubble.setTop(t, getWidth(), getHeight(), false, false);
        });
        return tv;
    }

    void refreshGeometry() {
        avatar.setRoundRadius(FGAvatars.corners(42f));
        avatar.invalidate();
        incoming.invalidate();
        outgoing.invalidate();
    }

    private void refreshWallpaper() {
        Drawable wallpaper = Theme.getCachedWallpaperNonBlocking();
        Bitmap b = wallpaper instanceof BitmapDrawable ? ((BitmapDrawable) wallpaper).getBitmap()
                : wallpaper instanceof MotionBackgroundDrawable ? ((MotionBackgroundDrawable) wallpaper).getBitmap() : null;
        if (b != null && !b.isRecycled()) backdrop.setImageBitmap(b);
        else if (wallpaper instanceof ColorDrawable) backdrop.setImageDrawable(new ColorDrawable(((ColorDrawable) wallpaper).getColor()));
        else if (wallpaper != null && wallpaper.getConstantState() != null) {
            backdrop.setImageDrawable(wallpaper.getConstantState().newDrawable(getResources()));
        }
        String id = TswanAppearanceConfig.getChatWallpaperPresetId();
        Theme.ThemeInfo active = Theme.getActiveTheme();
        if (active == null || active.overrideWallpaper == null || !TswanWallpaperPresets.isValidPresetSlug(active.overrideWallpaper.slug)) return;
        TswanWallpaperPresets.Preset[] presets = TswanWallpaperPresets.getPresets();
        for (int i = 0; i < presets.length; i++) {
            if (!presets[i].id.equals(id)) continue;
            WeakReference<ImageView> target = new WeakReference<>(backdrop);
            TswanWallpaperPresets.loadPreviewAsync(i, bitmap -> {
                ImageView view = target.get();
                if (view != null && bitmap != null && !bitmap.isRecycled()) view.setImageBitmap(bitmap);
            });
            break;
        }
    }
}
