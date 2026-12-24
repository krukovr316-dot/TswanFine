package com.th3nekit.finegram.tswan;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.th3nekit.finegram.chats.FGChatMenuInjector;
import com.th3nekit.finegram.core.configs.FinegramAppearanceConfig;
import com.th3nekit.finegram.core.configs.FinegramChatsConfig;
import com.th3nekit.finegram.core.configs.FinegramPrivacyConfig;
import com.th3nekit.finegram.core.helpers.FGResourcesHelper;
import com.th3nekit.finegram.core.helpers.backup.BackupHelper;
import com.th3nekit.finegram.preferences.AboutPreferencesEntry;
import com.th3nekit.finegram.preferences.AppearancePreferencesEntry;
import com.th3nekit.finegram.preferences.FGPreferencesEntry;
import com.th3nekit.finegram.preferences.anonymity.HiddenPeoplePreferencesEntry;
import com.th3nekit.finegram.preferences.anonymity.SavedMessagesPreferencesEntry;
import com.th3nekit.finegram.privacy.FGGhost;
import com.th3nekit.finegram.privacy.FGGhostExceptions;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FlagSecureReason;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.AppIconBulletinLayout;
import org.telegram.ui.Components.Bulletin;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.Switch;
import org.telegram.ui.LauncherIconController;
import org.telegram.ui.PhotoViewer;
import org.telegram.ui.SecretMediaViewer;
import org.telegram.ui.TswanWallpaperPresets;

import java.util.ArrayList;
import java.util.List;

/**
 * Material 3 Expressive hub "Твой TswanFine" with in-screen floating pill bottom navigation
 * across Home, Appearance, and Archive.
 */
public class TswanFineSettingsHubActivity extends BaseFragment {

    public static final int TAB_HOME = 0;
    public static final int TAB_APPEARANCE = 1;
    public static final int TAB_ARCHIVE = 2;

    private int activeTab;
    private int wallpaperCategoryFilter = TswanWallpaperPresets.CATEGORY_ALL;
    private boolean ghostSettingsExpanded = false;

    private FrameLayout rootLayout;
    private LinearLayout topBar;
    private ImageView backBtn;
    private TextView topTitleView;
    private ImageView menuBtn;
    private ScrollView scrollView;
    private LinearLayout contentColumn;
    private LinearLayout bottomPillBar;

    private final View[] navTabContainers = new View[3];
    private final ImageView[] navTabIcons = new ImageView[3];
    private final TextView[] navTabLabels = new TextView[3];

    private int insetTop = AndroidUtilities.statusBarHeight;
    private int insetBottom = AndroidUtilities.navigationBarHeight;
    private TswanAppearanceConfig.Palette palette;

    public TswanFineSettingsHubActivity() {
        this(TAB_HOME);
    }

    public TswanFineSettingsHubActivity(int initialTab) {
        this.activeTab = Math.max(0, Math.min(2, initialTab));
    }

    @Override
    public ActionBar createActionBar(Context context) {
        return null;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    public boolean isLightStatusBar() {
        TswanAppearanceConfig.Palette p = palette != null ? palette : TswanAppearanceConfig.resolvePalette(getResourceProvider());
        return !p.getHubDark();
    }

    @Override
    public View createView(Context context) {
        palette = TswanAppearanceConfig.resolvePalette(getResourceProvider());

        rootLayout = new FrameLayout(context);
        rootLayout.setBackgroundColor(palette.getHubBg());

        // Scrollable content column
        contentColumn = new LinearLayout(context);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        contentColumn.setPadding(dp(16), dp(8), dp(16), dp(24));

        scrollView = new ScrollView(context);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        scrollView.addView(contentColumn, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        rootLayout.addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        // Crisp non-overlapping top header bar
        topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(10), insetTop + dp(6), dp(10), dp(4));

        backBtn = new ImageView(context);
        backBtn.setImageResource(R.drawable.ic_ab_back);
        backBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        backBtn.setPadding(dp(9), dp(9), dp(9), dp(9));
        backBtn.setOnClickListener(v -> finishFragment());
        topBar.addView(backBtn, LayoutHelper.createLinear(36, 36));

        topTitleView = new TextView(context);
        topTitleView.setTypeface(AndroidUtilities.bold());
        topTitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18.5f);
        topTitleView.setGravity(Gravity.CENTER);
        topTitleView.setSingleLine(true);
        topTitleView.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(topTitleView, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 6, 0, 6, 0));

        menuBtn = new ImageView(context);
        menuBtn.setImageResource(R.drawable.ic_ab_other);
        menuBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        menuBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
        menuBtn.setOnClickListener(this::showMenuOptions);
        topBar.addView(menuBtn, LayoutHelper.createLinear(36, 36));

        rootLayout.addView(topBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));

        // Floating Pill Bottom Navigation inside TswanFine Settings
        bottomPillBar = new LinearLayout(context);
        bottomPillBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomPillBar.setGravity(Gravity.CENTER_VERTICAL);
        bottomPillBar.setPadding(dp(6), dp(6), dp(6), dp(6));

        final int[] icons = {
                R.drawable.msg_home,
                R.drawable.settings_palette_filled_solar,
                R.drawable.msg_archive
        };
        final String[] titles = {"Главная", "Дизайн", "Архив"};
        for (int i = 0; i < 3; i++) {
            final int tabIndex = i;
            LinearLayout tab = new LinearLayout(context);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(2), dp(6), dp(2), dp(6));

            ImageView iv = new ImageView(context);
            iv.setImageResource(icons[i]);
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            tab.addView(iv, LayoutHelper.createLinear(21, 21));

            TextView tv = new TextView(context);
            tv.setText(titles[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.5f);
            tv.setTypeface(AndroidUtilities.bold());
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setGravity(Gravity.CENTER);
            tab.addView(tv, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

            tab.setOnClickListener(v -> switchTab(tabIndex));

            navTabContainers[i] = tab;
            navTabIcons[i] = iv;
            navTabLabels[i] = tv;
            bottomPillBar.addView(tab, new LinearLayout.LayoutParams(0, LayoutHelper.MATCH_PARENT, 1f));
        }
        rootLayout.addView(bottomPillBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 66, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 14, 0, 14, 14));

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            insetTop = Math.max(sys.top, AndroidUtilities.statusBarHeight);
            insetBottom = Math.max(sys.bottom, AndroidUtilities.navigationBarHeight);
            applyInsets();
            return insets;
        });

        applyThemeColors();
        renderActiveTab();
        return fragmentView = rootLayout;
    }

    private void applyInsets() {
        if (topBar == null || scrollView == null || bottomPillBar == null) return;
        topBar.setPadding(dp(10), insetTop + dp(8), dp(10), dp(8));
        final int headerTotal = insetTop + dp(56);
        scrollView.setPadding(0, headerTotal, 0, insetBottom + dp(118));

        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) bottomPillBar.getLayoutParams();
        if (lp != null) {
            lp.bottomMargin = insetBottom + dp(12);
            bottomPillBar.setLayoutParams(lp);
        }
    }

    private void switchTab(int tab) {
        if (this.activeTab == tab) {
            scrollView.smoothScrollTo(0, 0);
            return;
        }
        this.activeTab = Math.max(0, Math.min(2, tab));
        scrollView.scrollTo(0, 0);
        applyThemeColors();
        renderActiveTab();
    }

    private void refreshPaletteAndRender() {
        final int prevScrollY = scrollView != null ? scrollView.getScrollY() : 0;
        TswanAppearanceConfig.applyGlobalPalette(false);
        palette = TswanAppearanceConfig.resolvePalette(getResourceProvider());
        applyThemeColors();
        renderActiveTab();
        TswanAppearanceConfig.notifyChanged();
        if (getParentLayout() != null && getParentLayout().getView() != null) {
            getParentLayout().getView().invalidate();
        }
        if (scrollView != null && prevScrollY > 0) {
            scrollView.post(() -> scrollView.scrollTo(0, prevScrollY));
        }
    }

    private void applyThemeColors() {
        if (rootLayout == null) return;
        palette = TswanAppearanceConfig.resolvePalette(getResourceProvider());
        rootLayout.setBackgroundColor(palette.getHubBg());
        GradientDrawable topBg = new GradientDrawable();
        topBg.setColor(0xFF000000 | (palette.getHubBg() & 0x00FFFFFF));
        GradientDrawable topDivider = new GradientDrawable();
        topDivider.setColor(palette.getHubCardStroke());
        android.graphics.drawable.LayerDrawable topLayers = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{topDivider, topBg});
        topLayers.setLayerInset(1, 0, 0, 0, Math.max(1, dp(0.7f)));
        topBar.setBackground(topLayers);
        topBar.setElevation(dp(4));
        topTitleView.setTextColor(palette.getHubTitle());
        topTitleView.setTypeface(AndroidUtilities.bold());
        topTitleView.setText(titleForTab(activeTab));

        backBtn.setColorFilter(new PorterDuffColorFilter(palette.getHubTitle(), PorterDuff.Mode.SRC_IN));
        menuBtn.setColorFilter(new PorterDuffColorFilter(palette.getHubTitle(), PorterDuff.Mode.SRC_IN));
        backBtn.setBackground(Theme.createSelectorDrawable(palette.getAccentChipTint(), Theme.RIPPLE_MASK_CIRCLE_20DP));
        menuBtn.setBackground(Theme.createSelectorDrawable(palette.getAccentChipTint(), Theme.RIPPLE_MASK_CIRCLE_20DP));

        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(palette.getHubPillBg());
        pillBg.setCornerRadius(dp(30));
        pillBg.setStroke(dp(1.1f), palette.getHubPillStroke());
        bottomPillBar.setBackground(pillBg);

        for (int i = 0; i < 3; i++) {
            boolean selected = i == activeTab;
            int fg = selected ? palette.getAccent() : palette.getHubSubtitle();
            navTabIcons[i].setColorFilter(new PorterDuffColorFilter(fg, PorterDuff.Mode.SRC_IN));
            navTabLabels[i].setTextColor(fg);
            navTabLabels[i].setTypeface(AndroidUtilities.bold());
            if (selected) {
                GradientDrawable activeBg = new GradientDrawable();
                activeBg.setColor(palette.getAccentChipTint());
                activeBg.setCornerRadius(dp(24));
                activeBg.setStroke(dp(1), ColorUtils.setAlphaComponent(palette.getAccent(), 110));
                navTabContainers[i].setBackground(activeBg);
            } else {
                navTabContainers[i].setBackground(null);
            }
        }
        applyInsets();
    }

    private String titleForTab(int tab) {
        switch (tab) {
            case TAB_APPEARANCE:
                return "Дизайн";
            case TAB_ARCHIVE:
                return "Архив";
            default:
                return "Твой TswanFine";
        }
    }

    private void renderActiveTab() {
        if (contentColumn == null || getContext() == null) return;
        contentColumn.removeAllViews();
        switch (activeTab) {
            case TAB_APPEARANCE:
                buildAppearanceTab(getContext());
                break;
            case TAB_ARCHIVE:
                buildArchiveTab(getContext());
                break;
            default:
                buildHomeTab(getContext());
                break;
        }
    }

    // ==================== TAB 0: HOME ("ГЛАВНАЯ") ====================

    private void buildHomeTab(Context context) {
        // Hero card
        LinearLayout hero = createCard(context, true);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(dp(18), dp(20), dp(18), dp(18));

        ImageView logo = new ImageView(context);
        logo.setImageResource(R.mipmap.icon_launcher_finegram);
        hero.addView(logo, LayoutHelper.createLinear(58, 58, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 10));

        TextView heroTitle = new TextView(context);
        heroTitle.setText("Твой TswanFine");
        heroTitle.setTypeface(AndroidUtilities.bold());
        heroTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 23);
        heroTitle.setTextColor(palette.getHubTitle());
        heroTitle.setGravity(Gravity.CENTER);
        hero.addView(heroTitle);

        // Accent pill inside Hero
        LinearLayout accentPill = new LinearLayout(context);
        accentPill.setOrientation(LinearLayout.HORIZONTAL);
        accentPill.setGravity(Gravity.CENTER_VERTICAL);
        accentPill.setPadding(dp(12), dp(5), dp(12), dp(5));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(palette.getAccentChipTint());
        pillBg.setCornerRadius(dp(16));
        pillBg.setStroke(dp(1), ColorUtils.setAlphaComponent(palette.getAccent(), 100));
        accentPill.setBackground(pillBg);

        View dot = new View(context);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(palette.getAccent());
        dot.setBackground(dotBg);
        accentPill.addView(dot, LayoutHelper.createLinear(9, 9, 0, 0, 7, 0));

        TextView accentNameTv = new TextView(context);
        accentNameTv.setText(TswanAppearanceConfig.currentAccent().getTitle() + " • " + TswanAppearanceConfig.currentSurface().getTitle());
        accentNameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        accentNameTv.setTypeface(AndroidUtilities.bold());
        accentNameTv.setTextColor(palette.getHubTitle());
        accentPill.addView(accentNameTv);
        accentPill.setOnClickListener(v -> switchTab(TAB_APPEARANCE));
        hero.addView(accentPill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 10, 0, 8));

        contentColumn.addView(hero, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        addSectionHeader(context, "ФИЧИ И ПЛАГИНЫ");
        contentColumn.addView(createActionRowCard(context, R.drawable.fg_plugin_puzzle, "Плагины",
                "Подключения и расширения",
                () -> presentFragment(new com.exteragram.messenger.plugins.ui.PluginsActivity())),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        addSectionHeader(context, "ПРИВАТНОСТЬ И ПРИЗРАК");

        addSwitchCard(context, R.drawable.msg_viewintopic, "Режим призрака",
                "Общий включатель выбранных ниже правил приватности",
                FinegramPrivacyConfig.INSTANCE.getGhostMode(), checked -> {
                    FGGhost.setEnabled(currentAccount, checked);
                    refreshPaletteAndRender();
                });

        addGhostSettingsExpandableCard(context);

        addSwitchCard(context, R.drawable.msg_stories_stealth2, "Скрыть просмотр историй (без Premium)",
                "Работает даже без Telegram Premium — не отправляет просмотры на сервер",
                FinegramPrivacyConfig.INSTANCE.getStealthStoryView(),
                checked -> FinegramPrivacyConfig.INSTANCE.setStealthStoryView(checked));

        addSwitchCard(context, R.drawable.msg_delete, "Анти-удаление сообщений",
                "Сохраняет удалённые сообщения и историю правок внутри чатов",
                FinegramPrivacyConfig.INSTANCE.getSaveDeleted(), checked -> {
                    FinegramPrivacyConfig.INSTANCE.setSaveDeleted(checked);
                    FinegramPrivacyConfig.INSTANCE.setKeepEdits(checked);
                });

        contentColumn.addView(createActionRowCard(context, R.drawable.msg_settings,
                "Сроки хранения и исключения",
                "Срок хранения, пометка удаления и исключения по чатам",
                () -> {
                    SavedMessagesPreferencesEntry f = new SavedMessagesPreferencesEntry();
                    f.setCurrentAccount(currentAccount);
                    presentFragment(f);
                }),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        final boolean bypassInitial = FinegramPrivacyConfig.INSTANCE.getPseudoForward()
                && FinegramPrivacyConfig.INSTANCE.getAllowScreenshots();
        addSwitchCard(context, R.drawable.msg_secret, "Обход запрета копирования и скриншотов",
                "Снимает FLAG_SECURE и ограничения noforwards в чатах и каналах",
                bypassInitial, checked -> {
                    FinegramPrivacyConfig.INSTANCE.setPseudoForward(checked);
                    FinegramPrivacyConfig.INSTANCE.setAllowScreenshots(checked);
                    FlagSecureReason.invalidateAll();
                    PhotoViewer.invalidateSecureFlags();
                    SecretMediaViewer.invalidateSecureFlags();
                });

        addSwitchCard(context, R.drawable.msg_secret, "Скриншоты в секретных чатах",
                "Убирает FLAG_SECURE и блокирует уведомление о скриншоте собеседнику",
                TswanAppearanceConfig.getSecretChatAllowScreenshots(), checked -> {
                    TswanAppearanceConfig.setSecretChatAllowScreenshots(checked);
                    FlagSecureReason.invalidateAll();
                    PhotoViewer.invalidateSecureFlags();
                    SecretMediaViewer.invalidateSecureFlags();
                });

        addSwitchCard(context, R.drawable.msg_forward, "Пересылка из секретных чатов",
                "Копирует текст и скачанные медиа в любой чат в хронологическом порядке",
                TswanAppearanceConfig.getSecretChatAllowForward(),
                checked -> TswanAppearanceConfig.setSecretChatAllowForward(checked));

        addSwitchCard(context, R.drawable.msg_view_file, getString(R.string.TswanViewOnceSaveTitle),
                getString(R.string.TswanViewOnceSaveDesc),
                FinegramPrivacyConfig.INSTANCE.getSaveSelfDestruct(),
                checked -> FinegramPrivacyConfig.INSTANCE.setSaveSelfDestruct(checked));

        addSwitchCard(context, R.drawable.msg_forward, getString(R.string.TswanViewOnceForwardTitle),
                getString(R.string.TswanViewOnceForwardDesc),
                TswanAppearanceConfig.getViewOnceAllowForwardAndCapture(), checked -> {
                    TswanAppearanceConfig.setViewOnceAllowForwardAndCapture(checked);
                    FlagSecureReason.invalidateAll();
                    PhotoViewer.invalidateSecureFlags();
                    SecretMediaViewer.invalidateSecureFlags();
                });

        addSwitchCard(context, R.drawable.msg_block, "Скрывать спонсорские посты",
                "Убирает рекламные сообщения Telegram Ads в каналах",
                FinegramChatsConfig.INSTANCE.getHideSponsoredMessages(),
                checked -> FinegramChatsConfig.INSTANCE.setHideSponsoredMessages(checked));

        addSectionHeader(context, "ПЛЕЕР И МЕДИА");

        addSwitchCard(context, R.drawable.msg_speed_medium, "Своя скорость для каждой песни",
                "Запоминает скорость отдельно для каждого трека (остальные — 1.0x)",
                TswanAppearanceConfig.getPerTrackMusicSpeedEnabled(), checked -> {
                    TswanAppearanceConfig.setPerTrackMusicSpeedEnabled(checked);
                    org.telegram.messenger.MediaController.getInstance().syncCurrentMusicPlaybackSpeed();
                });

        addSwitchCard(context, R.drawable.msg_media, "Не удалять музыку при очистке кэша",
                "Защищает скачанные треки при ручной и автоматической очистке кэша",
                TswanAppearanceConfig.getProtectMusicCache(),
                checked -> TswanAppearanceConfig.setProtectMusicCache(checked));

        addSectionHeader(context, "ЧАТЫ");

        addSwitchCard(context, R.drawable.msg_pin, "Снять лимит закреплённых чатов (до 50)",
                "Сохраняет закрепы сверх лимита Telegram (5 / 10) локально без окна Premium",
                TswanAppearanceConfig.getUnlimitedLocalPinsEnabled(), checked -> {
                    TswanAppearanceConfig.setUnlimitedLocalPinsEnabled(checked);
                    for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                        if (UserConfig.getInstance(a).isClientActivated()) {
                            MessagesController.getInstance(a).sortDialogs(null);
                            org.telegram.messenger.NotificationCenter.getInstance(a)
                                    .postNotificationName(org.telegram.messenger.NotificationCenter.dialogsNeedReload);
                        }
                    }
                });
    }

    // ==================== TAB 1: DESIGN ("ДИЗАЙН") ====================

    private void buildAppearanceTab(Context context) {
        // 1. Тема и акцентные цвета интерфейса
        addSectionHeader(context, "ТЕМА И АКЦЕНТЫ ИНТЕРФЕЙСА");

        addSubCaption(context, "Стиль поверхности");
        final List<TswanAppearanceConfig.SurfaceOption> surfaces = TswanAppearanceConfig.SURFACES;
        final String curSurface = TswanAppearanceConfig.getSurfaceStyleId();
        for (int i = 0; i < surfaces.size(); i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2; c++) {
                int idx = i + c;
                if (idx < surfaces.size()) {
                    TswanAppearanceConfig.SurfaceOption opt = surfaces.get(idx);
                    boolean sel = opt.getId().equals(curSurface);
                    View chip = createChip(context, opt.getDotColor(), opt.getTitle(), sel, () -> {
                        TswanAppearanceConfig.setSurfaceStyleId(opt.getId());
                        refreshPaletteAndRender();
                    });
                    row.addView(chip, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                }
            }
            contentColumn.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }

        addSubCaption(context, "Акцентный цвет");
        final List<TswanAppearanceConfig.AccentOption> accents = TswanAppearanceConfig.ACCENTS;
        final String curAccent = TswanAppearanceConfig.getAccentId();
        for (int i = 0; i < accents.size(); i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2; c++) {
                int idx = i + c;
                if (idx < accents.size()) {
                    TswanAppearanceConfig.AccentOption opt = accents.get(idx);
                    boolean sel = opt.getId().equals(curAccent);
                    View chip = createChip(context, opt.getColor(), opt.getTitle(), sel, () -> {
                        TswanAppearanceConfig.setAccentId(opt.getId());
                        refreshPaletteAndRender();
                    });
                    row.addView(chip, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                }
            }
            contentColumn.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }

        // 2. Шрифт всего интерфейса (с живым предпросмотром начертания и кириллицы)
        addSectionHeader(context, "ШРИФТ ИНТЕРФЕЙСА");
        addSubCaption(context, "Применяется ко всем чатам, сообщениям, меню и профилю · кириллица проверена");
        final String curFontId = TswanAppearanceConfig.getUiFontId();
        for (TswanFonts.FontOption fontOpt : TswanFonts.OPTIONS) {
            final boolean selected = fontOpt.id.equals(curFontId);
            contentColumn.addView(createFontOptionCard(context, fontOpt, selected, () -> {
                if (fontOpt.id.equals(TswanAppearanceConfig.getUiFontId())) {
                    return;
                }
                final int savedScroll = scrollView != null ? scrollView.getScrollY() : 0;
                TswanAppearanceConfig.setUiFontId(fontOpt.id);
                TswanFonts.applyCurrentFont(true);
                palette = TswanAppearanceConfig.resolvePalette(getResourceProvider());
                applyThemeColors();
                renderActiveTab();
                if (scrollView != null && savedScroll > 0) {
                    scrollView.post(() -> scrollView.scrollTo(0, savedScroll));
                }
            }), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }
        contentColumn.addView(new View(context), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 6));

        // 3. Цвет и стиль пузырей сообщений (полностью отдельно от обоев и темы!)
        addSectionHeader(context, "ПУЗЫРИ СООБЩЕНИЙ");
        addSubCaption(context, "Меняются отдельно от обоев и акцента интерфейса");
        contentColumn.addView(createBubbleLivePreview(context),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        final List<TswanAppearanceConfig.BubbleStyleOption> bubbles = TswanAppearanceConfig.BUBBLE_STYLES;
        final String curBubble = TswanAppearanceConfig.getBubbleStyleId();
        final List<TswanAppearanceConfig.BubbleStyleOption> borderedOptions = new ArrayList<>();
        final List<TswanAppearanceConfig.BubbleStyleOption> solidOptions = new ArrayList<>();
        TswanAppearanceConfig.BubbleStyleOption autoOption = null;
        for (TswanAppearanceConfig.BubbleStyleOption b : bubbles) {
            if ("accent".equals(b.getId())) {
                autoOption = b;
            } else if (b.getHasBorder()) {
                borderedOptions.add(b);
            } else {
                solidOptions.add(b);
            }
        }
        if (autoOption != null) {
            final TswanAppearanceConfig.BubbleStyleOption opt = autoOption;
            View autoChip = createChip(context, palette.getAccent(), opt.getTitle(), opt.getId().equals(curBubble), () -> {
                TswanAppearanceConfig.setBubbleStyleId(opt.getId());
                refreshPaletteAndRender();
            });
            contentColumn.addView(autoChip, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }

        addSubCaption(context, "Чёрные пузыри с цветной обводкой");
        for (int i = 0; i < borderedOptions.size(); i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2; c++) {
                int idx = i + c;
                if (idx < borderedOptions.size()) {
                    TswanAppearanceConfig.BubbleStyleOption opt = borderedOptions.get(idx);
                    boolean sel = opt.getId().equals(curBubble);
                    View chip = createBubbleChip(context, opt, sel, () -> {
                        TswanAppearanceConfig.setBubbleStyleId(opt.getId());
                        refreshPaletteAndRender();
                    });
                    row.addView(chip, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                }
            }
            contentColumn.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }

        addSubCaption(context, "Сочные заливки сообщений (" + solidOptions.size() + ")");
        for (int i = 0; i < solidOptions.size(); i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2; c++) {
                int idx = i + c;
                if (idx < solidOptions.size()) {
                    TswanAppearanceConfig.BubbleStyleOption opt = solidOptions.get(idx);
                    boolean sel = opt.getId().equals(curBubble);
                    View chip = createBubbleChip(context, opt, sel, () -> {
                        TswanAppearanceConfig.setBubbleStyleId(opt.getId());
                        refreshPaletteAndRender();
                    });
                    row.addView(chip, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                }
            }
            contentColumn.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }

        addSwitchCard(context, R.drawable.msg_message, getString(R.string.TswanGlassBubblesTitle),
                getString(R.string.TswanGlassBubblesDesc),
                TswanAppearanceConfig.getChatGlassBubblesEnabled(), checked -> {
                    TswanAppearanceConfig.setChatGlassBubblesEnabled(checked);
                    refreshPaletteAndRender();
                });

        // 4. Обои чатов TswanFine (живая сетка с категориями)
        addSectionHeader(context, "ОБОИ ЧАТОВ TSWANFINE");
        addWallpaperGallerySection(context);

        // 5. Цвет профиля и ника + живой ползунок яркости
        addSectionHeader(context, "ЦВЕТ ПРОФИЛЯ И НИКА");
        final Runnable[] profilePreviewUpdater = new Runnable[1];
        contentColumn.addView(createProfileColorPreviewRow(context, profilePreviewUpdater),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
        contentColumn.addView(createProfileBrightnessSliderCard(context, profilePreviewUpdater),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        // 6. Иконка приложения (36 адаптивных иконок TswanFine бесплатно)
        addSectionHeader(context, "ИКОНКА ПРИЛОЖЕНИЯ");
        addAppIconPickerSection(context);

        // 7. Стиль карточек
        addSectionHeader(context, "СТИЛЬ КАРТОЧЕК И ПОДСВЕТКИ");
        final boolean drawerCardsOn = TswanAppearanceConfig.getDrawerCardsEnabled()
                && FinegramAppearanceConfig.INSTANCE.getSideDrawerRounded();
        addSwitchCard(context, R.drawable.left_status_profile, "Карточки в боковом меню",
                "Скруглённые плитки с обводкой для всех аккаунтов и разделов",
                drawerCardsOn, checked -> {
                    TswanAppearanceConfig.setDrawerCardsEnabled(checked);
                    FinegramAppearanceConfig.INSTANCE.setSideDrawerRounded(checked);
                    refreshPaletteAndRender();
                });

        addSwitchCard(context, R.drawable.settings_chats_filled_solar, "Карточки чатов Material 3",
                "Скруглённые плитки с насыщенным цветом и чёткой рамкой",
                TswanAppearanceConfig.getChatCardsEnabled(), checked -> {
                    TswanAppearanceConfig.setChatCardsEnabled(checked);
                    refreshPaletteAndRender();
                });

        addSwitchCard(context, R.drawable.msg_viewintopic, "Выделение закреплённых чатов",
                "Акцентная заливка, обводка и боковая полоса для закрепов",
                TswanAppearanceConfig.getPinnedHighlightEnabled(), checked -> {
                    TswanAppearanceConfig.setPinnedHighlightEnabled(checked);
                    refreshPaletteAndRender();
                });

        addSubCaption(context, "Цвет подсветки закреплённых чатов");
        final List<TswanAppearanceConfig.PinnedColorOption> pinColors = TswanAppearanceConfig.PINNED_COLORS;
        final String curPinColor = TswanAppearanceConfig.getPinnedColorId();
        final List<TswanAppearanceConfig.PinnedColorOption> customPinColors = new ArrayList<>();
        for (TswanAppearanceConfig.PinnedColorOption opt : pinColors) {
            if ("accent".equals(opt.getId())) {
                boolean sel = opt.getId().equals(curPinColor);
                View autoPinChip = createChip(context, palette.getAccent(), opt.getTitle(), sel, () -> {
                    TswanAppearanceConfig.setPinnedColorId(opt.getId());
                    refreshPaletteAndRender();
                });
                contentColumn.addView(autoPinChip, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 7));
            } else {
                customPinColors.add(opt);
            }
        }
        for (int i = 0; i < customPinColors.size(); i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2; c++) {
                int idx = i + c;
                if (idx < customPinColors.size()) {
                    TswanAppearanceConfig.PinnedColorOption opt = customPinColors.get(idx);
                    boolean sel = opt.getId().equals(curPinColor);
                    View chip = createChip(context, opt.getColor(), opt.getTitle(), sel, () -> {
                        TswanAppearanceConfig.setPinnedColorId(opt.getId());
                        refreshPaletteAndRender();
                    });
                    row.addView(chip, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                }
            }
            contentColumn.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 7));
        }

        contentColumn.addView(createPinnedSaturationSliderCard(context),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 10));

        addSwitchCard(context, R.drawable.msg_colors, "Неоновое свечение и акцентный контур",
                "Мягкое свечение и градиентная обводка карточек Material 3 и нижней панели",
                TswanAppearanceConfig.getNeonGlowEnabled(), checked -> {
                    TswanAppearanceConfig.setNeonGlowEnabled(checked);
                    refreshPaletteAndRender();
                });

        addSwitchCard(context, R.drawable.msg_theme, "Глянцевый блик Liquid Glass",
                "Световой акцентный блик по верхней грани карточек и плавающей панели",
                TswanAppearanceConfig.getGlassSpecularEnabled(), checked -> {
                    TswanAppearanceConfig.setGlassSpecularEnabled(checked);
                    refreshPaletteAndRender();
                });

        // 8. Защита AMOLED-экрана
        addSectionHeader(context, "ЗАЩИТА ЭКРАНА");

        addSwitchCard(context, R.drawable.msg_brightness_high, "Антивыгорание экрана",
                "Скрывает верхнюю строку со временем, батареей и уведомлениями для защиты AMOLED-экрана от выгорания",
                TswanAppearanceConfig.getAntiBurnInEnabled(), checked -> {
                    TswanAppearanceConfig.setAntiBurnInEnabled(checked);
                    if (getParentActivity() instanceof org.telegram.ui.LaunchActivity) {
                        ((org.telegram.ui.LaunchActivity) getParentActivity()).applyTswanAntiBurnIn();
                    }
                });

        // 9. Настройки гирлянды (отдельно от снега, строго 1 чистая нить)
        addSectionHeader(context, "НАСТРОЙКИ ГИРЛЯНДЫ");
        addGarlandSettingsSection(context);

        // 10. Эффекты и атмосфера
        addSectionHeader(context, "ЭФФЕКТЫ И АТМОСФЕРА");

        addSwitchCard(context, R.drawable.msg_gift_premium, getString(R.string.TswanEffectTreeTitle),
                getString(R.string.TswanEffectTreeDesc),
                TswanAppearanceConfig.getChristmasTreeEnabled(), checked -> {
                    TswanAppearanceConfig.setChristmasTreeEnabled(checked);
                    notifyEffectsHost();
                });

        addSwitchCard(context, R.drawable.msg_gift_premium, "Падающий снег",
                "Снежинки поверх всего приложения",
                TswanAppearanceConfig.getFallingSnowEnabled(), checked -> {
                    TswanAppearanceConfig.setFallingSnowEnabled(checked);
                    notifyEffectsHost();
                    refreshPaletteAndRender();
                });

        addSwitchCard(context, R.drawable.msg_background, getString(R.string.TswanEffectAuroraTitle),
                getString(R.string.TswanEffectAuroraDesc),
                TswanAppearanceConfig.getAuroraEffectEnabled(), checked -> {
                    TswanAppearanceConfig.setAuroraEffectEnabled(checked);
                    notifyEffectsHost();
                });

        addSwitchCard(context, R.drawable.msg_emoji_smiles, getString(R.string.TswanEffectSparksTitle),
                getString(R.string.TswanEffectSparksDesc),
                TswanAppearanceConfig.getNeonSparksEnabled(), checked -> {
                    TswanAppearanceConfig.setNeonSparksEnabled(checked);
                    notifyEffectsHost();
                });

        addSwitchCard(context, R.drawable.msg_photo_blur, getString(R.string.TswanEffectFrostTitle),
                getString(R.string.TswanEffectFrostDesc),
                TswanAppearanceConfig.getFrostCrystalsEnabled(), checked -> {
                    TswanAppearanceConfig.setFrostCrystalsEnabled(checked);
                    notifyEffectsHost();
                });

        contentColumn.addView(createFestiveParticlesPickerCard(context),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        contentColumn.addView(createEffectsIntensitySliderCard(context),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        contentColumn.addView(createActionRowCard(context, R.drawable.settings_palette_filled_solar,
                "Папки, иконки и интерфейс", "Стиль списка чатов, вкладок и иконок Finegram",
                () -> presentFragment(new AppearancePreferencesEntry())),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 12));
    }

    private void addSubCaption(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        tv.setTextColor(palette.getHubSubtitle());
        contentColumn.addView(tv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 2, 4, 7));
    }

    private View createBubbleLivePreview(Context context) {
        LinearLayout box = createCard(context, false);
        box.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable canvasBg = new GradientDrawable();
        canvasBg.setCornerRadius(dp(18));
        canvasBg.setColor(palette.getHubDark() ? 0xFF0B0E16 : 0xFFEBF0F7);
        canvasBg.setStroke(dp(1), palette.getHubCardStroke());
        box.setBackground(canvasBg);

        TextView inBubble = new TextView(context);
        inBubble.setText("Обои сами по себе, сообщения сами по себе");
        inBubble.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        inBubble.setTextColor(palette.getHubDark() ? 0xFFF8FAFC : 0xFF111827);
        inBubble.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setCornerRadius(dp(14));
        inBg.setColor(palette.getHubDark() ? 0xFF1A1F2B : Color.WHITE);
        inBubble.setBackground(inBg);
        box.addView(inBubble, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.START, 0, 0, 32, 8));

        final TswanAppearanceConfig.BubbleStyleOption b = TswanAppearanceConfig.currentBubbleStyle();
        final int topColor;
        final int botColor;
        final int strokeColor = b.getBorderColor();
        if ("accent".equals(b.getId()) || b.getFillColor() == 0) {
            topColor = "white".equals(TswanAppearanceConfig.getAccentId()) ? 0xFFEF233C : palette.getAccent();
            botColor = ColorUtils.blendARGB(topColor, Color.BLACK, 0.14f);
        } else {
            topColor = b.getFillColor();
            botColor = b.getGradientBottomColor() != 0 ? b.getGradientBottomColor() : topColor;
        }
        final int outTextColor = b.getHasBorder()
                ? Color.WHITE
                : TswanAppearanceConfig.pickReadableTextColor(topColor, botColor);

        LinearLayout outBubble = new LinearLayout(context);
        outBubble.setOrientation(LinearLayout.VERTICAL);
        outBubble.setPadding(dp(12), dp(8), dp(12), dp(7));
        GradientDrawable outBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topColor, botColor});
        outBg.setCornerRadius(dp(14));
        if (b.getHasBorder()) {
            outBg.setStroke(dp(b.getBorderWidthDp()), strokeColor);
        }
        outBubble.setBackground(outBg);

        TextView outMsg = new TextView(context);
        outMsg.setText(b.getTitle() + "  18:45 ✓✓");
        outMsg.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        outMsg.setTypeface(AndroidUtilities.bold());
        outMsg.setTextColor(outTextColor);
        outBubble.addView(outMsg);
        box.addView(outBubble, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.END, 32, 0, 0, 0));
        return box;
    }

    private View createBubbleChip(Context context, TswanAppearanceConfig.BubbleStyleOption opt, boolean selected, Runnable onClick) {
        LinearLayout chip = new LinearLayout(context);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(dp(8), dp(9), dp(8), dp(9));

        final int borderStrokeColor = selected
                ? (opt.getHasBorder() ? opt.getBorderColor() : menuStrokeColor())
                : palette.getHubCardStroke();
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(15));
        bg.setColor(selected
                ? ColorUtils.blendARGB(palette.getHubCardBg(), opt.getHasBorder() ? opt.getBorderColor() : opt.getFillColor(), palette.getHubDark() ? 0.18f : 0.12f)
                : palette.getHubCardBg());
        bg.setStroke(dp(selected ? 1.5f : 1f), borderStrokeColor);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(15));
        chip.setBackground(new RippleDrawable(
                pressedRippleColor(palette.getHubDark() ? 46 : 32), bg, mask));

        View dot = new View(context);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(opt.getFillColor());
        if (opt.getHasBorder()) {
            dotBg.setStroke(dp(2.0f), opt.getBorderColor());
        } else {
            dotBg.setStroke(dp(0.8f), ColorUtils.setAlphaComponent(palette.getHubTitle(), 60));
        }
        dot.setBackground(dotBg);
        chip.addView(dot, LayoutHelper.createLinear(14, 14, 0, 0, 6, 0));

        TextView tv = new TextView(context);
        tv.setText(opt.getTitle());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.2f);
        tv.setTypeface(selected ? AndroidUtilities.bold() : null);
        tv.setTextColor(palette.getHubTitle());
        tv.setLineSpacing(dp(1.2f), 1f);
        tv.setIncludeFontPadding(false);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        chip.addView(tv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        chip.setOnClickListener(v -> onClick.run());
        return chip;
    }

    private String selectedProfileColorTitle() {
        final String id = TswanAppearanceConfig.getProfileColorId();
        if (TextUtils.isEmpty(id)) return "По умолчанию";
        for (TswanAppearanceConfig.ProfileColorOption option : TswanAppearanceConfig.PROFILE_COLORS) {
            if (option.getId().equals(id)) return option.getTitle();
        }
        return "По умолчанию";
    }

    private View createProfileColorPreviewRow(Context context, Runnable[] updaterOut) {
        final int profileColor = TswanAppearanceConfig.getProfileColor();
        final int secondColor = TswanAppearanceConfig.getProfileColor2();
        return createProfileCardView(context, profileColor, secondColor, selectedProfileColorTitle(), true, updaterOut);
    }

    private LinearLayout createProfileCardView(Context context, int profileColor, int secondColor, String colorLabel, boolean clickableRow) {
        return createProfileCardView(context, profileColor, secondColor, colorLabel, clickableRow, null);
    }

    private LinearLayout createProfileCardView(Context context, int profileColor, int secondColor, String colorLabel, boolean clickableRow, Runnable[] updaterOut) {
        final TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        final MessagesController.PeerColor resolved = profileColor != 0
                ? MessagesController.PeerColor.fromTswanColor(profileColor, secondColor) : null;
        final int c1 = resolved != null ? resolved.getColor1(palette.getHubDark()) : ColorUtils.blendARGB(palette.getHubCardBg(), palette.getAccent(), 0.25f);
        final int c2 = resolved != null ? resolved.getColor2(palette.getHubDark()) : ColorUtils.blendARGB(c1, Color.BLACK, 0.22f);
        final int swatch1 = profileColor != 0 ? profileColor : palette.getAccent();
        final int swatch2 = secondColor != 0 ? secondColor : ColorUtils.blendARGB(swatch1, Color.BLACK, 0.24f);

        final LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        final GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        background.setCornerRadius(dp(20));
        background.setStroke(dp(1.2f), ColorUtils.setAlphaComponent(swatch1, 200));
        if (clickableRow) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(dp(20));
            card.setBackground(new RippleDrawable(pressedRippleColor(64), background, mask));
            card.setOnClickListener(v -> showProfileColorChooser());
        } else {
            card.setBackground(background);
        }
        card.setPadding(dp(15), dp(14), dp(15), dp(14));

        LinearLayout identity = new LinearLayout(context);
        identity.setGravity(Gravity.CENTER_VERTICAL);
        BackupImageView avatar = new BackupImageView(context);
        avatar.setRoundRadius(dp(26));
        if (user != null) {
            avatar.setForUserOrChat(user, new AvatarDrawable(user), true);
        }
        identity.addView(avatar, new LinearLayout.LayoutParams(dp(50), dp(50)));

        LinearLayout text = new LinearLayout(context);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(context);
        name.setText(user != null ? UserObject.getUserName(user) : "Мой профиль");
        name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        name.setTypeface(AndroidUtilities.bold());
        name.setTextColor(Color.WHITE);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);

        final TextView status = new TextView(context);
        status.setText("●  в сети · " + colorLabel + " · яркость " + TswanAppearanceConfig.getProfileBrightness() + "%");
        status.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        status.setTextColor(0xEEFFFFFF);
        status.setSingleLine(true);
        status.setEllipsize(TextUtils.TruncateAt.END);

        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, dp(50), 1f);
        textParams.leftMargin = dp(12);
        text.addView(name, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        text.addView(status, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
        identity.addView(text, textParams);

        View swatch = new View(context);
        final GradientDrawable swatchBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{swatch1, swatch2});
        swatchBg.setShape(GradientDrawable.OVAL);
        swatchBg.setStroke(dp(2), Color.WHITE);
        swatch.setBackground(swatchBg);
        identity.addView(swatch, LayoutHelper.createLinear(28, 28, 8, 0, 0, 0));
        card.addView(identity, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        LinearLayout replyBar = new LinearLayout(context);
        replyBar.setOrientation(LinearLayout.HORIZONTAL);
        replyBar.setGravity(Gravity.CENTER_VERTICAL);
        replyBar.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable replyBg = new GradientDrawable();
        replyBg.setCornerRadius(dp(10));
        replyBg.setColor(0x28000000);
        replyBar.setBackground(replyBg);

        View stripe = new View(context);
        final GradientDrawable stripeBg = new GradientDrawable();
        stripeBg.setCornerRadius(dp(2));
        stripeBg.setColor(swatch1);
        stripe.setBackground(stripeBg);
        replyBar.addView(stripe, LayoutHelper.createLinear(3, 24, 0, 0, 8, 0));

        TextView nickPreview = new TextView(context);
        nickPreview.setText((user != null ? UserObject.getUserName(user) : "Ник в ответах") + "  ·  пример ника и шапки");
        nickPreview.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        nickPreview.setTypeface(AndroidUtilities.bold());
        nickPreview.setTextColor(Color.WHITE);
        nickPreview.setSingleLine(true);
        nickPreview.setEllipsize(TextUtils.TruncateAt.END);
        replyBar.addView(nickPreview, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        if (clickableRow) {
            TextView changeTag = new TextView(context);
            changeTag.setText("Сменить");
            changeTag.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            changeTag.setTypeface(AndroidUtilities.bold());
            changeTag.setTextColor(Color.WHITE);
            changeTag.setPadding(dp(9), dp(4), dp(9), dp(4));
            GradientDrawable tagBg = new GradientDrawable();
            tagBg.setCornerRadius(dp(12));
            tagBg.setColor(0x3DFFFFFF);
            changeTag.setBackground(tagBg);
            replyBar.addView(changeTag, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 8, 0, 0, 0));
        }

        if (updaterOut != null) {
            updaterOut[0] = () -> {
                final int pc = TswanAppearanceConfig.getProfileColor();
                final int pc2 = TswanAppearanceConfig.getProfileColor2();
                final int brightness = TswanAppearanceConfig.getProfileBrightness();
                final MessagesController.PeerColor live = pc != 0
                        ? MessagesController.PeerColor.fromTswanColor(pc, pc2) : null;
                final TswanAppearanceConfig.Palette livePal = TswanAppearanceConfig.resolvePalette(getResourceProvider());
                final int lc1 = live != null ? live.getColor1(livePal.getHubDark())
                        : ColorUtils.blendARGB(livePal.getHubCardBg(), livePal.getAccent(), Math.max(0.05f, 0.25f * (brightness / 100f)));
                final int lc2 = live != null ? live.getColor2(livePal.getHubDark())
                        : ColorUtils.blendARGB(lc1, Color.BLACK, 0.22f);
                final int sw1 = pc != 0 ? pc : livePal.getAccent();
                background.setColors(new int[]{lc1, lc2});
                background.setStroke(dp(1.2f), ColorUtils.setAlphaComponent(sw1, 120 + (brightness * 90 / 100)));
                status.setText("●  в сети · " + selectedProfileColorTitle() + " · яркость " + brightness + "%");
                card.invalidate();
            };
        }

        card.addView(replyBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 0));
        return card;
    }

    private View createProfileBrightnessSliderCard(Context context, Runnable[] profilePreviewUpdater) {
        LinearLayout card = createCard(context, false);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(13), dp(14), dp(13));

        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText("Яркость профиля");
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleTv.setTextColor(palette.getHubTitle());
        headerRow.addView(titleTv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 8, 0));

        final TextView pctBadge = new TextView(context);
        pctBadge.setText(TswanAppearanceConfig.getProfileBrightness() + "%");
        pctBadge.setTypeface(AndroidUtilities.bold());
        pctBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        pctBadge.setTextColor(palette.getOnAccent());
        pctBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable pctBg = new GradientDrawable();
        pctBg.setCornerRadius(dp(10));
        pctBg.setColor(palette.getAccent());
        pctBadge.setBackground(pctBg);
        headerRow.addView(pctBadge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        card.addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        SeekBar seekBar = new SeekBar(context);
        seekBar.setMax(100);
        seekBar.setProgress(TswanAppearanceConfig.getProfileBrightness());
        ColorStateList accentList = ColorStateList.valueOf(palette.getAccent());
        seekBar.setThumbTintList(accentList);
        seekBar.setProgressTintList(accentList);
        seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(palette.getAccent(), 64)));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!fromUser) return;
                TswanAppearanceConfig.setProfileBrightness(progress);
                pctBadge.setText(progress + "%");
                if (profilePreviewUpdater != null && profilePreviewUpdater[0] != null) {
                    profilePreviewUpdater[0].run();
                }
                TswanAppearanceConfig.notifyProfileAppearanceChanged();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                TswanAppearanceConfig.notifyChanged();
                if (getParentLayout() != null && getParentLayout().getView() != null) {
                    getParentLayout().getView().invalidate();
                }
            }
        });
        card.addView(seekBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 2));

        LinearLayout axisRow = new LinearLayout(context);
        axisRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView leftAxis = new TextView(context);
        leftAxis.setText("Спокойнее (0%)");
        leftAxis.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        leftAxis.setTextColor(palette.getHubSubtitle());
        TextView rightAxis = new TextView(context);
        rightAxis.setText("Максимум (100%)");
        rightAxis.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        rightAxis.setTextColor(palette.getHubSubtitle());
        rightAxis.setGravity(Gravity.END);
        axisRow.addView(leftAxis, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        axisRow.addView(rightAxis, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        card.addView(axisRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

        return card;
    }



    private void showProfileColorChooser() {
        if (getParentActivity() == null) return;
        final Context context = getParentActivity();
        final List<TswanAppearanceConfig.ProfileColorOption> colors = TswanAppearanceConfig.PROFILE_COLORS;
        final String[] draftId = {TswanAppearanceConfig.getProfileColorId()};

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(8), dp(14), dp(6));

        final FrameLayout previewHolder = new FrameLayout(context);
        root.addView(previewHolder, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        ScrollView scrollView = new ScrollView(context);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout gridList = new LinearLayout(context);
        gridList.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(gridList, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        root.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, dp(290)));

        final Runnable[] refreshDialogUi = new Runnable[1];
        refreshDialogUi[0] = () -> {
            TswanAppearanceConfig.ProfileColorOption selectedOpt = null;
            for (TswanAppearanceConfig.ProfileColorOption o : colors) {
                if (o.getId().equals(draftId[0])) {
                    selectedOpt = o;
                    break;
                }
            }
            previewHolder.removeAllViews();
            previewHolder.addView(createProfileCardView(
                    context,
                    selectedOpt != null ? selectedOpt.getColor() : 0,
                    selectedOpt != null ? selectedOpt.getSecondaryColor() : 0,
                    selectedOpt != null ? selectedOpt.getTitle() : "По умолчанию",
                    false
            ));

            gridList.removeAllViews();
            gridList.addView(createProfileSwatchRow(context, "", "По умолчанию (как акцент)", palette.getAccent(), 0,
                    TextUtils.isEmpty(draftId[0]), () -> {
                        draftId[0] = "";
                        refreshDialogUi[0].run();
                    }), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

            for (int i = 0; i < colors.size(); i += 2) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (int c = 0; c < 2; c++) {
                    int idx = i + c;
                    if (idx < colors.size()) {
                        TswanAppearanceConfig.ProfileColorOption opt = colors.get(idx);
                        boolean isSel = opt.getId().equals(draftId[0]);
                        View tile = createProfileSwatchRow(context, opt.getId(), opt.getTitle(), opt.getColor(), opt.getSecondaryColor(),
                                isSel, () -> {
                                    draftId[0] = opt.getId();
                                    refreshDialogUi[0].run();
                                });
                        row.addView(tile, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f,
                                c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                    } else {
                        row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                                c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                    }
                }
                gridList.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));
            }
        };

        refreshDialogUi[0].run();

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Цвет профиля и ника");
        builder.setView(root);
        builder.setNegativeButton(getString(R.string.Cancel), null);
        builder.setPositiveButton("Сохранить", (d, w) -> {
            TswanAppearanceConfig.setProfileColorId(draftId[0]);
            refreshPaletteAndRender();
        });
        showDialog(builder.create());
    }

    private View createProfileSwatchRow(Context context, String id, String title, int color1, int color2, boolean selected, Runnable onTap) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(9), dp(10), dp(9));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(14));
        bg.setColor(selected
                ? ColorUtils.blendARGB(palette.getHubCardBg(), color1, palette.getHubDark() ? 0.24f : 0.14f)
                : palette.getHubCardBg());
        bg.setStroke(dp(selected ? 1.5f : 1f), selected ? color1 : palette.getHubCardStroke());
        row.setBackground(bg);

        View dot = new View(context);
        int c2 = color2 != 0 ? color2 : ColorUtils.blendARGB(color1, Color.BLACK, 0.22f);
        GradientDrawable dotBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{color1, c2});
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setStroke(dp(1.2f), selected ? Color.WHITE : 0x44FFFFFF);
        dot.setBackground(dotBg);
        row.addView(dot, LayoutHelper.createLinear(20, 20, 0, 0, 8, 0));

        TextView tv = new TextView(context);
        tv.setText(title);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        tv.setTypeface(selected ? AndroidUtilities.bold() : null);
        tv.setTextColor(palette.getHubTitle());
        tv.setMaxLines(1);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(tv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        row.setOnClickListener(v -> onTap.run());
        return row;
    }

    // ==================== TAB 2: ARCHIVE ("АРХИВ") ====================

    private void buildArchiveTab(Context context) {
        final ArrayList<TLRPC.Dialog> archived = MessagesController.getInstance(currentAccount).getDialogs(1);
        final int count = archived != null ? archived.size() : 0;

        LinearLayout hero = createCard(context, true);
        hero.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView title = new TextView(context);
        title.setText("Архив чатов");
        title.setTypeface(AndroidUtilities.bold());
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        title.setTextColor(palette.getHubTitle());
        hero.addView(title);

        TextView sub = new TextView(context);
        sub.setText("Чатов в архиве: " + count);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        sub.setTextColor(palette.getHubSubtitle());
        hero.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 12));

        TextView openBtn = new TextView(context);
        openBtn.setText("Открыть Архив");
        openBtn.setTypeface(AndroidUtilities.bold());
        openBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
        openBtn.setTextColor(palette.getOnAccent());
        openBtn.setGravity(Gravity.CENTER);
        openBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(palette.getAccent());
        btnBg.setCornerRadius(dp(16));
        openBtn.setBackground(btnBg);
        openBtn.setOnClickListener(v -> FGChatMenuInjector.INSTANCE.openArchivedChats(this));
        hero.addView(openBtn);
        contentColumn.addView(hero, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        addSwitchCard(context, R.drawable.msg_archive, "Скрывать Архив из списка чатов",
                "Доступ к архиву останется через нижнюю панель и поиск",
                FinegramPrivacyConfig.INSTANCE.getHideArchiveFromChatsList(),
                checked -> FinegramPrivacyConfig.INSTANCE.setHideArchiveFromChatsList(checked));

        addSwitchCard(context, R.drawable.msg_secret, "Биометрия при открытии Архива",
                "Запрашивать подтверждение личности при входе в архив",
                FinegramPrivacyConfig.INSTANCE.getAskBiometricsToOpenArchive(),
                checked -> FinegramPrivacyConfig.INSTANCE.setAskBiometricsToOpenArchive(checked));

        contentColumn.addView(createActionRowCard(context, R.drawable.msg_block, "Спрятанные люди",
                "Список скрытых контактов и чатов",
                () -> presentFragment(new HiddenPeoplePreferencesEntry())),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        if (archived != null && !archived.isEmpty()) {
            addSectionHeader(context, "НЕДАВНИЕ В АРХИВЕ");
            int limit = Math.min(8, archived.size());
            for (int i = 0; i < limit; i++) {
                final TLRPC.Dialog d = archived.get(i);
                LinearLayout row = createActionRowCard(context, R.drawable.msg_archive,
                        resolveDialogName(d.id),
                        d.unread_count > 0 ? ("Непрочитано: " + d.unread_count) : "Открыть чат",
                        () -> openChatMessage(d.id, 0));
                contentColumn.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
            }
        }
    }

    // ==================== UI BUILDERS ====================

    private LinearLayout createCard(Context context, boolean highlighted) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(20));
        bg.setColor(highlighted
                ? ColorUtils.blendARGB(palette.getHubCardBg(), palette.getAccent(), 0.08f)
                : palette.getHubCardBg());
        bg.setStroke(dp(1), highlighted
                ? ColorUtils.setAlphaComponent(menuStrokeColor(), 168)
                : palette.getHubCardStroke());
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(20));
        card.setBackground(new RippleDrawable(
                pressedRippleColor(palette.getHubDark() ? 52 : 34), bg, mask));
        return card;
    }

    private ColorStateList pressedRippleColor(int alpha) {
        return new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_pressed}, new int[0]},
                new int[]{ColorUtils.setAlphaComponent(menuStrokeColor(), alpha), Color.TRANSPARENT}
        );
    }

    private int menuStrokeColor() {
        return palette.getAccent();
    }

    private LinearLayout createGridTile(Context context, int iconRes, String title, String subtitle, Runnable action) {
        LinearLayout card = createCard(context, false);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));

        FrameLayout iconBox = new FrameLayout(context);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(palette.getHubIconBg());
        ibg.setCornerRadius(dp(12));
        ibg.setStroke(dp(0.8f), ColorUtils.setAlphaComponent(palette.getAccent(), 60));
        iconBox.setBackground(ibg);

        ImageView iv = new ImageView(context);
        iv.setImageResource(iconRes);
        iv.setColorFilter(new PorterDuffColorFilter(palette.getAccent(), PorterDuff.Mode.SRC_IN));
        iconBox.addView(iv, LayoutHelper.createFrame(20, 20, Gravity.CENTER));
        card.addView(iconBox, LayoutHelper.createLinear(38, 38, 0, 0, 0, 12));

        TextView titleTv = new TextView(context);
        titleTv.setText(title);
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        titleTv.setTextColor(palette.getHubTitle());
        titleTv.setMaxLines(1);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(titleTv);

        TextView subTv = new TextView(context);
        subTv.setText(subtitle);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        subTv.setTextColor(palette.getHubSubtitle());
        subTv.setMaxLines(2);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(subTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 3, 0, 0));

        card.setOnClickListener(v -> action.run());
        return card;
    }

    private LinearLayout createActionRowCard(Context context, int iconRes, String title, String subtitle, Runnable action) {
        LinearLayout card = createCard(context, false);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(13), dp(14), dp(13));

        FrameLayout iconBox = new FrameLayout(context);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(palette.getHubIconBg());
        ibg.setCornerRadius(dp(12));
        ibg.setStroke(dp(0.8f), ColorUtils.setAlphaComponent(palette.getAccent(), 60));
        iconBox.setBackground(ibg);

        ImageView iv = new ImageView(context);
        iv.setImageResource(iconRes);
        iv.setColorFilter(new PorterDuffColorFilter(palette.getAccent(), PorterDuff.Mode.SRC_IN));
        iconBox.addView(iv, LayoutHelper.createFrame(20, 20, Gravity.CENTER));
        card.addView(iconBox, LayoutHelper.createLinear(40, 40, 0, 0, 12, 0));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText(title);
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        titleTv.setTextColor(palette.getHubTitle());
        titleTv.setMaxLines(1);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(titleTv);

        TextView subTv = new TextView(context);
        subTv.setText(subtitle);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        subTv.setTextColor(palette.getHubSubtitle());
        subTv.setMaxLines(2);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(subTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

        card.addView(textCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        card.setOnClickListener(v -> action.run());
        return card;
    }

    private void addAppIconPickerSection(Context context) {
        final LauncherIconController.LauncherIcon activeIcon = LauncherIconController.getCurrentEnabledIcon();
        final List<LauncherIconController.LauncherIcon> icons = LauncherIconController.getTswanSelectableIcons();

        // Header banner with currently active icon + one-tap restore to Obsidian Core
        LinearLayout headerCard = createCard(context, false);
        headerCard.setOrientation(LinearLayout.HORIZONTAL);
        headerCard.setGravity(Gravity.CENTER_VERTICAL);
        headerCard.setPadding(dp(13), dp(11), dp(13), dp(11));

        View activeImg = createLauncherPreviewView(context, activeIcon, 48, 14);
        headerCard.addView(activeImg, LayoutHelper.createLinear(48, 48, 0, 0, 12, 0));

        LinearLayout infoCol = new LinearLayout(context);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleTv = new TextView(context);
        final String activeLabel = activeIcon.displayLabel != null ? activeIcon.displayLabel : getString(activeIcon.title);
        titleTv.setText("Текущая: " + activeLabel);
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
        titleTv.setTextColor(palette.getHubTitle());
        infoCol.addView(titleTv);

        TextView subTv = new TextView(context);
        subTv.setText(icons.size() + " адаптивных иконок в стиле TswanFine");
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        subTv.setTextColor(palette.getHubSubtitle());
        infoCol.addView(subTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
        headerCard.addView(infoCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 8, 0));

        final boolean isDefaultActive = activeIcon == LauncherIconController.LauncherIcon.DEFAULT_ICON;
        TextView defBtn = new TextView(context);
        defBtn.setText(isDefaultActive ? "✓ Стандарт" : "Стандарт");
        defBtn.setTypeface(AndroidUtilities.bold());
        defBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        defBtn.setTextColor(isDefaultActive ? palette.getOnAccent() : palette.getHubTitle());
        defBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable defBg = new GradientDrawable();
        defBg.setCornerRadius(dp(12));
        defBg.setColor(isDefaultActive ? palette.getAccent() : palette.getAccentChipTint());
        if (!isDefaultActive) {
            defBg.setStroke(dp(1), ColorUtils.setAlphaComponent(palette.getAccent(), 110));
        }
        defBtn.setBackground(defBg);
        defBtn.setOnClickListener(v -> selectLauncherIcon(context, LauncherIconController.LauncherIcon.DEFAULT_ICON));
        headerCard.addView(defBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        contentColumn.addView(headerCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        // 4-column symmetrical grid showcasing ALL TswanFine adaptive icons (9x4 = 36)
        final int cols = 4;
        for (int i = 0; i < icons.size(); i += cols) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                int idx = i + c;
                if (idx < icons.size()) {
                    LauncherIconController.LauncherIcon ic = icons.get(idx);
                    View tile = createAppIconGridTile(context, ic, ic == activeIcon);
                    row.addView(tile, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f,
                            c == 0 ? 0 : 3, 0, c == cols - 1 ? 0 : 3, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                            c == 0 ? 0 : 3, 0, c == cols - 1 ? 0 : 3, 0));
                }
            }
            contentColumn.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }
        contentColumn.addView(new View(context), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 6));
    }

    private View createAppIconGridTile(Context context, LauncherIconController.LauncherIcon icon, boolean selected) {
        LinearLayout tile = new LinearLayout(context);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setPadding(dp(4), dp(9), dp(4), dp(12));

        GradientDrawable tileBg = new GradientDrawable();
        tileBg.setCornerRadius(dp(15));
        tileBg.setColor(selected
                ? ColorUtils.blendARGB(palette.getHubCardBg(), palette.getAccent(), palette.getHubDark() ? 0.24f : 0.14f)
                : palette.getHubCardBg());
        tileBg.setStroke(dp(selected ? 1.8f : 1.0f), selected ? menuStrokeColor() : palette.getHubCardStroke());
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(15));
        tile.setBackground(new RippleDrawable(
                pressedRippleColor(palette.getHubDark() ? 52 : 34), tileBg, mask));

        FrameLayout imgWrap = new FrameLayout(context);
        View preview = createLauncherPreviewView(context, icon, 52, 13);
        imgWrap.addView(preview, LayoutHelper.createFrame(52, 52, Gravity.CENTER));

        if (selected) {
            TextView check = new TextView(context);
            check.setText("✓");
            check.setTypeface(AndroidUtilities.bold());
            check.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 9.5f);
            check.setTextColor(palette.getOnAccent());
            check.setGravity(Gravity.CENTER);
            GradientDrawable checkBg = new GradientDrawable();
            checkBg.setShape(GradientDrawable.OVAL);
            checkBg.setColor(palette.getAccent());
            checkBg.setStroke(dp(1.4f), palette.getHubCardBg());
            check.setBackground(checkBg);
            imgWrap.addView(check, LayoutHelper.createFrame(18, 18, Gravity.TOP | Gravity.END, 0, 0, 0, 0));
        }

        tile.addView(imgWrap, LayoutHelper.createLinear(56, 56, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 5));

        TextView label = new TextView(context);
        final String name = icon.displayLabel != null ? icon.displayLabel : getString(icon.title);
        label.setText(name);
        label.setTypeface(selected ? AndroidUtilities.bold() : null);
        label.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.2f);
        label.setTextColor(selected ? palette.getAccent() : palette.getHubTitle());
        label.setGravity(Gravity.CENTER);
        label.setIncludeFontPadding(false);
        label.setLineSpacing(dp(1.5f), 1f);
        label.setMaxLines(2);
        label.setEllipsize(TextUtils.TruncateAt.END);
        tile.addView(label, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 1, 0, 1));

        tile.setOnClickListener(v -> selectLauncherIcon(context, icon));
        return tile;
    }

    private View createLauncherPreviewView(Context context, LauncherIconController.LauncherIcon icon, int sizeDp, int radiusDp) {
        FrameLayout box = new FrameLayout(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(radiusDp));
        bg.setColor(0xFF0B0E14);
        box.setBackground(bg);
        box.setClipToOutline(true);

        ImageView preview = new ImageView(context);
        if (icon != null && icon.previewMipmap != 0) {
            preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
            preview.setImageResource(icon.previewMipmap);
            box.addView(preview, LayoutHelper.createFrame(sizeDp, sizeDp, Gravity.CENTER));
        } else if (icon != null && icon.background != 0) {
            preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
            preview.setImageResource(icon.background);
            box.addView(preview, LayoutHelper.createFrame(sizeDp, sizeDp, Gravity.CENTER));
            if (icon.foreground != 0) {
                ImageView fg = new ImageView(context);
                fg.setScaleType(ImageView.ScaleType.FIT_CENTER);
                fg.setImageResource(icon.foreground);
                final int zoomedDp = Math.round(sizeDp * 1.5f);
                box.addView(fg, LayoutHelper.createFrame(zoomedDp, zoomedDp, Gravity.CENTER));
            }
        }
        return box;
    }

    private void selectLauncherIcon(Context context, LauncherIconController.LauncherIcon icon) {
        if (icon == null) return;
        final int savedScroll = scrollView != null ? scrollView.getScrollY() : 0;
        if (!LauncherIconController.isEnabled(icon)) {
            LauncherIconController.setIcon(icon);
        }
        renderActiveTab();
        if (scrollView != null && savedScroll > 0) {
            scrollView.post(() -> scrollView.scrollTo(0, savedScroll));
        }
        try {
            Bulletin.make(this, new AppIconBulletinLayout(context, icon, getResourceProvider()), Bulletin.DURATION_SHORT).show();
        } catch (Throwable ignored) {
            final String name = icon.displayLabel != null ? icon.displayLabel : getString(icon.title);
            android.widget.Toast.makeText(context, "Иконка «" + name + "» применена", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private View createFontOptionCard(Context context, TswanFonts.FontOption opt, boolean selected, Runnable onClick) {
        LinearLayout card = createCard(context, selected);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(13), dp(11), dp(13), dp(11));

        android.graphics.Typeface titleTf = TswanFonts.getPreviewTypeface(opt.id, 600);
        android.graphics.Typeface bodyTf = TswanFonts.getPreviewTypeface(opt.id, 400);

        TextView glyphBadge = new TextView(context);
        glyphBadge.setText("Аа");
        glyphBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        if (titleTf != null) glyphBadge.setTypeface(titleTf);
        glyphBadge.setGravity(Gravity.CENTER);
        glyphBadge.setTextColor(selected ? palette.getOnAccent() : palette.getAccent());
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(12));
        badgeBg.setColor(selected ? palette.getAccent() : palette.getHubIconBg());
        if (!selected) {
            badgeBg.setStroke(dp(0.9f), ColorUtils.setAlphaComponent(palette.getAccent(), 64));
        }
        glyphBadge.setBackground(badgeBg);
        card.addView(glyphBadge, LayoutHelper.createLinear(42, 42, 0, 0, 12, 0));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText(opt.title);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        if (titleTf != null) titleTv.setTypeface(titleTf);
        titleTv.setTextColor(palette.getHubTitle());
        textCol.addView(titleTv);

        TextView sampleTv = new TextView(context);
        sampleTv.setText("Привет, TswanFine · 12:45 — " + opt.subtitle);
        sampleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        if (bodyTf != null) sampleTv.setTypeface(bodyTf);
        sampleTv.setTextColor(palette.getHubSubtitle());
        sampleTv.setMaxLines(1);
        sampleTv.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(sampleTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

        card.addView(textCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 8, 0));

        if (selected) {
            TextView pill = new TextView(context);
            pill.setText("Выбран");
            pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f);
            if (titleTf != null) pill.setTypeface(titleTf);
            pill.setTextColor(palette.getOnAccent());
            pill.setPadding(dp(9), dp(4), dp(9), dp(4));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setCornerRadius(dp(10));
            pillBg.setColor(palette.getAccent());
            pill.setBackground(pillBg);
            card.addView(pill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        }

        card.setOnClickListener(v -> onClick.run());
        return card;
    }

    private View createPinnedSaturationSliderCard(Context context) {
        LinearLayout card = createCard(context, false);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(13), dp(14), dp(13));

        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText("Насыщенность закреплённых чатов");
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleTv.setTextColor(palette.getHubTitle());
        headerRow.addView(titleTv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 8, 0));

        final TextView pctBadge = new TextView(context);
        pctBadge.setText(TswanAppearanceConfig.getPinnedIntensity() + "%");
        pctBadge.setTypeface(AndroidUtilities.bold());
        pctBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        pctBadge.setTextColor(palette.getOnAccent());
        pctBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable pctBg = new GradientDrawable();
        pctBg.setCornerRadius(dp(10));
        pctBg.setColor(palette.getAccent());
        pctBadge.setBackground(pctBg);
        headerRow.addView(pctBadge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        card.addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        final LinearLayout previewCard = new LinearLayout(context);
        previewCard.setOrientation(LinearLayout.HORIZONTAL);
        previewCard.setGravity(Gravity.CENTER_VERTICAL);
        previewCard.setPadding(dp(6), dp(9), dp(12), dp(9));

        final View stripe = new View(context);
        final GradientDrawable stripeDrawable = new GradientDrawable();
        stripeDrawable.setCornerRadius(dp(2));
        stripe.setBackground(stripeDrawable);
        previewCard.addView(stripe, LayoutHelper.createLinear(4, 30, 0, 0, 10, 0));

        View avatarDot = new View(context);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(ColorUtils.setAlphaComponent(palette.getAccent(), 210));
        avatarDot.setBackground(avatarBg);
        previewCard.addView(avatarDot, LayoutHelper.createLinear(32, 32, 0, 0, 10, 0));

        LinearLayout previewText = new LinearLayout(context);
        previewText.setOrientation(LinearLayout.VERTICAL);
        TextView pName = new TextView(context);
        pName.setText("Закреплённый чат");
        pName.setTypeface(AndroidUtilities.bold());
        pName.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        pName.setTextColor(palette.getChatTitleText());
        TextView pSub = new TextView(context);
        pSub.setText("Превью яркости заливки и обводки");
        pSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        pSub.setTextColor(palette.getChatMessageText());
        previewText.addView(pName);
        previewText.addView(pSub);
        previewCard.addView(previewText, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        final Runnable updateMiniPreview = () -> {
            TswanAppearanceConfig.Palette livePal = TswanAppearanceConfig.resolvePalette(getResourceProvider());
            float ratio = livePal.getPinnedRatio();
            boolean dark = Theme.isCurrentThemeDark();
            int pinAccent = livePal.getPinnedAccent();
            avatarBg.setColor(ColorUtils.setAlphaComponent(pinAccent, 210));
            int fillTop = dark
                    ? ColorUtils.blendARGB(livePal.getPinnedCardBg(), pinAccent, 0.03f + ratio * 0.19f)
                    : ColorUtils.blendARGB(livePal.getPinnedCardBg(), Color.WHITE, 0.20f - ratio * 0.10f);
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{fillTop, livePal.getPinnedCardBg()});
            bg.setCornerRadius(dp(14));
            bg.setStroke(dp(1.1f + ratio * 0.5f), livePal.getPinnedCardStroke());
            previewCard.setBackground(bg);
            stripeDrawable.setColor(livePal.getPinnedStripe());
            pctBadge.setText(TswanAppearanceConfig.getPinnedIntensity() + "%");
        };
        updateMiniPreview.run();
        card.addView(previewCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        SeekBar seekBar = new SeekBar(context);
        seekBar.setMax(100);
        seekBar.setProgress(TswanAppearanceConfig.getPinnedIntensity());
        ColorStateList accentList = ColorStateList.valueOf(palette.getAccent());
        seekBar.setThumbTintList(accentList);
        seekBar.setProgressTintList(accentList);
        seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(palette.getAccent(), 64)));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!fromUser) return;
                TswanAppearanceConfig.setPinnedIntensity(progress);
                TswanAppearanceConfig.notifyChanged();
                updateMiniPreview.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                if (getParentLayout() != null && getParentLayout().getView() != null) {
                    getParentLayout().getView().invalidate();
                }
            }
        });
        card.addView(seekBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 2));

        LinearLayout axisRow = new LinearLayout(context);
        axisRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView leftAxis = new TextView(context);
        leftAxis.setText("Спокойнее (0%)");
        leftAxis.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        leftAxis.setTextColor(palette.getHubSubtitle());
        TextView rightAxis = new TextView(context);
        rightAxis.setText("Сочнее (100%)");
        rightAxis.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        rightAxis.setTextColor(palette.getHubSubtitle());
        rightAxis.setGravity(Gravity.END);
        axisRow.addView(leftAxis, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        axisRow.addView(rightAxis, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        card.addView(axisRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return card;
    }

    private interface OnToggleListener {
        void onToggle(boolean checked);
    }

    private void addSwitchCard(Context context, int iconRes, String title, String subtitle, boolean initialValue, OnToggleListener listener) {
        LinearLayout card = createCard(context, false);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(13), dp(14), dp(13));

        FrameLayout iconBox = new FrameLayout(context);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(palette.getHubIconBg());
        ibg.setCornerRadius(dp(12));
        ibg.setStroke(dp(0.8f), ColorUtils.setAlphaComponent(palette.getAccent(), 60));
        iconBox.setBackground(ibg);

        ImageView iv = new ImageView(context);
        iv.setImageResource(iconRes);
        iv.setColorFilter(new PorterDuffColorFilter(palette.getAccent(), PorterDuff.Mode.SRC_IN));
        iconBox.addView(iv, LayoutHelper.createFrame(20, 20, Gravity.CENTER));
        card.addView(iconBox, LayoutHelper.createLinear(38, 38, 0, 0, 12, 0));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText(title);
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleTv.setTextColor(palette.getHubTitle());
        titleTv.setMaxLines(2);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(titleTv);

        TextView subTv = new TextView(context);
        subTv.setText(subtitle);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        subTv.setTextColor(palette.getHubSubtitle());
        subTv.setMaxLines(3);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(subTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

        card.addView(textCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 10, 0));

        final Switch sw = new Switch(context, getResourceProvider());
        sw.setChecked(initialValue, false);
        sw.setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked, Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite);
        sw.setClickable(false);
        card.addView(sw, LayoutHelper.createLinear(37, 20));

        final boolean[] state = {initialValue};
        card.setOnClickListener(v -> {
            state[0] = !state[0];
            sw.setChecked(state[0], true);
            listener.onToggle(state[0]);
        });

        contentColumn.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
    }

    private void addSectionHeader(Context context, String text) {
        TextView header = new TextView(context);
        header.setText(text);
        header.setTypeface(AndroidUtilities.bold());
        header.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        header.setLetterSpacing(0.06f);
        header.setTextColor(palette.getHubSubtitle());
        contentColumn.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 4, 4, 8));
    }

    private View createChip(Context context, int dotColor, String title, boolean selected, Runnable onClick) {
        LinearLayout chip = new LinearLayout(context);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(dp(9), dp(9), dp(9), dp(9));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(15));
        bg.setColor(selected
                ? ColorUtils.blendARGB(palette.getHubCardBg(), palette.getAccent(), palette.getHubDark() ? 0.16f : 0.12f)
                : palette.getHubCardBg());
        bg.setStroke(dp(selected ? 1.5f : 1f), selected ? menuStrokeColor() : palette.getHubCardStroke());
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(15));
        chip.setBackground(new RippleDrawable(
                pressedRippleColor(palette.getHubDark() ? 46 : 32), bg, mask));

        View dot = new View(context);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(dotColor);
        dotBg.setStroke(dp(0.8f), ColorUtils.setAlphaComponent(palette.getHubTitle(), 60));
        dot.setBackground(dotBg);
        chip.addView(dot, LayoutHelper.createLinear(13, 13, 0, 0, 7, 0));

        TextView tv = new TextView(context);
        tv.setText(title);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        tv.setTypeface(selected ? AndroidUtilities.bold() : null);
        tv.setTextColor(palette.getHubTitle());
        tv.setIncludeFontPadding(false);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        chip.addView(tv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        chip.setOnClickListener(v -> onClick.run());
        return chip;
    }

    private String resolveDialogName(long dialogId) {
        try {
            if (dialogId > 0) {
                TLRPC.User u = MessagesController.getInstance(currentAccount).getUser(dialogId);
                if (u != null) return UserObject.getUserName(u);
            } else if (dialogId < 0) {
                TLRPC.Chat c = MessagesController.getInstance(currentAccount).getChat(-dialogId);
                if (c != null && !TextUtils.isEmpty(c.title)) return c.title;
            }
        } catch (Throwable ignored) {
        }
        return DialogObject.isEncryptedDialog(dialogId) ? "Секретный чат" : ("Чат " + dialogId);
    }

    private void openChatMessage(long dialogId, int messageId) {
        if (dialogId == 0) return;
        Bundle args = new Bundle();
        if (dialogId > 0) {
            args.putLong("user_id", dialogId);
        } else {
            args.putLong("chat_id", -dialogId);
        }
        if (messageId > 0) {
            args.putInt("message_id", messageId);
        }
        if (MessagesController.getInstance(currentAccount).checkCanOpenChat(args, this)) {
            ChatActivity chat = new ChatActivity(args);
            chat.setCurrentAccount(currentAccount);
            presentFragment(chat);
        }
    }

    private void notifyEffectsHost() {
        TswanAppearanceConfig.notifyChanged();
        if (getParentActivity() instanceof org.telegram.ui.LaunchActivity) {
            ((org.telegram.ui.LaunchActivity) getParentActivity()).refreshTswanEffects();
        }
        if (getParentLayout() != null && getParentLayout().getView() != null) {
            getParentLayout().getView().invalidate();
        }
    }

    private void addWallpaperGallerySection(Context context) {
        LinearLayout card = createCard(context, false);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout headerText = new LinearLayout(context);
        headerText.setOrientation(LinearLayout.VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText(TswanWallpaperPresets.getCurrentPresetTitle());
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f);
        titleTv.setTextColor(palette.getHubTitle());
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        headerText.addView(titleTv);

        TextView subTv = new TextView(context);
        subTv.setText(TswanWallpaperPresets.getPresetsCount() + " неоновых дудл-обоев · живое превью");
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        subTv.setTextColor(palette.getHubSubtitle());
        subTv.setSingleLine(true);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        headerText.addView(subTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
        headerRow.addView(headerText, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 8, 0));

        TextView resetBtn = new TextView(context);
        resetBtn.setText("Сброс");
        resetBtn.setTypeface(AndroidUtilities.bold());
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        resetBtn.setTextColor(palette.getAccent());
        resetBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable resetBg = new GradientDrawable();
        resetBg.setCornerRadius(dp(12));
        resetBg.setColor(palette.getAccentChipTint());
        resetBtn.setBackground(resetBg);
        resetBtn.setOnClickListener(v -> TswanWallpaperPresets.resetToDefault(getParentActivity(), this::refreshPaletteAndRender));
        headerRow.addView(resetBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        card.addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        // Live mini-chat preview updating instantaneously as brightness/dim sliders move
        final int previewPresetIdx = Math.max(0, TswanWallpaperPresets.getCurrentPresetIndex());
        FrameLayout livePreviewBox = new FrameLayout(context);
        GradientDrawable lpBg = new GradientDrawable();
        lpBg.setCornerRadius(dp(16));
        lpBg.setColor(Color.BLACK);
        lpBg.setStroke(dp(1), palette.getHubCardStroke());
        livePreviewBox.setBackground(lpBg);
        livePreviewBox.setClipToOutline(true);

        final ImageView liveBgView = new ImageView(context);
        liveBgView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        livePreviewBox.addView(liveBgView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout sampleChatCol = new LinearLayout(context);
        sampleChatCol.setOrientation(LinearLayout.VERTICAL);
        sampleChatCol.setGravity(Gravity.CENTER_VERTICAL);
        sampleChatCol.setPadding(dp(12), dp(10), dp(12), dp(10));

        TextView inSample = new TextView(context);
        inSample.setText("Новые неоновые дудл-обои");
        inSample.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        inSample.setTextColor(0xFFF8FAFC);
        inSample.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable inSampleBg = new GradientDrawable();
        inSampleBg.setCornerRadius(dp(12));
        inSampleBg.setColor(0xCC161923);
        inSample.setBackground(inSampleBg);
        sampleChatCol.addView(inSample, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.START, 0, 0, 24, 6));

        TextView outSample = new TextView(context);
        outSample.setText("Читаемость 100% · 120 FPS ✓✓");
        outSample.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        outSample.setTypeface(AndroidUtilities.bold());
        outSample.setTextColor(palette.getOnAccent());
        outSample.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable outSampleBg = new GradientDrawable();
        outSampleBg.setCornerRadius(dp(12));
        outSampleBg.setColor(palette.getAccent());
        outSample.setBackground(outSampleBg);
        sampleChatCol.addView(outSample, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.END, 24, 0, 0, 0));
        livePreviewBox.addView(sampleChatCol, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        final Runnable updateLivePreview = () -> {
            android.graphics.Bitmap bmp = TswanWallpaperPresets.renderLivePreviewBitmap(
                    previewPresetIdx,
                    540,
                    240,
                    TswanAppearanceConfig.getWallpaperPatternBrightness(),
                    TswanAppearanceConfig.getWallpaperBgDim()
            );
            if (bmp != null && !bmp.isRecycled()) {
                liveBgView.setImageBitmap(bmp);
            }
        };
        updateLivePreview.run();
        card.addView(livePreviewBox, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 98, 0, 0, 0, 10));

        // Slider 1: Яркость узора
        card.addView(createWallpaperSliderRow(context, "Яркость узора",
                TswanAppearanceConfig.getWallpaperPatternBrightness(),
                val -> {
                    TswanAppearanceConfig.setWallpaperPatternBrightness(val);
                    updateLivePreview.run();
                },
                () -> TswanWallpaperPresets.applyCurrentSliderSettings(getParentActivity(), null)),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        // Slider 2: Затемнение фона
        card.addView(createWallpaperSliderRow(context, "Затемнение фона",
                TswanAppearanceConfig.getWallpaperBgDim(),
                val -> {
                    TswanAppearanceConfig.setWallpaperBgDim(val);
                    updateLivePreview.run();
                },
                () -> TswanWallpaperPresets.applyCurrentSliderSettings(getParentActivity(), null)),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        // Category filter chips
        final int[] cats = {
                TswanWallpaperPresets.CATEGORY_ALL,
                TswanWallpaperPresets.CATEGORY_CRIMSON,
                TswanWallpaperPresets.CATEGORY_CLASSIC,
                TswanWallpaperPresets.CATEGORY_EXTRA
        };
        final String[] catLabels = {
                "Все (" + TswanWallpaperPresets.getPresetsCount() + ")",
                "TswanFine",
                "Классика",
                "Ещё"
        };
        LinearLayout filterRow = new LinearLayout(context);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < cats.length; i++) {
            final int cat = cats[i];
            boolean sel = wallpaperCategoryFilter == cat;
            TextView chip = new TextView(context);
            chip.setText(catLabels[i]);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setEllipsize(TextUtils.TruncateAt.END);
            chip.setTypeface(AndroidUtilities.bold());
            chip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            chip.setPadding(dp(4), dp(7), dp(4), dp(7));
            GradientDrawable cbg = new GradientDrawable();
            cbg.setCornerRadius(dp(12));
            cbg.setColor(sel ? palette.getAccent() : palette.getHubBg());
            cbg.setStroke(dp(1), sel ? palette.getAccent() : palette.getHubCardStroke());
            chip.setBackground(cbg);
            chip.setTextColor(sel ? palette.getOnAccent() : palette.getHubTitle());
            chip.setOnClickListener(v -> {
                if (wallpaperCategoryFilter != cat) {
                    wallpaperCategoryFilter = cat;
                    refreshPaletteAndRender();
                }
            });
            filterRow.addView(chip, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f,
                    i == 0 ? 0 : 4, 0, i == cats.length - 1 ? 0 : 4, 0));
        }
        card.addView(filterRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        final TswanWallpaperPresets.Preset[] allPresets = TswanWallpaperPresets.getPresets();
        final String activeId = TswanAppearanceConfig.getChatWallpaperPresetId();
        ArrayList<Integer> matchedIndices = new ArrayList<>();
        for (int i = 0; i < allPresets.length; i++) {
            if (wallpaperCategoryFilter == TswanWallpaperPresets.CATEGORY_ALL || allPresets[i].category == wallpaperCategoryFilter) {
                matchedIndices.add(i);
            }
        }
        for (int i = 0; i < matchedIndices.size(); i += 3) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                int pos = i + c;
                if (pos < matchedIndices.size()) {
                    final int presetIdx = matchedIndices.get(pos);
                    final TswanWallpaperPresets.Preset p = allPresets[presetIdx];
                    boolean isSel = p.id.equals(activeId);
                    View tile = TswanWallpaperPresets.createPreviewTile(
                            getParentActivity(),
                            presetIdx,
                            p,
                            isSel,
                            palette,
                            () -> TswanWallpaperPresets.applyByIndex(getParentActivity(), presetIdx, this::refreshPaletteAndRender)
                    );
                    row.addView(tile, LayoutHelper.createLinear(0, 128, 1f,
                            c == 0 ? 0 : 3, 0, c == 2 ? 0 : 3, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                            c == 0 ? 0 : 3, 0, c == 2 ? 0 : 3, 0));
                }
            }
            card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                    0, 0, 0, (i + 3 < matchedIndices.size()) ? 6 : 0));
        }

        contentColumn.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));
    }

    private interface OnIntChangeListener {
        void onChanged(int value);
    }

    private View createWallpaperSliderRow(Context context, String label, int initialValue,
                                          OnIntChangeListener onLiveChange, Runnable onCommit) {
        LinearLayout wrap = new LinearLayout(context);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout hdr = new LinearLayout(context);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(context);
        title.setText(label);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        title.setTextColor(palette.getHubTitle());
        hdr.addView(title, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        final TextView badge = new TextView(context);
        badge.setText(initialValue + "%");
        badge.setTypeface(AndroidUtilities.bold());
        badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        badge.setTextColor(palette.getAccent());
        hdr.addView(badge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        wrap.addView(hdr, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 2, 0, 2, 2));

        SeekBar sb = new SeekBar(context);
        sb.setMax(100);
        sb.setProgress(Math.max(0, Math.min(100, initialValue)));
        ColorStateList accentList = ColorStateList.valueOf(palette.getAccent());
        sb.setThumbTintList(accentList);
        sb.setProgressTintList(accentList);
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(palette.getAccent(), 64)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                badge.setText(progress + "%");
                if (onLiveChange != null) onLiveChange.onChanged(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (onCommit != null) onCommit.run();
            }
        });
        wrap.addView(sb, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return wrap;
    }

    private View createFestiveParticlesPickerCard(Context context) {
        LinearLayout card = createCard(context, false);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        TextView titleTv = new TextView(context);
        titleTv.setText(getString(R.string.TswanEffectParticlesTitle));
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f);
        titleTv.setTextColor(palette.getHubTitle());
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(titleTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        final int currentStyle = TswanAppearanceConfig.getFestiveParticlesStyle();
        final String[] labels = {
                getString(R.string.TswanEffectParticlesOff),
                getString(R.string.TswanEffectParticlesStars),
                getString(R.string.TswanEffectParticlesPetals),
                getString(R.string.TswanEffectParticlesConfetti)
        };
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 4; i++) {
            final int styleIdx = i;
            boolean sel = currentStyle == styleIdx;
            TextView btn = new TextView(context);
            btn.setText(labels[i]);
            btn.setGravity(Gravity.CENTER);
            btn.setSingleLine(true);
            btn.setEllipsize(TextUtils.TruncateAt.END);
            btn.setTypeface(sel ? AndroidUtilities.bold() : null);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
            btn.setPadding(dp(4), dp(8), dp(4), dp(8));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(12));
            bg.setColor(sel ? palette.getAccent() : palette.getHubBg());
            bg.setStroke(dp(1), sel ? palette.getAccent() : palette.getHubCardStroke());
            btn.setBackground(bg);
            btn.setTextColor(sel ? palette.getOnAccent() : palette.getHubTitle());
            btn.setOnClickListener(v -> {
                if (TswanAppearanceConfig.getFestiveParticlesStyle() != styleIdx) {
                    TswanAppearanceConfig.setFestiveParticlesStyle(styleIdx);
                    notifyEffectsHost();
                    refreshPaletteAndRender();
                }
            });
            row.addView(btn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f,
                    i == 0 ? 0 : 4, 0, i == 3 ? 0 : 4, 0));
        }
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return card;
    }

    private View createEffectsIntensitySliderCard(Context context) {
        LinearLayout card = createCard(context, false);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText(getString(R.string.TswanEffectIntensityTitle));
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f);
        titleTv.setTextColor(palette.getHubTitle());
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        headerRow.addView(titleTv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        final TextView pctBadge = new TextView(context);
        pctBadge.setTypeface(AndroidUtilities.bold());
        pctBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        pctBadge.setTextColor(palette.getAccent());
        pctBadge.setText(TswanAppearanceConfig.getEffectsIntensity() + "%");
        headerRow.addView(pctBadge);
        card.addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

        SeekBar seekBar = new SeekBar(context);
        seekBar.setMax(90); // maps 0..90 -> 10..100
        seekBar.setProgress(Math.max(0, Math.min(90, TswanAppearanceConfig.getEffectsIntensity() - 10)));
        ColorStateList accentList = ColorStateList.valueOf(palette.getAccent());
        seekBar.setThumbTintList(accentList);
        seekBar.setProgressTintList(accentList);
        seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(palette.getAccent(), 64)));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!fromUser) return;
                int val = 10 + progress;
                TswanAppearanceConfig.setEffectsIntensity(val);
                pctBadge.setText(val + "%");
                notifyEffectsHost();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                notifyEffectsHost();
            }
        });
        card.addView(seekBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return card;
    }

    private void addGhostSettingsExpandableCard(Context context) {
        final FinegramPrivacyConfig cfg = FinegramPrivacyConfig.INSTANCE;
        final boolean masterOn = cfg.getGhostMode();
        int activeCount = 0;
        if (cfg.getGhostHideOnline()) activeCount++;
        if (cfg.getGhostHideReading()) activeCount++;
        if (cfg.getGhostHideTyping()) activeCount++;
        if (cfg.getGhostHideStoryViews()) activeCount++;
        if (cfg.getGhostOfflineAfterSend()) activeCount++;
        if (cfg.getGhostReadOnReply()) activeCount++;

        LinearLayout container = createCard(context, ghostSettingsExpanded);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(14), dp(12), dp(14), ghostSettingsExpanded ? dp(12) : dp(12));

        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout iconBox = new FrameLayout(context);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(palette.getHubIconBg());
        ibg.setCornerRadius(dp(12));
        ibg.setStroke(dp(0.8f), ColorUtils.setAlphaComponent(palette.getAccent(), 60));
        iconBox.setBackground(ibg);
        ImageView iv = new ImageView(context);
        iv.setImageResource(R.drawable.msg_settings);
        iv.setColorFilter(new PorterDuffColorFilter(palette.getAccent(), PorterDuff.Mode.SRC_IN));
        iconBox.addView(iv, LayoutHelper.createFrame(20, 20, Gravity.CENTER));
        headerRow.addView(iconBox, LayoutHelper.createLinear(38, 38, 0, 0, 12, 0));

        LinearLayout titleCol = new LinearLayout(context);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleTv = new TextView(context);
        titleTv.setText("Настройки режима призрака");
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        titleTv.setTextColor(palette.getHubTitle());
        titleCol.addView(titleTv);

        TextView subTv = new TextView(context);
        subTv.setText((masterOn ? "Активно правил: " : "Выбрано правил (призрак выкл): ") + activeCount + " из 6");
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        subTv.setTextColor(palette.getHubSubtitle());
        titleCol.addView(subTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
        headerRow.addView(titleCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 8, 0));

        TextView arrow = new TextView(context);
        arrow.setText(ghostSettingsExpanded ? "▲" : "▼");
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        arrow.setTextColor(palette.getAccent());
        headerRow.addView(arrow, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        headerRow.setOnClickListener(v -> {
            ghostSettingsExpanded = !ghostSettingsExpanded;
            refreshPaletteAndRender();
        });
        container.addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        if (ghostSettingsExpanded) {
            View divider = new View(context);
            divider.setBackgroundColor(ColorUtils.setAlphaComponent(palette.getHubCardStroke(), 150));
            container.addView(divider, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 1, 0, 10, 0, 6));

            addInlineGhostToggle(container, context,
                    "Не показывать «в сети»",
                    "Блокирует отправку онлайн-статуса на всех аккаунтах",
                    cfg.getGhostHideOnline(), masterOn, checked -> {
                        cfg.setGhostHideOnline(checked);
                        FGGhost.syncAllAccountsOnlineState();
                        refreshPaletteAndRender();
                    });

            addInlineGhostToggle(container, context,
                    "Не читать сообщения",
                    "Блокирует галочки прочтения, голосовые и кружки",
                    cfg.getGhostHideReading(), masterOn, checked -> {
                        cfg.setGhostHideReading(checked);
                        refreshPaletteAndRender();
                    });

            addInlineGhostToggle(container, context,
                    "Скрывать «печатает...» и запись",
                    "Скрывает набор текста, запись аудио/кружков и выбор стикеров",
                    cfg.getGhostHideTyping(), masterOn, checked -> {
                        cfg.setGhostHideTyping(checked);
                        refreshPaletteAndRender();
                    });

            addInlineGhostToggle(container, context,
                    "Не просматривать истории",
                    "Не отправляет отметки просмотра сторис",
                    cfg.getGhostHideStoryViews(), masterOn, checked -> {
                        cfg.setGhostHideStoryViews(checked);
                        refreshPaletteAndRender();
                    });

            addInlineGhostToggle(container, context,
                    "Уходить в офлайн после отправки",
                    "Сразу возвращает офлайн-статус после отправки сообщения",
                    cfg.getGhostOfflineAfterSend(), masterOn, checked -> {
                        cfg.setGhostOfflineAfterSend(checked);
                        refreshPaletteAndRender();
                    });

            addInlineGhostToggle(container, context,
                    "Помечать прочитанным при ответе",
                    "Авто-прочтение чата, когда вы сами отправили в него ответ",
                    cfg.getGhostReadOnReply(), masterOn, checked -> {
                        cfg.setGhostReadOnReply(checked);
                        refreshPaletteAndRender();
                    });

            LinearLayout excRow = new LinearLayout(context);
            excRow.setOrientation(LinearLayout.HORIZONTAL);
            excRow.setGravity(Gravity.CENTER_VERTICAL);
            excRow.setPadding(dp(4), dp(10), dp(4), dp(4));
            TextView excTitle = new TextView(context);
            excTitle.setText("Исключения по чатам");
            excTitle.setTypeface(AndroidUtilities.bold());
            excTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
            excTitle.setTextColor(palette.getAccent());
            excRow.addView(excTitle, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
            int excCount = FGGhostExceptions.count();
            TextView excVal = new TextView(context);
            excVal.setText(excCount == 0 ? "Нет →" : (excCount + " →"));
            excVal.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            excVal.setTextColor(palette.getHubSubtitle());
            excRow.addView(excVal);
            excRow.setOnClickListener(v -> {
                org.telegram.ui.PrivacyUsersActivity users = new org.telegram.ui.PrivacyUsersActivity(
                        org.telegram.ui.PrivacyUsersActivity.TYPE_PRIVACY, FGGhostExceptions.snapshot(), false, true);
                users.setDelegate((ids, added) -> {
                    FGGhostExceptions.replace(ids);
                    refreshPaletteAndRender();
                });
                presentFragment(users);
            });
            container.addView(excRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));
        }

        contentColumn.addView(container, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
    }

    private void addInlineGhostToggle(LinearLayout parent, Context context, String title, String subtitle,
                                      boolean initialValue, boolean masterOn, OnToggleListener listener) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(8), dp(2), dp(8));
        row.setAlpha(masterOn ? 1f : 0.70f);

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleTv = new TextView(context);
        titleTv.setText(title);
        titleTv.setTypeface(AndroidUtilities.bold());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.8f);
        titleTv.setTextColor(palette.getHubTitle());
        textCol.addView(titleTv);

        TextView subTv = new TextView(context);
        subTv.setText(subtitle);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        subTv.setTextColor(palette.getHubSubtitle());
        textCol.addView(subTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 1, 0, 0));

        row.addView(textCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 10, 0));

        final Switch sw = new Switch(context, getResourceProvider());
        sw.setChecked(initialValue, false);
        sw.setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked, Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite);
        sw.setClickable(false);
        row.addView(sw, LayoutHelper.createLinear(37, 20));

        final boolean[] state = {initialValue};
        row.setOnClickListener(v -> {
            state[0] = !state[0];
            sw.setChecked(state[0], true);
            listener.onToggle(state[0]);
        });
        parent.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private void addGarlandSettingsSection(Context context) {
        addSwitchCard(context, R.drawable.msg_premium_liststar, "Гирлянда в шапке",
                "Одинарная чистая нить или двойная с ветками, как раньше",
                TswanAppearanceConfig.getGarlandEnabled(), checked -> {
                    TswanAppearanceConfig.setGarlandEnabled(checked);
                    notifyEffectsHost();
                    refreshPaletteAndRender();
                });

        LinearLayout card = createCard(context, false);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        // 0. Режим гирлянды: Одинарная / Двойная (как раньше)
        TextView modeLabel = new TextView(context);
        modeLabel.setText("Режим гирлянды");
        modeLabel.setTypeface(AndroidUtilities.bold());
        modeLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        modeLabel.setTextColor(palette.getHubTitle());
        card.addView(modeLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 7));

        final boolean isDouble = TswanAppearanceConfig.getGarlandDoubleMode();
        final String[] modeLabels = {"Одинарная", "Двойная (как раньше)"};
        LinearLayout modeRow = new LinearLayout(context);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 2; i++) {
            final boolean targetDouble = (i == 1);
            boolean sel = (isDouble == targetDouble);
            TextView btn = new TextView(context);
            btn.setText(modeLabels[i]);
            btn.setGravity(Gravity.CENTER);
            btn.setMaxLines(2);
            btn.setTypeface(sel ? AndroidUtilities.bold() : null);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.8f);
            btn.setPadding(dp(6), dp(9), dp(6), dp(9));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(12));
            bg.setColor(sel ? palette.getAccent() : palette.getHubBg());
            bg.setStroke(dp(1), sel ? palette.getAccent() : palette.getHubCardStroke());
            btn.setBackground(bg);
            btn.setTextColor(sel ? palette.getOnAccent() : palette.getHubTitle());
            btn.setOnClickListener(v -> {
                TswanAppearanceConfig.setGarlandDoubleMode(targetDouble);
                notifyEffectsHost();
                refreshPaletteAndRender();
            });
            modeRow.addView(btn, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f,
                    i == 0 ? 0 : 4, 0, i == 1 ? 0 : 4, 0));
        }
        card.addView(modeRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        // 1. Палитра огней
        TextView palLabel = new TextView(context);
        palLabel.setText("Палитра огней");
        palLabel.setTypeface(AndroidUtilities.bold());
        palLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        palLabel.setTextColor(palette.getHubTitle());
        card.addView(palLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 7));

        final List<TswanAppearanceConfig.GarlandPaletteOption> gPalettes = TswanAppearanceConfig.GARLAND_PALETTES;
        final String curGPal = TswanAppearanceConfig.getGarlandPaletteId();
        for (int i = 0; i < gPalettes.size(); i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2; c++) {
                int idx = i + c;
                if (idx < gPalettes.size()) {
                    TswanAppearanceConfig.GarlandPaletteOption opt = gPalettes.get(idx);
                    boolean sel = opt.getId().equals(curGPal);
                    int dotColor = (opt.getColors().length > 0) ? opt.getColors()[0] : palette.getAccent();
                    View chip = createChip(context, dotColor, opt.getTitle(), sel, () -> {
                        TswanAppearanceConfig.setGarlandPaletteId(opt.getId());
                        notifyEffectsHost();
                        refreshPaletteAndRender();
                    });
                    row.addView(chip, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, 1, 1f,
                            c == 0 ? 0 : 4, 0, c == 1 ? 0 : 4, 0));
                }
            }
            card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));
        }

        // 2. Плотность лампочек
        TextView densLabel = new TextView(context);
        densLabel.setText("Плотность лампочек");
        densLabel.setTypeface(AndroidUtilities.bold());
        densLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        densLabel.setTextColor(palette.getHubTitle());
        card.addView(densLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 7));

        final String[] densLabels = {"Редкая", "Средняя", "Густая"};
        final int curDens = TswanAppearanceConfig.getGarlandDensity();
        LinearLayout densRow = new LinearLayout(context);
        densRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 3; i++) {
            final int val = i;
            boolean sel = curDens == val;
            TextView btn = new TextView(context);
            btn.setText(densLabels[i]);
            btn.setGravity(Gravity.CENTER);
            btn.setSingleLine(true);
            btn.setTypeface(sel ? AndroidUtilities.bold() : null);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.8f);
            btn.setPadding(dp(4), dp(8), dp(4), dp(8));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(12));
            bg.setColor(sel ? palette.getAccent() : palette.getHubBg());
            bg.setStroke(dp(1), sel ? palette.getAccent() : palette.getHubCardStroke());
            btn.setBackground(bg);
            btn.setTextColor(sel ? palette.getOnAccent() : palette.getHubTitle());
            btn.setOnClickListener(v -> {
                TswanAppearanceConfig.setGarlandDensity(val);
                notifyEffectsHost();
                refreshPaletteAndRender();
            });
            densRow.addView(btn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f,
                    i == 0 ? 0 : 4, 0, i == 2 ? 0 : 4, 0));
        }
        card.addView(densRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        // 3. Яркость свечения (20% - 100%, по умолчанию 65%)
        LinearLayout glowHdr = new LinearLayout(context);
        glowHdr.setOrientation(LinearLayout.HORIZONTAL);
        glowHdr.setGravity(Gravity.CENTER_VERTICAL);
        TextView glowTitle = new TextView(context);
        glowTitle.setText("Яркость свечения");
        glowTitle.setTypeface(AndroidUtilities.bold());
        glowTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        glowTitle.setTextColor(palette.getHubTitle());
        glowHdr.addView(glowTitle, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        final TextView glowPct = new TextView(context);
        glowPct.setTypeface(AndroidUtilities.bold());
        glowPct.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        glowPct.setTextColor(palette.getAccent());
        glowPct.setText(TswanAppearanceConfig.getGarlandGlowBrightness() + "%");
        glowHdr.addView(glowPct);
        card.addView(glowHdr, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 4));

        SeekBar glowSeek = new SeekBar(context);
        glowSeek.setMax(80); // maps 0..80 -> 20..100
        glowSeek.setProgress(Math.max(0, Math.min(80, TswanAppearanceConfig.getGarlandGlowBrightness() - 20)));
        ColorStateList accentList = ColorStateList.valueOf(palette.getAccent());
        glowSeek.setThumbTintList(accentList);
        glowSeek.setProgressTintList(accentList);
        glowSeek.setProgressBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(palette.getAccent(), 64)));
        glowSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!fromUser) return;
                int val = 20 + progress;
                TswanAppearanceConfig.setGarlandGlowBrightness(val);
                glowPct.setText(val + "%");
                notifyEffectsHost();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                notifyEffectsHost();
            }
        });
        card.addView(glowSeek, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        // 4. Анимация мерцания
        TextView animLabel = new TextView(context);
        animLabel.setText("Анимация мерцания");
        animLabel.setTypeface(AndroidUtilities.bold());
        animLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        animLabel.setTextColor(palette.getHubTitle());
        card.addView(animLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 7));

        final String[] animLabels = {"Выкл (статичная)", "Плавное дыхание", "Переливание"};
        final int curAnim = TswanAppearanceConfig.getGarlandAnimationMode();
        LinearLayout animRow = new LinearLayout(context);
        animRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 3; i++) {
            final int val = i;
            boolean sel = curAnim == val;
            TextView btn = new TextView(context);
            btn.setText(animLabels[i]);
            btn.setGravity(Gravity.CENTER);
            btn.setMaxLines(2);
            btn.setTypeface(sel ? AndroidUtilities.bold() : null);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.8f);
            btn.setPadding(dp(4), dp(8), dp(4), dp(8));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(12));
            bg.setColor(sel ? palette.getAccent() : palette.getHubBg());
            bg.setStroke(dp(1), sel ? palette.getAccent() : palette.getHubCardStroke());
            btn.setBackground(bg);
            btn.setTextColor(sel ? palette.getOnAccent() : palette.getHubTitle());
            btn.setOnClickListener(v -> {
                TswanAppearanceConfig.setGarlandAnimationMode(val);
                notifyEffectsHost();
                refreshPaletteAndRender();
            });
            animRow.addView(btn, LayoutHelper.createLinear(0, LayoutHelper.MATCH_PARENT, 1f,
                    i == 0 ? 0 : 4, 0, i == 2 ? 0 : 4, 0));
        }
        card.addView(animRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        contentColumn.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        addSwitchCard(context, R.drawable.msg_photo_blur, "Угловой декор (иней и ветки)",
                "Аккуратные веточки строго в углах экрана, не перекрывают меню и кнопки",
                TswanAppearanceConfig.getCornerDecorEnabled(), checked -> {
                    TswanAppearanceConfig.setCornerDecorEnabled(checked);
                    notifyEffectsHost();
                });
    }

    private void showMenuOptions(View button) {
        ItemOptions o = ItemOptions.makeOptions(this, button);
        o.add(R.drawable.msg_instant_link_solar, getString(R.string.FG_ExportSettings), () -> BackupHelper.INSTANCE.backupSettings(this));
        o.add(R.drawable.msg_photo_settings_solar, getString(R.string.FG_ImportSettings), () -> BackupHelper.INSTANCE.importSettings(this));
        o.show();
    }
}
