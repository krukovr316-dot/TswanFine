package com.th3nekit.finegram.tswan;

import android.os.SystemClock;

import org.telegram.messenger.FileLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.ui.CacheControlActivity;

import java.io.File;

/**
 * Guards downloaded music tracks from accidental deletion during manual and
 * automatic cache cleanup when {@link TswanAppearanceConfig#getProtectMusicCache()}
 * is enabled.
 *
 * Note on Telegram directory/type constants:
 * - {@link CacheControlActivity#TYPE_MUSIC} is {@code 3} (cache category enum).
 * - {@link FileLoader#MEDIA_DIR_DOCUMENT} is also {@code 3} (directory enum).
 *   Always call {@link #isProtectedForCacheType(File, int)} for cache category
 *   values and {@link #isProtectedForDirType(File, int)} for {@code FileLoader.MEDIA_DIR_*}
 *   values so the two enum spaces are never confused.
 * - {@link FileLoader#MEDIA_DIR_AUDIO} ("Telegram Audio") holds voice notes
 *   (.ogg) and WebFile audio/* entries, whereas music tracks (.mp3, .m4a, .flac,
 *   etc.) are normally stored in MEDIA_DIR_DOCUMENT ("Telegram Documents") and
 *   MEDIA_DIR_FILES ("Telegram Files").
 */
public final class TswanMusicCacheGuard {

    private static final String AUDIO_DIR_SEGMENT = "Telegram Audio";
    private static final long AUDIO_DIR_CACHE_TTL_MS = 5000L;
    private static volatile String cachedAudioDirPath;
    private static volatile long cachedAudioDirAt;

    private static final String[] PROTECTED_EXTENSIONS = {
            ".mp3",
            ".flac",
            ".m4a",
            ".aac",
            ".wav",
            ".alac"
    };

    private static final String[] TEMP_EXTENSIONS = {
            ".tmp",
            ".temp",
            ".preload",
            ".part"
    };

    private TswanMusicCacheGuard() {
    }

    public static boolean isEnabled() {
        try {
            return TswanAppearanceConfig.getProtectMusicCache();
        } catch (Throwable ignore) {
            return true;
        }
    }

    /**
     * Returns true for {@link CacheControlActivity#TYPE_MUSIC}.
     * Do NOT pass {@code FileLoader.MEDIA_DIR_*} constants here.
     */
    public static boolean isMusicCategory(int cacheMediaType) {
        return cacheMediaType == CacheControlActivity.TYPE_MUSIC;
    }

    /**
     * Case-insensitive, allocation-free check for protected music extensions.
     * Deliberately excludes .ogg/.opus so Telegram voice messages are not
     * blindly treated as music everywhere.
     */
    public static boolean isProtectedMusicExtension(String pathOrName) {
        if (pathOrName == null || pathOrName.isEmpty()) {
            return false;
        }
        for (int i = 0; i < PROTECTED_EXTENSIONS.length; i++) {
            if (endsWithIgnoreCase(pathOrName, PROTECTED_EXTENSIONS[i])) {
                return true;
            }
        }
        return false;
    }

    public static boolean isInAudioDirectory(File file) {
        return file != null && isInAudioDirectory(file.getPath());
    }

    public static boolean isInAudioDirectory(String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }
        try {
            final long now = SystemClock.elapsedRealtime();
            String audioPath = cachedAudioDirPath;
            if (audioPath == null || now - cachedAudioDirAt >= AUDIO_DIR_CACHE_TTL_MS) {
                File audioDir = FileLoader.checkDirectory(FileLoader.MEDIA_DIR_AUDIO);
                audioPath = audioDir != null ? audioDir.getPath() : null;
                if (audioPath != null) {
                    cachedAudioDirPath = audioPath;
                    cachedAudioDirAt = now;
                }
            }
            if (audioPath != null && isSameOrInsideDir(path, audioPath)) {
                return true;
            }
        } catch (Throwable ignore) {
        }
        return hasAudioSegment(path);
    }

    /**
     * True when protection is enabled and the file is either a protected music
     * extension or a non-temporary file inside the Telegram Audio directory.
     */
    public static boolean isProtectedFile(File file) {
        if (file == null || !isEnabled()) {
            return false;
        }
        String name = file.getName();
        if (isTempOrMetaFileName(name)) {
            return false;
        }
        return isProtectedMusicExtension(name) || isInAudioDirectory(file.getPath());
    }

    /**
     * Variant for cache category constants ({@code CacheControlActivity.TYPE_*}).
     */
    public static boolean isProtectedForCacheType(File file, int cacheType) {
        if (!isEnabled()) {
            return false;
        }
        return isMusicCategory(cacheType) || isProtectedFile(file);
    }

    /**
     * Variant for directory constants ({@code FileLoader.MEDIA_DIR_*}).
     */
    public static boolean isProtectedForDirType(File file, int dirType) {
        if (!isEnabled()) {
            return false;
        }
        if (dirType == FileLoader.MEDIA_DIR_AUDIO) {
            return file == null || !isTempOrMetaFileName(file.getName());
        }
        return isProtectedFile(file);
    }

    /**
     * Variant for manual per-chat / per-file cache clearing UI, where the user
     * can explicitly select {@link CacheControlActivity#TYPE_VOICE} (.ogg voice
     * notes stored in Telegram Audio) while music tracks stay protected.
     */
    public static boolean isProtectedForManualCacheItem(File file, int cacheType) {
        if (!isEnabled()) {
            return false;
        }
        if (isMusicCategory(cacheType)) {
            return true;
        }
        if (file == null) {
            return false;
        }
        String name = file.getName();
        if (isTempOrMetaFileName(name)) {
            return false;
        }
        if (isProtectedMusicExtension(name)) {
            return true;
        }
        return cacheType != CacheControlActivity.TYPE_VOICE && isInAudioDirectory(file.getPath());
    }

    public static String getProtectedNotice() {
        try {
            String lang = LocaleController.getInstance().getCurrentLocale().getLanguage();
            if ("ru".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang) || "be".equalsIgnoreCase(lang)) {
                return "Защита кэша музыки включена";
            }
        } catch (Throwable ignore) {
        }
        return "Music cache protection is enabled";
    }

    private static boolean isTempOrMetaFileName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        if (".nomedia".equalsIgnoreCase(name)) {
            return true;
        }
        for (int i = 0; i < TEMP_EXTENSIONS.length; i++) {
            if (endsWithIgnoreCase(name, TEMP_EXTENSIONS[i])) {
                return true;
            }
        }
        return false;
    }

    private static boolean endsWithIgnoreCase(String value, String suffix) {
        int valueLen = value.length();
        int suffixLen = suffix.length();
        if (valueLen < suffixLen) {
            return false;
        }
        return value.regionMatches(true, valueLen - suffixLen, suffix, 0, suffixLen);
    }

    private static boolean isSameOrInsideDir(String path, String dirPath) {
        if (path == null || dirPath == null || dirPath.isEmpty()) {
            return false;
        }
        int dirLen = dirPath.length();
        while (dirLen > 1 && isPathSeparator(dirPath.charAt(dirLen - 1))) {
            dirLen--;
        }
        if (path.length() < dirLen) {
            return false;
        }
        if (!path.regionMatches(true, 0, dirPath, 0, dirLen)) {
            return false;
        }
        return path.length() == dirLen || isPathSeparator(path.charAt(dirLen));
    }

    private static boolean hasAudioSegment(String path) {
        int segLen = AUDIO_DIR_SEGMENT.length();
        int len = path.length();
        int from = 0;
        while (from <= len - segLen) {
            int idx = indexOfIgnoreCase(path, AUDIO_DIR_SEGMENT, from);
            if (idx < 0) {
                return false;
            }
            boolean leftOk = idx == 0 || isPathSeparator(path.charAt(idx - 1));
            int after = idx + segLen;
            boolean rightOk = after == len || isPathSeparator(path.charAt(after));
            if (leftOk && rightOk) {
                return true;
            }
            from = idx + 1;
        }
        return false;
    }

    private static int indexOfIgnoreCase(String haystack, String needle, int fromIndex) {
        int hayLen = haystack.length();
        int needleLen = needle.length();
        int max = hayLen - needleLen;
        for (int i = fromIndex; i <= max; i++) {
            if (haystack.regionMatches(true, i, needle, 0, needleLen)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isPathSeparator(char c) {
        return c == '/' || c == '\\';
    }
}
