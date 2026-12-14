package com.pocketarcade.minigames;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.appopen.AppOpenAd;

/**
 * App Open ads: shown when the app comes back from the background, and once right after
 * a cold start if the ad loads within a few seconds.
 *
 * Debug builds use Google's test ad unit, release builds use your real one.
 * Loading starts only after the web layer reports that consent was handled and the
 * Mobile Ads SDK was initialised (see AdsEnvPlugin.appOpenReady).
 */
public class PocketArcadeApp extends Application
        implements Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {

    static final String APP_OPEN_LIVE = "ca-app-pub-5402259589427112/4727100414";
    static final String APP_OPEN_TEST = "ca-app-pub-3940256099942544/9257395921"; // Google sample ID

    private static final long AD_MAX_AGE_MS = 4L * 60 * 60 * 1000; // an App Open ad expires after 4 hours
    private static final long COLD_START_WINDOW_MS = 8000;         // show on launch only if loaded this fast
    private static final long MIN_GAP_MS = 30000;                  // never twice within 30 seconds

    private final Handler main = new Handler(Looper.getMainLooper());
    private final long processStart = SystemClock.elapsedRealtime();

    private AppOpenAd appOpenAd;
    private long loadedAt;
    private long lastShownAt = -1;
    private boolean enabled, loading, showing, backgrounded, coldStartHandled;
    private Activity resumed;

    static boolean isDebuggable(Context c) {
        return (c.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(this);
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
    }

    /** Called (from any thread) once consent is handled and MobileAds is initialised. */
    void enableAppOpen() {
        main.post(() -> {
            enabled = true;
            loadIfNeeded();
        });
    }

    private boolean isFresh() {
        return appOpenAd != null && (SystemClock.elapsedRealtime() - loadedAt) < AD_MAX_AGE_MS;
    }

    private void loadIfNeeded() {
        if (!enabled || loading || isFresh()) return;
        loading = true;
        String unit = isDebuggable(this) ? APP_OPEN_TEST : APP_OPEN_LIVE;
        AppOpenAd.load(this, unit, new AdRequest.Builder().build(), new AppOpenAd.AppOpenAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull AppOpenAd ad) {
                appOpenAd = ad;
                loadedAt = SystemClock.elapsedRealtime();
                loading = false;
                if (!coldStartHandled) {
                    coldStartHandled = true;
                    if (SystemClock.elapsedRealtime() - processStart < COLD_START_WINDOW_MS) {
                        showIfPossible(resumed);
                    }
                }
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError error) {
                loading = false;
                coldStartHandled = true;
            }
        });
    }

    private static boolean isAdActivity(Activity a) {
        return a != null && a.getClass().getName().startsWith("com.google.android.gms.ads");
    }

    private void showIfPossible(Activity activity) {
        if (showing || activity == null || isAdActivity(activity) || !isFresh()) return;
        if (lastShownAt >= 0 && SystemClock.elapsedRealtime() - lastShownAt < MIN_GAP_MS) return;
        final AppOpenAd ad = appOpenAd;
        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdShowedFullScreenContent() {
                showing = true;
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                showing = false;
                appOpenAd = null;
                lastShownAt = SystemClock.elapsedRealtime();
                loadIfNeeded();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError error) {
                showing = false;
                appOpenAd = null;
                loadIfNeeded();
            }
        });
        showing = true;
        ad.show(activity);
    }

    // ---- process lifecycle: app moved to background / foreground
    @Override
    public void onStart(@NonNull LifecycleOwner owner) {
        loadIfNeeded();
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {
        backgrounded = true;
    }

    // ---- activity lifecycle: show when the app screen is back in front
    @Override
    public void onActivityResumed(@NonNull Activity activity) {
        resumed = activity;
        if (backgrounded && !isAdActivity(activity)) {
            backgrounded = false;
            showIfPossible(activity);
        }
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        if (resumed == activity) resumed = null;
    }

    @Override public void onActivityCreated(@NonNull Activity a, Bundle b) {}
    @Override public void onActivityStarted(@NonNull Activity a) {}
    @Override public void onActivityStopped(@NonNull Activity a) {}
    @Override public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) {}
    @Override public void onActivityDestroyed(@NonNull Activity a) {}
}
