package com.th3nekit.finegram.tswan;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class TswanTrackSpeedManager {

    private static final String PREFS_NAME = "tswan_track_speeds";
    private static final String KEY_SPEEDS_JSON = "speeds_json";
    private static final int MAX_ENTRIES = 1000;
    private static final float DEFAULT_SPEED = 1.0f;
    private static final float MIN_SPEED = 0.2f;
    private static final float MAX_SPEED = 10.0f;
    private static final float DEFAULT_EPSILON = 0.005f;
    private static final long SAVE_DEBOUNCE_MS = 200L;

    private static final Object LOCK = new Object();
    private static boolean loaded = false;
    private static final LinkedHashMap<String, Float> trackSpeeds = new LinkedHashMap<String, Float>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Float> eldest) {
            return size() > MAX_ENTRIES;
        }
    };

    private static final Runnable SAVE_RUNNABLE = TswanTrackSpeedManager::persistSnapshot;

    private TswanTrackSpeedManager() {
    }

    public static boolean isEnabled() {
        return TswanAppearanceConfig.getPerTrackMusicSpeedEnabled();
    }

    public static float getSpeed(MessageObject messageObject) {
        String key = buildKey(messageObject);
        if (key == null) {
            return DEFAULT_SPEED;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            Float speed = trackSpeeds.get(key);
            return speed != null ? clampSpeed(speed) : DEFAULT_SPEED;
        }
    }

    public static void setSpeed(MessageObject messageObject, float speed) {
        String key = buildKey(messageObject);
        if (key == null) {
            return;
        }
        float clamped = clampSpeed(speed);
        boolean changed;
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (Math.abs(clamped - DEFAULT_SPEED) < DEFAULT_EPSILON) {
                changed = trackSpeeds.remove(key) != null;
            } else {
                Float prev = trackSpeeds.put(key, clamped);
                changed = prev == null || Math.abs(prev - clamped) >= 0.0001f;
            }
        }
        if (changed) {
            scheduleSave();
        }
    }

    public static boolean hasCustomSpeed(MessageObject messageObject) {
        String key = buildKey(messageObject);
        if (key == null) {
            return false;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            return trackSpeeds.containsKey(key);
        }
    }

    public static void clearAll() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            trackSpeeds.clear();
        }
        scheduleSaveImmediate();
    }

    public static String buildKey(MessageObject messageObject) {
        if (messageObject == null) {
            return null;
        }
        TLRPC.Document doc = messageObject.getDocument();
        if (doc != null && doc.id != 0) {
            return "doc_" + doc.id;
        }
        String fileName = FileLoader.getDocumentFileName(doc);
        if (TextUtils.isEmpty(fileName) && messageObject.messageOwner != null && !TextUtils.isEmpty(messageObject.messageOwner.attachPath)) {
            fileName = new File(messageObject.messageOwner.attachPath).getName();
        }
        if (TextUtils.isEmpty(fileName)) {
            String moFileName = messageObject.getFileName();
            if (!TextUtils.isEmpty(moFileName) && !moFileName.startsWith("0_0")) {
                fileName = moFileName;
            }
        }
        fileName = fileName != null ? fileName.trim() : "";
        long durationSec = Math.max(0L, Math.round(messageObject.getDuration()));
        if (TextUtils.isEmpty(fileName) && durationSec <= 0) {
            return null;
        }
        return "fn_" + fileName.toLowerCase(Locale.ROOT) + "_" + durationSec;
    }

    private static float clampSpeed(float speed) {
        if (Float.isNaN(speed) || Float.isInfinite(speed)) {
            return DEFAULT_SPEED;
        }
        return Math.max(MIN_SPEED, Math.min(MAX_SPEED, speed));
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        Context context = ApplicationLoader.applicationContext;
        if (context == null) {
            return;
        }
        loaded = true;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Activity.MODE_PRIVATE);
            String json = prefs.getString(KEY_SPEEDS_JSON, null);
            if (TextUtils.isEmpty(json)) {
                return;
            }
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONArray pair = array.optJSONArray(i);
                if (pair == null || pair.length() < 2) {
                    continue;
                }
                String key = pair.optString(0, null);
                if (TextUtils.isEmpty(key)) {
                    continue;
                }
                double rawSpeed = pair.optDouble(1, DEFAULT_SPEED);
                if (Double.isNaN(rawSpeed) || Double.isInfinite(rawSpeed)) {
                    continue;
                }
                float speed = clampSpeed((float) rawSpeed);
                if (Math.abs(speed - DEFAULT_SPEED) < DEFAULT_EPSILON) {
                    continue;
                }
                trackSpeeds.put(key, speed);
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private static void scheduleSave() {
        Utilities.globalQueue.cancelRunnable(SAVE_RUNNABLE);
        Utilities.globalQueue.postRunnable(SAVE_RUNNABLE, SAVE_DEBOUNCE_MS);
    }

    private static void scheduleSaveImmediate() {
        Utilities.globalQueue.cancelRunnable(SAVE_RUNNABLE);
        Utilities.globalQueue.postRunnable(SAVE_RUNNABLE);
    }

    private static void persistSnapshot() {
        Context context = ApplicationLoader.applicationContext;
        if (context == null) {
            return;
        }
        final String[] keys;
        final float[] values;
        synchronized (LOCK) {
            if (!loaded) {
                return;
            }
            int size = trackSpeeds.size();
            keys = new String[size];
            values = new float[size];
            int idx = 0;
            for (Map.Entry<String, Float> entry : trackSpeeds.entrySet()) {
                keys[idx] = entry.getKey();
                values[idx] = entry.getValue();
                idx++;
            }
        }
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Activity.MODE_PRIVATE);
            if (keys.length == 0) {
                prefs.edit().remove(KEY_SPEEDS_JSON).apply();
                return;
            }
            JSONArray array = new JSONArray();
            for (int i = 0; i < keys.length; i++) {
                JSONArray pair = new JSONArray();
                pair.put(keys[i]);
                pair.put((double) values[i]);
                array.put(pair);
            }
            prefs.edit().putString(KEY_SPEEDS_JSON, array.toString()).apply();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }
}
