/**
 * This is the source code of Finegram for Android.
 * It is licensed under GNU GPL v. 2 or later.
 *
 * Some ideas come from re:extera (GPL-3.0, Copyright the re:extera authors, https://github.com/fossSquad/re-extera).
 */

package com.th3nekit.finegram.privacy;

import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.TLEnumObject;
import org.telegram.tlgen.*;

import com.th3nekit.finegram.core.configs.FinegramPrivacyConfig;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class FGGhost {

    private static final Set<TLObject> attentionReads = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<TLObject> replyReads = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));
    private static final long[] lastOfflineAfterSendAt = new long[org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT];
    private static final boolean[] pendingOfflineAfterSend = new boolean[org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT];
    private static final Runnable[] offlineAfterSendRunnables = new Runnable[org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT];
    private static final long[] lastEnsureOfflineAt = new long[org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT];

    public static final class SendContext {
        public final long dialogId;
        public final long replyTopMsgId;
        public final boolean isSendingAction;
        public final boolean isReplyCandidate;

        SendContext(long dialogId, long replyTopMsgId, boolean isSendingAction, boolean isReplyCandidate) {
            this.dialogId = dialogId;
            this.replyTopMsgId = replyTopMsgId;
            this.isSendingAction = isSendingAction;
            this.isReplyCandidate = isReplyCandidate;
        }
    }

    private FGGhost() {
    }

    public static final String SHORTCUT_ID = "fg_ghost";
    public static final String SHORTCUT_ACTION = "com.tswan.fine.GHOST_OPEN";

    public static androidx.core.content.pm.ShortcutInfoCompat launcherShortcut(android.content.Context context) {
        final android.content.Intent intent = new android.content.Intent(context, org.telegram.ui.LaunchActivity.class);
        intent.setAction(SHORTCUT_ACTION);
        final String label = org.telegram.messenger.LocaleController.getString(org.telegram.messenger.R.string.FG_GhostShortcut);
        return new androidx.core.content.pm.ShortcutInfoCompat.Builder(context, SHORTCUT_ID)
                .setShortLabel(label)
                .setLongLabel(org.telegram.messenger.LocaleController.getString(org.telegram.messenger.R.string.FG_GhostShortcut_Long))
                .setIcon(androidx.core.graphics.drawable.IconCompat.createWithResource(context, org.telegram.messenger.R.drawable.fg_shortcut_ghost))
                .setRank(1)
                .setIntent(intent)
                .build();
    }

    public static void setEnabled(int account, boolean enable) {
        FinegramPrivacyConfig.INSTANCE.setGhostMode(enable);
        syncAllAccountsOnlineState();
    }

    public static void syncAllAccountsOnlineState() {
        final boolean hideOnline = shouldHideOnline();
        Utilities.stageQueue.postRunnable(() -> {
            for (int a = 0; a < org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT; a++) {
                try {
                    if (!org.telegram.messenger.UserConfig.getInstance(a).isClientActivated()) {
                        continue;
                    }
                    org.telegram.messenger.MessagesController.getInstance(a).syncGhostOnlineState(hideOnline);
                    if (hideOnline) {
                        sendOfflineStatus(a);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
        org.telegram.messenger.AndroidUtilities.runOnUIThread(() -> {
            try {
                if (org.telegram.ui.LaunchActivity.instance != null) {
                    org.telegram.ui.LaunchActivity.instance.refreshTswanEffects();
                }
                org.telegram.messenger.NotificationCenter.getGlobalInstance()
                        .postNotificationName(org.telegram.messenger.NotificationCenter.mainUserInfoChanged);
            } catch (Throwable ignored) {
            }
        });
    }

    public static void ensureOfflineAllIfNeeded() {
        if (!shouldHideOnline()) {
            return;
        }
        for (int a = 0; a < org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT; a++) {
            try {
                if (org.telegram.messenger.UserConfig.getInstance(a).isClientActivated()) {
                    ensureOfflineIfNeeded(a);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void ensureOfflineIfNeeded(int account) {
        if (account < 0 || account >= org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT) {
            return;
        }
        if (!shouldHideOnline()) {
            return;
        }
        final long now = android.os.SystemClock.elapsedRealtime();
        synchronized (lastEnsureOfflineAt) {
            if (lastEnsureOfflineAt[account] != 0L && now - lastEnsureOfflineAt[account] < 3000L) {
                return;
            }
            lastEnsureOfflineAt[account] = now;
        }
        Utilities.stageQueue.postRunnable(() -> {
            try {
                if (!shouldHideOnline() || !org.telegram.messenger.UserConfig.getInstance(account).isClientActivated()) {
                    return;
                }
                org.telegram.messenger.MessagesController.getInstance(account).syncGhostOnlineState(true);
                sendOfflineStatus(account);
            } catch (Throwable ignored) {
            }
        });
    }

    private static void sendOfflineStatus(int account) {
        try {
            if (!org.telegram.messenger.UserConfig.getInstance(account).isClientActivated()) {
                return;
            }
            final TLMethod_account_updateStatus offline = new TLMethod_account_updateStatus();
            offline.offline = true;
            ConnectionsManager.getInstance(account).sendRequest(offline, (response, error) -> {});
        } catch (Throwable ignored) {
        }
    }

    public static boolean onLaunchIntent(android.content.Intent intent) {
        if (intent == null || !SHORTCUT_ACTION.equals(intent.getAction())) return false;
        intent.setAction(android.content.Intent.ACTION_MAIN);
        if (on()) return true;
        setEnabled(org.telegram.messenger.UserConfig.selectedAccount, true);
        org.telegram.messenger.AndroidUtilities.runOnUIThread(() -> {
            try {
                org.telegram.ui.Components.BulletinFactory.global().createSimpleBulletin(
                        org.telegram.messenger.R.raw.chats_infotip,
                        org.telegram.messenger.LocaleController.getString(org.telegram.messenger.R.string.FG_GhostShortcut_Enabled)).show();
            } catch (Throwable ignored) {
            }
        }, 900);
        return true;
    }

    public static final int PASS = 0;
    public static final int DROP = 1;

    private static boolean on() {
        return FinegramPrivacyConfig.INSTANCE.getGhostMode();
    }

    public static boolean isMasterEnabled() {
        return on();
    }

    public static boolean shouldHideOnline() {
        return on() && FinegramPrivacyConfig.INSTANCE.getGhostHideOnline();
    }

    public static boolean shouldHideReadingFor(long dialogId) {
        return on() && FinegramPrivacyConfig.INSTANCE.getGhostHideReading()
                && (FGGhostExceptions.empty() || !FGGhostExceptions.excluded(dialogId));
    }

    public static boolean shouldHideTypingFor(long dialogId) {
        return on() && FinegramPrivacyConfig.INSTANCE.getGhostHideTyping()
                && (FGGhostExceptions.empty() || !FGGhostExceptions.excluded(dialogId));
    }

    public static boolean shouldOfflineAfterSend() {
        return on() && FinegramPrivacyConfig.INSTANCE.getGhostOfflineAfterSend();
    }

    public static boolean shouldReadOnReply() {
        return on() && FinegramPrivacyConfig.INSTANCE.getGhostReadOnReply();
    }

    public static boolean isStealthStoriesActive() {
        return FinegramPrivacyConfig.INSTANCE.getStealthStoryView()
                || (on() && FinegramPrivacyConfig.INSTANCE.getGhostHideStoryViews());
    }

    public static boolean isStealthStoriesFor(long dialogId) {
        if (FinegramPrivacyConfig.INSTANCE.getStealthStoryView()) {
            return true;
        }
        return on() && FinegramPrivacyConfig.INSTANCE.getGhostHideStoryViews()
                && (FGGhostExceptions.empty() || !FGGhostExceptions.excluded(dialogId));
    }

    public static boolean toggleStealthStories(long dialogId) {
        final boolean currentlyActive = isStealthStoriesFor(dialogId);
        if (currentlyActive) {
            FinegramPrivacyConfig.INSTANCE.setStealthStoryView(false);
            if (on() && FinegramPrivacyConfig.INSTANCE.getGhostHideStoryViews()) {
                FinegramPrivacyConfig.INSTANCE.setGhostHideStoryViews(false);
            }
            return false;
        } else {
            FinegramPrivacyConfig.INSTANCE.setStealthStoryView(true);
            return true;
        }
    }

    public static int decide(TLObject request) {
        if (request == null) return PASS;
        if (attentionReads.remove(request)) return PASS;
        if (replyReads.remove(request)) return PASS;

        if (isStoryView(request)) {
            if (FinegramPrivacyConfig.INSTANCE.getStealthStoryView()) {
                return DROP;
            }
            if (on() && FinegramPrivacyConfig.INSTANCE.getGhostHideStoryViews()
                    && (FGGhostExceptions.empty() || !FGGhostExceptions.excluded(peerOf(request)))) {
                return DROP;
            }
            return PASS;
        }

        if (!on()) return PASS;

        if (request instanceof TLMethod_account_updateStatus) {
            if (FinegramPrivacyConfig.INSTANCE.getGhostHideOnline()
                    && !((TLMethod_account_updateStatus) request).offline) {
                return DROP;
            }
            return PASS;
        }

        if (!FGGhostExceptions.empty() && FGGhostExceptions.excluded(peerOf(request))) {
            return PASS;
        }

        if (FinegramPrivacyConfig.INSTANCE.getGhostHideReading() && isReading(request)) {
            return DROP;
        }
        if (FinegramPrivacyConfig.INSTANCE.getGhostHideTyping() && isTyping(request)) {
            return DROP;
        }
        return PASS;
    }

    public static void allowAttentionRead(TLObject request) {
        if (request instanceof TLMethod_messages_readMessageContents
                || request instanceof TLMethod_channels_readMessageContents) {
            attentionReads.add(request);
        }
    }

    public static void allowReplyRead(TLObject request) {
        if (request != null) {
            replyReads.add(request);
        }
    }

    public static void amend(TLObject request) {
        if (request == null || !on()) return;
        if (FinegramPrivacyConfig.INSTANCE.getGhostHideOnline()
                && request instanceof TLMethod_account_updateStatus) {
            ((TLMethod_account_updateStatus) request).offline = true;
        }
    }

    public static TLObject fakeAnswer(TLObject request) {
        if (request instanceof TLMethod_stories_readStories) {
            return new org.telegram.tgnet.Vector<>(org.telegram.tgnet.Vector.Int::TLDeserialize);
        }
        if (request instanceof TLMethod_stories_incrementStoryViews
                || request instanceof TLMethod_account_updateStatus
                || isTyping(request)
                || request instanceof TLMethod_channels_readHistory
                || request instanceof TLMethod_channels_readMessageContents
                || request instanceof TLMethod_messages_readEncryptedHistory
                || request instanceof TLMethod_messages_readDiscussion
                || request instanceof TLMethod_messages_readSavedHistory) {
            return new TLEnumObject<>(TLGen_Bool.boolTrue);
        }
        if (request instanceof TLMethod_messages_readHistory
                || request instanceof TLMethod_messages_readMessageContents) {
            TLGen_messages_AffectedMessages affected = new TLGen_messages_AffectedMessages();
            affected.pts = -1;
            affected.pts_count = 0;
            return affected;
        }
        if (request instanceof TLMethod_messages_readMentions
                || request instanceof TLMethod_messages_readReactions) {
            TLGen_messages_AffectedHistory affected = new TLGen_messages_AffectedHistory();
            affected.pts = -1;
            affected.pts_count = 0;
            return affected;
        }
        return null;
    }

    public static SendContext captureSendContext(TLObject request) {
        if (request == null || !isSending(request)) {
            return null;
        }
        long dialogId = 0;
        long topMsgId = 0;
        boolean replyCandidate = false;
        try {
            if (request instanceof TLRPC.TL_messages_sendMessage) {
                TLRPC.TL_messages_sendMessage r = (TLRPC.TL_messages_sendMessage) request;
                dialogId = peerId(r.peer);
                topMsgId = extractTopMsgId(r.reply_to);
                replyCandidate = r.schedule_date == 0;
            } else if (request instanceof TLRPC.TL_messages_sendMedia) {
                TLRPC.TL_messages_sendMedia r = (TLRPC.TL_messages_sendMedia) request;
                dialogId = peerId(r.peer);
                topMsgId = extractTopMsgId(r.reply_to);
                replyCandidate = r.schedule_date == 0;
            } else if (request instanceof TLMethod_messages_sendMultiMedia) {
                TLMethod_messages_sendMultiMedia r = (TLMethod_messages_sendMultiMedia) request;
                dialogId = peerId(r.peer);
                topMsgId = extractTopMsgId(r.reply_to);
                replyCandidate = r.schedule_date == 0;
            } else if (request instanceof TLMethod_messages_forwardMessages) {
                TLMethod_messages_forwardMessages r = (TLMethod_messages_forwardMessages) request;
                dialogId = peerId(r.to_peer);
                topMsgId = r.top_msg_id != 0 ? r.top_msg_id : extractTopMsgId(r.reply_to);
                replyCandidate = r.schedule_date == 0;
            } else if (request instanceof TLMethod_messages_sendInlineBotResult) {
                TLMethod_messages_sendInlineBotResult r = (TLMethod_messages_sendInlineBotResult) request;
                dialogId = peerId(r.peer);
                topMsgId = extractTopMsgId(r.reply_to);
                replyCandidate = r.schedule_date == 0;
            } else if (request instanceof TLMethod_messages_sendQuickReplyMessages) {
                TLMethod_messages_sendQuickReplyMessages r = (TLMethod_messages_sendQuickReplyMessages) request;
                dialogId = peerId(r.peer);
                replyCandidate = true;
            } else if (request instanceof TLMethod_messages_sendEncrypted) {
                TLMethod_messages_sendEncrypted r = (TLMethod_messages_sendEncrypted) request;
                if (r.peer != null) {
                    dialogId = org.telegram.messenger.DialogObject.makeEncryptedDialogId(r.peer.chat_id);
                }
                replyCandidate = true;
            } else if (request instanceof TLMethod_messages_sendEncryptedFile) {
                TLMethod_messages_sendEncryptedFile r = (TLMethod_messages_sendEncryptedFile) request;
                if (r.peer != null) {
                    dialogId = org.telegram.messenger.DialogObject.makeEncryptedDialogId(r.peer.chat_id);
                }
                replyCandidate = true;
            } else if (request instanceof TLRPC.TL_messages_sendEncryptedMultiMedia) {
                replyCandidate = false;
            }
        } catch (Throwable ignored) {
        }
        return new SendContext(dialogId, topMsgId, true, replyCandidate);
    }

    private static long extractTopMsgId(TLGen_InputReplyTo replyTo) {
        if (replyTo instanceof TLGen_InputReplyTo_inputReplyToMessage) {
            return ((TLGen_InputReplyTo_inputReplyToMessage) replyTo).top_msg_id;
        }
        return 0;
    }

    public static void afterSend(int account, TLObject request) {
        afterSend(account, request, captureSendContext(request));
    }

    public static void afterSend(int account, TLObject request, SendContext ctx) {
        if (!on()) return;
        if (account < 0 || account >= org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT) return;
        final boolean sending = (ctx != null && ctx.isSendingAction) || isSending(request);
        if (!sending) return;

        if (shouldReadOnReply() && ctx != null && ctx.isReplyCandidate && ctx.dialogId != 0
                && shouldHideReadingFor(ctx.dialogId)) {
            org.telegram.messenger.AndroidUtilities.runOnUIThread(() -> sendReplyRead(account, ctx.dialogId, ctx.replyTopMsgId));
        }

        if (shouldOfflineAfterSend()) {
            scheduleOfflineAfterSend(account);
        }
    }

    private static void scheduleOfflineAfterSend(int account) {
        final long now = android.os.SystemClock.elapsedRealtime();
        final boolean fireNow;
        final long delayMs;
        final Runnable task;
        final Runnable cancelPrev;
        synchronized (lastOfflineAfterSendAt) {
            final long last = lastOfflineAfterSendAt[account];
            final long elapsed = now - last;
            if (last == 0L || elapsed >= 250L) {
                lastOfflineAfterSendAt[account] = now;
                pendingOfflineAfterSend[account] = false;
                cancelPrev = offlineAfterSendRunnables[account];
                offlineAfterSendRunnables[account] = null;
                fireNow = true;
                delayMs = 0L;
            } else if (!pendingOfflineAfterSend[account]) {
                pendingOfflineAfterSend[account] = true;
                cancelPrev = null;
                fireNow = false;
                delayMs = Math.max(50L, 250L - elapsed);
            } else {
                return;
            }
            task = () -> {
                if (!fireNow) {
                    synchronized (lastOfflineAfterSendAt) {
                        pendingOfflineAfterSend[account] = false;
                        offlineAfterSendRunnables[account] = null;
                        lastOfflineAfterSendAt[account] = android.os.SystemClock.elapsedRealtime();
                    }
                }
                try {
                    if (!shouldOfflineAfterSend() || !org.telegram.messenger.UserConfig.getInstance(account).isClientActivated()) {
                        return;
                    }
                    if (shouldHideOnline()) {
                        org.telegram.messenger.MessagesController.getInstance(account).syncGhostOnlineState(true);
                    }
                    sendOfflineStatus(account);
                } catch (Throwable ignored) {
                }
            };
            if (!fireNow) {
                offlineAfterSendRunnables[account] = task;
            }
        }
        if (cancelPrev != null) {
            Utilities.stageQueue.cancelRunnable(cancelPrev);
        }
        if (fireNow) {
            Utilities.stageQueue.postRunnable(task);
        } else {
            Utilities.stageQueue.postRunnable(task, delayMs);
        }
    }

    private static void sendReplyRead(int account, long dialogId, long topMsgId) {
        try {
            if (!org.telegram.messenger.UserConfig.getInstance(account).isClientActivated()) {
                return;
            }
            final org.telegram.messenger.MessagesController mc =
                    org.telegram.messenger.MessagesController.getInstance(account);
            if (org.telegram.messenger.DialogObject.isEncryptedDialog(dialogId)) {
                TLRPC.EncryptedChat chat = mc.getEncryptedChat(org.telegram.messenger.DialogObject.getEncryptedChatId(dialogId));
                if (chat instanceof TLRPC.TL_encryptedChat && chat.auth_key != null && chat.auth_key.length > 1) {
                    TLMethod_messages_readEncryptedHistory req = new TLMethod_messages_readEncryptedHistory();
                    req.peer = new TLGen_InputEncryptedChat();
                    req.peer.chat_id = chat.id;
                    req.peer.access_hash = chat.access_hash;
                    req.max_date = ConnectionsManager.getInstance(account).getCurrentTime();
                    allowReplyRead(req);
                    ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> {});
                }
                return;
            }
            final TLGen_InputPeer inputPeer = mc.getInputPeer(dialogId);
            if (inputPeer == null || inputPeer instanceof TLGen_InputPeer_inputPeerEmpty) {
                return;
            }
            final TLGen_Dialog dialog = mc.dialogs_dict.get(dialogId);
            final int maxId = dialog != null && dialog.top_message > 0 ? dialog.top_message : 0;
            final org.telegram.tgnet.TLMethod<?> req;
            if (topMsgId != 0 && !mc.isForum(dialogId)) {
                TLMethod_messages_readDiscussion d = new TLMethod_messages_readDiscussion();
                d.peer = inputPeer;
                d.msg_id = (int) topMsgId;
                d.read_max_id = maxId;
                req = d;
            } else if (inputPeer instanceof TLGen_InputPeer_inputPeerChannel) {
                TLMethod_channels_readHistory ch = new TLMethod_channels_readHistory();
                ch.channel = mc.getInputChannel(-dialogId);
                if (ch.channel == null) {
                    return;
                }
                ch.max_id = maxId;
                req = ch;
            } else {
                TLMethod_messages_readHistory rh = new TLMethod_messages_readHistory();
                rh.peer = inputPeer;
                rh.max_id = maxId;
                req = rh;
            }
            allowReplyRead(req);
            ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> {
                if (error == null && response instanceof TLGen_messages_AffectedMessages) {
                    TLGen_messages_AffectedMessages res = (TLGen_messages_AffectedMessages) response;
                    mc.processNewDifferenceParams(-1, res.pts, -1, res.pts_count);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static long peerOf(TLObject request) {
        try {
            if (request instanceof TLMethod_messages_readHistory) {
                return peerId(((TLMethod_messages_readHistory) request).peer);
            }
            if (request instanceof TLMethod_messages_readSavedHistory) {
                final TLMethod_messages_readSavedHistory typed = (TLMethod_messages_readSavedHistory) request;
                return peerId(typed.parent_peer != null ? typed.parent_peer : typed.peer);
            }
            if (request instanceof TLMethod_messages_setTyping) {
                return peerId(((TLMethod_messages_setTyping) request).peer);
            }
            if (request instanceof TLMethod_messages_readEncryptedHistory) {
                final TLMethod_messages_readEncryptedHistory typed = (TLMethod_messages_readEncryptedHistory) request;
                return typed.peer == null ? 0 : org.telegram.messenger.DialogObject.makeEncryptedDialogId(typed.peer.chat_id);
            }
            if (request instanceof TLMethod_messages_setEncryptedTyping) {
                final TLMethod_messages_setEncryptedTyping typed = (TLMethod_messages_setEncryptedTyping) request;
                return typed.peer == null ? 0 : org.telegram.messenger.DialogObject.makeEncryptedDialogId(typed.peer.chat_id);
            }
            if (request instanceof TLMethod_messages_readMentions) {
                return peerId(((TLMethod_messages_readMentions) request).peer);
            }
            if (request instanceof TLMethod_messages_readReactions) {
                return peerId(((TLMethod_messages_readReactions) request).peer);
            }
            if (request instanceof TLMethod_channels_readHistory) {
                final TLMethod_channels_readHistory typed = (TLMethod_channels_readHistory) request;
                return typed.channel == null ? 0 : -typed.channel.channel_id;
            }
            if (request instanceof TLMethod_messages_readDiscussion) {
                return peerId(((TLMethod_messages_readDiscussion) request).peer);
            }
            if (request instanceof TLMethod_channels_readMessageContents) {
                final TLMethod_channels_readMessageContents typed = (TLMethod_channels_readMessageContents) request;
                return typed.channel == null ? 0 : -typed.channel.channel_id;
            }
            if (request instanceof TLMethod_stories_readStories) {
                return peerId(((TLMethod_stories_readStories) request).peer);
            }
            if (request instanceof TLMethod_stories_incrementStoryViews) {
                return peerId(((TLMethod_stories_incrementStoryViews) request).peer);
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static long peerId(TLGen_InputPeer peer) {
        if (peer == null) {
            return 0;
        }
        if (peer.user_id != 0) {
            return peer.user_id;
        }
        if (peer.chat_id != 0) {
            return -peer.chat_id;
        }
        if (peer.channel_id != 0) {
            return -peer.channel_id;
        }
        return 0;
    }

    private static boolean isReading(TLObject request) {
        return request instanceof TLMethod_messages_readHistory
                || request instanceof TLMethod_channels_readHistory
                || request instanceof TLMethod_messages_readDiscussion
                || request instanceof TLMethod_messages_readEncryptedHistory
                || request instanceof TLMethod_channels_readMessageContents
                || request instanceof TLMethod_messages_readMessageContents
                || request instanceof TLMethod_messages_readSavedHistory
                || request instanceof TLMethod_messages_readMentions
                || request instanceof TLMethod_messages_readReactions;
    }

    private static boolean isTyping(TLObject request) {
        return request instanceof TLMethod_messages_setTyping
                || request instanceof TLMethod_messages_setEncryptedTyping;
    }

    private static boolean isStoryView(TLObject request) {
        return request instanceof TLMethod_stories_readStories
                || request instanceof TLMethod_stories_incrementStoryViews;
    }

    private static boolean isSending(TLObject request) {
        return request instanceof TLRPC.TL_messages_sendMessage
                || request instanceof TLRPC.TL_messages_sendMedia
                || request instanceof TLMethod_messages_sendMultiMedia
                || request instanceof TLMethod_messages_forwardMessages
                || request instanceof TLMethod_messages_sendInlineBotResult
                || request instanceof TLMethod_messages_editMessage
                || request instanceof TLMethod_messages_sendReaction
                || request instanceof TLMethod_messages_sendScheduledMessages
                || request instanceof TLMethod_messages_sendEncrypted
                || request instanceof TLMethod_messages_sendEncryptedFile
                || request instanceof TLRPC.TL_messages_sendEncryptedMultiMedia
                || request instanceof TLMethod_messages_sendVote
                || request instanceof TLMethod_messages_sendQuickReplyMessages
                || request instanceof TLMethod_messages_sendWebViewData;
    }
}
