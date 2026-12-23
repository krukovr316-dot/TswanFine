package com.th3nekit.finegram.privacy;

import static org.telegram.messenger.LocaleController.getString;

import android.app.Activity;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.io.File;

import com.th3nekit.finegram.core.configs.FinegramPrivacyConfig;

public final class FGSecretMediaSaver implements NotificationCenter.NotificationCenterDelegate {

    private final int account;
    private final String fileName;
    private final MessageObject message;
    private final Activity activity;
    private final BaseFragment fragment;

    private FGSecretMediaSaver(int account, String fileName, MessageObject message, Activity activity, BaseFragment fragment) {
        this.account = account;
        this.fileName = fileName;
        this.message = message;
        this.activity = activity;
        this.fragment = fragment;
    }

    public static boolean canSave(MessageObject message) {
        return com.th3nekit.finegram.tswan.TswanViewOnceManager.canCaptureOrForward(message);
    }

    public static void save(BaseFragment fragment, Activity activity, MessageObject message) {
        com.th3nekit.finegram.tswan.TswanViewOnceManager.saveToDevice(fragment, activity, message);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (args.length == 0 || !fileName.equals(args[0])) {
            return;
        }
        NotificationCenter.getInstance(this.account).removeObserver(this, NotificationCenter.fileLoaded);
        NotificationCenter.getInstance(this.account).removeObserver(this, NotificationCenter.fileLoadFailed);
        if (id == NotificationCenter.fileLoaded) {
            File file = args.length > 1 && args[1] instanceof File ? (File) args[1] : FileLoader.getInstance(this.account).getPathToMessage(message.messageOwner);
            if (file != null && file.exists()) {
                saveFile(fragment, activity, message, file);
                return;
            }
        }
        showError(fragment);
    }

    private static void saveFile(BaseFragment fragment, Activity activity, MessageObject message, File file) {
        final boolean video = !message.isPhoto();
        MediaController.saveFile(file.toString(), activity, video ? 1 : 0, null, null, uri -> {
            if (fragment != null && fragment.getParentActivity() != null) {
                BulletinFactory.of(fragment).createDownloadBulletin(video ? BulletinFactory.FileType.VIDEO : BulletinFactory.FileType.PHOTO, fragment.getResourceProvider()).show();
            } else {
                android.widget.Toast.makeText(activity, getString(video ? R.string.VideoSavedHint : R.string.PhotoSavedHint), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static void showError(BaseFragment fragment) {
        if (fragment != null && fragment.getParentActivity() != null) {
            BulletinFactory.of(fragment).createErrorBulletin(getString(R.string.FG_SaveSelfDestructFailed)).show();
        }
    }

    public static void saveFromViewer(Activity activity, MessageObject message) {
        com.th3nekit.finegram.tswan.TswanViewOnceManager.saveToDevice(
                org.telegram.ui.LaunchActivity.getSafeLastFragment(),
                activity,
                message
        );
    }
}
