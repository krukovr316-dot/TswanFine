package com.th3nekit.finegram.tswan;

import android.text.TextUtils;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.secretmedia.EncryptedFileInputStream;
import org.telegram.tgnet.TLRPC;
import org.telegram.tlgen.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public final class TswanSecretChatHelper {

    private TswanSecretChatHelper() {
    }

    public static boolean isScreenshotsAllowed() {
        return TswanAppearanceConfig.getSecretChatAllowScreenshots();
    }

    public static boolean isForwardAllowed() {
        return TswanAppearanceConfig.getSecretChatAllowForward();
    }

    public static boolean isSecretChatMessage(MessageObject msg) {
        return msg != null && msg.messageOwner != null
                && (DialogObject.isEncryptedDialog(msg.getDialogId())
                || msg.messageOwner instanceof TLRPC.TL_message_secret);
    }

    public static boolean isSecretChatMessage(TLRPC.Message msg) {
        return msg != null
                && (msg instanceof TLRPC.TL_message_secret
                || DialogObject.isEncryptedDialog(MessageObject.getDialogId(msg)));
    }

    public static boolean shouldSuppressScreenshotNotification(TLRPC.EncryptedChat encryptedChat) {
        return encryptedChat != null && isScreenshotsAllowed();
    }

    public static boolean canForwardSecretMessage(MessageObject msg) {
        if (!isForwardAllowed() || !isSecretChatMessage(msg)) {
            return false;
        }
        if (msg.getId() == 0) {
            return false;
        }
        TLRPC.Message owner = msg.messageOwner;
        if (msg.isQuickReply()
                || owner instanceof TLRPC.TL_messageService
                || owner.action != null && !(owner.action instanceof TLGen_MessageAction_messageActionEmpty)
                || msg.isLiveLocation()
                || msg.type == MessageObject.TYPE_PHONE_CALL
                || msg.isSponsored()
                || msg.type == MessageObject.TYPE_PAID_MEDIA
                || MessageObject.getMedia(owner) instanceof TLRPC.TL_messageMediaPaidMedia
                || msg.isPaidSuggestedPostProtected()
                || msg.type == MessageObject.TYPE_GIFT_STARS
                || msg.type == MessageObject.TYPE_GIFT_THEME_UPDATE
                || msg.type == MessageObject.TYPE_SUGGEST_BIRTHDAY
                || msg.type == MessageObject.TYPE_GIFT_OFFER
                || msg.type == MessageObject.TYPE_SHARING_OFFER
                || msg.type == MessageObject.TYPE_COMMUNITY_CHANGED) {
            return false;
        }
        if (TswanViewOnceManager.isViewOnceOrTtl(msg)) {
            return TswanViewOnceManager.canCaptureOrForward(msg)
                    || TswanViewOnceManager.hasSavedArchive(msg.currentAccount, msg.getDialogId(), msg.getId())
                    || hasQuickLocalFile(msg.currentAccount, owner);
        }
        return true;
    }

    public static boolean hasAnySecretChatMessage(ArrayList<MessageObject> messages) {
        if (messages == null || messages.isEmpty()) {
            return false;
        }
        for (int i = 0; i < messages.size(); i++) {
            if (isSecretChatMessage(messages.get(i))) {
                return true;
            }
        }
        return false;
    }

    public static ArrayList<MessageObject> sortChronologically(ArrayList<MessageObject> messages) {
        ArrayList<MessageObject> result = new ArrayList<>();
        if (messages == null || messages.isEmpty()) {
            return result;
        }
        ArrayList<IndexedMessage> indexed = new ArrayList<>(messages.size());
        for (int i = 0; i < messages.size(); i++) {
            MessageObject msg = messages.get(i);
            if (msg != null) {
                indexed.add(new IndexedMessage(msg, i));
            }
        }
        Collections.sort(indexed, (a, b) -> {
            int dateA = a.message.messageOwner != null ? a.message.messageOwner.date : 0;
            int dateB = b.message.messageOwner != null ? b.message.messageOwner.date : 0;
            int cmp = Integer.compare(dateA, dateB);
            if (cmp != 0) {
                return cmp;
            }
            cmp = Integer.compare(Math.abs(a.message.getId()), Math.abs(b.message.getId()));
            if (cmp != 0) {
                return cmp;
            }
            return Integer.compare(a.index, b.index);
        });
        for (int i = 0; i < indexed.size(); i++) {
            result.add(indexed.get(i).message);
        }
        return result;
    }

    public static File resolveDecryptedLocalFile(int account, MessageObject messageObject) {
        if (messageObject == null || messageObject.messageOwner == null) {
            return null;
        }
        try {
            File plain = TswanViewOnceManager.resolvePlaintextFile(account, messageObject);
            if (plain != null && plain.isFile() && plain.length() > 0 && !plain.getName().endsWith(".enc")) {
                return plain;
            }
            TLRPC.Message msg = messageObject.messageOwner;
            TLRPC.MessageMedia media = MessageObject.getMedia(msg);
            if (media instanceof TLRPC.TL_messageMediaDocument && media.document != null) {
                FileLoader loader = FileLoader.getInstance(account);
                File[] candidates = new File[] {
                        loader.getPathToAttach(media.document, true),
                        loader.getPathToAttach(media.document, false)
                };
                for (File candidate : candidates) {
                    File resolved = resolveCandidateFile(candidate, media);
                    if (resolved != null && resolved.isFile() && resolved.length() > 0) {
                        return resolved;
                    }
                }
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return null;
    }

    public static void showMissingMediaToast(int missingCount) {
        AndroidUtilities.runOnUIThread(() -> {
            if (ApplicationLoader.applicationContext == null) {
                return;
            }
            String text = missingCount > 1
                    ? "Некоторые медиа из секретного чата ещё не скачаны или удалены по таймеру"
                    : "Медиа из секретного чата ещё не скачано или удалено по таймеру";
            Toast.makeText(ApplicationLoader.applicationContext, text, Toast.LENGTH_SHORT).show();
        });
    }

    private static boolean hasQuickLocalFile(int account, TLRPC.Message owner) {
        if (owner == null) {
            return false;
        }
        try {
            if (!TextUtils.isEmpty(owner.attachPath)) {
                File f = new File(owner.attachPath);
                if (f.isFile() && f.length() > 0) {
                    return true;
                }
                File fEnc = new File(owner.attachPath + ".enc");
                if (fEnc.isFile() && fEnc.length() > 0) {
                    return true;
                }
            }
            FileLoader loader = FileLoader.getInstance(account);
            File p1 = loader.getPathToMessage(owner, false, false);
            if (p1 != null && ((p1.isFile() && p1.length() > 0) || hasEncFile(p1))) {
                return true;
            }
            File p2 = loader.getPathToMessage(owner, true, false);
            if (p2 != null && ((p2.isFile() && p2.length() > 0) || hasEncFile(p2))) {
                return true;
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return false;
    }

    private static boolean hasEncFile(File base) {
        if (base == null) {
            return false;
        }
        File enc = new File(base.getAbsolutePath() + ".enc");
        return enc.isFile() && enc.length() > 0;
    }

    private static File resolveCandidateFile(File candidate, TLRPC.MessageMedia media) {
        if (candidate == null) {
            return null;
        }
        if (candidate.isFile() && candidate.length() > 0) {
            return candidate.getName().endsWith(".enc") ? decryptToCache(candidate, media) : candidate;
        }
        File enc = new File(candidate.getAbsolutePath() + ".enc");
        if (enc.isFile() && enc.length() > 0) {
            return decryptToCache(enc, media);
        }
        return null;
    }

    private static File decryptToCache(File source, TLRPC.MessageMedia media) {
        if (source == null || !source.isFile() || source.length() == 0) {
            return null;
        }
        File cacheDir = FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE);
        if (cacheDir == null) {
            return null;
        }
        File keyFile = new File(FileLoader.getInternalCacheDir(), source.getName() + ".key");
        if (!keyFile.isFile()) {
            File parent = source.getParentFile();
            keyFile = parent != null ? new File(parent, source.getName() + ".key") : null;
        }
        if (keyFile == null || !keyFile.isFile()) {
            return null;
        }
        String ext = detectExtension(media);
        File tempOut = new File(cacheDir, "tswan_sec_dec_" + Math.abs(source.getName().hashCode()) + ext);
        if (tempOut.isFile() && tempOut.length() > 0) {
            return tempOut;
        }
        File tmp = new File(cacheDir, tempOut.getName() + ".tmp");
        InputStream in = null;
        FileOutputStream out = null;
        try {
            in = new EncryptedFileInputStream(source, keyFile);
            out = new FileOutputStream(tmp);
            byte[] buf = new byte[32 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
            out.close();
            out = null;
            if (tmp.isFile() && tmp.length() > 0) {
                if (tempOut.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    tempOut.delete();
                }
                if (tmp.renameTo(tempOut) && tempOut.isFile() && tempOut.length() > 0) {
                    return tempOut;
                }
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignore) {
            }
            try {
                if (out != null) out.close();
            } catch (Throwable ignore) {
            }
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
        return null;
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

    private static final class IndexedMessage {
        final MessageObject message;
        final int index;

        IndexedMessage(MessageObject message, int index) {
            this.message = message;
            this.index = index;
        }
    }
}
