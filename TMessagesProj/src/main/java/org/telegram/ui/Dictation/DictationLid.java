// [DICTATION] tinylid (in tinyasr, github.com/dkaraush/tinyasr): spoken language identification on-device (now 78 languages + "other";
// older models: 58 + yue + "other", 15 + "other", 125 + "nospeech"), a 4-bit Whisper-tiny encoder linked into the native library. Its weights (~4.4 MB) are not in the APK: they come from the server as a
// Document (DictationModels, "tinylid"; a retrained model arrives by itself; a model the compiled code can't read is
// rejected by tinylid_load) when tinyasr runs with Auto-Detect (dictation, voice messages, call captions), and checked
// for an update at most once a day. The model loads on its own thread; predictions run there too.
package org.telegram.ui.Dictation;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.Utilities;
import org.telegram.tlgen.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class DictationLid {

    private static final String FILE_NAME = "tinylid.bin";
    private static final long MODEL_BYTES = 4_400_000L; // until the server says
    private static final long UPDATE_CHECK_PERIOD = 60 * 60 * 1000L; // checked when used, not more often than this
    private static final int MAX_SPEECH_BYTES = 30_000 * 32; // cap tinylid to 30 s of 16 kHz PCM16 speech

    public interface Result {

        void done(float[] probs, long ms, int speechMs);
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor(r -> new Thread(r, "DictationLid")); // load + predict (a dictation's beside tinyasr's cores, see nativePredict)
    private static final ExecutorService downloader = Executors.newSingleThreadExecutor();
    private static volatile long model;
    private static volatile String[] languages;
    private static boolean loadStarted;
    private static volatile boolean downloading, loading;
    private static volatile boolean updating;
    private static final Object loadLock = new Object();
    // on the executor: the model handle given Silero VAD (see vad), and the VAD file a handle couldn't take
    private static long vadModel, vadFailedModel, vadFailedStamp;

    private DictationLid() {}

    private static File file(Context context) {
        return new File(context.getFilesDir(), FILE_NAME);
    }

    /** tinyasr is about to run: with Auto-Detect or several languages picked, tinylid picks its language — have the
     *  model and load it. */
    public static void ensureForAsr(Context context) {
        if (DictationAsr.isLidPicking()) ensure(context);
    }


    public static void ensureForFile(Context context) {
        ensure(context);
    }

    /** A language model was downloaded or updated by hand in settings: ensure tinylid is downloaded/updated too, even
     *  with auto-download disabled. */
    public static void ensureManual(Context context) {
        if (context == null) return;
        ensure(context, true, true);
    }

    /** App startup: if the user previously downloaded any language model manually, download or update tinylid even if
     *  auto-download is disabled (without preloading it into memory). */
    public static void ensureOnStartup(Context context) {
        if (context == null || !DictationAsr.anyManualDownloaded()) return;
        ensure(context, true, false);
    }

    private static void ensure(Context context) {
        ensure(context, DictationAsr.anyManualDownloaded(), true);
    }

    private static void ensure(Context context, boolean force, boolean preload) {
        final Context app = context.getApplicationContext();
        final File f = file(app);
        final SharedPreferences prefs = MessagesController.getGlobalMainSettings();
        final boolean due = System.currentTimeMillis() - prefs.getLong("tinylid_checked", 0) > UPDATE_CHECK_PERIOD;
        if (preload && f.exists()) preload(app);
        if (!f.exists() && !force && !DictationModels.canAutoDownload()) return; // auto-download off: not by itself
        // tinylid is about to be used: the list known so far has another Document for it — the new model now (online: a
        // voice message waits for it, see awaitLoad); else the server is asked about it again (once an hour)
        final boolean updated = DictationModels.hasUpdate(DictationModels.find(DictationModels.cachedList(), DictationModels.LID), f);
        if (!f.exists() || due || updated) download(app, updated && org.telegram.messenger.ApplicationLoader.isNetworkOnline());
    }


    public static void preload(Context context) {
        if (loadStarted) return;
        final File f = file(context.getApplicationContext());
        if (!f.exists()) return;
        loadStarted = true;
        loading = true;
        executor.execute(() -> load(f));
    }


    private static void load(File f) {
        final long t0 = SystemClock.elapsedRealtime();
        try (InputStream in = new FileInputStream(f)) {
            final byte[] bytes = new byte[(int) f.length()];
            int o = 0, n;
            while (o < bytes.length && (n = in.read(bytes, o, bytes.length - o)) > 0) o += n;
            final long m = nativeLoad(bytes);
            if (m == 0) {
                FileLog.e("Dictation: tinylid: model rejected (" + f.length() + " bytes)");
                return;
            }
            final long old = model;
            languages = nativeLanguages(m);
            model = m;
            if (old != 0) nativeFree(old);
            FileLog.d("Dictation: tinylid: loaded " + languages.length + " classes in " + (SystemClock.elapsedRealtime() - t0) + " ms");
        } catch (Throwable e) {
            FileLog.e("Dictation: tinylid: load failed", e); // no native part on this build
        } finally {
            loading = false;
            loaded();
        }
    }

    private static void loaded() {
        synchronized (loadLock) {
            loadLock.notifyAll();
        }
    }


    public static boolean awaitLoad(long timeoutMs) {
        final long end = SystemClock.elapsedRealtime() + timeoutMs;
        synchronized (loadLock) {
            long left;
            while ((model == 0 || updating) && (downloading || loading) && (left = end - SystemClock.elapsedRealtime()) > 0) {
                try {
                    loadLock.wait(left);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
        return model != 0;
    }


    private static void download(Context app, boolean known) {
        if (downloading) return;
        downloading = true;
        updating = known;
        final File f = file(app);
        if (!f.exists()) DictationAsr.missingStart(FILE_NAME, Math.max(DictationModels.size(DictationModels.LID), MODEL_BYTES));
        downloader.execute(() -> {
            final SharedPreferences prefs = MessagesController.getGlobalMainSettings();
            final long[] lastNotify = {0};
            boolean reloading = false;
            try {
                final TLGen_TranscriptionModel entry = DictationModels.find(DictationModels.fresh(), DictationModels.LID);
                if (entry == null && !f.exists()) FileLog.d("Dictation: tinylid: not on the server");
                if (DictationModels.hasUpdate(entry, f)) FileLog.d("Dictation: tinylid: a newer model on the server, updating");
                final int r = DictationModels.download(entry, f, true, (read, total) -> {
                    DictationAsr.missingProgress(FILE_NAME, read, total);
                    final long now = SystemClock.elapsedRealtime();
                    if (now - lastNotify[0] > 100) {
                        lastNotify[0] = now;
                        DictationAsr.notifyChanged();
                    }
                });
                if (r >= 0) prefs.edit().putLong("tinylid_checked", System.currentTimeMillis()).apply();
                if (r > 0) {
                    loadStarted = true;
                    loading = true;
                    reloading = true;
                    executor.execute(() -> {
                        load(f);
                        updating = false;
                        loaded();
                    });
                }
            } catch (Throwable e) {
                FileLog.e("Dictation: tinylid: download failed", e);
            } finally {
                if (!reloading) updating = false;
                downloading = false;
                loaded();
                DictationAsr.missingEnd(FILE_NAME);
            }
        });
    }


    static void delete(Context context) {
        final File f = file(context.getApplicationContext());
        f.delete();
        DictationModels.forget(f);
        MessagesController.getGlobalMainSettings().edit().remove("tinylid_etag").remove("tinylid_checked").remove("tinylid_lang").apply();
        loadStarted = false;
        executor.execute(() -> {
            final long m = model;
            model = 0;
            if (m != 0) nativeFree(m);
        });
    }

    public static boolean isReady() {
        return model != 0;
    }

    public static String[] languages() {
        return languages;
    }

    /**
     * 16 kHz mono PCM16 LE → the speech in it only (pauses, noise and music cut out: Silero VAD, see speech); with at least
     * {@code minSpeechMs} of it, its language in fast mode (only the real audio, no padding to 30 s). Beside tinyasr (a
     * dictation, a call's captions: it has the fast cores): on threads on the cores it doesn't take, where there are such.
     */
    public static void predict(byte[] pcm, int minSpeechMs, Result result) {
        predict(pcm, minSpeechMs, null, result);
    }


    public static void predict(byte[] pcm, int minSpeechMs, String allowed, Result result) {
        if (model == 0) return;
        executor.execute(() -> {
            final long m = model;
            if (m == 0) return;
            final long t0 = SystemClock.elapsedRealtime();
            final byte[] speech = speech(m, pcm, false);
            final int len = Math.min(speech.length, MAX_SPEECH_BYTES);
            final int speechMs = len / 32;
            if (speechMs < minSpeechMs) {
                AndroidUtilities.runOnUIThread(() -> result.done(null, 0, speechMs));
                return;
            }
            final float[] probs = new float[languages.length];
            final boolean ok = nativePredict(m, speech, 0, len, false, false, probs);
            if (ok && allowed != null && !allowed.isEmpty()) nativeRestrict(m, probs, allowed);
            final long ms = SystemClock.elapsedRealtime() - t0;
            FileLog.d("Dictation: tinylid: " + speechMs + " ms of speech heard in " + ms + " ms");
            AndroidUtilities.runOnUIThread(() -> result.done(ok ? probs : null, ms, speechMs));
        });
    }

    /** {@link #predict}, waiting for the result: on a background thread. Null without a model or with too little speech.
     *  Something waits for it (a voice message's text, a video's captions): on the fast cores and tinyasr's threads. */
    public static float[] predictNow(byte[] pcm, int minSpeechMs, int[] speechMsOut) {
        return predictNow(pcm, minSpeechMs, speechMsOut, 0, null);
    }

    /**
     * {@link #predictNow}; with less than {@code shortMs} of speech, among {@code allowed} only (as {@link #predict}'s
     * {@code allowed}: a short phrase is told apart from the languages it could be in, a longer one from all of them).
     */
    public static float[] predictNow(byte[] pcm, int minSpeechMs, int[] speechMsOut, int shortMs, String allowed) {
        if (model == 0) return null;
        final Future<float[]> f = executor.submit(() -> {
            final long m = model; // read here: a reload (on this executor) frees the one before
            if (m == 0) return null;
            final byte[] speech = speech(m, pcm, true);
            final int len = Math.min(speech.length, MAX_SPEECH_BYTES);
            speechMsOut[0] = len / 32;
            if (speechMsOut[0] < minSpeechMs) return null;
            final float[] probs = new float[languages.length];
            if (!nativePredict(m, speech, 0, len, false, true, probs)) return null;
            if (speechMsOut[0] < shortMs && allowed != null && !allowed.isEmpty()) nativeRestrict(m, probs, allowed);
            return probs;
        });
        try {
            return f.get();
        } catch (Exception e) {
            return null;
        }
    }


    public static final class Verdict {
        public final String lang;
        public final float p;
        public final boolean sure;

        Verdict(String lang, float p, boolean sure) {
            this.lang = lang;
            this.p = p;
            this.sure = sure;
        }

        @Override
        public String toString() {
            return lang + String.format(Locale.US, " %.2f", p) + (sure ? " sure" : "");
        }
    }


    public static final int[] STEPS = {1000, 2000, 5000, 10000, 20000};


    public static int nextStep(int speechMs) {
        for (int i = 0; i < STEPS.length; i++) {
            if (STEPS[i] > speechMs) return i;
        }
        return -1;
    }


    public static final float SWITCH_CONFIRMED = .8f;


    public static float minConfidence(int speechMs) {
        if (speechMs < 1000) return 2;
        if (speechMs < 2000) return .85f;
        if (speechMs < 5000) return .75f;
        if (speechMs < 10000) return .6f;
        return .5f;
    }


    public static Verdict verdict(float[] probs, float minP) {
        final String[] langs = languages;
        if (probs == null || langs == null || langs.length != probs.length) return null;
        int top = 0;
        for (int i = 1; i < probs.length; i++) if (probs[i] > probs[top]) top = i;
        final String lang = langs[top];
        final boolean speech = !"other".equals(lang) && !"nospeech".equals(lang);
        return new Verdict(lang, probs[top], speech && probs[top] >= minP);
    }


    public static String lastLanguage() {
        return MessagesController.getGlobalMainSettings().getString("tinylid_lang", null);
    }


    public static void forgetLanguage() {
        MessagesController.getGlobalMainSettings().edit().remove("tinylid_lang").apply();
    }

    public static void saveLanguage(String lang) {
        if (lang != null && !lang.equals(lastLanguage())) {
            MessagesController.getGlobalMainSettings().edit().putString("tinylid_lang", lang).apply();
        }
    }

    /**
     * How much speech Silero VAD hears in {@code audio} [from, to) (16 kHz mono; ms), waiting for it: on a background
     * thread. -1 without the model or without Silero VAD (no speech model downloaded yet).
     */
    public static int speechMs(float[] audio, int from, int to) {
        if (model == 0) return -1;
        try {
            return executor.submit(() -> {
                final long m = model;
                return m != 0 && vad(m) ? nativeSpeechMs(m, audio, from, to - from, true) : -1;
            }).get();
        } catch (Exception e) {
            return -1;
        }
    }

    /** On the executor: whether model {@code m} has Silero VAD — given it now, when the file is here (once per file). */
    private static boolean vad(long m) {
        if (m == vadModel) return true;
        final File f = DictationAsr.vadFile();
        final long stamp = f.lastModified() ^ f.length();
        if (!f.exists() || m == vadFailedModel && stamp == vadFailedStamp) return false;
        final long t0 = SystemClock.elapsedRealtime();
        boolean ok = false;
        try (InputStream in = new FileInputStream(f)) {
            final byte[] bytes = new byte[(int) f.length()];
            int o = 0, n;
            while (o < bytes.length && (n = in.read(bytes, o, bytes.length - o)) > 0) o += n;
            ok = o == bytes.length && nativeSetVad(m, bytes);
        } catch (Throwable e) {
            FileLog.e("Dictation: tinylid: can't read Silero VAD", e);
        }
        if (ok) {
            vadModel = m;
        } else {
            vadFailedModel = m;
            vadFailedStamp = stamp;
        }
        FileLog.d("Dictation: tinylid: Silero VAD " + (ok ? "set" : "rejected") + " in " + (SystemClock.elapsedRealtime() - t0) + " ms");
        return ok;
    }

    /** On the executor: the speech in {@code pcm} as Silero VAD hears it (music, an intro's jingle, noise: not speech),
     *  else (no Silero VAD yet: it comes with the speech models; no tinylid) as loud as speech is. {@code fast}: on the
     *  fast cores (something waits for it), else beside tinyasr's. */
    private static byte[] speech(long m, byte[] pcm, boolean fast) {
        final byte[] out = m != 0 && vad(m) ? nativeSpeech(m, pcm, 0, pcm.length, fast) : null;
        return out != null ? out : speechOnly(pcm);
    }

    /** How much speech {@code pcm} holds (ms, pauses cut out as below, capped at 30 s). On the main thread. */
    public static void measureSpeech(byte[] pcm, Utilities.Callback<Integer> result) {
        executor.execute(() -> {
            final int ms = Math.min(speech(model, pcm, false).length, MAX_SPEECH_BYTES) / 32;
            AndroidUtilities.runOnUIThread(() -> result.run(ms));
        });
    }

    /** {@link #speechOnly(byte[], float)} at −55 dBFS; when that leaves under 0.5 s of 2 s or more (a quiet mic: speech
     *  peaking at −54 dBFS left one frame, 450 ms with its padding, and tinylid never ran), again at −65 dBFS. */
    static byte[] speechOnly(byte[] pcm) {
        final byte[] out = speechOnly(pcm, -55);
        if (out.length >= 500 * 32 || pcm.length < 2000 * 32) return out;
        final byte[] quiet = speechOnly(pcm, -65);
        return quiet.length > out.length ? quiet : out;
    }

    /** 30 ms frames louder than the mic's own noise floor (+12 dB, at least {@code floorDb} dBFS), plus 200 ms around them. */
    private static byte[] speechOnly(byte[] pcm, float floorDb) {
        final int hop = 480 * 2; // 30 ms of 16 kHz PCM16
        final int nf = pcm.length / hop;
        if (nf == 0) return new byte[0];
        final float[] db = new float[nf];
        for (int f = 0; f < nf; f++) {
            double e = 0;
            for (int i = f * hop; i < (f + 1) * hop; i += 2) {
                final float v = (short) ((pcm[i] & 0xFF) | (pcm[i + 1] << 8)) / 32768f;
                e += v * v;
            }
            db[f] = (float) (10 * Math.log10(e / 480 + 1e-12));
        }
        final float[] sorted = db.clone();
        java.util.Arrays.sort(sorted);
        final float thr = Math.max(sorted[(int) (nf * .1f)] + 12, floorDb);
        final int pad = Math.round(.2f / .03f);
        final boolean[] keep = new boolean[nf];
        int kept = 0;
        for (int f = 0; f < nf; f++) {
            if (db[f] <= thr) continue;
            for (int g = Math.max(0, f - pad); g <= Math.min(nf - 1, f + pad); g++) keep[g] = true;
        }
        for (boolean k : keep) if (k) kept++;
        final byte[] out = new byte[kept * hop];
        int o = 0;
        for (int f = 0; f < nf; f++) {
            if (!keep[f]) continue;
            System.arraycopy(pcm, f * hop, out, o, hop);
            o += hop;
        }
        return out;
    }

    private static native long nativeLoad(byte[] model);
    private static native void nativeFree(long model);
    private static native String[] nativeLanguages(long model);
    /** {@code fast}: on the fast cores and tinyasr's threads (something waits for it), else wherever this thread runs. */
    private static native boolean nativePredict(long model, byte[] pcm, int offset, int length, boolean exact, boolean fast, float[] probs);
    private static native boolean nativeRestrict(long model, float[] probs, String langs);
    private static native boolean nativeSetVad(long model, byte[] vad);
    private static native byte[] nativeSpeech(long model, byte[] pcm, int offset, int length, boolean fast);
    private static native int nativeSpeechMs(long model, float[] audio, int offset, int length, boolean fast);
}
