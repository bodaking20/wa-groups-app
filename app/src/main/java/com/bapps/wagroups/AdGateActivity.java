package com.bapps.wagroups;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bapps.wagroups.data.CatalogRepo;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.material.button.MaterialButton;

/**
 * Shows the preloaded AdMob interstitial before opening a group, then opens the link.
 *
 * Rules:
 *  - the SDK is initialized once in Application.onCreate and one ad is kept warm there
 *  - at most one ad per MIN_GAP_MS (60s) per device
 *  - a ready ad is shown immediately; if none is ready we wait at most MAX_WAIT_MS,
 *    then the group opens anyway (no ad = no delay for the user)
 *
 * The ad unit id lives in build.gradle (ADMOB_INTERSTITIAL_ID).
 */
public class AdGateActivity extends AppCompatActivity {

    private static final String TAG = "AdGate";
    private static final long MIN_GAP_MS = 60_000L;
    private static final long MAX_WAIT_MS = 4_000L;

    private String url = "";
    private boolean opened = false;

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

        Ads.init(this);
        Ads.load(this);

        CatalogRepo repo = CatalogRepo.get(this);
        long since = System.currentTimeMillis() - repo.prefs().lastAdShown();
        Log.i(TAG, "gate opened: url=" + url + " sinceLastAdMs=" + since);
        if (since < MIN_GAP_MS) {
            Log.i(TAG, "no ad: one was shown " + since + "ms ago (min gap " + MIN_GAP_MS + "ms)");
            open();
            return;
        }

        status.setText("بنحضّر حاجة صغيرة…");

        Ads.withAd(this, MAX_WAIT_MS, (InterstitialAd ad) -> {
            if (ad == null) {
                open();
                return;
            }
            Ads.attach(this, ad, this::open);
            try {
                ad.show(this);
            } catch (Exception e) {
                Log.w(TAG, "show() threw " + e + " -> continuing");
                open();
            }
        });
    }

    private void open() {
        if (opened) return;
        opened = true;
        Log.i(TAG, "opening group link " + url);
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
        open();
    }
}
