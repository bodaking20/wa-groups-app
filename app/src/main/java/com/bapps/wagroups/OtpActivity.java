package com.bapps.wagroups;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bapps.wagroups.data.CatalogRepo;
import com.bapps.wagroups.data.OtpClient;
import com.bapps.wagroups.ui.Ui;

public class OtpActivity extends AppCompatActivity {

    private final EditText[] boxes = new EditText[6];
    private String phone = "";
    private TextView error, helpNote, btnResend;
    private com.google.android.material.button.MaterialButton btnVerify;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        phone = getIntent().getStringExtra("phone");
        error = findViewById(R.id.error);
        helpNote = findViewById(R.id.helpNote);
        btnResend = findViewById(R.id.btnResend);
        btnVerify = findViewById(R.id.btnVerify);

        TextView sub = findViewById(R.id.otpSub);
        sub.setText("بعتنالك كود من 6 أرقام على " + pretty(phone));

        buildBoxes();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnVerify.setOnClickListener(v -> submit());
        btnResend.setOnClickListener(v -> sendCode());

        if (!OtpClient.configured()) {
            btnVerify.setText("متابعة من غير تحقق");
            helpNote.setVisibility(TextView.VISIBLE);
            helpNote.setText("التحقق التلقائي بالرسائل لسه مش متفعّل في النسخة دي.\nرقمك هيتسجل على حسابك، وباقي التطبيق شغال عادي. أول ما مزوّد الرسائل يتوصل، التحقق بيتفعّل من غير تحديث.");
        } else {
            sendCode();
        }
    }

    private void buildBoxes() {
        LinearLayout row = findViewById(R.id.boxes);
        row.removeAllViews();
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            EditText e = new EditText(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 58), 1f);
            lp.setMarginEnd(i < 5 ? Ui.dp(this, 8) : 0);
            e.setLayoutParams(lp);
            e.setBackgroundResource(R.drawable.bg_otp_box);
            e.setGravity(Gravity.CENTER);
            e.setInputType(InputType.TYPE_CLASS_NUMBER);
            e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1)});
            e.setTextSize(22f);
            e.setTextColor(getResources().getColor(R.color.ink));
            e.addTextChangedListener(new android.text.TextWatcher() {
                public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                public void onTextChanged(CharSequence s, int a, int b, int c) { }
                public void afterTextChanged(android.text.Editable s) {
                    if (s.length() == 1 && idx < 5) boxes[idx + 1].requestFocus();
                    if (s.length() == 1 && idx == 5) submit();
                }
            });
            boxes[i] = e;
            row.addView(e);
        }
        boxes[0].requestFocus();
    }

    private String code() {
        StringBuilder sb = new StringBuilder();
        for (EditText b : boxes) sb.append(b.getText().toString());
        return sb.toString();
    }

    private void sendCode() {
        error.setVisibility(TextView.GONE);
        if (!OtpClient.configured()) {
            btnVerify.setText("متابعة من غير تحقق");
            helpNote.setVisibility(TextView.VISIBLE);
            return;
        }
        btnResend.setEnabled(false);
        btnResend.setText("بيتبعت…");
        new Thread(() -> {
            OtpClient.Result r = OtpClient.request(phone);
            runOnUiThread(() -> {
                btnResend.setEnabled(true);
                btnResend.setText("إعادة إرسال الكود");
                if (!r.ok) {
                    error.setText(r.message);
                    error.setVisibility(TextView.VISIBLE);
                }
            });
        }).start();
    }

    private void submit() {
        error.setVisibility(TextView.GONE);
        final String entered = code();
        if (!OtpClient.configured()) {
            finishWithPhone(false);
            return;
        }
        if (entered.length() != 6) {
            error.setText("اكتب الأرقام الستة كلها");
            error.setVisibility(TextView.VISIBLE);
            return;
        }
        btnVerify.setEnabled(false);
        new Thread(() -> {
            OtpClient.Result r = OtpClient.verify(phone, entered);
            runOnUiThread(() -> {
                btnVerify.setEnabled(true);
                if (r.ok) finishWithPhone(true);
                else {
                    error.setText(r.message.isEmpty() ? "الكود غلط، جرّب تاني" : r.message);
                    error.setVisibility(TextView.VISIBLE);
                }
            });
        }).start();
    }

    private void finishWithPhone(boolean verified) {
        CatalogRepo repo = CatalogRepo.get(this);
        repo.prefs().setPhone(phone);
        repo.prefs().setVerified(verified);
        startActivity(new Intent(this, AddGroupActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private String pretty(String e164) {
        if (e164 == null) return "";
        String d = e164.replace("+20", "0");
        return d;
    }
}
