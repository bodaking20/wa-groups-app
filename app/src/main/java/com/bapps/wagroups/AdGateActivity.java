package com.bapps.wagroups;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

/**
 * Full-screen ad slot shown before a group is opened.
 *
 * With an AdMob account, put the interstitial unit id in ADMOB_INTERSTITIAL_ID
 * and load an interstitial here instead of the house card. Until then this is a
 * house placement: 3 second countdown, then the WhatsApp link opens.
 */
public class AdGateActivity extends AppCompatActivity {

    private int seconds = 3;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String url = "";
    private boolean opened = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ad_gate);
        url = getIntent().getStringExtra("url");

        final TextView countdown = findViewById(R.id.countdown);
        final MaterialButton skip = findViewById(R.id.btnSkip);
        skip.setEnabled(false);
        skip.setAlpha(0.5f);
        skip.setOnClickListener(v -> open());

        final Runnable[] tick = new Runnable[1];
        tick[0] = () -> {
            if (seconds > 0) {
                countdown.setText("هيتم فتح الجروب خلال " + seconds);
                seconds--;
                handler.postDelayed(tick[0], 1000);
            } else {
                open();
            }
        };
        handler.postDelayed(tick[0], 250);
        handler.postDelayed(() -> {
            skip.setEnabled(true);
            skip.animate().alpha(1f).setDuration(200).start();
            skip.setText("تخطي وافتح الجروب");
        }, 900);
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
        super.onBackPressed();
    }
}
