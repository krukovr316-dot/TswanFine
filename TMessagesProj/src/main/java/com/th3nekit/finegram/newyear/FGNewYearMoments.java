package com.th3nekit.finegram.newyear;

import android.app.Activity;
import android.view.View;

import java.util.regex.Pattern;

public final class FGNewYearMoments {

    private static final Pattern GREETING = Pattern.compile(
            "(?iu)(с\\s+(наступающим|новым\\s+годом|нг\\b|рождеством)|счастливого\\s+нового\\s+года|happy\\s+new\\s+year|merry\\s+christmas|з\\s+новим\\s+роком|🎆|🎇|🎄|🥂)");

    private FGNewYearMoments() {
    }

    public static boolean isGreeting(CharSequence text) {
        return text != null && text.length() <= 4096 && GREETING.matcher(text).find();
    }

    public static void onMessageSent(Activity activity, View from, CharSequence text) {
        if (activity != null && NewYear.greeting() && isGreeting(text)) {
            FGFireworksView.burst(activity, from);
        }
    }
}
