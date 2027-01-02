package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.tlgen.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Per-account local manager for hidden chats ("Спрятанные") in TswanFine.
 * Supports users, bots, groups, supergroups, channels, and secret chats.
 * Never mutates Telegram's server-side dialog lists or deletes anything on Telegram servers.
 */
public final class TswanHiddenChatsManager {

    private static final String PREFS_NAME = "tswan_hidden_chats";
    private static final String KEY_ACCOUNT_PREFIX = "hidden_dialogs_";
    private static final String KEY_BIOMETRIC_ENABLED = "biometric_enabled";

    private static final Object LOCK = new Object();
    private static final AtomicLong REVISION = new AtomicLong();
    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    @SuppressWarnings("unchecked")
    private static final AtomicReference<HashSet<Long>>[] CACHE = new AtomicReference[UserConfig.MAX_ACCOUNT_COUNT];
    private static final HashSet<Long> EMPTY = new HashSet<>(0);

    private static volatile boolean loaded;
    private static volatile boolean loading;
    private static volatile boolean biometricEnabled;

    static {
        for (int i = 0; i < UserConfig.MAX_ACCOUNT_COUNT; i++) {
            CACHE[i] = new AtomicReference<>(EMPTY);
        }
    }

    private TswanHiddenChatsManager() {
    }

    private static boolean isValidAccount(int account) {
        return account >= 0 && account < UserConfig.MAX_ACCOUNT_COUNT;
    }

    private static String accountKey(int account) {
        return KEY_ACCOUNT_PREFIX + account;
    }

    @Nullable
    private static SharedPreferences getPrefs() {
        final Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (LOCK) {
            if (loaded) {
                return;
            }
            loadLocked();
        }
    }

    private static boolean loadLocked() {
        final SharedPreferences prefs = getPrefs();
        if (prefs == null) {
            return false;
        }
        boolean anyHidden = false;
        for (int account = 0; account < UserConfig.MAX_ACCOUNT_COUNT; account++) {
            final Set<String> raw = prefs.getStringSet(accountKey(account), null);
            if (raw == null || raw.isEmpty()) {
                CACHE[account].set(EMPTY);
                continue;
            }
            final HashSet<Long> parsed = new HashSet<>(raw.size());
            for (String item : raw) {
                if (item == null || item.isEmpty()) {
                    continue;
                }
                try {
                    final long id = Long.parseLong(item);
                    if (id != 0) {
                        parsed.add(id);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            if (parsed.isEmpty()) {
                CACHE[account].set(EMPTY);
            } else {
                CACHE[account].set(parsed);
                anyHidden = true;
            }
        }
        biometricEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false);
        loaded = true;
        loading = false;
        if (anyHidden) {
            REVISION.incrementAndGet();
        }
        return anyHidden;
    }

    public static void preload() {
        if (loaded) {
            return;
        }
        synchronized (LOCK) {
            if (loaded || loading) {
                return;
            }
            loading = true;
        }
        Utilities.globalQueue.postRunnable(() -> {
            final boolean anyHidden;
            synchronized (LOCK) {
                if (loaded) {
                    loading = false;
                    return;
                }
                anyHidden = loadLocked();
            }
            if (anyHidden) {
                AndroidUtilities.runOnUIThread(() -> {
                    for (int account = 0; account < UserConfig.MAX_ACCOUNT_COUNT; account++) {
                        if (!CACHE[account].get().isEmpty()) {
                            NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.dialogsNeedReload, true);
                        }
                    }
                    notifyListenersOnly();
                });
            }
        });
    }

    public static void addListener(@NonNull Runnable listener) {
        LISTENERS.addIfAbsent(listener);
    }

    public static void removeListener(@NonNull Runnable listener) {
        LISTENERS.remove(listener);
    }

    private static void notifyListenersOnly() {
        for (Runnable listener : LISTENERS) {
            try {
                listener.run();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void notifyChanged(int account) {
        AndroidUtilities.runOnUIThread(() -> {
            if (isValidAccount(account)) {
                try {
                    NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.dialogsNeedReload, true);
                } catch (Throwable ignored) {
                }
            }
            notifyListenersOnly();
        });
    }

    private static void persistAccountLocked(int account, HashSet<Long> ids) {
        final SharedPreferences prefs = getPrefs();
        if (prefs == null) {
            return;
        }
        final SharedPreferences.Editor editor = prefs.edit();
        if (ids.isEmpty()) {
            editor.remove(accountKey(account));
        } else {
            final HashSet<String> encoded = new HashSet<>(ids.size());
            for (Long id : ids) {
                if (id != null && id != 0L) {
                    encoded.add(String.valueOf(id));
                }
            }
            editor.putStringSet(accountKey(account), encoded);
        }
        editor.apply();
    }

    public static boolean isHidden(int account, long dialogId) {
        if (dialogId == 0L || !isValidAccount(account)) {
            return false;
        }
        ensureLoaded();
        final HashSet<Long> set = CACHE[account].get();
        return !set.isEmpty() && set.contains(dialogId);
    }

    public static void hide(int account, long dialogId) {
        if (dialogId == 0L || !isValidAccount(account)) {
            return;
        }
        final boolean changed;
        synchronized (LOCK) {
            ensureLoaded();
            final HashSet<Long> current = CACHE[account].get();
            if (current.contains(dialogId)) {
                return;
            }
            final HashSet<Long> next = new HashSet<>(current.size() + 1);
            next.addAll(current);
            next.add(dialogId);
            CACHE[account].set(next);
            REVISION.incrementAndGet();
            persistAccountLocked(account, next);
            changed = true;
        }
        if (changed) {
            notifyChanged(account);
        }
    }

    public static void hideAll(int account, @Nullable Collection<Long> dialogIds) {
        if (dialogIds == null || dialogIds.isEmpty() || !isValidAccount(account)) {
            return;
        }
        final boolean changed;
        synchronized (LOCK) {
            ensureLoaded();
            final HashSet<Long> current = CACHE[account].get();
            HashSet<Long> next = null;
            for (Long id : dialogIds) {
                if (id == null || id == 0L || current.contains(id)) {
                    continue;
                }
                if (next == null) {
                    next = new HashSet<>(current.size() + dialogIds.size());
                    next.addAll(current);
                }
                next.add(id);
            }
            if (next == null) {
                return;
            }
            CACHE[account].set(next);
            REVISION.incrementAndGet();
            persistAccountLocked(account, next);
            changed = true;
        }
        if (changed) {
            notifyChanged(account);
        }
    }

    public static void unhide(int account, long dialogId) {
        if (dialogId == 0L || !isValidAccount(account)) {
            return;
        }
        final boolean changed;
        synchronized (LOCK) {
            ensureLoaded();
            final HashSet<Long> current = CACHE[account].get();
            if (!current.contains(dialogId)) {
                return;
            }
            final HashSet<Long> next;
            if (current.size() == 1) {
                next = EMPTY;
            } else {
                next = new HashSet<>(current);
                next.remove(dialogId);
            }
            CACHE[account].set(next);
            REVISION.incrementAndGet();
            persistAccountLocked(account, next);
            changed = true;
        }
        if (changed) {
            notifyChanged(account);
        }
    }

    public static void unhideAll(int account, @Nullable Collection<Long> dialogIds) {
        if (dialogIds == null || dialogIds.isEmpty() || !isValidAccount(account)) {
            return;
        }
        final boolean changed;
        synchronized (LOCK) {
            ensureLoaded();
            final HashSet<Long> current = CACHE[account].get();
            if (current.isEmpty()) {
                return;
            }
            HashSet<Long> next = null;
            for (Long id : dialogIds) {
                if (id == null || id == 0L || !current.contains(id)) {
                    continue;
                }
                if (next == null) {
                    next = new HashSet<>(current);
                }
                next.remove(id);
            }
            if (next == null) {
                return;
            }
            final HashSet<Long> finalSet = next.isEmpty() ? EMPTY : next;
            CACHE[account].set(finalSet);
            REVISION.incrementAndGet();
            persistAccountLocked(account, finalSet);
            changed = true;
        }
        if (changed) {
            notifyChanged(account);
        }
    }

    public static boolean toggle(int account, long dialogId) {
        if (dialogId == 0L || !isValidAccount(account)) {
            return false;
        }
        final boolean nowHidden;
        synchronized (LOCK) {
            ensureLoaded();
            final HashSet<Long> current = CACHE[account].get();
            final HashSet<Long> next;
            if (current.contains(dialogId)) {
                nowHidden = false;
                if (current.size() == 1) {
                    next = EMPTY;
                } else {
                    next = new HashSet<>(current);
                    next.remove(dialogId);
                }
            } else {
                nowHidden = true;
                next = new HashSet<>(current.size() + 1);
                next.addAll(current);
                next.add(dialogId);
            }
            CACHE[account].set(next);
            REVISION.incrementAndGet();
            persistAccountLocked(account, next);
        }
        notifyChanged(account);
        return nowHidden;
    }

    @NonNull
    public static ArrayList<Long> getHiddenDialogIds(int account) {
        if (!isValidAccount(account)) {
            return new ArrayList<>();
        }
        ensureLoaded();
        final HashSet<Long> set = CACHE[account].get();
        if (set.isEmpty()) {
            return new ArrayList<>();
        }
        final ArrayList<Long> snapshot = new ArrayList<>(set);
        Collections.sort(snapshot);
        return snapshot;
    }

    public static int getCount(int account) {
        if (!isValidAccount(account)) {
            return 0;
        }
        ensureLoaded();
        return CACHE[account].get().size();
    }

    public static boolean isEmpty(int account) {
        if (!isValidAccount(account)) {
            return true;
        }
        ensureLoaded();
        return CACHE[account].get().isEmpty();
    }

    public static long getRevision() {
        ensureLoaded();
        return REVISION.get();
    }

    @NonNull
    public static ArrayList<TLGen_Dialog> filterVisibleDialogs(int account, @Nullable ArrayList<TLGen_Dialog> source) {
        if (source == null) {
            return new ArrayList<>();
        }
        if (source.isEmpty() || !isValidAccount(account)) {
            return source;
        }
        ensureLoaded();
        final HashSet<Long> hidden = CACHE[account].get();
        if (hidden.isEmpty()) {
            return source;
        }
        ArrayList<TLGen_Dialog> visible = null;
        final int size = source.size();
        for (int i = 0; i < size; i++) {
            final TLGen_Dialog dialog = source.get(i);
            if (dialog != null && hidden.contains(dialog.id)) {
                if (visible == null) {
                    visible = new ArrayList<>(size - 1);
                    if (i > 0) {
                        visible.addAll(source.subList(0, i));
                    }
                }
            } else if (visible != null) {
                visible.add(dialog);
            }
        }
        return visible != null ? visible : source;
    }

    public static boolean hidesSearchResult(int account, @Nullable Object obj) {
        if (obj == null || !isValidAccount(account)) {
            return false;
        }
        ensureLoaded();
        final HashSet<Long> hidden = CACHE[account].get();
        if (hidden.isEmpty()) {
            return false;
        }
        if (obj instanceof TLGen_Dialog) {
            return hidden.contains(((TLGen_Dialog) obj).id);
        }
        if (obj instanceof TLGen_User) {
            return hidden.contains(((TLGen_User) obj).id);
        }
        if (obj instanceof TLGen_Chat) {
            return hidden.contains(-((TLGen_Chat) obj).id);
        }
        if (obj instanceof TLRPC.EncryptedChat) {
            return hidden.contains(DialogObject.makeEncryptedDialogId(((TLRPC.EncryptedChat) obj).id));
        }
        if (obj instanceof TLGen_Peer) {
            final long did = DialogObject.getPeerDialogId((TLGen_Peer) obj);
            return did != 0L && hidden.contains(did);
        }
        if (obj instanceof TLGen_TopPeer) {
            final TLGen_Peer peer = ((TLGen_TopPeer) obj).peer;
            if (peer != null) {
                final long did = DialogObject.getPeerDialogId(peer);
                return did != 0L && hidden.contains(did);
            }
        }
        return false;
    }

    @NonNull
    public static ArrayList<TLGen_TopPeer> visibleHints(int account, @Nullable ArrayList<TLGen_TopPeer> hints) {
        if (hints == null) {
            return new ArrayList<>();
        }
        if (hints.isEmpty() || !isValidAccount(account)) {
            return hints;
        }
        ensureLoaded();
        final HashSet<Long> hidden = CACHE[account].get();
        if (hidden.isEmpty()) {
            return hints;
        }
        ArrayList<TLGen_TopPeer> visible = null;
        final int size = hints.size();
        for (int i = 0; i < size; i++) {
            final TLGen_TopPeer hint = hints.get(i);
            final long did = (hint != null && hint.peer != null) ? DialogObject.getPeerDialogId(hint.peer) : 0L;
            if (did != 0L && hidden.contains(did)) {
                if (visible == null) {
                    visible = new ArrayList<>(size - 1);
                    if (i > 0) {
                        visible.addAll(hints.subList(0, i));
                    }
                }
            } else if (visible != null) {
                visible.add(hint);
            }
        }
        return visible != null ? visible : hints;
    }

    public static boolean isBiometricEnabled() {
        ensureLoaded();
        return biometricEnabled;
    }

    public static void setBiometricEnabled(boolean enabled) {
        synchronized (LOCK) {
            ensureLoaded();
            if (biometricEnabled == enabled) {
                return;
            }
            biometricEnabled = enabled;
            final SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply();
            }
        }
        AndroidUtilities.runOnUIThread(TswanHiddenChatsManager::notifyListenersOnly);
    }
}
