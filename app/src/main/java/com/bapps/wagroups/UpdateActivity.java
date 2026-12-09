package com.bapps.wagroups;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bapps.wagroups.data.UpdateChecker;
import com.google.android.material.button.MaterialButton;

public class UpdateActivity extends AppCompatActivity {

    public static final String EXTRA_VERSION = "version";
    public static final String EXTRA_URL = "url";
    public static final String EXTRA_FORCED = "forced";

    private String url = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        url = getIntent().getStringExtra(EXTRA_URL);
        String version = getIntent().getStringExtra(EXTRA_VERSION);
        boolean forced = getIntent().getBooleanExtra(EXTRA_FORCED, false);

        TextView title = findViewById(R.id.title);
        TextView body = findViewById(R.id.body);
        MaterialButton later = findViewById(R.id.btnLater);

        title.setText(forced ? "التحديث مطلوب" : "فيه نسخة جديدة");
        body.setText(forced
                ? "النسخة اللي معاك (" + BuildConfig.VERSION_NAME + ") مبقتش مدعومة. نزّل النسخة " + version + " عشان تكمل."
                : "نزلت نسخة " + version + " وفيها تحسينات وجروبات أكتر. التحديث دقيقة واحدة.");

        if (forced) {
            later.setVisibility(View.GONE);
        } else {
            later.setOnClickListener(v -> finish());
        }

        ((MaterialButton) findViewById(R.id.btnUpdate)).setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) { }
            if (!forced) finish();
        });
    }

    @Override
    public void onBackPressed() {
        if (getIntent().getBooleanExtra(EXTRA_FORCED, false)) return;
        super.onBackPressed();
    }
}
