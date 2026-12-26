package com.th3nekit.finegram.tswan;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Thread-safe persistent storage for local pinned dialogs beyond Telegram's server limit.
 *
 * <p>Entries are isolated by {@code (account, folderId)}, preserve insertion order,
 * and are persisted immediately via {@link SharedPreferences.Editor#commit()} on mutations.
 * Reads and sorting use immutable per-folder order maps rebuilt only on mutation so hot paths
 * never allocate, never block on disk I/O, and never violate TimSort's comparison contract.
 */
public final class TswanLocalPinsManager {

    private static final String PREFS_NAME = "tswan_local_pins";
    private static final String KEY_PREFIX = "pins_";
    private static final int MAX_TOTAL_PINS = 50;

    private static final Object LOCK = new Object();
    private static volatile boolean loaded = false;
    private static final Map<String, ArrayList<Long>> pinLists = new HashMap<>();
    private static final Map<String, Map<Long, Integer>> orderMaps = new HashMap<>();
    private static volatile Map<String, Map<Long, Integer>> orderMapsSnapshot = Collections.emptyMap();
    private static final String[] MAIN_FOLDER_KEYS = new String[UserConfig.MAX_ACCOUNT_COUNT];
    private static final String[] ARCHIVE_FOLDER_KEYS = new String[UserConfig.MAX_ACCOUNT_COUNT];

    static {
        for (int i = 0; i < UserConfig.MAX_ACCOUNT_COUNT; i++) {
            MAIN_FOLDER_KEYS[i] = KEY_PREFIX + i + "_0";
            ARCHIVE_FOLDER_KEYS[i] = KEY_PREFIX + i + "_1";
        }
    }

    private TswanLocalPinsManager() {
    }

    public static boolean isEnabled() {
        try {
            if (ApplicationLoader.applicationContext == null) {
                return true;
            }
            return TswanAppearanceConfig.getUnlimitedLocalPinsEnabled();
        } catch (Throwable t) {
            FileLog.e(t);
            return true;
        }
    }

    public static int getTotalPinLimit() {
        return MAX_TOTAL_PINS;
    }

    public static boolean isLocallyPinned(int account, int folderId, long dialogId) {
        return getLocalPinOrder(account, folderId, dialogId) >= 0;
    }

    public static int getLocalPinOrder(int account, int folderId, long dialogId) {
        if (!isValidArgs(account, folderId) || dialogId == 0) {
            return -1;
        }
        Map<String, Map<Long, Integer>> snapshot = loaded ? orderMapsSnapshot : loadAndGetOrderSnapshot();
        Map<Long, Integer> map = snapshot.get(makeKey(account, folderId));
        if (map == null) {
            return -1;
        }
        Integer order = map.get(dialogId);
        return order != null ? order : -1;
    }

    /**
     * Returns an immutable {@code dialogId -> orderIndex} snapshot for sorting.
     * Safe to read outside {@link #LOCK} without risk of {@code ConcurrentModificationException}
     * or comparator contract violations during {@code Collections.sort}.
     */
    public static Map<Long, Integer> getLocalPinOrderMap(int account, int folderId) {
        if (!isValidArgs(account, folderId)) {
            return Collections.emptyMap();
        }
        Map<String, Map<Long, Integer>> snapshot = loaded ? orderMapsSnapshot : loadAndGetOrderSnapshot();
        Map<Long, Integer> map = snapshot.get(makeKey(account, folderId));
        return map != null ? map : Collections.emptyMap();
    }

    private static Map<String, Map<Long, Integer>> loadAndGetOrderSnapshot() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return orderMapsSnapshot;
        }
    }

    public static boolean hasAnyLocalPins(int account) {
        if (!isValidAccount(account)) {
            return false;
        }
        final String accountPrefix = KEY_PREFIX + account + "_";
        synchronized (LOCK) {
            ensureLoadedLocked();
            for (Map.Entry<String, ArrayList<Long>> entry : pinLists.entrySet()) {
                if (entry.getKey().startsWith(accountPrefix) && !entry.getValue().isEmpty()) {
                    return true;
                }
            }
            return false;
        }
    }

    public static int getLocalPinnedCount(int account, int folderId) {
        if (!isValidArgs(account, folderId)) {
            return 0;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            ArrayList<Long> list = pinLists.get(makeKey(account, folderId));
            return list != null ? list.size() : 0;
        }
    }

    public static List<Long> getLocalPinnedIds(int account, int folderId) {
        if (!isValidArgs(account, folderId)) {
            return new ArrayList<>();
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            ArrayList<Long> list = pinLists.get(makeKey(account, folderId));
            if (list == null || list.isEmpty()) {
                return new ArrayList<>();
            }
            return new ArrayList<>(list);
        }
    }

    public static boolean addLocalPin(int account, int folderId, long dialogId) {
        return addLocalPin(account, folderId, dialogId, 0);
    }

    public static boolean addLocalPin(int account, int folderId, long dialogId, int serverPinnedCount) {
        if (!isValidArgs(account, folderId) || dialogId == 0) {
            return false;
        }
        if (ApplicationLoader.applicationContext == null) {
            return false;
        }
        final int safeServerCount = Math.max(0, serverPinnedCount);
        synchronized (LOCK) {
            ensureLoadedLocked();
            String key = makeKey(account, folderId);
            ArrayList<Long> list = pinLists.get(key);
            if (list == null) {
                list = new ArrayList<>();
            }
            if (list.contains(dialogId)) {
                return false;
            }
            if (safeServerCount + list.size() >= MAX_TOTAL_PINS) {
                return false;
            }
            list.add(dialogId);
            pinLists.put(key, list);
            rebuildOrderMapLocked(key, list);
            saveKeyLocked(key, list);
            return true;
        }
    }

    public static boolean removeLocalPin(int account, int folderId, long dialogId) {
        if (!isValidArgs(account, folderId) || dialogId == 0) {
            return false;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            String key = makeKey(account, folderId);
            ArrayList<Long> list = pinLists.get(key);
            if (list == null || list.isEmpty()) {
                return false;
            }
            boolean removed = list.remove(Long.valueOf(dialogId));
            if (!removed) {
                return false;
            }
            if (list.isEmpty()) {
                pinLists.remove(key);
                orderMaps.remove(key);
                publishOrderSnapshotLocked();
            } else {
                rebuildOrderMapLocked(key, list);
            }
            saveKeyLocked(key, list);
            return true;
        }
    }

    public static boolean removeFromAllFolders(int account, long dialogId) {
        if (!isValidAccount(account) || dialogId == 0) {
            return false;
        }
        final String accountPrefix = KEY_PREFIX + account + "_";
        synchronized (LOCK) {
            ensureLoadedLocked();
            ArrayList<String> keysToSave = null;
            ArrayList<String> keysToRemove = null;
            for (Map.Entry<String, ArrayList<Long>> entry : pinLists.entrySet()) {
                String key = entry.getKey();
                if (!key.startsWith(accountPrefix)) {
                    continue;
                }
                ArrayList<Long> list = entry.getValue();
                if (list.remove(Long.valueOf(dialogId))) {
                    if (list.isEmpty()) {
                        if (keysToRemove == null) {
                            keysToRemove = new ArrayList<>();
                        }
                        keysToRemove.add(key);
                    } else {
                        rebuildOrderMapLocked(key, list);
                        if (keysToSave == null) {
                            keysToSave = new ArrayList<>();
                        }
                        keysToSave.add(key);
                    }
                }
            }
            if (keysToRemove == null && keysToSave == null) {
                return false;
            }
            if (keysToRemove != null) {
                for (int i = 0; i < keysToRemove.size(); i++) {
                    String key = keysToRemove.get(i);
                    pinLists.remove(key);
                    orderMaps.remove(key);
                }
                publishOrderSnapshotLocked();
            }
            commitBatchLocked(keysToSave, keysToRemove);
            return true;
        }
    }

    public static boolean isEffectivelyPinned(int account, int folderId, TLRPC.Dialog dialog) {
        if (dialog == null) {
            return false;
        }
        return dialog.pinned || (isEnabled() && isLocallyPinned(account, folderId, dialog.id));
    }

    public static boolean isLocallyPinnedOnly(int account, int folderId, TLRPC.Dialog dialog) {
        if (dialog == null || dialog.pinned) {
            return false;
        }
        return isEnabled() && isLocallyPinned(account, folderId, dialog.id);
    }

    private static boolean isValidAccount(int account) {
        return account >= 0 && account < UserConfig.MAX_ACCOUNT_COUNT;
    }

    private static boolean isValidArgs(int account, int folderId) {
        return isValidAccount(account) && folderId >= 0;
    }

    private static String makeKey(int account, int folderId) {
        if (folderId == 0) {
            return MAIN_FOLDER_KEYS[account];
        }
        if (folderId == 1) {
            return ARCHIVE_FOLDER_KEYS[account];
        }
        return KEY_PREFIX + account + "_" + folderId;
    }

    private static void rebuildOrderMapLocked(String key, ArrayList<Long> list) {
        if (list == null || list.isEmpty()) {
            orderMaps.remove(key);
        } else {
            HashMap<Long, Integer> map = new HashMap<>(list.size() * 2);
            for (int i = 0, n = list.size(); i < n; i++) {
                map.put(list.get(i), i);
            }
            orderMaps.put(key, Collections.unmodifiableMap(map));
        }
        publishOrderSnapshotLocked();
    }

    private static void publishOrderSnapshotLocked() {
        orderMapsSnapshot = orderMaps.isEmpty()
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new HashMap<>(orderMaps));
    }

    private static SharedPreferences getPrefsLocked() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        SharedPreferences prefs = getPrefsLocked();
        if (prefs == null) {
            return;
        }
        try {
            Map<String, ?> all = prefs.getAll();
            if (all != null) {
                for (Map.Entry<String, ?> entry : all.entrySet()) {
                    String key = entry.getKey();
                    if (key == null || !key.startsWith(KEY_PREFIX)) {
                        continue;
                    }
                    if (!isValidKey(key)) {
                        continue;
                    }
                    Object value = entry.getValue();
                    if (!(value instanceof String)) {
                        continue;
                    }
                    String raw = (String) value;
                    if (TextUtils.isEmpty(raw)) {
                        continue;
                    }
                    ArrayList<Long> list = new ArrayList<>();
                    Set<Long> seen = new HashSet<>();
                    String[] parts = raw.split(",");
                    for (int i = 0; i < parts.length && list.size() < MAX_TOTAL_PINS; i++) {
                        String part = parts[i].trim();
                        if (part.isEmpty()) {
                            continue;
                        }
                        try {
                            long dialogId = Long.parseLong(part);
                            if (dialogId != 0 && seen.add(dialogId)) {
                                list.add(dialogId);
                            }
                        } catch (NumberFormatException ignore) {
                        }
                    }
                    if (!list.isEmpty()) {
                        pinLists.put(key, list);
                        HashMap<Long, Integer> map = new HashMap<>(list.size() * 2);
                        for (int i = 0, n = list.size(); i < n; i++) {
                            map.put(list.get(i), i);
                        }
                        orderMaps.put(key, Collections.unmodifiableMap(map));
                    }
                }
            }
            publishOrderSnapshotLocked();
            loaded = true;
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }

    private static boolean isValidKey(String key) {
        String suffix = key.substring(KEY_PREFIX.length());
        int sep = suffix.indexOf('_');
        if (sep <= 0 || sep >= suffix.length() - 1) {
            return false;
        }
        try {
            int account = Integer.parseInt(suffix.substring(0, sep));
            int folderId = Integer.parseInt(suffix.substring(sep + 1));
            return isValidArgs(account, folderId);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String serializeList(ArrayList<Long> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(list.size() * 12);
        for (int i = 0, n = list.size(); i < n; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(list.get(i));
        }
        return sb.toString();
    }

    private static void saveKeyLocked(String key, ArrayList<Long> list) {
        SharedPreferences prefs = getPrefsLocked();
        if (prefs == null) {
            return;
        }
        try {
            SharedPreferences.Editor editor = prefs.edit();
            if (list == null || list.isEmpty()) {
                editor.remove(key);
            } else {
                editor.putString(key, serializeList(list));
            }
            editor.commit();
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }

    private static void commitBatchLocked(ArrayList<String> keysToSave, ArrayList<String> keysToRemove) {
        SharedPreferences prefs = getPrefsLocked();
        if (prefs == null) {
            return;
        }
        try {
            SharedPreferences.Editor editor = prefs.edit();
            if (keysToSave != null) {
                for (int i = 0; i < keysToSave.size(); i++) {
                    String key = keysToSave.get(i);
                    ArrayList<Long> list = pinLists.get(key);
                    if (list == null || list.isEmpty()) {
                        editor.remove(key);
                    } else {
                        editor.putString(key, serializeList(list));
                    }
                }
            }
            if (keysToRemove != null) {
                for (int i = 0; i < keysToRemove.size(); i++) {
                    editor.remove(keysToRemove.get(i));
                }
            }
            editor.commit();
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }
}
