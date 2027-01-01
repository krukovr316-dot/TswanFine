package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;

import androidx.annotation.NonNull;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildConfig;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Lightweight uncaught exception logger that persists the last crash report
 * to Android/data/com.tswan.fine/files/tswanfine_last_crash.txt via
 * {@link Context#getExternalFilesDir(String)} without requesting extra permissions,
 * then delegates immediately to the previously installed handler.
 */
public final class TswanCrashLogger implements Thread.UncaughtExceptionHandler {

    public static final String CRASH_FILE_NAME = "tswanfine_last_crash.txt";

    private static final Object LOCK = new Object();

    private final Context appContext;
    private final Thread.UncaughtExceptionHandler previousHandler;

    private TswanCrashLogger(Context context, Thread.UncaughtExceptionHandler previousHandler) {
        Context safe = context != null ? context.getApplicationContext() : null;
        this.appContext = safe != null ? safe : context;
        this.previousHandler = previousHandler;
    }

    public static void install(Context context) {
        try {
            synchronized (LOCK) {
                Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
                if (current instanceof TswanCrashLogger) {
                    return;
                }
                Context safe = context != null ? context : ApplicationLoader.applicationContext;
                Thread.setDefaultUncaughtExceptionHandler(new TswanCrashLogger(safe, current));
            }
        } catch (Throwable ignored) {
        }
    }

    public static File getCrashFile(Context context) {
        try {
            Context ctx = context != null ? context : ApplicationLoader.applicationContext;
            if (ctx == null) {
                return null;
            }
            File extDir = ctx.getExternalFilesDir(null);
            if (extDir == null) {
                return null;
            }
            if (!extDir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                extDir.mkdirs();
            }
            return new File(extDir, CRASH_FILE_NAME);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public void uncaughtException(@NonNull Thread thread, @NonNull Throwable throwable) {
        try {
            writeCrashReport(thread, throwable);
        } catch (Throwable ignored) {
        }
        try {
            if (previousHandler != null && previousHandler != this) {
                previousHandler.uncaughtException(thread, throwable);
            }
        } catch (Throwable ignored) {
        }
    }

    private void writeCrashReport(Thread thread, Throwable throwable) {
        File file = getCrashFile(appContext);
        if (file == null) {
            return;
        }
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US).format(new Date());
        String versionLine = resolveVersionString();
        StringWriter sw = new StringWriter(2048);
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        pw.flush();

        StringBuilder sb = new StringBuilder(2560);
        sb.append("=== TswanFine Crash Report ===\n");
        sb.append("Date: ").append(timestamp).append('\n');
        sb.append("App Version: ").append(versionLine).append('\n');
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(" (").append(Build.DEVICE).append(", ").append(Build.PRODUCT).append(")\n");
        sb.append("Android: ").append(Build.VERSION.RELEASE)
                .append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Thread: ").append(thread != null ? thread.getName() : "unknown").append('\n');
        sb.append("Exception: ").append(throwable.getClass().getName())
                .append(": ").append(throwable.getMessage()).append('\n');
        sb.append("\nStacktrace:\n");
        sb.append(sw);
        sb.append('\n');

        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream fos = new FileOutputStream(file, false)) {
            fos.write(bytes);
            fos.flush();
            try {
                fos.getFD().sync();
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private String resolveVersionString() {
        StringBuilder v = new StringBuilder();
        try {
            v.append(BuildConfig.BUILD_VERSION_STRING);
        } catch (Throwable ignored) {
            v.append("unknown");
        }
        try {
            if (appContext != null && appContext.getPackageManager() != null) {
                PackageInfo info = appContext.getPackageManager().getPackageInfo(appContext.getPackageName(), 0);
                if (info != null) {
                    v.append(" [").append(info.packageName)
                            .append(" v").append(info.versionName)
                            .append(" (").append(info.versionCode).append(")]");
                }
            }
        } catch (Throwable ignored) {
        }
        return v.toString();
    }
}
