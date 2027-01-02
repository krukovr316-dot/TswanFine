package com.th3nekit.finegram.tswan;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tlgen.*;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Displays all hidden chats ("Спрятанные") for the current account with avatars,
 * type badges, instant return ("Вернуть"), and optional biometric lock entry.
 */
public class TswanHiddenChatsActivity extends BaseFragment {

    private static final String TITLE = "Спрятанные";

    private TswanAppearanceConfig.Palette palette;
    private FrameLayout rootLayout;
    private RecyclerView listView;
    private LinearLayout emptyContainer;
    private HiddenChatsAdapter adapter;

    private final ArrayList<Long> hiddenIds = new ArrayList<>();
    private final HashSet<Long> loadingEntityIds = new HashSet<>();

    private final Runnable hiddenListener = this::reloadData;
    private final Runnable appearanceListener = this::refreshThemeAndUi;

    public static void openWithOptionalBiometric(BaseFragment parent) {
        if (parent == null) {
            return;
        }
        if (!TswanHiddenChatsManager.isBiometricEnabled()) {
            openDirectly(parent);
            return;
        }
        final Activity activity = parent.getParentActivity();
        if (!(activity instanceof FragmentActivity)) {
            openDirectly(parent);
            return;
        }
        try {
            final BiometricManager biometricManager = BiometricManager.from(activity);
            final BiometricPrompt.PromptInfo promptInfo;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                final int authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
                if (biometricManager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
                    openDirectly(parent);
                    return;
                }
                promptInfo = new BiometricPrompt.PromptInfo.Builder()
                        .setTitle(TITLE)
                        .setSubtitle("Подтвердите личность")
                        .setAllowedAuthenticators(authenticators)
                        .setConfirmationRequired(false)
                        .build();
            } else {
                final boolean hasBiometric = biometricManager.canAuthenticate(
                        BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS;
                final KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
                final boolean hasDeviceCredential = km != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && km.isDeviceSecure();
                if (!hasBiometric && !hasDeviceCredential) {
                    openDirectly(parent);
                    return;
                }
                promptInfo = new BiometricPrompt.PromptInfo.Builder()
                        .setTitle(TITLE)
                        .setSubtitle("Подтвердите личность")
                        .setDeviceCredentialAllowed(true)
                        .setConfirmationRequired(false)
                        .build();
            }

            final BiometricPrompt prompt = new BiometricPrompt(
                    (FragmentActivity) activity,
                    ContextCompat.getMainExecutor(activity),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                            openDirectly(parent);
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                            if (errorCode == BiometricPrompt.ERROR_HW_NOT_PRESENT
                                    || errorCode == BiometricPrompt.ERROR_HW_UNAVAILABLE
                                    || errorCode == BiometricPrompt.ERROR_NO_BIOMETRICS
                                    || errorCode == BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL) {
                                openDirectly(parent);
                            }
                        }
                    }
            );
            prompt.authenticate(promptInfo);
        } catch (Throwable ignored) {
            openDirectly(parent);
        }
    }

    private static void openDirectly(BaseFragment parent) {
        if (parent == null || parent.isFinished) {
            return;
        }
        final TswanHiddenChatsActivity fragment = new TswanHiddenChatsActivity();
        fragment.setCurrentAccount(parent.getCurrentAccount());
        parent.presentFragment(fragment);
    }

    @Override
    public boolean onFragmentCreate() {
        TswanHiddenChatsManager.addListener(hiddenListener);
        TswanAppearanceConfig.addListener(appearanceListener);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        TswanHiddenChatsManager.removeListener(hiddenListener);
        TswanAppearanceConfig.removeListener(appearanceListener);
        super.onFragmentDestroy();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshThemeAndUi();
        reloadData();
    }

    @Override
    public View createView(Context context) {
        palette = TswanAppearanceConfig.resolvePalette(getResourceProvider());

        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(TITLE);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        rootLayout = new FrameLayout(context);

        listView = new RecyclerView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setClipToPadding(false);
        listView.setPadding(0, dp(10), 0, dp(24));
        listView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        adapter = new HiddenChatsAdapter(context);
        listView.setAdapter(adapter);
        rootLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        emptyContainer = buildEmptyState(context);
        rootLayout.addView(emptyContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        applyTheme();
        reloadData();
        return fragmentView = rootLayout;
    }

    private LinearLayout buildEmptyState(Context context) {
        final LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        container.setPadding(dp(32), dp(24), dp(32), dp(48));

        final FrameLayout iconCircle = new FrameLayout(context);
        iconCircle.setTag("empty_circle");
        final ImageView icon = new ImageView(context);
        icon.setTag("empty_icon");
        icon.setImageResource(R.drawable.msg_archive_hide);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        iconCircle.addView(icon, LayoutHelper.createFrame(34, 34, Gravity.CENTER));
        container.addView(iconCircle, LayoutHelper.createLinear(76, 76, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 18));

        final TextView titleView = new TextView(context);
        titleView.setTag("empty_title");
        titleView.setText("Скрытых чатов нет");
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        titleView.setGravity(Gravity.CENTER);
        container.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        final TextView hintView = new TextView(context);
        hintView.setTag("empty_hint");
        hintView.setText("Откройте любой чат, нажмите ⋮ → «Спрятать» или удерживайте чат в списке диалогов.");
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        hintView.setLineSpacing(dp(2), 1f);
        hintView.setGravity(Gravity.CENTER);
        container.addView(hintView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        return container;
    }

    private void applyTheme() {
        palette = TswanAppearanceConfig.resolvePalette(getResourceProvider());
        if (actionBar != null) {
            actionBar.setBackgroundColor(palette.getHubBg());
            actionBar.setTitleColor(palette.getHubTitle());
            actionBar.setSubtitleColor(palette.getHubSubtitle());
            actionBar.setItemsColor(palette.getHubTitle(), false);
            actionBar.setItemsBackgroundColor(ColorUtils.setAlphaComponent(palette.getAccent(), palette.getHubDark() ? 52 : 34), false);
        }
        if (rootLayout != null) {
            rootLayout.setBackgroundColor(palette.getHubBg());
        }
        if (emptyContainer != null) {
            final View circle = emptyContainer.findViewWithTag("empty_circle");
            if (circle != null) {
                final GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(palette.getHubIconBg());
                bg.setStroke(dp(1), ColorUtils.setAlphaComponent(palette.getAccent(), palette.getHubDark() ? 130 : 95));
                circle.setBackground(bg);
            }
            final ImageView icon = emptyContainer.findViewWithTag("empty_icon");
            if (icon != null) {
                icon.setColorFilter(new PorterDuffColorFilter(palette.getAccent(), PorterDuff.Mode.SRC_IN));
            }
            final TextView titleView = emptyContainer.findViewWithTag("empty_title");
            if (titleView != null) {
                titleView.setTextColor(palette.getHubTitle());
            }
            final TextView hintView = emptyContainer.findViewWithTag("empty_hint");
            if (hintView != null) {
                hintView.setTextColor(palette.getHubSubtitle());
            }
        }
    }

    private void refreshThemeAndUi() {
        applyTheme();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void reloadData() {
        hiddenIds.clear();
        hiddenIds.addAll(TswanHiddenChatsManager.getHiddenDialogIds(currentAccount));
        updateSubtitle();
        if (emptyContainer != null && listView != null) {
            final boolean isEmpty = hiddenIds.isEmpty();
            emptyContainer.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            listView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void updateSubtitle() {
        if (actionBar == null) {
            return;
        }
        final int count = hiddenIds.size();
        actionBar.setSubtitle(count > 0 ? ("Скрыто чатов: " + count) : null);
    }

    private void openHiddenChat(long dialogId) {
        final Bundle args = new Bundle();
        if (DialogObject.isEncryptedDialog(dialogId)) {
            final int encId = DialogObject.getEncryptedChatId(dialogId);
            final TLRPC.EncryptedChat encChat = getMessagesController().getEncryptedChat(encId);
            if (encChat == null) {
                BulletinFactory.of(this).createSimpleBulletin(R.raw.error, "Секретный чат недоступен").show();
                return;
            }
            args.putInt("enc_id", encChat.id);
        } else if (DialogObject.isUserDialog(dialogId)) {
            args.putLong("user_id", dialogId);
        } else if (DialogObject.isChatDialog(dialogId)) {
            args.putLong("chat_id", -dialogId);
        } else {
            return;
        }
        presentFragment(new ChatActivity(args));
    }

    private void requestEntityFromStorage(long dialogId) {
        if (!loadingEntityIds.add(dialogId)) {
            return;
        }
        final int account = currentAccount;
        final MessagesStorage storage = MessagesStorage.getInstance(account);
        final MessagesController mc = MessagesController.getInstance(account);
        storage.getStorageQueue().postRunnable(() -> {
            try {
                if (DialogObject.isEncryptedDialog(dialogId)) {
                    final TLRPC.EncryptedChat enc = storage.getEncryptedChat(DialogObject.getEncryptedChatId(dialogId));
                    if (enc != null) {
                        final TLGen_User peerUser = storage.getUser(enc.user_id);
                        AndroidUtilities.runOnUIThread(() -> {
                            mc.putEncryptedChat(enc, true);
                            if (peerUser != null) {
                                mc.putUser(peerUser, true);
                            }
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                } else if (DialogObject.isUserDialog(dialogId)) {
                    final TLGen_User user = storage.getUser(dialogId);
                    if (user != null) {
                        AndroidUtilities.runOnUIThread(() -> {
                            mc.putUser(user, true);
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                } else if (DialogObject.isChatDialog(dialogId)) {
                    final TLGen_Chat chat = storage.getChat(-dialogId);
                    if (chat != null) {
                        AndroidUtilities.runOnUIThread(() -> {
                            mc.putChat(chat, true);
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                }
            } catch (Throwable ignored) {
            }
        });
    }

    private final class HiddenChatsAdapter extends RecyclerView.Adapter<HiddenChatHolder> {

        private final Context context;

        HiddenChatsAdapter(Context context) {
            this.context = context;
        }

        @NonNull
        @Override
        public HiddenChatHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            final FrameLayout wrapper = new FrameLayout(context);
            wrapper.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            wrapper.setPadding(dp(12), dp(4), dp(12), dp(4));

            final LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), dp(10), dp(12), dp(10));

            final BackupImageView avatarView = new BackupImageView(context);
            avatarView.setRoundRadius(dp(23));
            card.addView(avatarView, LayoutHelper.createLinear(46, 46, Gravity.CENTER_VERTICAL, 0, 0, 12, 0));

            final LinearLayout textColumn = new LinearLayout(context);
            textColumn.setOrientation(LinearLayout.VERTICAL);

            final TextView titleView = new TextView(context);
            titleView.setTypeface(AndroidUtilities.bold());
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            textColumn.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

            final TextView badgeView = new TextView(context);
            badgeView.setTypeface(AndroidUtilities.bold());
            badgeView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
            badgeView.setSingleLine(true);
            badgeView.setPadding(dp(8), dp(2), dp(8), dp(2));
            textColumn.addView(badgeView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

            card.addView(textColumn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 0, 0, 10, 0));

            final TextView restoreBtn = new TextView(context);
            restoreBtn.setText("Вернуть");
            restoreBtn.setTypeface(AndroidUtilities.bold());
            restoreBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
            restoreBtn.setGravity(Gravity.CENTER);
            restoreBtn.setPadding(dp(14), dp(8), dp(14), dp(8));
            card.addView(restoreBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));

            wrapper.addView(card, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            return new HiddenChatHolder(wrapper, card, avatarView, titleView, badgeView, restoreBtn);
        }

        @Override
        public void onBindViewHolder(@NonNull HiddenChatHolder holder, int position) {
            final long dialogId = hiddenIds.get(position);
            final MessagesController mc = getMessagesController();

            final boolean isEncrypted = DialogObject.isEncryptedDialog(dialogId);
            TLObject entity = null;
            String title = null;
            final String badgeLabel;
            final int badgeColor;

            if (isEncrypted) {
                badgeLabel = "Секретный";
                badgeColor = 0xFF10B981;
                final TLRPC.EncryptedChat encChat = mc.getEncryptedChat(DialogObject.getEncryptedChatId(dialogId));
                if (encChat != null) {
                    final TLGen_User user = mc.getUser(encChat.user_id);
                    if (user != null) {
                        entity = user;
                        title = ContactsController.formatName(user.first_name, user.last_name);
                    }
                }
            } else if (DialogObject.isUserDialog(dialogId)) {
                final TLGen_User user = mc.getUser(dialogId);
                if (user != null) {
                    entity = user;
                    title = ContactsController.formatName(user.first_name, user.last_name);
                    if (user.bot) {
                        badgeLabel = "Бот";
                        badgeColor = 0xFF6366F1;
                    } else {
                        badgeLabel = "Личный";
                        badgeColor = palette.getAccent();
                    }
                } else {
                    badgeLabel = "Личный";
                    badgeColor = palette.getAccent();
                }
            } else {
                final TLGen_Chat chat = mc.getChat(-dialogId);
                if (chat != null) {
                    entity = chat;
                    title = chat.title;
                    if (ChatObject.isChannel(chat) && !chat.megagroup) {
                        badgeLabel = "Канал";
                        badgeColor = 0xFF0EA5E9;
                    } else {
                        badgeLabel = "Группа";
                        badgeColor = 0xFFF59E0B;
                    }
                } else {
                    badgeLabel = "Чат";
                    badgeColor = palette.getHubSubtitle();
                }
            }

            if (entity == null) {
                requestEntityFromStorage(dialogId);
            }
            if (TextUtils.isEmpty(title)) {
                title = "Чат #" + Math.abs(dialogId);
            }

            final AvatarDrawable avatarDrawable = new AvatarDrawable();
            if (entity instanceof TLGen_User) {
                avatarDrawable.setInfo((TLGen_User) entity);
                holder.avatarView.setForUserOrChat(entity, avatarDrawable);
            } else if (entity instanceof TLGen_Chat) {
                avatarDrawable.setInfo((TLGen_Chat) entity);
                holder.avatarView.setForUserOrChat(entity, avatarDrawable);
            } else {
                avatarDrawable.setInfo(dialogId, title, null);
                holder.avatarView.setImageDrawable(avatarDrawable);
            }

            holder.titleView.setText(title);
            holder.titleView.setTextColor(palette.getHubTitle());

            holder.badgeView.setText(badgeLabel);
            final int badgeTextColor = palette.getHubDark()
                    ? ColorUtils.blendARGB(badgeColor, Color.WHITE, 0.35f)
                    : ColorUtils.blendARGB(badgeColor, Color.BLACK, 0.25f);
            holder.badgeView.setTextColor(badgeTextColor);
            final GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(dp(9));
            badgeBg.setColor(ColorUtils.setAlphaComponent(badgeColor, palette.getHubDark() ? 52 : 30));
            holder.badgeView.setBackground(badgeBg);

            final GradientDrawable cardBg = new GradientDrawable();
            cardBg.setCornerRadius(dp(18));
            cardBg.setColor(palette.getHubCardBg());
            cardBg.setStroke(dp(1), palette.getHubCardStroke());
            final GradientDrawable cardMask = new GradientDrawable();
            cardMask.setColor(Color.WHITE);
            cardMask.setCornerRadius(dp(18));
            holder.card.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(ColorUtils.setAlphaComponent(palette.getAccent(), palette.getHubDark() ? 46 : 28)),
                    cardBg,
                    cardMask
            ));

            final GradientDrawable btnBg = new GradientDrawable();
            btnBg.setCornerRadius(dp(16));
            btnBg.setColor(palette.getAccentChipTint());
            btnBg.setStroke(dp(1), ColorUtils.setAlphaComponent(palette.getAccent(), palette.getHubDark() ? 140 : 105));
            final GradientDrawable btnMask = new GradientDrawable();
            btnMask.setColor(Color.WHITE);
            btnMask.setCornerRadius(dp(16));
            holder.restoreBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(ColorUtils.setAlphaComponent(palette.getAccent(), palette.getHubDark() ? 80 : 52)),
                    btnBg,
                    btnMask
            ));
            holder.restoreBtn.setTextColor(palette.getHubDark()
                    ? ColorUtils.blendARGB(palette.getAccent(), Color.WHITE, 0.30f)
                    : palette.getAccent());

            holder.card.setOnClickListener(v -> openHiddenChat(dialogId));
            holder.restoreBtn.setOnClickListener(v -> {
                TswanHiddenChatsManager.unhide(currentAccount, dialogId);
                BulletinFactory.of(TswanHiddenChatsActivity.this)
                        .createSimpleBulletin(R.raw.chats_unhide, "Чат возвращён в список")
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return hiddenIds.size();
        }
    }

    private static final class HiddenChatHolder extends RecyclerView.ViewHolder {
        final LinearLayout card;
        final BackupImageView avatarView;
        final TextView titleView;
        final TextView badgeView;
        final TextView restoreBtn;

        HiddenChatHolder(
                View itemView,
                LinearLayout card,
                BackupImageView avatarView,
                TextView titleView,
                TextView badgeView,
                TextView restoreBtn
        ) {
            super(itemView);
            this.card = card;
            this.avatarView = avatarView;
            this.titleView = titleView;
            this.badgeView = badgeView;
            this.restoreBtn = restoreBtn;
        }
    }
}
