/**
 * This is the source code of Finegram for Android.
 * It is licensed under GNU GPL v. 2 or later.
 *
 * Based on Cherrygram (Copyright github.com/arsLan4k1390, 2022-2026),
 * itself based on Telegram for Android (github.com/DrKLO/Telegram).
 */

package com.th3nekit.finegram.preferences;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;

import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.PrivacyUsersActivity;

import java.util.ArrayList;

import com.th3nekit.finegram.core.configs.FinegramChatsConfig;
import com.th3nekit.finegram.core.configs.FinegramPrivacyConfig;
import com.th3nekit.finegram.preferences.anonymity.GhostPreferencesEntry;
import com.th3nekit.finegram.preferences.anonymity.HiddenPeoplePreferencesEntry;
import com.th3nekit.finegram.preferences.anonymity.SavedMessagesPreferencesEntry;
import com.th3nekit.finegram.preferences.anonymity.UnlockPreferencesEntry;
import com.th3nekit.finegram.preferences.helpers.SettingsHelper;
import com.th3nekit.finegram.privacy.FGDeletedStore;
import com.th3nekit.finegram.privacy.FGGhost;
import com.th3nekit.finegram.privacy.FGGhostExceptions;
import com.th3nekit.finegram.privacy.FGShadowbanStore;
import com.th3nekit.finegram.tswan.TswanFineSettingsHubActivity;
import org.telegram.messenger.FlagSecureReason;
import org.telegram.ui.PhotoViewer;
import org.telegram.ui.SecretMediaViewer;

public class AnonymityPreferencesEntry extends BaseCGPreferencesEntry {

    private final int ghostMasterRow = 1;
    private final int ghostReadingRow = 2;
    private final int ghostStoriesRow = 3;
    private final int ghostTypingRow = 4;
    private final int ghostOnlineRow = 5;
    private final int ghostOfflineAfterSendRow = 6;
    private final int ghostExceptionsRow = 7;

    private final int saveDeletedRow = 8;
    private final int dimDeletedRow = 9;
    private final int keepEditsRow = 10;
    private final int savedDetailsRow = 11;

    private final int hiddenRow = 12;
    private final int unlockRow = 13;
    private final int bypassScreenshotsCopyRow = 14;
    private final int hideSponsoredRow = 15;
    private final int openDeletedViewerRow = 16;
    private final int stealthStoriesStandaloneRow = 17;

    @Override
    public void onResume() {
        super.onResume();
        updateRows(false);
    }

    @Override
    public String getTitle() {
        return getString(R.string.FG_Anonymity);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        final boolean ghostOn = FinegramPrivacyConfig.INSTANCE.getGhostMode();
        final boolean saveDeletedOn = FinegramPrivacyConfig.INSTANCE.getSaveDeleted();

        items.add(UItem.asShadow(null));
        items.add(SettingsHelper.asSwitchCG(ghostMasterRow, getString(R.string.FG_Ghost))
                .setChecked(ghostOn));
        items.add(UItem.asCheck(ghostReadingRow, getString(R.string.FG_Ghost_Reading))
                .setChecked(FinegramPrivacyConfig.INSTANCE.getGhostHideReading()).setEnabled(ghostOn));
        items.add(UItem.asCheck(ghostStoriesRow, getString(R.string.FG_Ghost_Stories))
                .setChecked(FinegramPrivacyConfig.INSTANCE.getGhostHideStoryViews()).setEnabled(ghostOn));
        items.add(UItem.asCheck(ghostTypingRow, getString(R.string.FG_Ghost_Typing))
                .setChecked(FinegramPrivacyConfig.INSTANCE.getGhostHideTyping()).setEnabled(ghostOn));
        items.add(UItem.asCheck(ghostOnlineRow, getString(R.string.FG_Ghost_Online))
                .setChecked(FinegramPrivacyConfig.INSTANCE.getGhostHideOnline()).setEnabled(ghostOn));
        items.add(UItem.asCheck(ghostOfflineAfterSendRow, getString(R.string.FG_Ghost_OfflineAfterSend))
                .setChecked(FinegramPrivacyConfig.INSTANCE.getGhostOfflineAfterSend()).setEnabled(ghostOn));
        items.add(UItem.asButton(ghostExceptionsRow, R.drawable.msg_contacts,
                getString(R.string.FG_Ghost_Exceptions), ghostExceptionsValue()));
        items.add(UItem.asShadow(getString(R.string.FG_Ghost_Desc)));

        items.add(SettingsHelper.asSwitchCG(stealthStoriesStandaloneRow,
                "Скрыть просмотр историй (без Premium)",
                "Локальный перехват просмотров без серверного Stealth Mode")
                .setChecked(FinegramPrivacyConfig.INSTANCE.getStealthStoryView()));

        items.add(UItem.asHeader(getString(R.string.FG_PrivacySectionHeader)));
        items.add(SettingsHelper.asSwitchCG(saveDeletedRow, getString(R.string.FG_Saved))
                .setChecked(saveDeletedOn));
        items.add(UItem.asCheck(dimDeletedRow, getString(R.string.FG_DimDeleted))
                .setChecked(FinegramPrivacyConfig.INSTANCE.getDimDeleted()).setEnabled(saveDeletedOn));
        items.add(SettingsHelper.asSwitchCG(keepEditsRow, getString(R.string.FG_KeepEdits),
                        getString(R.string.FG_KeepEdits_Desc))
                .setChecked(FinegramPrivacyConfig.INSTANCE.getKeepEdits()));
        items.add(UItem.asButton(savedDetailsRow, R.drawable.msg_message,
                getString(R.string.FG_Saved_Settings), savedValue()));
        items.add(UItem.asShadow(getString(R.string.FG_Saved_Desc)));

        items.add(UItem.asButton(openDeletedViewerRow, R.drawable.msg_delete,
                "Удалённые и правки", savedValue()));
        items.add(UItem.asButton(hiddenRow, R.drawable.msg_block,
                getString(R.string.FG_Shadowban), hiddenValue()));
        items.add(SettingsHelper.asSwitchCG(bypassScreenshotsCopyRow,
                "Обход запрета копирования и скриншотов",
                "Отключает FLAG_SECURE и ограничения noforwards в чатах и каналах")
                .setChecked(FinegramPrivacyConfig.INSTANCE.getPseudoForward()
                        && FinegramPrivacyConfig.INSTANCE.getAllowScreenshots()));
        items.add(SettingsHelper.asSwitchCG(hideSponsoredRow,
                getString(R.string.FG_HideSponsored),
                getString(R.string.FG_HideSponsored_Desc))
                .setChecked(FinegramChatsConfig.INSTANCE.getHideSponsoredMessages()));
        items.add(UItem.asButton(unlockRow, R.drawable.msg_premium_liststar,
                getString(R.string.FG_Unlock), unlockValue()));
        items.add(UItem.asShadow(getString(R.string.FG_Anonymity_Hint)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ghostMasterRow) {
            final boolean on = !FinegramPrivacyConfig.INSTANCE.getGhostMode();
            FGGhost.setEnabled(currentAccount, on);
            if (on && GhostPreferencesEntry.enabledCount() == 0) {
                FinegramPrivacyConfig.INSTANCE.setGhostHideOnline(true);
                FinegramPrivacyConfig.INSTANCE.setGhostHideTyping(true);
                FinegramPrivacyConfig.INSTANCE.setGhostHideReading(true);
                FinegramPrivacyConfig.INSTANCE.setGhostHideStoryViews(true);
            }
            updateRows(true);
        } else if (item.id == ghostReadingRow) {
            FinegramPrivacyConfig.INSTANCE.setGhostHideReading(!FinegramPrivacyConfig.INSTANCE.getGhostHideReading());
            updateRows(false);
        } else if (item.id == ghostStoriesRow) {
            FinegramPrivacyConfig.INSTANCE.setGhostHideStoryViews(!FinegramPrivacyConfig.INSTANCE.getGhostHideStoryViews());
            updateRows(false);
        } else if (item.id == ghostTypingRow) {
            FinegramPrivacyConfig.INSTANCE.setGhostHideTyping(!FinegramPrivacyConfig.INSTANCE.getGhostHideTyping());
            updateRows(false);
        } else if (item.id == ghostOnlineRow) {
            FinegramPrivacyConfig.INSTANCE.setGhostHideOnline(!FinegramPrivacyConfig.INSTANCE.getGhostHideOnline());
            updateRows(false);
        } else if (item.id == ghostOfflineAfterSendRow) {
            FinegramPrivacyConfig.INSTANCE.setGhostOfflineAfterSend(!FinegramPrivacyConfig.INSTANCE.getGhostOfflineAfterSend());
            updateRows(false);
        } else if (item.id == ghostExceptionsRow) {
            PrivacyUsersActivity users = new PrivacyUsersActivity(
                    PrivacyUsersActivity.TYPE_PRIVACY, FGGhostExceptions.snapshot(), false, true);
            users.setDelegate((ids, added) -> {
                FGGhostExceptions.replace(ids);
                updateRows(false);
            });
            presentFragment(users);
        } else if (item.id == saveDeletedRow) {
            FinegramPrivacyConfig.INSTANCE.setSaveDeleted(!FinegramPrivacyConfig.INSTANCE.getSaveDeleted());
            updateRows(true);
        } else if (item.id == dimDeletedRow) {
            if (!FinegramPrivacyConfig.INSTANCE.getSaveDeleted()) return;
            FinegramPrivacyConfig.INSTANCE.setDimDeleted(!FinegramPrivacyConfig.INSTANCE.getDimDeleted());
            updateRows(false);
        } else if (item.id == keepEditsRow) {
            FinegramPrivacyConfig.INSTANCE.setKeepEdits(!FinegramPrivacyConfig.INSTANCE.getKeepEdits());
            SettingsHelper.updateCheckState(view, FinegramPrivacyConfig.INSTANCE.getKeepEdits());
        } else if (item.id == savedDetailsRow) {
            final SavedMessagesPreferencesEntry fragment = new SavedMessagesPreferencesEntry();
            fragment.setCurrentAccount(currentAccount);
            presentFragment(fragment);
        } else if (item.id == openDeletedViewerRow) {
            presentFragment(new TswanFineSettingsHubActivity(TswanFineSettingsHubActivity.TAB_DELETED));
        } else if (item.id == stealthStoriesStandaloneRow) {
            FinegramPrivacyConfig.INSTANCE.setStealthStoryView(!FinegramPrivacyConfig.INSTANCE.getStealthStoryView());
            SettingsHelper.updateCheckState(view, FinegramPrivacyConfig.INSTANCE.getStealthStoryView());
        } else if (item.id == bypassScreenshotsCopyRow) {
            final boolean next = !(FinegramPrivacyConfig.INSTANCE.getPseudoForward()
                    && FinegramPrivacyConfig.INSTANCE.getAllowScreenshots());
            FinegramPrivacyConfig.INSTANCE.setPseudoForward(next);
            FinegramPrivacyConfig.INSTANCE.setAllowScreenshots(next);
            SettingsHelper.updateCheckState(view, next);
            FlagSecureReason.invalidateAll();
            PhotoViewer.invalidateSecureFlags();
            SecretMediaViewer.invalidateSecureFlags();
        } else if (item.id == hideSponsoredRow) {
            final boolean next = !FinegramChatsConfig.INSTANCE.getHideSponsoredMessages();
            FinegramChatsConfig.INSTANCE.setHideSponsoredMessages(next);
            SettingsHelper.updateCheckState(view, next);
        } else if (item.id == hiddenRow) {
            presentFragment(new HiddenPeoplePreferencesEntry());
        } else if (item.id == unlockRow) {
            presentFragment(new UnlockPreferencesEntry());
        }
    }

    private CharSequence ghostExceptionsValue() {
        final int count = FGGhostExceptions.count();
        return count == 0 ? getString(R.string.FG_Off) : String.valueOf(count);
    }

    private CharSequence savedValue() {
        if (!FinegramPrivacyConfig.INSTANCE.getSaveDeleted()) {
            return getString(R.string.FG_Off);
        }
        return String.valueOf(FGDeletedStore.count(currentAccount));
    }

    private CharSequence hiddenValue() {
        final int count = FGShadowbanStore.count();
        return count == 0 ? getString(R.string.FG_Off) : String.valueOf(count);
    }

    private CharSequence unlockValue() {
        int on = 0;
        if (FinegramPrivacyConfig.INSTANCE.getLocalPremium()) on++;
        if (FinegramPrivacyConfig.INSTANCE.getAllowScreenshots()) on++;
        if (FinegramPrivacyConfig.INSTANCE.getPseudoForward()) on++;
        return on == 0 ? getString(R.string.FG_Off) : on + "/3";
    }
}
