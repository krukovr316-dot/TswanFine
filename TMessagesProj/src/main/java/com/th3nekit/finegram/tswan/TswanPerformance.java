package com.th3nekit.finegram.tswan;

import android.app.Activity;
import android.content.Context;
import android.os.PowerManager;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.SharedConfig;

import java.lang.ref.WeakReference;

/** Presentation hints only. Never change OS display modes or Telegram's animation preferences. */
public final class TswanPerformance {
    private static volatile boolean systemSaver;
    private static volatile WeakReference<View> settling;

    private TswanPerformance() {}

    public static void applyWindow(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        TswanUiConfig.load();
        PowerManager manager = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
        systemSaver = manager != null && manager.isPowerSaveMode();
        int mode = TswanUiConfig.mode();
        float rate = mode == 2 || systemSaver ? 60f : mode == 0 ? Math.min(120f, AndroidUtilities.screenMaxRefreshRate) : 0f;
        AndroidUtilities.setPreferredMaxRefreshRate(activity.getWindow(), rate);
    }

    public static void scroll(View list, int state) {
        if (list == null) return;
        WeakReference<View> current = settling;
        if (state == 2) { // RecyclerView.SCROLL_STATE_SETTLING covers flings and smooth scrolls.
            settling = new WeakReference<>(list);
        } else if (current != null && current.get() == list) {
            settling = null;
            list.postInvalidateOnAnimation();
        }
    }

    static boolean fling() {
        WeakReference<View> current = settling;
        if (current == null) return false;
        View list = current.get();
        return list != null && list.isAttachedToWindow() && list.isShown();
    }

    public static boolean lite() {
        return TswanUiConfig.mode() == 2 || systemSaver || fling();
    }

    public static int frameMillis() {
        int mode = TswanUiConfig.mode();
        if (mode == 2 || systemSaver || !ApplicationLoader.isScreenOn || ApplicationLoader.mainInterfacePaused
                || !SharedConfig.animationsEnabled() || LiteMode.isPowerSaverApplied()) return 0;
        return fling() ? 32 : mode == 0 ? 8 : 16;
    }

    public static void nextFrame(View v, int interval) {
        if (interval <= 0 || !v.isAttachedToWindow() || !v.hasWindowFocus()
                || v.getWindowVisibility() != View.VISIBLE || !v.isShown()) return;
        int delay = interval - Math.round(AndroidUtilities.screenRefreshTime);
        if (delay <= 0) v.postInvalidateOnAnimation();
        else v.postInvalidateDelayed(delay);
    }
}
