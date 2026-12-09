package com.bapps.wagroups;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bapps.wagroups.data.Catalog;
import com.bapps.wagroups.data.CatalogRepo;
import com.bapps.wagroups.data.Group;
import com.bapps.wagroups.ui.Ui;
import com.google.android.material.button.MaterialButton;

public class GroupActivity extends AppCompatActivity {

    private Group group;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group);

        String code = getIntent().getStringExtra("code");
        group = CatalogRepo.get(this).catalog().byCode(code);
        if (group == null) { finish(); return; }

        TextView name = findViewById(R.id.name);
        TextView letter = findViewById(R.id.letter);
        TextView catPill = findViewById(R.id.catPill);
        TextView desc = findViewById(R.id.desc);
        TextView statState = findViewById(R.id.statState);
        TextView statChecked = findViewById(R.id.statChecked);
        TextView statMembers = findViewById(R.id.statMembers);

        name.setText(group.name);
        letter.setText(group.letter());
        Ui.paintAvatarOnDark(this, findViewById(R.id.bigAvatar), group.cat);
        catPill.setText(Catalog.label(group.cat));
        statState.setText("شغال");
        statChecked.setText(Ui.ago(group.verified));
        statMembers.setText("دليل عام");
        desc.setText("جروب واتساب في قسم «" + Catalog.label(group.cat) + "». اللينك اتفحص "
                + Ui.ago(group.verified) + " واتأكد إنه لسه بيفتح جروب موجود، مش لينك ميت ولا مقفول.\n\n"
                + "اللينكات بتيجي من صفحات عامة ومن إضافة المستخدمين. مفيش أي أرقام أعضاء بتتسحب من جوه الجروبات.");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnShareTop).setOnClickListener(v -> share());
        ((MaterialButton) findViewById(R.id.btnShare)).setOnClickListener(v -> share());
        ((MaterialButton) findViewById(R.id.btnReport)).setOnClickListener(v -> report());
        ((MaterialButton) findViewById(R.id.btnJoin)).setOnClickListener(v -> {
            android.util.Log.i("AdGate", "join click -> AdGateActivity code=" + group.code);
            Intent i = new Intent(this, AdGateActivity.class);
            i.putExtra("url", group.url());
            startActivity(i);
        });
        Ui.animateIn(findViewById(R.id.btnJoin), 1);
    }

    private void share() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, group.name + "\n" + group.url() + "\n\nمن دليل جروبات واتساب");
        startActivity(Intent.createChooser(i, "مشاركة الجروب"));
    }

    private void report() {
        String text = "بلاغ عن جروب: " + group.name + " " + group.url();
        Intent i = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/" + BuildConfig.ADMIN_WHATSAPP + "?text=" + Uri.encode(text)));
        try { startActivity(i); } catch (Exception e) { }
    }
}
