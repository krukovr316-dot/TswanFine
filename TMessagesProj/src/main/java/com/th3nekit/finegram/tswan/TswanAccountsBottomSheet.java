package com.th3nekit.finegram.tswan;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import com.th3nekit.finegram.core.ui.FGBulletinCreator;

import org.telegram.PhoneFormat.PhoneFormat;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.LoginActivity;

import java.util.ArrayList;

/**
 * Material 3 BottomSheet account switcher supporting up to 50 accounts with
 * unmasked phone numbers and direct account creation.
 */
public final class TswanAccountsBottomSheet {

    private TswanAccountsBottomSheet() {}

    public static void show(BaseFragment fragment, int currentAccount) {
        if (fragment == null || fragment.getContext() == null) return;
        final Context context = fragment.getContext();
        final TswanAppearanceConfig.Palette palette = TswanAppearanceConfig.resolvePalette(fragment.getResourceProvider());

        final BottomSheet sheet = new BottomSheet(context, false, fragment.getResourceProvider());
        sheet.fixNavigationBar(palette.getHubCardBg());
        sheet.setBackgroundColor(palette.getHubBg());

        final LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(8), dp(16), dp(16));

        // Handle pill
        final View handle = new View(context);
        final GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(ColorUtils.setAlphaComponent(palette.getHubSubtitle(), 110));
        handleBg.setCornerRadius(dp(3));
        handle.setBackground(handleBg);
        root.addView(handle, LayoutHelper.createLinear(38, 4, Gravity.CENTER_HORIZONTAL, 0, 4, 0, 12));

        // Title bar
        final LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        final TextView titleView = new TextView(context);
        titleView.setText("Аккаунты TswanFine");
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
        titleView.setTextColor(palette.getHubTitle());
        header.addView(titleView, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        final TextView countBadge = new TextView(context);
        final int activeCount = UserConfig.getActivatedAccountsCount();
        countBadge.setText(activeCount + " / " + UserConfig.MAX_ACCOUNT_COUNT);
        countBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        countBadge.setTypeface(AndroidUtilities.bold());
        countBadge.setTextColor(palette.getAccent());
        countBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        final GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(palette.getAccentChipTint());
        badgeBg.setCornerRadius(dp(12));
        badgeBg.setStroke(dp(1), ColorUtils.setAlphaComponent(palette.getAccent(), 95));
        countBadge.setBackground(badgeBg);
        header.addView(countBadge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        root.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        final ArrayList<Integer> accounts = UserConfig.getOrderedAccounts(true);

        final LinearLayout listLayout = new LinearLayout(context);
        listLayout.setOrientation(LinearLayout.VERTICAL);

        for (int acc : accounts) {
            final boolean isSelected = acc == currentAccount;
            final TLRPC.User user = UserConfig.getInstance(acc).getCurrentUser();
            if (user == null) continue;

            final LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), dp(10), dp(12), dp(10));

            final GradientDrawable cardBg = new GradientDrawable();
            cardBg.setCornerRadius(dp(16));
            cardBg.setColor(isSelected
                    ? ColorUtils.blendARGB(palette.getHubCardBg(), palette.getAccent(), 0.14f)
                    : palette.getHubCardBg());
            cardBg.setStroke(
                    dp(isSelected ? 1.5f : 1f),
                    isSelected ? palette.getAccent() : palette.getHubCardStroke()
            );
            card.setBackground(cardBg);

            final BackupImageView avatarView = new BackupImageView(context);
            avatarView.setRoundRadius(dp(22));
            avatarView.getImageReceiver().setCurrentAccount(acc);
            avatarView.setForUserOrChat(user, new AvatarDrawable(user));
            card.addView(avatarView, LayoutHelper.createLinear(44, 44, 0, 0, 12, 0));

            final LinearLayout textCol = new LinearLayout(context);
            textCol.setOrientation(LinearLayout.VERTICAL);

            final TextView nameTv = new TextView(context);
            nameTv.setText(UserObject.getUserName(user));
            nameTv.setTypeface(AndroidUtilities.bold());
            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
            nameTv.setSingleLine(true);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            nameTv.setTextColor(palette.getHubTitle());
            textCol.addView(nameTv);

            final StringBuilder sub = new StringBuilder();
            if (!TextUtils.isEmpty(user.phone)) {
                try {
                    sub.append(PhoneFormat.getInstance().format("+" + user.phone));
                } catch (Throwable ignored) {
                    sub.append("+").append(user.phone);
                }
            }
            final String username = UserObject.getPublicUsername(user);
            if (!TextUtils.isEmpty(username)) {
                if (sub.length() > 0) sub.append(" • ");
                sub.append("@").append(username);
            }
            if (sub.length() > 0) {
                final TextView subTv = new TextView(context);
                subTv.setText(sub.toString());
                subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
                subTv.setSingleLine(true);
                subTv.setEllipsize(TextUtils.TruncateAt.END);
                subTv.setTextColor(palette.getHubSubtitle());
                textCol.addView(subTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
            }
            card.addView(textCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

            final int unread = MessagesStorage.getInstance(acc).getMainUnreadCount();
            if (unread > 0) {
                final TextView unreadView = new TextView(context);
                unreadView.setText(unread > 999 ? "999+" : String.valueOf(unread));
                unreadView.setTypeface(AndroidUtilities.bold());
                unreadView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
                unreadView.setTextColor(palette.getOnAccent());
                unreadView.setPadding(dp(8), dp(3), dp(8), dp(3));
                final GradientDrawable ub = new GradientDrawable();
                ub.setColor(palette.getAccent());
                ub.setCornerRadius(dp(11));
                unreadView.setBackground(ub);
                card.addView(unreadView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 8, 0, 4, 0));
            }

            if (isSelected) {
                final ImageView check = new ImageView(context);
                check.setImageResource(R.drawable.msg_select);
                check.setColorFilter(palette.getAccent());
                card.addView(check, LayoutHelper.createLinear(22, 22, 6, 0, 0, 0));
            }

            card.setOnClickListener(v -> {
                sheet.dismiss();
                if (acc != currentAccount && LaunchActivity.instance != null) {
                    LaunchActivity.instance.switchToAccount(acc, true);
                    FGBulletinCreator.INSTANCE.createSwitchAccountBulletin(acc);
                }
            });

            listLayout.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }

        final ScrollView scroll = new ScrollView(context) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int maxH = (int) (AndroidUtilities.displaySize.y * 0.52f);
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(maxH, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(listLayout);
        root.addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Add Account Button
        if (activeCount < UserConfig.MAX_ACCOUNT_COUNT) {
            final LinearLayout addBtn = new LinearLayout(context);
            addBtn.setOrientation(LinearLayout.HORIZONTAL);
            addBtn.setGravity(Gravity.CENTER);
            addBtn.setPadding(dp(16), dp(13), dp(16), dp(13));
            final GradientDrawable btnBg = new GradientDrawable();
            btnBg.setColor(palette.getAccent());
            btnBg.setCornerRadius(dp(16));
            addBtn.setBackground(btnBg);

            final ImageView addIcon = new ImageView(context);
            addIcon.setImageResource(R.drawable.msg_add);
            addIcon.setColorFilter(palette.getOnAccent());
            addBtn.addView(addIcon, LayoutHelper.createLinear(20, 20, 0, 0, 8, 0));

            final TextView addTv = new TextView(context);
            addTv.setText(getString(R.string.AddAccount));
            addTv.setTypeface(AndroidUtilities.bold());
            addTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            addTv.setTextColor(palette.getOnAccent());
            addBtn.addView(addTv);

            addBtn.setOnClickListener(v -> {
                sheet.dismiss();
                Integer freeAccount = null;
                for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                    if (!UserConfig.getInstance(a).isClientActivated()) {
                        freeAccount = a;
                        break;
                    }
                }
                if (freeAccount != null) {
                    fragment.presentFragment(new LoginActivity(freeAccount));
                }
            });

            root.addView(addBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 4));
        }

        sheet.setCustomView(root);
        sheet.show();
    }
}
