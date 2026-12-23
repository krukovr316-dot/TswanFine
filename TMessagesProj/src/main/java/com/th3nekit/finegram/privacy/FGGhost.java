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
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stories;

import com.th3nekit.finegram.core.configs.FinegramPrivacyConfig;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class FGGhost {

    private static final Set<TLObject> attentionReads = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));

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
        final boolean hideOnline = enable && FinegramPrivacyConfig.INSTANCE.getGhostHideOnline();
        Utilities.globalQueue.postRunnable(() -> {
            for (int a = 0; a < org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT; a++) {
                try {
                    if (!org.telegram.messenger.UserConfig.getInstance(a).isClientActivated()) {
                        continue;
                    }
                    org.telegram.messenger.MessagesController.getInstance(a).syncGhostOnlineState(hideOnline);
                    if (hideOnline) {
                        final TL_account.updateStatus offline = new TL_account.updateStatus();
                        offline.offline = true;
                        ConnectionsManager.getInstance(a).sendRequest(offline, (response, error) -> {});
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

    public static boolean shouldHideOnline() {
        return on() && FinegramPrivacyConfig.INSTANCE.getGhostHideOnline();
    }

    public static boolean shouldHideTypingFor(long dialogId) {
        return on() && FinegramPrivacyConfig.INSTANCE.getGhostHideTyping()
                && (FGGhostExceptions.empty() || !FGGhostExceptions.excluded(dialogId));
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
        if (attentionReads.remove(request)) return PASS;
        if (request == null) return PASS;

        if (isStoryView(request)) {
            if (FinegramPrivacyConfig.INSTANCE.getStealthStoryView()) {
                return DROP;
            }
            if (on() && FinegramPrivacyConfig.INSTANCE.getGhostHideStoryViews()
                    && (FGGhostExceptions.empty() || !FGGhostExceptions.excluded(peerOf(request)))) {
                return DROP;
            }
        }

        if (!on()) return PASS;

        if (request instanceof TL_account.updateStatus) {
            if (FinegramPrivacyConfig.INSTANCE.getGhostHideOnline()
                    && !((TL_account.updateStatus) request).offline) {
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
        if (FinegramPrivacyConfig.INSTANCE.getGhostHideStoryViews() && isStoryView(request)) {
            return DROP;
        }
        return PASS;
    }

    public static void allowAttentionRead(TLObject request) {
        if (request instanceof TLRPC.TL_messages_readMessageContents
                || request instanceof TLRPC.TL_channels_readMessageContents) {
            attentionReads.add(request);
        }
    }

    public static void amend(TLObject request) {
        if (request == null || !on()) return;
        if (FinegramPrivacyConfig.INSTANCE.getGhostHideOnline()
                && request instanceof TL_account.updateStatus) {
            ((TL_account.updateStatus) request).offline = true;
        }
    }

    public static TLObject fakeAnswer(TLObject request) {
        if (isStoryView(request)
                || request instanceof TL_account.updateStatus
                || isTyping(request)
                || request instanceof TLRPC.TL_channels_readHistory
                || request instanceof TLRPC.TL_channels_readMessageContents
                || request instanceof TLRPC.TL_messages_readEncryptedHistory
                || request instanceof TLRPC.TL_messages_readDiscussion) {
            return new TLRPC.TL_boolTrue();
        }
        if (request instanceof TLRPC.TL_messages_readHistory
                || request instanceof TLRPC.TL_messages_readMessageContents
                || request instanceof TLRPC.TL_messages_readSavedHistory) {
            TLRPC.TL_messages_affectedMessages affected = new TLRPC.TL_messages_affectedMessages();
            affected.pts = -1;
            affected.pts_count = 0;
            return affected;
        }
        if (request instanceof TLRPC.TL_messages_readMentions
                || request instanceof TLRPC.TL_messages_readReactions) {
            TLRPC.TL_messages_affectedHistory affected = new TLRPC.TL_messages_affectedHistory();
            affected.pts = -1;
            affected.pts_count = 0;
            return affected;
        }
        return null;
    }

    public static void afterSend(int account, TLObject request) {
        if (request == null || !on()) return;
        if (!FinegramPrivacyConfig.INSTANCE.getGhostOfflineAfterSend()) return;
        if (!isSending(request)) return;
        Utilities.globalQueue.postRunnable(() -> {
            try {
                final TL_account.updateStatus offline = new TL_account.updateStatus();
                offline.offline = true;
                ConnectionsManager.getInstance(account).sendRequest(offline, (response, error) -> {});
            } catch (Throwable ignored) {
            }
        });
    }

    private static long peerOf(TLObject request) {
        try {
            if (request instanceof TLRPC.TL_messages_readHistory) {
                return peerId(((TLRPC.TL_messages_readHistory) request).peer);
            }
            if (request instanceof TLRPC.TL_messages_readSavedHistory) {
                final TLRPC.TL_messages_readSavedHistory typed = (TLRPC.TL_messages_readSavedHistory) request;
                return peerId(typed.parent_peer != null ? typed.parent_peer : typed.peer);
            }
            if (request instanceof TLRPC.TL_messages_setTyping) {
                return peerId(((TLRPC.TL_messages_setTyping) request).peer);
            }
            if (request instanceof TLRPC.TL_messages_readEncryptedHistory) {
                final TLRPC.TL_messages_readEncryptedHistory typed = (TLRPC.TL_messages_readEncryptedHistory) request;
                return typed.peer == null ? 0 : org.telegram.messenger.DialogObject.makeEncryptedDialogId(typed.peer.chat_id);
            }
            if (request instanceof TLRPC.TL_messages_setEncryptedTyping) {
                final TLRPC.TL_messages_setEncryptedTyping typed = (TLRPC.TL_messages_setEncryptedTyping) request;
                return typed.peer == null ? 0 : org.telegram.messenger.DialogObject.makeEncryptedDialogId(typed.peer.chat_id);
            }
            if (request instanceof TLRPC.TL_messages_readMentions) {
                return peerId(((TLRPC.TL_messages_readMentions) request).peer);
            }
            if (request instanceof TLRPC.TL_messages_readReactions) {
                return peerId(((TLRPC.TL_messages_readReactions) request).peer);
            }
            if (request instanceof TLRPC.TL_channels_readHistory) {
                final TLRPC.TL_channels_readHistory typed = (TLRPC.TL_channels_readHistory) request;
                return typed.channel == null ? 0 : -typed.channel.channel_id;
            }
            if (request instanceof TLRPC.TL_messages_readDiscussion) {
                return peerId(((TLRPC.TL_messages_readDiscussion) request).peer);
            }
            if (request instanceof TLRPC.TL_channels_readMessageContents) {
                final TLRPC.TL_channels_readMessageContents typed = (TLRPC.TL_channels_readMessageContents) request;
                return typed.channel == null ? 0 : -typed.channel.channel_id;
            }
            if (request instanceof TL_stories.TL_stories_readStories) {
                return peerId(((TL_stories.TL_stories_readStories) request).peer);
            }
            if (request instanceof TL_stories.TL_stories_incrementStoryViews) {
                return peerId(((TL_stories.TL_stories_incrementStoryViews) request).peer);
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static long peerId(TLRPC.InputPeer peer) {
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
        return request instanceof TLRPC.TL_messages_readHistory
                || request instanceof TLRPC.TL_channels_readHistory
                || request instanceof TLRPC.TL_messages_readDiscussion
                || request instanceof TLRPC.TL_messages_readEncryptedHistory
                || request instanceof TLRPC.TL_channels_readMessageContents
                || request instanceof TLRPC.TL_messages_readMessageContents
                || request instanceof TLRPC.TL_messages_readSavedHistory
                || request instanceof TLRPC.TL_messages_readMentions
                || request instanceof TLRPC.TL_messages_readReactions;
    }

    private static boolean isTyping(TLObject request) {
        return request instanceof TLRPC.TL_messages_setTyping
                || request instanceof TLRPC.TL_messages_setEncryptedTyping;
    }

    private static boolean isStoryView(TLObject request) {
        return request instanceof TL_stories.TL_stories_readStories
                || request instanceof TL_stories.TL_stories_incrementStoryViews;
    }

    private static boolean isSending(TLObject request) {
        return request instanceof TLRPC.TL_messages_sendMessage
                || request instanceof TLRPC.TL_messages_sendMedia
                || request instanceof TLRPC.TL_messages_sendMultiMedia
                || request instanceof TLRPC.TL_messages_forwardMessages
                || request instanceof TLRPC.TL_messages_sendInlineBotResult
                || request instanceof TLRPC.TL_messages_editMessage
                || request instanceof TLRPC.TL_messages_sendReaction
                || request instanceof TLRPC.TL_messages_sendScheduledMessages
                || request instanceof TLRPC.TL_messages_sendEncrypted
                || request instanceof TLRPC.TL_messages_sendEncryptedFile
                || request instanceof TLRPC.TL_messages_sendEncryptedMultiMedia;
    }
}
