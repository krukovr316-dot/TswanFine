package org.telegram.utils.twidget;

/**
 * widget-sandbox's gesture policy (docs/sdk-v1.md §5.5): who gets a press over a widget, the widget or the bubble.
 * The client's recognizers over one widget feed it the press with the widget's claim and act on its verdicts.
 * The rules are widget-sandbox's own GestureArbiter (the Rust crate twidget_gesture, checked against the shared
 * fixture on every platform), reached through WidgetClientNative, so the chat follows the same policy as the sandbox
 * and the renderer that sends the widget its dblclick and contextmenu. UI thread.
 *
 * <p>Coordinates are CSS px from the widget's leading edge (the right one in a right-to-left UI) and its top;
 * times are ms on one clock. A verdict is an int: {@link #NONE} for no open press, else its fields through
 * {@link #owner}, {@link #gesture}, {@link #cancel}, {@link #action}, {@link #edge}.
 */
public final class WidgetGestureArbiter {

    public static final int NONE = -1;
    public static final int OWNER_PENDING = 0, OWNER_WIDGET = 1, OWNER_BUBBLE = 2;
    public static final int PRESS = 0, TAP = 1, DOUBLE_TAP = 2, HOLD = 3, DRAG_X = 4, DRAG_Y = 5, MENU_CLICK = 6;
    public static final int ACTION_NONE = 0, ACTION_MENU = 1, ACTION_SWIPE = 2, ACTION_SCROLL = 3, ACTION_BACK = 4;

    private long handle;

    private long handle() {
        if (handle == 0) handle = WidgetClientNative.arbiterCreate();
        return handle;
    }


    public int down(double t, double x, double y, boolean claimX, boolean claimY, boolean hold) {
        return down(t, x, y, claimX, claimY, hold, false, 0);
    }


    public int down(double t, double x, double y, boolean claimX, boolean claimY, boolean hold, boolean mouse, int button) {
        return WidgetClientNative.arbiterDown(handle(), t, x, y, claimX, claimY, hold, mouse, button);
    }

    public int move(double t, double x, double y) {
        return handle == 0 ? NONE : WidgetClientNative.arbiterMove(handle, t, x, y);
    }


    public int tick(double t) {
        return handle == 0 ? NONE : WidgetClientNative.arbiterTick(handle, t);
    }

    public int up(double t, double x, double y) {
        return handle == 0 ? NONE : WidgetClientNative.arbiterUp(handle, t, x, y);
    }


    public void cancel() {
        if (handle != 0) WidgetClientNative.arbiterCancel(handle);
    }


    public double holdDeadline() {
        return handle == 0 ? -1 : WidgetClientNative.arbiterHoldDeadline(handle);
    }


    public void release() {
        if (handle == 0) return;
        WidgetClientNative.arbiterDestroy(handle);
        handle = 0;
    }

    public static int owner(int verdict) {
        return verdict & 3;
    }

    public static int gesture(int verdict) {
        return (verdict >> 2) & 7;
    }


    public static boolean cancel(int verdict) {
        return (verdict & (1 << 5)) != 0;
    }


    public static int action(int verdict) {
        return (verdict >> 6) & 7;
    }


    public static boolean edge(int verdict) {
        return (verdict & (1 << 11)) != 0;
    }
}
