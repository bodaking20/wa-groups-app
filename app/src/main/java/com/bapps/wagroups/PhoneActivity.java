package com.bapps.wagroups;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bapps.wagroups.data.CatalogRepo;
import com.bapps.wagroups.data.OtpClient;

public class PhoneActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phone);

        EditText phone = findViewById(R.id.phone);
        TextView error = findViewById(R.id.error);

        findViewById(R.id.btnSend).setOnClickListener(v -> {
            String e164 = validNumber(phone, error);
            if (e164 == null) {
                shake(phone);
                return;
            }
            Intent i = new Intent(this, OtpActivity.class);
            i.putExtra("phone", e164);
            startActivity(i);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });

        // While no SMS provider is connected there is nothing to verify, so offer a
        // one-tap route to the add-group form: the number is saved, the account is
        // marked unverified, and the user never lands back on a login screen.
        TextView skipCode = findViewById(R.id.btnSkipCode);
        if (!OtpClient.configured()) {
            skipCode.setVisibility(TextView.VISIBLE);
            skipCode.setOnClickListener(v -> {
                String e164 = validNumber(phone, error);
                if (e164 == null) {
                    shake(phone);
                    return;
                }
                CatalogRepo repo = CatalogRepo.get(this);
                repo.prefs().setPhone(e164);
                repo.prefs().setVerified(false);
                startActivity(new Intent(this, AddGroupActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            });
        }

        findViewById(R.id.btnLater).setOnClickListener(v -> finish());
    }

    /** Returns the E.164 number, or shows the inline error and returns null. */
    private String validNumber(EditText phone, TextView error) {
        String raw = phone.getText().toString().replaceAll("[^0-9]", "");
        String e164 = normalize(raw);
        if (e164 == null) {
            error.setText("رقم الموبايل لازم يبقى 11 رقم ويبدأ بـ 010 أو 011 أو 012 أو 015");
            error.setVisibility(TextView.VISIBLE);
            return null;
        }
        error.setVisibility(TextView.GONE);
        return e164;
    }

    private void shake(android.view.View v) {
        v.animate().translationX(8).setDuration(50).withEndAction(() ->
                v.animate().translationX(-8).setDuration(50).withEndAction(() ->
                        v.animate().translationX(0).setDuration(50).start()).start()).start();
    }

    /** Accepts 01012345678, 1012345678 or 201012345678 and returns +201012345678. */
    public static String normalize(String digits) {
        String d = digits;
        if (d.startsWith("0020")) d = d.substring(4);
        else if (d.startsWith("20") && d.length() >= 12) d = d.substring(2);
        if (d.startsWith("0")) d = d.substring(1);
        if (d.length() != 10) return null;
        if (!(d.startsWith("10") || d.startsWith("11") || d.startsWith("12") || d.startsWith("15"))) return null;
        return "+20" + d;
    }
}
