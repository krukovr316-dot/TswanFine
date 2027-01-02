

package org.telegram.ui.VoiceLive;

import org.telegram.messenger.MessagesController;

public final class VoiceLive {

    static final String TAG = "VoiceLive";

    private VoiceLive() {}


    public static final String ENABLED_KEY = "asr_live_text";

    public static boolean isEnabled() {
        return MessagesController.getGlobalMainSettings().getBoolean(ENABLED_KEY, true);
    }

    public static void setEnabled(boolean on) {
        MessagesController.getGlobalMainSettings().edit().putBoolean(ENABLED_KEY, on).apply();
    }


    public static final String FIELD_KEY = "design_voice_live_field";

    public static boolean isFieldMode() {
        return MessagesController.getGlobalMainSettings().getBoolean(FIELD_KEY, true);
    }

    public static void setFieldMode(boolean on) {
        MessagesController.getGlobalMainSettings().edit().putBoolean(FIELD_KEY, on).apply();
    }

    /** [VOICE-FIELD-SAVE] the paused field's checkbox: the voice is sent with its recognised text as the transcription
     *  (on by default; the last choice is kept) */
    public static final String SAVE_TEXT_KEY = "voice_field_save_text";

    public static boolean isSaveText() {
        return MessagesController.getGlobalMainSettings().getBoolean(SAVE_TEXT_KEY, true);
    }

    public static void setSaveText(boolean on) {
        MessagesController.getGlobalMainSettings().edit().putBoolean(SAVE_TEXT_KEY, on).apply();
    }

    /** On, and the server has speech models: tinyasr (as dictation) needs nothing more. */
    public static boolean isAvailable(long dialogId) {
        return isEnabled() && org.telegram.ui.Dictation.DictationAsr.isUsable();
    }
}
