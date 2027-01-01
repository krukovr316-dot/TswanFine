package com.th3nekit.finegram.tswan;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import com.th3nekit.finegram.core.configs.FinegramPrivacyConfig;
import com.th3nekit.finegram.privacy.FGGhostExceptions;

import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.ImageLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessageSuggestionParams;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.secretmedia.EncryptedFileInputStream;
import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.DialogsActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class TswanViewOnceManager {

    private static final String DIR_NAME = "TswanFine/SavedViewOnce";
    private static final int MAGIC = 0x54564F32; // TVO2
    private static final int VERSION = 1;
    private static final File NO_FILE_SENTINEL = new File("");

    private static final Object ARCHIVE_LOCK = new Object();
    private static volatile boolean indexInitialized = false;
    private static volatile File cachedStorageDir;
    private static final Set<String> knownArchiveStems = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, File> cachedMediaFiles = new ConcurrentHashMap<>();

    private TswanViewOnceManager() {
    }

    public static boolean isPreserveEnabled() {
        return FinegramPrivacyConfig.INSTANCE.getSaveSelfDestruct();
    }

    public static boolean isForwardAndCaptureEnabled() {
        return TswanAppearanceConfig.getViewOnceAllowForwardAndCapture();
    }

    public static boolean canCaptureOrForward() {
        return isForwardAndCaptureEnabled();
    }

    public static boolean canCaptureOrForward(MessageObject message) {
        return message != null && isViewOnceOrTtl(message) && isForwardAndCaptureEnabled();
    }

    public static boolean shouldSuppressReadContents(long dialogId) {
        if (!FinegramPrivacyConfig.INSTANCE.getGhostMode()) {
            return false;
        }
        if (!FinegramPrivacyConfig.INSTANCE.getGhostHideReading()) {
            return false;
        }
        return FGGhostExceptions.empty() || !FGGhostExceptions.excluded(dialogId);
    }

    public static boolean isViewOnceOrTtl(MessageObject messageObject) {
        return messageObject != null && isViewOnceOrTtl(messageObject.messageOwner);
    }

    public static boolean isViewOnceOrTtl(TLRPC.Message message) {
        if (message == null) {
            return false;
        }
        TLRPC.MessageMedia media = MessageObject.getMedia(message);
        if (media != null && media.ttl_seconds != 0) {
            if (media instanceof TLRPC.TL_messageMediaPhoto
                    || media instanceof TLRPC.TL_messageMediaDocument
                    || media instanceof TLRPC.TL_messageMediaEmpty) {
                return true;
            }
        }
        if (message instanceof TLRPC.TL_message_secret && message.ttl > 0 && message.ttl <= 60 && media != null) {
            return media instanceof TLRPC.TL_messageMediaPhoto
                    || media instanceof TLRPC.TL_messageMediaDocument
                    || media instanceof TLRPC.TL_messageMediaEmpty;
        }
        return false;
    }

    public static boolean hasValidMedia(TLRPC.MessageMedia media) {
        if (media == null || media instanceof TLRPC.TL_messageMediaEmpty) {
            return false;
        }
        if (media instanceof TLRPC.TL_messageMediaPhoto) {
            return media.photo != null
                    && !(media.photo instanceof TLRPC.TL_photoEmpty)
                    && media.photo.sizes != null
                    && !media.photo.sizes.isEmpty();
        }
        if (media instanceof TLRPC.TL_messageMediaDocument) {
            return media.document != null && !(media.document instanceof TLRPC.TL_documentEmpty);
        }
        return false;
    }

    public static boolean isExpiredOrEmptyMedia(TLRPC.MessageMedia media) {
        if (media == null || media instanceof TLRPC.TL_messageMediaEmpty) {
            return true;
        }
        if (media instanceof TLRPC.TL_messageMediaPhoto) {
            return media.photo == null || media.photo instanceof TLRPC.TL_photoEmpty;
        }
        if (media instanceof TLRPC.TL_messageMediaDocument) {
            return media.document == null || media.document instanceof TLRPC.TL_documentEmpty;
        }
        return false;
    }

    public static boolean hasSavedArchive(int account, long dialogId, int msgId) {
        if (msgId == 0 || dialogId == 0) {
            return false;
        }
        ensureIndex();
        return knownArchiveStems.contains(stemFor(account, dialogId, msgId));
    }

    public static boolean shouldPreserveMessage(int account, long dialogId, int msgId) {
        if (!isPreserveEnabled()) {
            return false;
        }
        return hasSavedArchive(account, dialogId, msgId);
    }

    public static File getSavedFile(int account, TLRPC.Message message) {
        if (message == null || message.id == 0) {
            return null;
        }
        long did = resolveDialogId(message);
        return getSavedFile(account, did, message.id);
    }

    public static File getSavedFile(int account, long dialogId, int msgId) {
        if (dialogId == 0 || msgId == 0) {
            return null;
        }
        ensureIndex();
        String stem = stemFor(account, dialogId, msgId);
        File cached = cachedMediaFiles.get(stem);
        if (cached != null) {
            if (cached == NO_FILE_SENTINEL) {
                return null;
            }
            if (cached.isFile() && cached.length() > 0) {
                return cached;
            }
            cachedMediaFiles.remove(stem);
        }
        if (!knownArchiveStems.contains(stem)) {
            return null;
        }
        File dir = getStorageDir();
        if (dir == null) {
            return null;
        }
        String ext = readExtFromMetadata(new File(dir, stem + ".media"));
        if (!TextUtils.isEmpty(ext)) {
            File f = new File(dir, stem + ext);
            if (f.isFile() && f.length() > 0) {
                cachedMediaFiles.put(stem, f);
                return f;
            }
        }
        String[] exts = {".jpg", ".mp4", ".ogg", ".m4a", ".mkv", ".webp", ".bin"};
        for (String candidateExt : exts) {
            File f = new File(dir, stem + candidateExt);
            if (f.isFile() && f.length() > 0) {
                cachedMediaFiles.put(stem, f);
                return f;
            }
        }
        cachedMediaFiles.put(stem, NO_FILE_SENTINEL);
        return null;
    }

    public static void onFileLoaded(int account, Object parentObject, File finalFile) {
        if (finalFile == null || !isPreserveEnabled()) {
            return;
        }
        TLRPC.Message message = null;
        if (parentObject instanceof MessageObject) {
            message = ((MessageObject) parentObject).messageOwner;
        } else if (parentObject instanceof TLRPC.Message) {
            message = (TLRPC.Message) parentObject;
        }
        if (message == null || !isViewOnceOrTtl(message)) {
            return;
        }
        final TLRPC.Message finalMsg = message;
        final long did = resolveDialogId(finalMsg);
        if (did == 0 || finalMsg.id == 0) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> archiveSync(account, did, finalMsg, finalFile));
    }

    public static void archiveAsync(int account, MessageObject messageObject) {
        if (messageObject == null || messageObject.messageOwner == null || !isPreserveEnabled()) {
            return;
        }
        final TLRPC.Message msg = messageObject.messageOwner;
        if (!isViewOnceOrTtl(msg)) {
            return;
        }
        final long did = messageObject.getDialogId();
        Utilities.globalQueue.postRunnable(() -> archiveSync(account, did, msg, null));
    }

    public static File archiveSync(int account, long dialogId, TLRPC.Message message, File preferredSource) {
        if (message == null || message.id == 0 || !isPreserveEnabled()) {
            return null;
        }
        long did = dialogId != 0 ? dialogId : resolveDialogId(message);
        if (did == 0) {
            return null;
        }
        TLRPC.MessageMedia media = MessageObject.getMedia(message);
        if (!hasValidMedia(media)) {
            return getSavedFile(account, did, message.id);
        }
        File dir = getStorageDir();
        if (dir == null) {
            return null;
        }
        ensureIndex();
        String stem = stemFor(account, did, message.id);
        String ext = detectExtension(media);
        File mediaMetaFile = new File(dir, stem + ".media");
        File destFile = new File(dir, stem + ext);

        synchronized (ARCHIVE_LOCK) {
            if (!mediaMetaFile.isFile() || mediaMetaFile.length() == 0) {
                writeMetadataFile(mediaMetaFile, message, media, ext);
                knownArchiveStems.add(stem);
            }
            File source = resolveBestDiskSource(account, message, media, preferredSource);
            if (source != null && source.isFile() && source.length() > 0) {
                File tmp = new File(dir, stem + ext + ".tmp");
                try {
                    boolean copied = decryptOrCopy(source, tmp);
                    if (copied && tmp.isFile() && tmp.length() > 0) {
                        if (!destFile.exists() || tmp.length() > destFile.length()) {
                            if (destFile.exists()) {
                                //noinspection ResultOfMethodCallIgnored
                                destFile.delete();
                            }
                            if (tmp.renameTo(destFile)) {
                                cachedMediaFiles.put(stem, destFile);
                                knownArchiveStems.add(stem);
                            }
                        } else {
                            //noinspection ResultOfMethodCallIgnored
                            tmp.delete();
                        }
                    } else if (tmp.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        tmp.delete();
                    }
                } catch (Throwable e) {
                    FileLog.e(e);
                    if (tmp.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        tmp.delete();
                    }
                }
            }
        }
        return destFile.isFile() && destFile.length() > 0 ? destFile : getSavedFile(account, did, message.id);
    }

    public static boolean restoreIfSaved(int account, TLRPC.Message message) {
        return restoreIfSaved(account, 0, message);
    }

    public static boolean restoreIfSaved(int account, long dialogId, TLRPC.Message message) {
        if (message == null || message.id == 0 || !isPreserveEnabled()) {
            return false;
        }
        if (!isExpiredOrEmptyMedia(message.media)) {
            return false;
        }
        long did = dialogId != 0 ? dialogId : resolveDialogId(message);
        if (did == 0) {
            return false;
        }
        ensureIndex();
        String stem = stemFor(account, did, message.id);
        if (!knownArchiveStems.contains(stem)) {
            return false;
        }
        File dir = getStorageDir();
        if (dir == null) {
            return false;
        }
        File metaFile = new File(dir, stem + ".media");
        if (!metaFile.isFile() || metaFile.length() == 0) {
            return false;
        }
        byte[] bytes = readAllBytes(metaFile);
        if (bytes == null || bytes.length < 16) {
            return false;
        }
        SerializedData data = null;
        try {
            data = new SerializedData(bytes);
            int magic = data.readInt32(false);
            if (magic != MAGIC) {
                return false;
            }
            int version = data.readInt32(false);
            if (version != VERSION) {
                return false;
            }
            int savedTtl = data.readInt32(false);
            int savedTtlSeconds = data.readInt32(false);
            data.readString(false); // ext
            int constructor = data.readInt32(false);
            TLRPC.MessageMedia restored = TLRPC.MessageMedia.TLdeserialize(data, constructor, false);
            if (restored != null && !isExpiredOrEmptyMedia(restored)) {
                message.media = restored;
                message.flags |= TLRPC.MESSAGE_FLAG_HAS_MEDIA;
                if (message.ttl == 0 && savedTtl != 0) {
                    message.ttl = savedTtl;
                }
                if (restored.ttl_seconds == 0 && savedTtlSeconds != 0) {
                    restored.ttl_seconds = savedTtlSeconds;
                    restored.flags |= 4;
                }
                File savedFile = getSavedFile(account, did, message.id);
                if (savedFile != null) {
                    message.attachPath = savedFile.getAbsolutePath();
                }
                return true;
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (data != null) {
                data.cleanup();
            }
        }
        return false;
    }

    public static File resolvePlaintextFile(int account, MessageObject messageObject) {
        if (messageObject == null || messageObject.messageOwner == null) {
            return null;
        }
        long did = messageObject.getDialogId();
        File saved = getSavedFile(account, did, messageObject.getId());
        if (saved != null && saved.isFile() && saved.length() > 0) {
            return saved;
        }
        TLRPC.Message msg = messageObject.messageOwner;
        File disk = resolveBestDiskSource(account, msg, MessageObject.getMedia(msg), null);
        if (disk == null || !disk.isFile() || disk.length() == 0) {
            return null;
        }
        if (disk.getName().endsWith(".enc")) {
            if (isPreserveEnabled()) {
                File archived = archiveSync(account, did, msg, disk);
                if (archived != null && archived.isFile() && archived.length() > 0) {
                    return archived;
                }
            }
            File tempOut = new File(FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE),
                    "tswan_dec_" + Math.abs(disk.getName().hashCode()) + detectExtension(MessageObject.getMedia(msg)));
            if (tempOut.isFile() && tempOut.length() > 0) {
                return tempOut;
            }
            if (decryptOrCopy(disk, tempOut) && tempOut.isFile() && tempOut.length() > 0) {
                return tempOut;
            }
            return null;
        }
        if (isPreserveEnabled() && isViewOnceOrTtl(msg)) {
            File archived = archiveSync(account, did, msg, disk);
            if (archived != null && archived.isFile() && archived.length() > 0) {
                return archived;
            }
        }
        return disk;
    }

    public static void saveToDevice(BaseFragment fragment, Activity activity, MessageObject message) {
        if (activity == null || !canCaptureOrForward(message)) {
            return;
        }
        final int account = message.currentAccount;
        Utilities.globalQueue.postRunnable(() -> {
            File ready = resolvePlaintextFile(account, message);
            if (ready != null && ready.isFile() && ready.length() > 0) {
                AndroidUtilities.runOnUIThread(() -> performExport(fragment, activity, message, ready));
            } else {
                AndroidUtilities.runOnUIThread(() -> downloadAndSave(fragment, activity, message));
            }
        });
    }

    private static void downloadAndSave(BaseFragment fragment, Activity activity, MessageObject message) {
        final int account = message.currentAccount;
        String fileName = null;
        int cacheType = message.shouldEncryptPhotoOrVideo() ? 2 : 1;
        if (message.isPhoto()) {
            TLRPC.PhotoSize size = FileLoader.getClosestPhotoSizeWithSize(message.photoThumbs, AndroidUtilities.getPhotoSize(true), false, null, true);
            if (size != null) {
                fileName = FileLoader.getAttachFileName(size);
                FileLoader.getInstance(account).loadFile(ImageLocation.getForObject(size, message.photoThumbsObject), message, "jpg", FileLoader.PRIORITY_HIGH, cacheType);
            }
        } else {
            TLRPC.Document document = message.getDocument();
            if (document != null) {
                fileName = FileLoader.getAttachFileName(document);
                FileLoader.getInstance(account).loadFile(document, message, FileLoader.PRIORITY_HIGH, cacheType);
            }
        }
        if (fileName == null) {
            showSaveError(fragment, activity);
            return;
        }
        final String targetName = fileName;
        final WeakReference<BaseFragment> fragmentRef = new WeakReference<>(fragment);
        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        NotificationCenter.NotificationCenterDelegate[] holder = new NotificationCenter.NotificationCenterDelegate[1];
        holder[0] = (id, acc, args) -> {
            if (args.length == 0 || !targetName.equals(args[0])) {
                return;
            }
            NotificationCenter.getInstance(account).removeObserver(holder[0], NotificationCenter.fileLoaded);
            NotificationCenter.getInstance(account).removeObserver(holder[0], NotificationCenter.fileLoadFailed);
            if (id == NotificationCenter.fileLoaded) {
                File loaded = args.length > 1 && args[1] instanceof File ? (File) args[1] : null;
                Utilities.globalQueue.postRunnable(() -> {
                    File out = loaded != null && !loaded.getName().endsWith(".enc") && loaded.length() > 0
                            ? loaded
                            : resolvePlaintextFile(account, message);
                    if (isPreserveEnabled()) {
                        File archived = archiveSync(account, message.getDialogId(), message.messageOwner, loaded);
                        if (archived != null && archived.length() > 0) {
                            out = archived;
                        }
                    }
                    final File finalOut = out;
                    AndroidUtilities.runOnUIThread(() -> {
                        BaseFragment f = fragmentRef.get();
                        Activity a = activityRef.get();
                        if (!isActivityAlive(a)) {
                            return;
                        }
                        if (finalOut != null && finalOut.isFile() && finalOut.length() > 0) {
                            performExport(f, a, message, finalOut);
                        } else {
                            showSaveError(f, a);
                        }
                    });
                });
            } else {
                Activity a = activityRef.get();
                if (isActivityAlive(a)) {
                    showSaveError(fragmentRef.get(), a);
                }
            }
        };
        NotificationCenter.getInstance(account).addObserver(holder[0], NotificationCenter.fileLoaded);
        NotificationCenter.getInstance(account).addObserver(holder[0], NotificationCenter.fileLoadFailed);
        if (fragment != null && fragment.getParentActivity() != null) {
            BulletinFactory.of(fragment).createSimpleBulletin(R.raw.ic_download, LocaleController.getString(R.string.FG_SaveSelfDestructLoading)).show();
        } else {
            Toast.makeText(activity, LocaleController.getString(R.string.FG_SaveSelfDestructLoading), Toast.LENGTH_SHORT).show();
        }
    }

    private static boolean isActivityAlive(Activity activity) {
        return activity != null && !activity.isFinishing()
                && (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1 || !activity.isDestroyed());
    }

    private static void performExport(BaseFragment fragment, Activity activity, MessageObject message, File plaintextFile) {
        if (!isActivityAlive(activity)) {
            return;
        }
        if (message.isVoice()) {
            String ext = ".ogg";
            String pathName = plaintextFile.getName().toLowerCase(Locale.ROOT);
            if (pathName.endsWith(".m4a")) {
                ext = ".m4a";
            }
            String exportName = "voice_" + Math.abs(message.getId()) + "_" + System.currentTimeMillis() + ext;
            String mime = ext.equals(".m4a") ? "audio/mp4" : "audio/ogg";
            MediaController.saveFile(plaintextFile.getAbsolutePath(), activity, 2, exportName, mime, uri -> {
                if (fragment != null && fragment.getParentActivity() != null) {
                    BulletinFactory.of(fragment).createDownloadBulletin(BulletinFactory.FileType.AUDIO, fragment.getResourceProvider()).show();
                } else {
                    Toast.makeText(activity, LocaleController.getString(R.string.SaveToDownloads), Toast.LENGTH_SHORT).show();
                }
            });
            return;
        }
        final boolean isVideo = !message.isPhoto();
        MediaController.saveFile(plaintextFile.getAbsolutePath(), activity, isVideo ? 1 : 0, null, null, uri -> {
            if (fragment != null && fragment.getParentActivity() != null) {
                BulletinFactory.of(fragment).createDownloadBulletin(isVideo ? BulletinFactory.FileType.VIDEO : BulletinFactory.FileType.PHOTO, fragment.getResourceProvider()).show();
            } else {
                Toast.makeText(activity, LocaleController.getString(isVideo ? R.string.VideoSavedHint : R.string.PhotoSavedHint), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static void showSaveError(BaseFragment fragment, Activity activity) {
        if (fragment != null && fragment.getParentActivity() != null) {
            BulletinFactory.of(fragment).createErrorBulletin(LocaleController.getString(R.string.FG_SaveSelfDestructFailed)).show();
        } else if (activity != null) {
            Toast.makeText(activity, LocaleController.getString(R.string.FG_SaveSelfDestructFailed), Toast.LENGTH_SHORT).show();
        }
    }

    public static void ensureReadyAndForwardCopies(int account, ArrayList<MessageObject> messages, long targetDid,
            boolean hideCaption, boolean notify, int scheduleDate, int scheduleRepeatPeriod,
            MessageObject replyToTopMsg, long payStars, long monoForumPeerId,
            MessageSuggestionParams suggestionParams) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        final ArrayList<MessageObject> snapshot = new ArrayList<>(messages);
        Utilities.globalQueue.postRunnable(() -> {
            ArrayList<MessageObject> missing = new ArrayList<>();
            for (MessageObject msg : snapshot) {
                if (msg == null || msg.messageOwner == null) {
                    continue;
                }
                if (isViewOnceOrTtl(msg)) {
                    File file = resolvePlaintextFile(account, msg);
                    if (file == null || !file.isFile() || file.length() == 0) {
                        missing.add(msg);
                    }
                }
            }
            if (missing.isEmpty()) {
                AndroidUtilities.runOnUIThread(() ->
                        SendMessagesHelper.getInstance(account).sendMessage(
                                snapshot, targetDid, true, hideCaption, notify, scheduleDate,
                                scheduleRepeatPeriod, replyToTopMsg, -1, payStars, monoForumPeerId, suggestionParams));
                return;
            }
            downloadListAndSend(account, snapshot, missing, 0, targetDid, hideCaption, notify, scheduleDate,
                    scheduleRepeatPeriod, replyToTopMsg, payStars, monoForumPeerId, suggestionParams);
        });
    }

    private static void downloadListAndSend(int account, ArrayList<MessageObject> allMessages, ArrayList<MessageObject> missing,
            int index, long targetDid, boolean hideCaption, boolean notify, int scheduleDate,
            int scheduleRepeatPeriod, MessageObject replyToTopMsg, long payStars, long monoForumPeerId,
            MessageSuggestionParams suggestionParams) {
        if (index >= missing.size()) {
            AndroidUtilities.runOnUIThread(() ->
                    SendMessagesHelper.getInstance(account).sendMessage(
                            allMessages, targetDid, true, hideCaption, notify, scheduleDate,
                            scheduleRepeatPeriod, replyToTopMsg, -1, payStars, monoForumPeerId, suggestionParams));
            return;
        }
        MessageObject msg = missing.get(index);
        AndroidUtilities.runOnUIThread(() -> {
            String fileName = null;
            int cacheType = msg.shouldEncryptPhotoOrVideo() ? 2 : 1;
            if (msg.isPhoto()) {
                TLRPC.PhotoSize size = FileLoader.getClosestPhotoSizeWithSize(msg.photoThumbs, AndroidUtilities.getPhotoSize(true), false, null, true);
                if (size != null) {
                    fileName = FileLoader.getAttachFileName(size);
                    FileLoader.getInstance(account).loadFile(ImageLocation.getForObject(size, msg.photoThumbsObject), msg, "jpg", FileLoader.PRIORITY_HIGH, cacheType);
                }
            } else {
                TLRPC.Document document = msg.getDocument();
                if (document != null) {
                    fileName = FileLoader.getAttachFileName(document);
                    FileLoader.getInstance(account).loadFile(document, msg, FileLoader.PRIORITY_HIGH, cacheType);
                }
            }
            if (fileName == null) {
                downloadListAndSend(account, allMessages, missing, index + 1, targetDid, hideCaption, notify,
                        scheduleDate, scheduleRepeatPeriod, replyToTopMsg, payStars, monoForumPeerId, suggestionParams);
                return;
            }
            final String targetName = fileName;
            NotificationCenter.NotificationCenterDelegate[] holder = new NotificationCenter.NotificationCenterDelegate[1];
            holder[0] = (id, acc, args) -> {
                if (args.length == 0 || !targetName.equals(args[0])) {
                    return;
                }
                NotificationCenter.getInstance(account).removeObserver(holder[0], NotificationCenter.fileLoaded);
                NotificationCenter.getInstance(account).removeObserver(holder[0], NotificationCenter.fileLoadFailed);
                if (id == NotificationCenter.fileLoaded) {
                    File loaded = args.length > 1 && args[1] instanceof File ? (File) args[1] : null;
                    Utilities.globalQueue.postRunnable(() -> {
                        if (isPreserveEnabled()) {
                            archiveSync(account, msg.getDialogId(), msg.messageOwner, loaded);
                        }
                        downloadListAndSend(account, allMessages, missing, index + 1, targetDid, hideCaption, notify,
                                scheduleDate, scheduleRepeatPeriod, replyToTopMsg, payStars, monoForumPeerId, suggestionParams);
                    });
                } else {
                    downloadListAndSend(account, allMessages, missing, index + 1, targetDid, hideCaption, notify,
                            scheduleDate, scheduleRepeatPeriod, replyToTopMsg, payStars, monoForumPeerId, suggestionParams);
                }
            };
            NotificationCenter.getInstance(account).addObserver(holder[0], NotificationCenter.fileLoaded);
            NotificationCenter.getInstance(account).addObserver(holder[0], NotificationCenter.fileLoadFailed);
        });
    }

    public static boolean openForwardPicker(BaseFragment hostFragment, MessageObject message, Runnable afterSelect) {
        if (hostFragment == null || hostFragment.getParentActivity() == null || message == null || !canCaptureOrForward(message)) {
            return false;
        }
        Bundle args = new Bundle();
        args.putBoolean("onlySelect", true);
        args.putInt("dialogsType", DialogsActivity.DIALOGS_TYPE_FORWARD);
        args.putInt("messagesCount", 1);
        DialogsActivity dialogsActivity = new DialogsActivity(args);
        dialogsActivity.setDelegate((fragment, dids, replyMessage, param, notify, scheduleDate, scheduleRepeatPeriod, topicsFragment) -> {
            if (dids == null || dids.isEmpty()) {
                return true;
            }
            final int account = message.currentAccount;
            final ArrayList<MessageObject> list = new ArrayList<>(1);
            list.add(message);
            for (int i = 0; i < dids.size(); i++) {
                long targetDid = dids.get(i).dialogId;
                MessageObject replyTop = null;
                if (dids.get(i).topicId != 0 && dids.get(i).topicId != targetDid) {
                    TLRPC.TL_message replyMsg = new TLRPC.TL_message();
                    replyMsg.id = (int) dids.get(i).topicId;
                    replyTop = new MessageObject(account, replyMsg, false, false);
                }
                ensureReadyAndForwardCopies(account, list, targetDid, false, notify, scheduleDate,
                        scheduleRepeatPeriod, replyTop, 0, 0, null);
            }
            if (afterSelect != null) {
                afterSelect.run();
            }
            dialogsActivity.finishFragment();
            if (hostFragment.getParentActivity() != null) {
                BulletinFactory.of(hostFragment).createSimpleBulletin(
                        R.raw.forward,
                        LocaleController.getString(R.string.TswanForwardCopySent)).show();
            }
            return true;
        });
        hostFragment.presentFragment(dialogsActivity);
        return true;
    }

    public static TLRPC.TL_document normalizeDocumentForCopyForward(TLRPC.Document sourceDoc, File localFile) {
        if (sourceDoc == null) {
            return null;
        }
        TLRPC.TL_document doc = new TLRPC.TL_document();
        doc.id = 0;
        doc.access_hash = 0;
        doc.dc_id = 0;
        doc.file_reference = new byte[0];
        doc.date = sourceDoc.date;
        doc.mime_type = !TextUtils.isEmpty(sourceDoc.mime_type) ? sourceDoc.mime_type : "application/octet-stream";
        doc.size = localFile != null && localFile.isFile() ? localFile.length() : sourceDoc.size;
        doc.attributes = new ArrayList<>();
        if (sourceDoc.attributes != null) {
            for (int i = 0; i < sourceDoc.attributes.size(); i++) {
                TLRPC.DocumentAttribute attr = sourceDoc.attributes.get(i);
                if (attr instanceof TLRPC.TL_documentAttributeVideo) {
                    TLRPC.TL_documentAttributeVideo srcV = (TLRPC.TL_documentAttributeVideo) attr;
                    TLRPC.TL_documentAttributeVideo v = new TLRPC.TL_documentAttributeVideo();
                    v.round_message = srcV.round_message;
                    v.supports_streaming = true;
                    v.nosound = srcV.nosound;
                    v.duration = srcV.duration;
                    v.w = srcV.w;
                    v.h = srcV.h;
                    v.flags = srcV.flags & ~2; // clean supports_streaming handled below if needed
                    if (srcV.round_message) {
                        v.flags |= 1;
                    }
                    doc.attributes.add(v);
                } else if (attr instanceof TLRPC.TL_documentAttributeAudio) {
                    TLRPC.TL_documentAttributeAudio srcA = (TLRPC.TL_documentAttributeAudio) attr;
                    TLRPC.TL_documentAttributeAudio a = new TLRPC.TL_documentAttributeAudio();
                    a.voice = srcA.voice;
                    a.duration = srcA.duration;
                    a.title = srcA.title;
                    a.performer = srcA.performer;
                    a.waveform = srcA.waveform;
                    a.flags = srcA.flags;
                    doc.attributes.add(a);
                } else {
                    doc.attributes.add(attr);
                }
            }
        }
        if ((MessageObject.isVideoDocument(doc) || MessageObject.isRoundVideoDocument(doc))
                && localFile != null && localFile.isFile() && localFile.length() > 0) {
            try {
                Bitmap thumb = SendMessagesHelper.createVideoThumbnailAtTime(localFile.getAbsolutePath(), 0);
                if (thumb != null) {
                    TLRPC.PhotoSize size = ImageLoader.scaleAndSaveImage(thumb, 320, 320, 80, false);
                    if (size != null) {
                        doc.thumbs.add(size);
                        doc.flags |= 1;
                    }
                }
            } catch (Throwable e) {
                FileLog.e(e);
            }
        }
        return doc;
    }

    private static File resolveBestDiskSource(int account, TLRPC.Message message, TLRPC.MessageMedia media, File preferred) {
        if (preferred != null && preferred.isFile() && preferred.length() > 0) {
            return preferred;
        }
        if (!TextUtils.isEmpty(message.attachPath)) {
            File f = new File(message.attachPath);
            if (f.isFile() && f.length() > 0) {
                return f;
            }
            File fEnc = new File(message.attachPath + ".enc");
            if (fEnc.isFile() && fEnc.length() > 0) {
                return fEnc;
            }
        }
        FileLoader loader = FileLoader.getInstance(account);
        File p1 = loader.getPathToMessage(message, false, false);
        if (p1 != null) {
            if (p1.isFile() && p1.length() > 0) {
                return p1;
            }
            File p1Enc = new File(p1.getAbsolutePath() + ".enc");
            if (p1Enc.isFile() && p1Enc.length() > 0) {
                return p1Enc;
            }
        }
        File p2 = loader.getPathToMessage(message, true, false);
        if (p2 != null) {
            if (p2.isFile() && p2.length() > 0) {
                return p2;
            }
            File p2Enc = new File(p2.getAbsolutePath() + ".enc");
            if (p2Enc.isFile() && p2Enc.length() > 0) {
                return p2Enc;
            }
        }
        if (media instanceof TLRPC.TL_messageMediaPhoto && media.photo != null && media.photo.sizes != null) {
            ArrayList<TLRPC.PhotoSize> sizes = new ArrayList<>(media.photo.sizes);
            Collections.sort(sizes, (a, b) -> Integer.compare(b.w * b.h, a.w * a.h));
            for (TLRPC.PhotoSize s : sizes) {
                if (s instanceof TLRPC.TL_photoStrippedSize || s instanceof TLRPC.TL_photoPathSize) {
                    continue;
                }
                File a = loader.getPathToAttach(s, false);
                if (a != null && a.isFile() && a.length() > 0) {
                    return a;
                }
                if (a != null) {
                    File aEnc = new File(a.getAbsolutePath() + ".enc");
                    if (aEnc.isFile() && aEnc.length() > 0) {
                        return aEnc;
                    }
                }
                File b = loader.getPathToAttach(s, true);
                if (b != null && b.isFile() && b.length() > 0) {
                    return b;
                }
                if (b != null) {
                    File bEnc = new File(b.getAbsolutePath() + ".enc");
                    if (bEnc.isFile() && bEnc.length() > 0) {
                        return bEnc;
                    }
                }
            }
        }
        if (media instanceof TLRPC.TL_messageMediaDocument && media.document != null) {
            File d1 = loader.getPathToAttach(media.document, false);
            if (d1 != null && d1.isFile() && d1.length() > 0) {
                return d1;
            }
            if (d1 != null) {
                File d1Enc = new File(d1.getAbsolutePath() + ".enc");
                if (d1Enc.isFile() && d1Enc.length() > 0) {
                    return d1Enc;
                }
            }
        }
        return null;
    }

    private static boolean decryptOrCopy(File source, File dest) {
        if (source == null || !source.isFile() || source.length() == 0) {
            return false;
        }
        InputStream in = null;
        FileOutputStream out = null;
        try {
            if (source.getName().endsWith(".enc")) {
                File keyFile = new File(FileLoader.getInternalCacheDir(), source.getName() + ".key");
                if (!keyFile.isFile()) {
                    keyFile = new File(source.getParentFile(), source.getName() + ".key");
                }
                if (!keyFile.isFile()) {
                    return false;
                }
                in = new EncryptedFileInputStream(source, keyFile);
            } else {
                in = new FileInputStream(source);
            }
            File parent = dest.getParentFile();
            if (parent != null && !parent.exists()) {
                //noinspection ResultOfMethodCallIgnored
                parent.mkdirs();
            }
            out = new FileOutputStream(dest);
            byte[] buf = new byte[32 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
            return dest.isFile() && dest.length() > 0;
        } catch (Throwable e) {
            FileLog.e(e);
            return false;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignore) {
            }
            try {
                if (out != null) out.close();
            } catch (Throwable ignore) {
            }
        }
    }

    private static void writeMetadataFile(File metaFile, TLRPC.Message message, TLRPC.MessageMedia media, String ext) {
        SerializedData data = null;
        FileOutputStream out = null;
        File tmp = new File(metaFile.getParentFile(), metaFile.getName() + ".tmp");
        try {
            data = new SerializedData();
            data.writeInt32(MAGIC);
            data.writeInt32(VERSION);
            data.writeInt32(message.ttl);
            data.writeInt32(media.ttl_seconds);
            data.writeString(ext != null ? ext : "");
            media.serializeToStream(data);
            byte[] bytes = data.toByteArray();
            out = new FileOutputStream(tmp);
            out.write(bytes);
            out.flush();
            out.close();
            out = null;
            if (metaFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                metaFile.delete();
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.renameTo(metaFile);
        } catch (Throwable e) {
            FileLog.e(e);
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } finally {
            if (data != null) {
                data.cleanup();
            }
            try {
                if (out != null) out.close();
            } catch (Throwable ignore) {
            }
        }
    }

    private static String readExtFromMetadata(File metaFile) {
        if (!metaFile.isFile() || metaFile.length() < 16) {
            return null;
        }
        byte[] bytes = readAllBytes(metaFile);
        if (bytes == null) {
            return null;
        }
        SerializedData data = null;
        try {
            data = new SerializedData(bytes);
            if (data.readInt32(false) != MAGIC) return null;
            if (data.readInt32(false) != VERSION) return null;
            data.readInt32(false);
            data.readInt32(false);
            return data.readString(false);
        } catch (Throwable ignore) {
            return null;
        } finally {
            if (data != null) {
                data.cleanup();
            }
        }
    }

    private static byte[] readAllBytes(File file) {
        try (FileInputStream in = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream((int) Math.min(file.length(), 65536))) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Throwable e) {
            return null;
        }
    }

    private static String detectExtension(TLRPC.MessageMedia media) {
        if (media instanceof TLRPC.TL_messageMediaPhoto) {
            return ".jpg";
        }
        if (media instanceof TLRPC.TL_messageMediaDocument && media.document != null) {
            TLRPC.Document doc = media.document;
            if (MessageObject.isRoundVideoDocument(doc) || MessageObject.isVideoDocument(doc)) {
                return ".mp4";
            }
            if (MessageObject.isVoiceDocument(doc)) {
                if (!TextUtils.isEmpty(doc.mime_type) && (doc.mime_type.contains("mp4") || doc.mime_type.contains("m4a") || doc.mime_type.contains("aac"))) {
                    return ".m4a";
                }
                return ".ogg";
            }
            if (MessageObject.isGifDocument(doc)) {
                return "video/x-matroska".equals(doc.mime_type) ? ".mkv" : ".mp4";
            }
            String fileName = FileLoader.getDocumentFileName(doc);
            if (!TextUtils.isEmpty(fileName)) {
                int dot = fileName.lastIndexOf('.');
                if (dot >= 0 && dot < fileName.length() - 1) {
                    return fileName.substring(dot).toLowerCase(Locale.ROOT);
                }
            }
            if ("video/mp4".equals(doc.mime_type)) return ".mp4";
            if ("image/webp".equals(doc.mime_type)) return ".webp";
            if ("image/jpeg".equals(doc.mime_type)) return ".jpg";
            if ("image/png".equals(doc.mime_type)) return ".png";
        }
        return ".bin";
    }

    private static long resolveDialogId(TLRPC.Message message) {
        if (message == null) {
            return 0;
        }
        if (message.dialog_id != 0) {
            return message.dialog_id;
        }
        return MessageObject.getDialogId(message);
    }

    private static String stemFor(int account, long dialogId, int msgId) {
        return "vo_" + account + "_"
                + (dialogId < 0 ? "n" + String.valueOf(dialogId).substring(1) : "p" + dialogId)
                + "_"
                + (msgId < 0 ? "n" + String.valueOf(msgId).substring(1) : "p" + msgId);
    }

    private static void ensureIndex() {
        if (indexInitialized) {
            return;
        }
        synchronized (ARCHIVE_LOCK) {
            if (indexInitialized) {
                return;
            }
            File dir = getStorageDir();
            if (dir != null && dir.isDirectory()) {
                String[] names = dir.list();
                if (names != null) {
                    for (String name : names) {
                        if (name.startsWith("vo_") && name.endsWith(".media")) {
                            knownArchiveStems.add(name.substring(0, name.length() - ".media".length()));
                        }
                    }
                }
            }
            indexInitialized = true;
        }
    }

    private static File getStorageDir() {
        File cached = cachedStorageDir;
        if (cached != null && cached.isDirectory()) {
            return cached;
        }
        if (ApplicationLoader.applicationContext == null) {
            return null;
        }
        File filesDir = ApplicationLoader.applicationContext.getFilesDir();
        if (filesDir == null) {
            return null;
        }
        File dir = new File(filesDir, DIR_NAME);
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File nomedia = new File(dir, ".nomedia");
        if (!nomedia.exists()) {
            try {
                //noinspection ResultOfMethodCallIgnored
                nomedia.createNewFile();
            } catch (Throwable ignore) {
            }
        }
        if (dir.isDirectory()) {
            cachedStorageDir = dir;
        }
        return dir;
    }
}
