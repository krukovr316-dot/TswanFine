/**
 * This is the source code of Finegram for Android.
 * It is licensed under GNU GPL v. 2 or later.
 */

package com.th3nekit.finegram.drawer;

import com.th3nekit.finegram.tswan.TswanUiIcons;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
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

import com.th3nekit.finegram.core.configs.FinegramAppearanceConfig;
import com.th3nekit.finegram.core.configs.FinegramPrivacyConfig;
import com.th3nekit.finegram.plugins.FGPluginsMenu;
import com.th3nekit.finegram.tswan.TswanAppearanceConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class FGDrawerView extends LinearLayout {

    private static final int AVATAR_SIZE_DP = 48;
    private static final int SIDE_PADDING_DP = 16;
    private static final int ROW_HEIGHT_DP = 40;
    private static final int ACCOUNT_ROW_HEIGHT_DP = 44;
    private static final int ICON_SIZE_DP = 22;
    private static final int ACCOUNT_AVATAR_DP = 32;

    private static final int TEXT_LEFT_DP = SIDE_PADDING_DP + ICON_SIZE_DP + 18;

    private static final long ROW_STAGGER = 22;
    private static final long ROW_APPEAR = 260;
    private static final int MAX_STAGGERED_ROWS = 12;
    private static final long PLUGIN_ACTION_DELAY = 200;

    public interface Listener {
        void onItemClick(int item);

        void onProfileClick();

        void onThemeToggle(View anchor);

        void onAccountClick(int account);

        void onAddAccount();

        void onBotClick(TLRPC.TL_attachMenuBot bot);
    }

    private final Theme.ResourcesProvider resourcesProvider;
    private RowView ghostRow;

    private final HeaderView header;
    private final BackupImageView avatarView;
    private final TextView nameView;
    private final TextView phoneView;
    private final ImageView themeView;
    private final ImageView chevronView;
    private final LinearLayout accountsLayout;
    private final ScrollView scroll;
    private final LinearLayout itemsLayout;

    private Listener listener;
    private boolean accountsExpanded;

    public FGDrawerView(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        setOrientation(VERTICAL);
        setLayoutDirection(LocaleController.isRTL ? LAYOUT_DIRECTION_RTL : LAYOUT_DIRECTION_LTR);

        header = new HeaderView(context);
        header.setOrientation(VERTICAL);
        header.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProfileClick();
            }
        });

        FrameLayout topRow = new FrameLayout(context);
        avatarView = new BackupImageView(context);
        avatarView.setRoundRadius(AndroidUtilities.dp(AVATAR_SIZE_DP / 2f));
        topRow.addView(avatarView, LayoutHelper.createFrame(AVATAR_SIZE_DP, AVATAR_SIZE_DP,
                (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT) | Gravity.TOP));

        themeView = new ImageView(context);
        themeView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        themeView.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(12),
                AndroidUtilities.dp(12), AndroidUtilities.dp(12));
        themeView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onThemeToggle(v);
            }
        });
        topRow.addView(themeView, LayoutHelper.createFrame(44, 44,
                (LocaleController.isRTL ? Gravity.LEFT : Gravity.RIGHT) | Gravity.TOP));
        header.addView(topRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        FrameLayout nameRow = new FrameLayout(context);
        nameRow.setMinimumHeight(AndroidUtilities.dp(40));
        LinearLayout profileText = new LinearLayout(context);
        profileText.setOrientation(VERTICAL);
        nameView = new TextView(context);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        nameView.setTypeface(AndroidUtilities.bold());
        nameView.setMaxLines(1);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        nameView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        profileText.addView(nameView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        phoneView = new TextView(context);
        phoneView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        phoneView.setMaxLines(1);
        phoneView.setEllipsize(TextUtils.TruncateAt.END);
        phoneView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        profileText.addView(phoneView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                0, 4, 0, 0));
        nameRow.addView(profileText, LayoutHelper.createFrameRelatively(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                Gravity.START | Gravity.CENTER_VERTICAL, 0, 0, 56, 0));

        chevronView = new ImageView(context);
        chevronView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        chevronView.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(12),
                AndroidUtilities.dp(12), AndroidUtilities.dp(12));
        chevronView.setImageResource(R.drawable.arrow_more);
        chevronView.setContentDescription(LocaleController.getString(R.string.AccountSwitch));
        chevronView.setOnClickListener(v -> setAccountsExpanded(!accountsExpanded, true));
        nameRow.addView(chevronView, LayoutHelper.createFrame(40, 40,
                (LocaleController.isRTL ? Gravity.LEFT : Gravity.RIGHT) | Gravity.CENTER_VERTICAL));
        header.addView(nameRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));

        addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        itemsLayout = new LinearLayout(context);
        itemsLayout.setOrientation(VERTICAL);

        accountsLayout = new LinearLayout(context);
        accountsLayout.setOrientation(VERTICAL);
        accountsLayout.setVisibility(GONE);

        LinearLayout scrollContent = new LinearLayout(context);
        scrollContent.setOrientation(VERTICAL);
        scrollContent.addView(accountsLayout, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        scrollContent.addView(itemsLayout, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        scroll.addView(scrollContent, new ScrollView.LayoutParams(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        addView(scroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f));

        updateColors();
    }

    private int panelColor() {
        final int base = Theme.getColor(Theme.key_windowBackgroundWhite, resourcesProvider);
        final float lift = Theme.isCurrentThemeDark() ? 0.055f : 0.02f;
        return ColorUtils.blendARGB(base, Theme.isCurrentThemeDark() ? Color.WHITE : Color.BLACK, lift);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void updateColors() {
        setBackgroundColor(panelColor());
        nameView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        phoneView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourcesProvider));
        final int iconColor = Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon, resourcesProvider);
        chevronView.setColorFilter(new PorterDuffColorFilter(iconColor, PorterDuff.Mode.SRC_IN));
        themeView.setColorFilter(new PorterDuffColorFilter(iconColor, PorterDuff.Mode.SRC_IN));
        final int selector = Theme.getColor(Theme.key_listSelector, resourcesProvider);
        chevronView.setBackground(Theme.createSelectorDrawable(selector, Theme.RIPPLE_MASK_CIRCLE_20DP));
        themeView.setBackground(Theme.createSelectorDrawable(selector, Theme.RIPPLE_MASK_CIRCLE_20DP));
        themeView.setImageResource(Theme.isCurrentThemeDark() ? R.drawable.menu_day_mode_24 : R.drawable.menu_night_mode_24);
        themeView.setContentDescription(LocaleController.getString(Theme.isCurrentThemeDark()
                ? R.string.SwitchThemeToDay : R.string.SwitchThemeToNight));
        header.updateColors();
        if (ghostRow != null) {
            final boolean ghostOn = FinegramPrivacyConfig.INSTANCE.getGhostMode();
            ghostRow.setBadgeText(LocaleController.getString(ghostOn ? R.string.FG_On : R.string.FG_Off));
        }
        for (LinearLayout layout : new LinearLayout[]{itemsLayout, accountsLayout}) {
            for (int i = 0; i < layout.getChildCount(); i++) {
                final View child = layout.getChildAt(i);
                if (child instanceof RowView) {
                    ((RowView) child).updateColors();
                } else if (child instanceof DividerView) {
                    child.invalidate();
                }
            }
        }
    }

    public void refresh() {
        final boolean withPhone = FinegramAppearanceConfig.INSTANCE.getSideDrawerPhone();
        final int account = UserConfig.selectedAccount;
        final TLRPC.User user = UserConfig.getInstance(account).getCurrentUser();
        if (user != null) {
            final AvatarDrawable avatarDrawable = new AvatarDrawable(user);
            avatarView.setForUserOrChat(user, avatarDrawable);
            nameView.setText(UserObject.getUserName(user));
            if (withPhone && user.phone != null && !user.phone.isEmpty()) {
                phoneView.setText(PhoneFormatter.format(user.phone));
            } else {
                final String username = UserObject.getPublicUsername(user);
                phoneView.setText(username == null ? "" : "@" + username);
            }
        }
        phoneView.setVisibility(phoneView.length() > 0 ? VISIBLE : GONE);
        header.applyPadding();
        updateColors();

        buildAccounts();
        setAccountsExpanded(accountsExpanded, false);

        itemsLayout.removeAllViews();
        ghostRow = null;
        int row = 0;
        final List<Integer> items = FGDrawerItems.visible();
        for (int i = 0; i < items.size(); i++) {
            final int item = items.get(i);
            if (FGDrawerItems.startsGroup(item)) {
                if (i > 0) addDivider();
                addSectionLabel(sectionTitle(item));
            }
            final RowView view = addRow(FGDrawerItems.iconOf(item),
                    LocaleController.getString(FGDrawerItems.titleOf(item)), null);
            if (item == FGDrawerItems.ITEM_GHOST) {
                ghostRow = view;
                final boolean ghostOn = FinegramPrivacyConfig.INSTANCE.getGhostMode();
                view.setBadgeText(LocaleController.getString(ghostOn ? R.string.FG_On : R.string.FG_Off));
            }
            view.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
            appear(view, row++);
        }

        final List<TLRPC.TL_attachMenuBot> bots = sideMenuBots(account);
        if (!bots.isEmpty()) {
            addDivider();
            for (TLRPC.TL_attachMenuBot bot : bots) {
                final RowView view = addRow(R.drawable.msg_bot, bot.short_name, null);
                view.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onBotClick(bot);
                    }
                });
                appear(view, row++);
            }
        }

        final HashMap<String, Object> pluginContext = new HashMap<>();
        FGPluginsMenu.fillContext(pluginContext, account, org.telegram.ui.LaunchActivity.getLastFragmentIncludeMainTabs());
        final List<FGPluginsMenu.Row> pluginRows = new java.util.ArrayList<>(
                FGPluginsMenu.rows(FGPluginsMenu.DRAWER, getContext(), pluginContext));
        pluginRows.addAll(FGPluginsMenu.rows(FGPluginsMenu.MAIN, getContext(), pluginContext));
        if (!pluginRows.isEmpty()) {
            addDivider();
            for (FGPluginsMenu.Row pluginRow : pluginRows) {
                final RowView view = addRow(pluginRow.icon, pluginRow.text, null);
                view.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onItemClick(-1);
                    }
                    FGPluginsMenu.fillContext(pluginContext, account,
                            org.telegram.ui.LaunchActivity.getLastFragmentIncludeMainTabs());
                    AndroidUtilities.runOnUIThread(pluginRow.action, PLUGIN_ACTION_DELAY);
                });
                appear(view, row++);
            }
        }

        scroll.setPadding(0, AndroidUtilities.dp(6), 0,
                AndroidUtilities.navigationBarHeight + AndroidUtilities.dp(10));
        scroll.scrollTo(0, 0);
        appear(header, 0);
    }

    private static List<TLRPC.TL_attachMenuBot> sideMenuBots(int account) {
        final ArrayList<TLRPC.TL_attachMenuBot> out = new ArrayList<>();
        final TLRPC.TL_attachMenuBots bots = MediaDataController.getInstance(account).getAttachMenuBots();
        if (bots != null && bots.bots != null) {
            for (TLRPC.TL_attachMenuBot bot : bots.bots) {
                if (bot.show_in_side_menu) {
                    out.add(bot);
                }
            }
        }
        return out;
    }

    private void buildAccounts() {
        accountsLayout.removeAllViews();
        final ArrayList<Integer> accounts = UserConfig.getOrderedAccounts(true);
        for (int acc : accounts) {
            final TLRPC.User user = UserConfig.getInstance(acc).getCurrentUser();
            if (user == null) {
                continue;
            }
            final RowView view = new RowView(getContext(), resourcesProvider);
            view.bindAccount(user, MessagesStorage.getInstance(acc).getMainUnreadCount(), acc == UserConfig.selectedAccount);
            view.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAccountClick(acc);
                }
            });
            view.setMinimumHeight(AndroidUtilities.dp(ACCOUNT_ROW_HEIGHT_DP));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT);
            params.setMargins(AndroidUtilities.dp(8), AndroidUtilities.dp(2), AndroidUtilities.dp(8), AndroidUtilities.dp(2));
            accountsLayout.addView(view, params);
        }
        if (UserConfig.getActivatedAccountsCount() < UserConfig.MAX_ACCOUNT_COUNT) {
            final RowView add = new RowView(getContext(), resourcesProvider);
            add.bind(R.drawable.msg_add, LocaleController.getString(R.string.AddAccount), null);
            add.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddAccount();
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT);
            params.setMargins(AndroidUtilities.dp(8), AndroidUtilities.dp(2), AndroidUtilities.dp(8), AndroidUtilities.dp(2));
            accountsLayout.addView(add, params);
        }
        accountsLayout.addView(new DividerView(getContext()), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 13));
    }

    private void setAccountsExpanded(boolean expanded, boolean animated) {
        animated = animated && animationsEnabled();
        accountsExpanded = expanded;
        accountsLayout.setVisibility(expanded ? VISIBLE : GONE);
        final float rotation = expanded ? 180f : 0f;
        if (animated) {
            chevronView.animate().rotation(rotation).setDuration(220)
                    .setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT).start();
            if (expanded) {
                for (int i = 0; i < accountsLayout.getChildCount(); i++) {
                    appear(accountsLayout.getChildAt(i), i);
                }
                scroll.smoothScrollTo(0, 0);
            }
        } else {
            chevronView.animate().cancel();
            chevronView.setRotation(rotation);
        }
    }

    private RowView addRow(int icon, CharSequence title, TLRPC.User user) {
        final RowView view = new RowView(getContext(), resourcesProvider);
        view.bind(icon, title, user);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT);
        params.setMargins(AndroidUtilities.dp(8), AndroidUtilities.dp(2), AndroidUtilities.dp(8), AndroidUtilities.dp(2));
        itemsLayout.addView(view, params);
        return view;
    }

    private String sectionTitle(int item) {
        if (item == FGDrawerItems.ITEM_NEW_GROUP) return "ЧАТЫ";
        if (item == FGDrawerItems.ITEM_SETTINGS) return "НАСТРОЙКИ И ОФОРМЛЕНИЕ";
        if (item == FGDrawerItems.ITEM_GHOST) return "ПРИВАТНОСТЬ И ПРИЗРАК";
        if (item == FGDrawerItems.ITEM_PLUGINS) return "ФИЧИ И ПЛАГИНЫ";
        if (item == FGDrawerItems.ITEM_QR) return "ИНСТРУМЕНТЫ";
        return "";
    }

    private void addSectionLabel(String text) {
        if (TextUtils.isEmpty(text)) return;
        TextView label = new TextView(getContext());
        label.setText(text);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        label.setTypeface(AndroidUtilities.bold());
        label.setLetterSpacing(0.08f);
        label.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourcesProvider));
        label.setPadding(AndroidUtilities.dp(SIDE_PADDING_DP + 2), AndroidUtilities.dp(6),
                AndroidUtilities.dp(SIDE_PADDING_DP), AndroidUtilities.dp(2));
        itemsLayout.addView(label, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private void addDivider() {
        itemsLayout.addView(new DividerView(getContext()), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 13));
    }

    private void appear(View view, int index) {
        view.animate().cancel();
        if (!animationsEnabled()) {
            view.setAlpha(1f);
            view.setTranslationX(0f);
            return;
        }
        view.setAlpha(0f);
        view.setTranslationX(AndroidUtilities.dp(LocaleController.isRTL ? 12 : -12));
        view.animate().alpha(1f).translationX(0)
                .setStartDelay(ROW_STAGGER * Math.min(index, MAX_STAGGERED_ROWS))
                .setDuration(ROW_APPEAR)
                .setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT)
                .start();
    }

    private boolean animationsEnabled() {
        return SharedConfig.animationsEnabled() && !LiteMode.isPowerSaverApplied()
                && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled());
    }

    private class HeaderView extends LinearLayout {

        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dividerPaint = new Paint();
        private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF surfaceBounds = new RectF();
        private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private final Paint treeFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint treeOutlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint treeLightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path treePath = new Path();

        HeaderView(Context context) {
            super(context);
            setWillNotDraw(false);
            outlinePaint.setStyle(Paint.Style.STROKE);
            outlinePaint.setStrokeWidth(AndroidUtilities.dp(0.75f));
            applyPadding();
        }

        void applyPadding() {
            setPadding(AndroidUtilities.dp(SIDE_PADDING_DP),
                    AndroidUtilities.statusBarHeight + AndroidUtilities.dp(12),
                    AndroidUtilities.dp(SIDE_PADDING_DP),
                    AndroidUtilities.dp(10));
        }

        void updateColors() {
            dividerPaint.setColor(ColorUtils.setAlphaComponent(
                    Theme.isCurrentThemeDark() ? Color.WHITE : Color.BLACK, 28));
            setBackground(Theme.createSelectorDrawable(
                    Theme.getColor(Theme.key_listSelector, resourcesProvider), Theme.RIPPLE_MASK_ALL));
            updateGlow(getMeasuredWidth(), getMeasuredHeight());
            invalidate();
        }

        private void updateGlow(int w, int h) {
            if (w == 0 || h == 0) {
                glowPaint.setShader(null);
                return;
            }
            final int accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueText, resourcesProvider);
            final int background = Theme.getColor(Theme.key_windowBackgroundWhite, resourcesProvider);
            surfacePaint.setColor(ColorUtils.blendARGB(background, accent,
                    Theme.isCurrentThemeDark() ? 0.08f : 0.05f));
            outlinePaint.setColor(ColorUtils.setAlphaComponent(accent,
                    Theme.isCurrentThemeDark() ? 32 : 22));
            surfaceBounds.set(AndroidUtilities.dp(8), AndroidUtilities.statusBarHeight + AndroidUtilities.dp(6),
                    w - AndroidUtilities.dp(8), h - AndroidUtilities.dp(4));
            glowPaint.setShader(new LinearGradient(0, surfaceBounds.top, w, surfaceBounds.bottom,
                    new int[]{ColorUtils.setAlphaComponent(accent, 38), ColorUtils.setAlphaComponent(accent, 5), 0x0effffff},
                    new float[]{0f, .54f, 1f}, Shader.TileMode.CLAMP));
            float offset = AndroidUtilities.dp(54);
            float x = org.telegram.messenger.LocaleController.isRTL ? surfaceBounds.right - offset : surfaceBounds.left + offset;
            light.setShader(new android.graphics.RadialGradient(x, surfaceBounds.centerY(), AndroidUtilities.dp(84),
                    ColorUtils.setAlphaComponent(accent, 67), ColorUtils.setAlphaComponent(accent, 0), Shader.TileMode.CLAMP));
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            updateGlow(w, h);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (glowPaint.getShader() != null) {
                final float radius = AndroidUtilities.dp(24);
                canvas.drawRoundRect(surfaceBounds, radius, radius, surfacePaint);
                canvas.drawRoundRect(surfaceBounds, radius, radius, glowPaint);
                if (!com.th3nekit.finegram.tswan.TswanPerformance.lite()) {
                    canvas.drawRoundRect(surfaceBounds, radius, radius, light);
                }
                canvas.drawRoundRect(surfaceBounds, radius, radius, outlinePaint);
            }
            if (com.th3nekit.finegram.tswan.TswanAppearanceConfig.getChristmasTreeEnabled()
                    && getWidth() > AndroidUtilities.dp(140)) {
                final float cx = org.telegram.messenger.LocaleController.isRTL
                        ? surfaceBounds.left + AndroidUtilities.dp(74)
                        : surfaceBounds.right - AndroidUtilities.dp(74);
                final float bottomY = surfaceBounds.top + AndroidUtilities.dp(50);
                com.th3nekit.finegram.tswan.TswanEffectsOverlay.drawNeonChristmasTree(
                        canvas, cx, bottomY, AndroidUtilities.dp(40), android.os.SystemClock.uptimeMillis(),
                        treeFillPaint, treeOutlinePaint, treeLightPaint, treePath);
                if (animationsEnabled() && FGDrawerView.this.getVisibility() == VISIBLE) {
                    com.th3nekit.finegram.tswan.TswanPerformance.nextFrame(this,
                            com.th3nekit.finegram.tswan.TswanPerformance.frameMillis());
                }
            }
        }
    }

    private static class DividerView extends View {

        private final Paint paint = new Paint();

        DividerView(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            paint.setColor(ColorUtils.setAlphaComponent(
                    Theme.isCurrentThemeDark() ? Color.WHITE : Color.BLACK, 24));
            final float y = getMeasuredHeight() / 2f;
            canvas.drawRect(AndroidUtilities.dp(SIDE_PADDING_DP), y,
                    getMeasuredWidth() - AndroidUtilities.dp(SIDE_PADDING_DP), y + Math.max(1, AndroidUtilities.dp(0.66f)), paint);
        }
    }

    private static class RowView extends FrameLayout {

        private final ImageView icon;
        private final BackupImageView avatar;
        private final TextView title;
        private final TextView badge;
        private final Theme.ResourcesProvider resourcesProvider;
    private RowView ghostRow;
        private boolean activeAccount;

        RowView(Context context, Theme.ResourcesProvider resourcesProvider) {
            super(context);
            this.resourcesProvider = resourcesProvider;
            setLayoutDirection(LocaleController.isRTL ? LAYOUT_DIRECTION_RTL : LAYOUT_DIRECTION_LTR);
            setMinimumHeight(AndroidUtilities.dp(ROW_HEIGHT_DP));

            icon = new ImageView(context);
            icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            addView(icon, LayoutHelper.createFrameRelatively(ICON_SIZE_DP, ICON_SIZE_DP,
                    Gravity.START | Gravity.CENTER_VERTICAL, SIDE_PADDING_DP, 0, 0, 0));

            avatar = new BackupImageView(context);
            avatar.setRoundRadius(AndroidUtilities.dp(ACCOUNT_AVATAR_DP / 2f));
            avatar.setVisibility(GONE);
            final int avatarInset = SIDE_PADDING_DP - (ACCOUNT_AVATAR_DP - ICON_SIZE_DP) / 2;
            addView(avatar, LayoutHelper.createFrameRelatively(ACCOUNT_AVATAR_DP, ACCOUNT_AVATAR_DP,
                    Gravity.START | Gravity.CENTER_VERTICAL, avatarInset, 0, 0, 0));

            badge = new TextView(context);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            badge.setTypeface(AndroidUtilities.bold());
            badge.setGravity(Gravity.CENTER);
            badge.setSingleLine(true);
            badge.setEllipsize(TextUtils.TruncateAt.END);
            badge.setPadding(AndroidUtilities.dp(7), AndroidUtilities.dp(2),
                    AndroidUtilities.dp(7), AndroidUtilities.dp(2));
            badge.setMinWidth(AndroidUtilities.dp(22));
            badge.setMinHeight(AndroidUtilities.dp(22));
            badge.setVisibility(GONE);
            addView(badge, LayoutHelper.createFrameRelatively(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT,
                    Gravity.END | Gravity.CENTER_VERTICAL, 0, 10, SIDE_PADDING_DP, 10));

            title = new TextView(context);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            title.setTypeface(AndroidUtilities.bold());
            title.setSingleLine(false);
            title.setLineSpacing(AndroidUtilities.dp(2), 1f);
            title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            addView(title, LayoutHelper.createFrameRelatively(LayoutHelper.MATCH_PARENT,
                    LayoutHelper.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL,
                    TEXT_LEFT_DP, 10, SIDE_PADDING_DP, 10));

            updateColors();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            final int available = Math.max(0, MeasureSpec.getSize(widthMeasureSpec)
                    - AndroidUtilities.dp(TEXT_LEFT_DP) - AndroidUtilities.dp(SIDE_PADDING_DP));
            int badgeSpace = 0;
            if (badge.getVisibility() != GONE) {
                final int gap = AndroidUtilities.dp(10);
                final int badgeWidth = Math.max(0, available - Math.min(AndroidUtilities.dp(48), available) - gap);
                badge.setMaxWidth(badgeWidth);
                badge.measure(MeasureSpec.makeMeasureSpec(badgeWidth, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                badgeSpace = badge.getMeasuredWidth() + gap;
            }
            final FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) title.getLayoutParams();
            params.leftMargin = LocaleController.isRTL ? AndroidUtilities.dp(SIDE_PADDING_DP) + badgeSpace : AndroidUtilities.dp(TEXT_LEFT_DP);
            params.rightMargin = LocaleController.isRTL ? AndroidUtilities.dp(TEXT_LEFT_DP) : AndroidUtilities.dp(SIDE_PADDING_DP) + badgeSpace;
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }

        void bind(int iconRes, CharSequence text, TLRPC.User user) {
            activeAccount = false;
            icon.setVisibility(VISIBLE);
            avatar.setVisibility(GONE);
            TswanUiIcons.bind(icon, iconRes);
            title.setText(text);
            badge.setVisibility(GONE);
            updateColors();
        }

        void setBadgeText(String text) {
            if (TextUtils.isEmpty(text)) {
                badge.setVisibility(GONE);
            } else {
                badge.setText(text);
                badge.setVisibility(VISIBLE);
            }
        }

        void bindAccount(TLRPC.User user, int unread, boolean isActive) {
            activeAccount = isActive;
            icon.setVisibility(GONE);
            avatar.setVisibility(VISIBLE);
            avatar.setForUserOrChat(user, new AvatarDrawable(user));
            title.setText(UserObject.getUserName(user));
            if (unread > 0) {
                badge.setText(unread > 999 ? "999+" : String.valueOf(unread));
                badge.setVisibility(VISIBLE);
            } else {
                badge.setVisibility(GONE);
            }
            updateColors();
        }

        void updateColors() {
            title.setTypeface(AndroidUtilities.bold());
            title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
            final int accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueText, resourcesProvider);
            final boolean dark = Theme.isCurrentThemeDark();
            icon.setColorFilter(new PorterDuffColorFilter(
                    Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon, resourcesProvider), PorterDuff.Mode.SRC_IN));
            badge.setTypeface(AndroidUtilities.bold());
            badge.setTextColor(Theme.getColor(Theme.key_chats_unreadCounterText, resourcesProvider));
            badge.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(11),
                    Theme.getColor(Theme.key_chats_unreadCounter, resourcesProvider)));
            final boolean showCards = TswanAppearanceConfig.getDrawerCardsEnabled()
                    && FinegramAppearanceConfig.INSTANCE.getSideDrawerRounded();
            final int bg = Theme.getColor(Theme.key_windowBackgroundWhite, resourcesProvider);
            if (showCards) {
                GradientDrawable surface = new GradientDrawable();
                surface.setCornerRadius(AndroidUtilities.dp(14));
                if (activeAccount) {
                    surface.setColor(ColorUtils.blendARGB(bg, accent, dark ? 0.16f : 0.10f));
                    surface.setStroke(AndroidUtilities.dp(1.1f), ColorUtils.setAlphaComponent(accent, 148));
                } else {
                    final int elevatedBase = dark
                            ? ColorUtils.blendARGB(bg, Color.WHITE, 0.048f)
                            : ColorUtils.blendARGB(bg, Color.BLACK, 0.025f);
                    surface.setColor(ColorUtils.blendARGB(elevatedBase, accent, dark ? 0.055f : 0.04f));
                    surface.setStroke(AndroidUtilities.dp(0.9f), dark
                            ? ColorUtils.setAlphaComponent(ColorUtils.blendARGB(Color.WHITE, accent, 0.35f), 36)
                            : ColorUtils.setAlphaComponent(accent, 44));
                }
                GradientDrawable mask = new GradientDrawable();
                mask.setColor(Color.WHITE);
                mask.setCornerRadius(AndroidUtilities.dp(14));
                setBackground(new RippleDrawable(
                        ColorStateList.valueOf(ColorUtils.setAlphaComponent(accent, activeAccount ? 46 : 30)),
                        surface, mask));
            } else if (activeAccount) {
                GradientDrawable surface = new GradientDrawable();
                surface.setCornerRadius(AndroidUtilities.dp(14));
                surface.setColor(ColorUtils.setAlphaComponent(accent, dark ? 32 : 20));
                GradientDrawable mask = new GradientDrawable();
                mask.setColor(Color.WHITE);
                mask.setCornerRadius(AndroidUtilities.dp(14));
                setBackground(new RippleDrawable(
                        ColorStateList.valueOf(ColorUtils.setAlphaComponent(accent, 42)), surface, mask));
            } else {
                setBackground(Theme.createSelectorDrawable(
                        Theme.getColor(Theme.key_listSelector, resourcesProvider), Theme.RIPPLE_MASK_ALL));
            }
        }
    }

    private static final class PhoneFormatter {
        static String format(String phone) {
            try {
                return org.telegram.PhoneFormat.PhoneFormat.getInstance().format("+" + phone);
            } catch (Throwable ignore) {
                return "+" + phone;
            }
        }
    }
}
