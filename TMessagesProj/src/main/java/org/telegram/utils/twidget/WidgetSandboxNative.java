package org.telegram.utils.twidget;


final class WidgetSandboxNative {


    static native long create(
            byte[] directory,
            byte[] html,
            byte[] theme,
            float width,
            float density,
            int cpuMultiplier,
            byte[] locale,
            byte[] storage,
            byte[] sdk,
            byte[] stoppedLabel,
            boolean visible,
            Object backend);


    static native void registerResources(
            byte[] key, byte[] sandbox, byte[] validator, byte[] renderer);


    static native void prepare(byte[] directory);

    static native void destroy(long session);

    static native void visible(long session, boolean visible);


    static native void theme(long session, byte[] theme);

    static native void width(long session, float width);


    static native void data(long session, byte[] data);


    static native void safeArea(long session, byte[] area);


    static native void answerRequest(long session, long request, int failure, byte[] result);


    static native void repaint(long session);


    static native void tick(
            long session, float timeMs, boolean frame, boolean animate, boolean paint);


    static native void touch(
            long session, int action, float x, float y, int pointer, boolean primary, boolean mouse, int modifiers,
            int button);


    static native void hover(long session, int action, float x, float y, int modifiers);


    static native void conformance(boolean enabled);


    static native void limits(byte[] json);


    static native void attackScan(boolean enabled);

    // Why the library did not load (the UnsatisfiedLinkError's text), null once it did.
    private static String loadError;
    // libtwidget.so, whose JNI_OnLoad registers these: in the isolated engine process (WidgetEngineService), and in the
    // client only for the private builds' in-process engine (WidgetEngine#LOCAL), which checks #available first. The
    // client's own share of the native code (filters, the gesture arbiter) is WidgetClientNative, in the client library.
    private static final boolean LOADED = load();

    private static boolean load() {
        try {
            System.loadLibrary("twidget");
            return true;
        } catch (Throwable error) {
            loadError = String.valueOf(error);
            return false;
        }
    }

    static boolean available() {
        return LOADED;
    }

    /** Why #available is false; null when it is true. */
    static String loadError() {
        return LOADED ? null : loadError;
    }

    private WidgetSandboxNative() {}
}
