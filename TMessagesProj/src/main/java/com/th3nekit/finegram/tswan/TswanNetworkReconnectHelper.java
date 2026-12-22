package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.th3nekit.finegram.core.configs.FinegramCoreConfig;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;

/**
 * Monitors default network transitions (Wi-Fi <-> Cellular / VPN / Ethernet) on API 24+
 * using ConnectivityManager.registerDefaultNetworkCallback with debounce and leak safety,
 * immediately nudging active accounts to drop stalled connections and reconnect.
 */
public final class TswanNetworkReconnectHelper {

    private static final long DEBOUNCE_DELAY_MS = 350L;
    private static final Object LOCK = new Object();

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static Context appContext;
    private static ConnectivityManager connectivityManager;
    private static ConnectivityManager.NetworkCallback networkCallback;
    private static Network trackedNetwork;
    private static int lastTransportMask = 0;
    private static int lastNetworkSignature = 0;
    private static boolean lastValidated = false;
    private static boolean pendingTransportChanged = false;
    private static boolean pendingForceReconnect = false;
    private static Runnable pendingDispatchRunnable;

    private TswanNetworkReconnectHelper() {
    }

    public static void register(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return;
        }
        final Context safeAppContext = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        synchronized (LOCK) {
            if (networkCallback != null) {
                return;
            }
            appContext = safeAppContext;
            try {
                connectivityManager = (ConnectivityManager) safeAppContext.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (connectivityManager == null) {
                    return;
                }
                Network active = connectivityManager.getActiveNetwork();
                NetworkCapabilities activeCaps = active != null ? connectivityManager.getNetworkCapabilities(active) : null;
                trackedNetwork = active;
                lastTransportMask = computeTransportMask(activeCaps);
                lastNetworkSignature = computeNetworkSignature(active, activeCaps);
                lastValidated = activeCaps != null && activeCaps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);

                ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onAvailable(@NonNull Network network) {
                        handleNetworkAvailable(network);
                    }

                    @Override
                    public void onLost(@NonNull Network network) {
                        handleNetworkLost(network);
                    }

                    @Override
                    public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities caps) {
                        handleCapabilitiesChanged(network, caps);
                    }
                };
                connectivityManager.registerDefaultNetworkCallback(callback);
                networkCallback = callback;
            } catch (Throwable e) {
                FileLog.e("TswanNetworkReconnectHelper register failed", e);
                networkCallback = null;
            }
        }
    }

    public static void unregister() {
        final ConnectivityManager cm;
        final ConnectivityManager.NetworkCallback cb;
        synchronized (LOCK) {
            cm = connectivityManager;
            cb = networkCallback;
            networkCallback = null;
            trackedNetwork = null;
            lastTransportMask = 0;
            lastNetworkSignature = 0;
            lastValidated = false;
            pendingTransportChanged = false;
            pendingForceReconnect = false;
            if (pendingDispatchRunnable != null) {
                mainHandler.removeCallbacks(pendingDispatchRunnable);
                pendingDispatchRunnable = null;
            }
            appContext = null;
            connectivityManager = null;
        }
        if (cm != null && cb != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                cm.unregisterNetworkCallback(cb);
            } catch (Throwable ignore) {
            }
        }
    }

    public static boolean isRegistered() {
        synchronized (LOCK) {
            return networkCallback != null;
        }
    }

    /**
     * Cancels any queued debounced dispatch and optionally schedules a fresh check.
     */
    public static void scheduleCheck(boolean transportChanged, boolean forceReconnect) {
        synchronized (LOCK) {
            pendingTransportChanged |= transportChanged;
            pendingForceReconnect |= forceReconnect;
            if (pendingDispatchRunnable != null) {
                mainHandler.removeCallbacks(pendingDispatchRunnable);
            }
            final Runnable r = TswanNetworkReconnectHelper::flushPendingReconnect;
            pendingDispatchRunnable = r;
            mainHandler.postDelayed(r, DEBOUNCE_DELAY_MS);
        }
    }

    /**
     * Immediate foreground kick (used when resuming from background or receiver fallback).
     */
    public static void kickNow(boolean transportChanged) {
        synchronized (LOCK) {
            if (pendingDispatchRunnable != null) {
                mainHandler.removeCallbacks(pendingDispatchRunnable);
                pendingDispatchRunnable = null;
            }
            pendingTransportChanged = false;
            pendingForceReconnect = false;
        }
        applyReconnect(transportChanged, transportChanged);
    }

    private static void handleNetworkAvailable(@NonNull Network network) {
        final ConnectivityManager cm;
        synchronized (LOCK) {
            cm = connectivityManager;
        }
        NetworkCapabilities caps = null;
        if (cm != null) {
            try {
                caps = cm.getNetworkCapabilities(network);
            } catch (Throwable ignore) {
            }
        }
        final int mask = computeTransportMask(caps);
        final int sig = computeNetworkSignature(network, caps);
        final boolean validated = caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        final boolean transportChanged;
        synchronized (LOCK) {
            transportChanged = lastNetworkSignature == 0 || sig != lastNetworkSignature || mask != lastTransportMask;
            trackedNetwork = network;
            lastTransportMask = mask;
            lastNetworkSignature = sig;
            lastValidated = validated;
        }
        scheduleCheck(transportChanged, true);
    }

    private static void handleNetworkLost(@NonNull Network network) {
        final ConnectivityManager cm;
        final boolean isCurrentTracked;
        synchronized (LOCK) {
            cm = connectivityManager;
            isCurrentTracked = trackedNetwork == null || trackedNetwork.equals(network);
        }
        if (!isCurrentTracked) {
            // Ignore losing an older overlapping network when a newer default network is already active.
            return;
        }
        Network currentActive = null;
        NetworkCapabilities currentCaps = null;
        if (cm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                currentActive = cm.getActiveNetwork();
                if (currentActive != null && !currentActive.equals(network)) {
                    currentCaps = cm.getNetworkCapabilities(currentActive);
                } else {
                    currentActive = null;
                }
            } catch (Throwable ignore) {
            }
        }
        synchronized (LOCK) {
            if (currentActive != null) {
                trackedNetwork = currentActive;
                lastTransportMask = computeTransportMask(currentCaps);
                lastNetworkSignature = computeNetworkSignature(currentActive, currentCaps);
                lastValidated = currentCaps != null && currentCaps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            } else {
                trackedNetwork = null;
                lastTransportMask = 0;
                lastNetworkSignature = 0;
                lastValidated = false;
            }
        }
        scheduleCheck(true, currentActive != null);
    }

    private static void handleCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities caps) {
        final int mask = computeTransportMask(caps);
        final int sig = computeNetworkSignature(network, caps);
        final boolean validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        final boolean transportChanged;
        final boolean validationChanged;
        synchronized (LOCK) {
            transportChanged = sig != lastNetworkSignature || mask != lastTransportMask;
            validationChanged = validated != lastValidated;
            if (!transportChanged && !validationChanged) {
                return;
            }
            trackedNetwork = network;
            lastTransportMask = mask;
            lastNetworkSignature = sig;
            lastValidated = validated;
        }
        scheduleCheck(transportChanged, transportChanged || validated);
    }

    private static void flushPendingReconnect() {
        final boolean transportChanged;
        final boolean forceReconnect;
        synchronized (LOCK) {
            pendingDispatchRunnable = null;
            transportChanged = pendingTransportChanged;
            forceReconnect = pendingForceReconnect;
            pendingTransportChanged = false;
            pendingForceReconnect = false;
        }
        applyReconnect(transportChanged, forceReconnect);
    }

    private static void applyReconnect(boolean transportChanged, boolean forceReconnect) {
        try {
            ApplicationLoader.refreshNetworkStateSnapshot();
        } catch (Throwable ignore) {
        }
        final boolean online;
        final boolean isSlow;
        try {
            online = ApplicationLoader.isNetworkOnline();
            isSlow = FinegramCoreConfig.INSTANCE.getSlowNetworkMode();
        } catch (Throwable e) {
            FileLog.e("TswanNetworkReconnectHelper state query failed", e);
            return;
        }

        for (int i = 0; i < UserConfig.MAX_ACCOUNT_COUNT; i++) {
            try {
                if (!UserConfig.getInstance(i).isClientActivated() && i != UserConfig.selectedAccount) {
                    continue;
                }
                ConnectionsManager cm = ConnectionsManager.getInstance(i);
                if (cm == null) {
                    continue;
                }
                if (forceReconnect || transportChanged || !online) {
                    cm.reconnectOnNetworkChange(transportChanged);
                } else {
                    cm.checkConnection();
                }
                if (online) {
                    cm.resumeNetworkMaybe();
                }
                FileLoader.getInstance(i).onNetworkChanged(isSlow);
            } catch (Throwable e) {
                FileLog.e("TswanNetworkReconnectHelper reconnect failed for account " + i, e);
            }
        }
    }

    private static int computeTransportMask(NetworkCapabilities caps) {
        if (caps == null) {
            return 0;
        }
        int mask = 0;
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) mask |= 1;
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) mask |= 1 << 1;
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) mask |= 1 << 2;
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) mask |= 1 << 3;
        return mask;
    }

    private static int computeNetworkSignature(Network network, NetworkCapabilities caps) {
        int sig = computeTransportMask(caps);
        if (caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            sig |= 1 << 4;
        }
        if (network != null) {
            sig = 31 * sig + network.hashCode();
        }
        return sig;
    }
}
