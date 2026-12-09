package com.bapps.wagroups;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bapps.wagroups.data.CatalogRepo;
import com.bapps.wagroups.ui.Ui;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        CatalogRepo repo = CatalogRepo.get(this);
        String phone = repo.prefs().phone();

        TextView phoneView = findViewById(R.id.phone);
        TextView state = findViewById(R.id.state);
        TextView letter = findViewById(R.id.letter);
        TextView subCount = findViewById(R.id.subCount);
        TextView syncState = findViewById(R.id.syncState);

        if (phone.isEmpty()) {
            phoneView.setText("مفيش حساب");
            state.setText("سجّل رقمك عشان تضيف جروبات");
            letter.setText("؟");
        } else {
            phoneView.setText(phone.replace("+20", "0"));
            state.setText(repo.prefs().verified() ? "رقم موثّق" : "رقم غير موثّق");
            letter.setText(phone.substring(phone.length() - 2));
        }
        Ui.paintAvatarOnDark(this, findViewById(R.id.bigAvatar), "jobs");

        subCount.setText(String.valueOf(repo.prefs().submissions()));
        long sync = repo.prefs().lastSync();
        syncState.setText(sync > 0 ? Ui.ago(sync / 1000L) : "لسه");

        findViewById(R.id.rowSubmissions).setOnClickListener(v -> {
            if (phone.isEmpty()) {
                startActivity(new Intent(this, PhoneActivity.class));
            } else {
                startActivity(new Intent(this, AddGroupActivity.class));
            }
        });

        findViewById(R.id.rowRefresh).setOnClickListener(v -> {
            syncState.setText("بيحدّث…");
            repo.refreshAsync();
            v.postDelayed(() -> {
                long s = repo.prefs().lastSync();
                syncState.setText(s > 0 ? Ui.ago(s / 1000L) : "لسه");
            }, 2500);
        });

        findViewById(R.id.rowPrivacy).setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("سياسة الخصوصية")
                    .setMessage("بنسجل رقم موبايلك لما تسجّل، وبس عشان نتأكد إنك شخص حقيقي ونمنع الحسابات الوهمية.\n\n"
                            + "الرقم مش بيظهر لأي مستخدم تاني، ومش بيتبعت لأي طرف ثالث، ومش بنستخدمه في رسائل دعائية.\n\n"
                            + "الجروبات اللي بتضيفها بتتراجع قبل النشر. مفيش أي بيانات عن أعضاء الجروبات بتتجمع.\n\n"
                            + "لو عايز تحذف حسابك، كلّمنا على واتساب وهنحذف رقمك.")
                    .setPositiveButton("تمام", null)
                    .show();
        });

        findViewById(R.id.rowContact).setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/" + BuildConfig.ADMIN_WHATSAPP)));
            } catch (Exception ignored) { }
        });
    }
}
