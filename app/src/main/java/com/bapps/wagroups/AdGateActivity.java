package com.bapps.wagroups;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bapps.wagroups.data.CatalogRepo;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.material.button.MaterialButton;

/**
 * Shows an AdMob interstitial before opening a group, then opens the link.
 *
 * Rules:
 *  - at most one ad per MIN_GAP_MS (60s) per device
 *  - waits at most LOAD_TIMEOUT_MS for an ad; if none loads, the group opens anyway
 *  - if the ad fails to show, the group opens anyway
 *
 * The ad unit id lives in build.gradle (ADMOB_INTERSTITIAL_ID). Right now it holds
 * Google's official test id, so the SDK serves test ads and no revenue is involved.
 */
public class AdGateActivity extends AppCompatActivity {

    private static final long MIN_GAP_MS = 60_000L;
    private static final long LOAD_TIMEOUT_MS = 1600L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private String url = "";
    private boolean opened = false;
    private boolean adShowing = false;
    private InterstitialAd ad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ad_gate);

        url = getIntent().getStringExtra("url");
        final TextView status = findViewById(R.id.countdown);
        final MaterialButton skip = findViewById(R.id.btnSkip);

        skip.setText("تخطي وافتح الجروب");
        skip.setEnabled(true);
        skip.setAlpha(1f);
        skip.setOnClickListener(v -> open());

        CatalogRepo repo = CatalogRepo.get(this);
        long since = System.currentTimeMillis() - repo.prefs().lastAdShown();
        if (since < MIN_GAP_MS) {
            open();
            return;
        }

        status.setText("بنحضّر حاجة صغيرة…");

        // Safety net: never let the ad hold the user hostage.
        handler.postDelayed(this::openIfNoAd, LOAD_TIMEOUT_MS);

        MobileAds.initialize(this, initializationStatus -> loadInterstitial());
    }

    private void loadInterstitial() {
        if (opened) return;
        InterstitialAd.load(this, BuildConfig.ADMOB_INTERSTITIAL_ID,
                new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        ad = interstitialAd;
                        if (opened) return;
                        showInterstitial();
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        ad = null;
                        openIfNoAd();
                    }
                });
    }

    private void showInterstitial() {
        if (ad == null || opened) {
            openIfNoAd();
            return;
        }
        handler.removeCallbacksAndMessages(null);
        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdShowedFullScreenContent() {
                adShowing = true;
                CatalogRepo.get(AdGateActivity.this).prefs().setLastAdShown(System.currentTimeMillis());
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                open();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                open();
            }
        });
        ad.show(this);
    }

    private void openIfNoAd() {
        if (!adShowing) open();
    }

    private void open() {
        if (opened) return;
        opened = true;
        handler.removeCallbacksAndMessages(null);
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) { }
        }
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public void onBackPressed() {
        handler.removeCallbacksAndMessages(null);
        open();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
