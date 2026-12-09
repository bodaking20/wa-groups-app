package com.bapps.wagroups;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

/**
 * One interstitial, preloaded once and kept warm.
 *
 * The SDK is initialized in Application.onCreate, the ad is requested right after that,
 * and it is re-requested every time it is shown or fails. The ad gate then either shows
 * a ready ad immediately or waits a few seconds for one that is still loading.
 *
 * Every step logs under the "AdGate" tag, so a device logcat answers "why no ad".
 */
public final class Ads {

    public interface Callback { void onAd(InterstitialAd ad); }

    private static final String TAG = "AdGate";

    private static InterstitialAd ad;
    private static boolean initStarted;
    private static boolean initDone;
    private static boolean loading;
    private static boolean failed;
    private static final Handler handler = new Handler(Looper.getMainLooper());

    private Ads() { }

    /** Safe to call more than once; only the first call reaches the SDK. */
    public static void init(Context ctx) {
        if (initStarted) return;
        initStarted = true;
        final Context app = ctx.getApplicationContext();
        Log.i(TAG, "MobileAds.initialize() from Application, unit=" + BuildConfig.ADMOB_INTERSTITIAL_ID);
        MobileAds.initialize(app, status -> {
            initDone = true;
            Log.i(TAG, "MobileAds initialized");
            load(app);
        });
    }

    /** Requests an interstitial if none is ready and none is in flight. */
    public static void load(Context ctx) {
        final Context app = ctx.getApplicationContext();
        if (ad != null || loading || !initDone) return;
        loading = true;
        failed = false;
        Log.i(TAG, "preloading interstitial for unit " + BuildConfig.ADMOB_INTERSTITIAL_ID);
        InterstitialAd.load(app, BuildConfig.ADMOB_INTERSTITIAL_ID,
                new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        ad = interstitialAd;
                        loading = false;
                        Log.i(TAG, "onAdLoaded (ad ready)");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        ad = null;
                        loading = false;
                        failed = true;
                        Log.w(TAG, "onAdFailedToLoad code=" + loadAdError.getCode()
                                + " (" + codeName(loadAdError.getCode()) + ")"
                                + " domain=" + loadAdError.getDomain()
                                + " message=" + loadAdError.getMessage());
                        // Try again later; the gate never blocks on a missing ad.
                        handler.postDelayed(() -> load(app), 30_000L);
                    }
                });
    }

    /**
     * Hands over a ready ad, or waits up to maxWaitMs for one that is still loading.
     * The callback runs once with an ad, or once with null when the wait ran out.
     */
    public static void withAd(Context ctx, long maxWaitMs, final Callback cb) {
        init(ctx);
        InterstitialAd ready = ad;
        if (ready != null) {
            ad = null;
            Log.i(TAG, "ad already ready -> showing now");
            cb.onAd(ready);
            return;
        }
        load(ctx);
        final long deadline = SystemClock.uptimeMillis() + maxWaitMs;
        final Runnable[] poll = new Runnable[1];
        poll[0] = () -> {
            InterstitialAd a = ad;
            if (a != null) {
                ad = null;
                handler.removeCallbacks(poll[0]);
                Log.i(TAG, "ad became ready while waiting -> showing now");
                cb.onAd(a);
                return;
            }
            if (failed) {
                handler.removeCallbacks(poll[0]);
                Log.w(TAG, "the request failed (see the code above) -> continuing without an ad");
                cb.onAd(null);
                return;
            }
            if (SystemClock.uptimeMillis() >= deadline) {
                handler.removeCallbacks(poll[0]);
                Log.w(TAG, "no ad within " + maxWaitMs + "ms -> continuing without an ad");
                cb.onAd(null);
                return;
            }
            handler.postDelayed(poll[0], 150L);
        };
        handler.postDelayed(poll[0], 150L);
    }

    /** Wires the "ad is gone" callbacks so the next gate has a warm ad again. */
    public static void attach(Context ctx, InterstitialAd a, Runnable afterAd) {
        final Context app = ctx.getApplicationContext();
        a.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdShowedFullScreenContent() {
                Log.i(TAG, "onAdShowedFullScreenContent");
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                Log.i(TAG, "onAdDismissedFullScreenContent");
                load(app);
                afterAd.run();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                Log.w(TAG, "onAdFailedToShowFullScreenContent code=" + adError.getCode()
                        + " (" + codeName(adError.getCode()) + ") -> continuing");
                load(app);
                afterAd.run();
            }
        });
    }

    /** AdMob error codes, spelled out so the log names the reason. */
    public static String codeName(int code) {
        switch (code) {
            case AdRequest.ERROR_CODE_INTERNAL_ERROR: return "INTERNAL_ERROR";
            case AdRequest.ERROR_CODE_INVALID_REQUEST: return "INVALID_REQUEST";
            case AdRequest.ERROR_CODE_NETWORK_ERROR: return "NETWORK_ERROR";
            case AdRequest.ERROR_CODE_NO_FILL: return "NO_FILL";
            default: return "UNKNOWN";
        }
    }
}
