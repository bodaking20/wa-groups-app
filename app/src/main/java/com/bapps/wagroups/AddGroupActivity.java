package com.bapps.wagroups;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bapps.wagroups.data.Catalog;
import com.bapps.wagroups.data.CatalogRepo;
import com.bapps.wagroups.ui.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddGroupActivity extends AppCompatActivity {

    private static final Pattern LINK = Pattern.compile("chat\\.whatsapp\\.com/(?:invite/)?([A-Za-z0-9]{14,30})");

    private EditText link, name, note;
    private TextView error, linkState;
    private String cat = "clothes";
    private final List<TextView> chips = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_group);

        link = findViewById(R.id.link);
        name = findViewById(R.id.name);
        note = findViewById(R.id.note);
        error = findViewById(R.id.error);
        linkState = findViewById(R.id.linkState);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        buildChips();

        link.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable s) {
                String code = codeOf(s.toString());
                if (code == null) {
                    linkState.setText("");
                } else {
                    linkState.setText("لينك صحيح · الكود " + code.substring(0, 4) + "…");
                }
            }
        });

        findViewById(R.id.btnSubmit).setOnClickListener(v -> submit());
    }

    private void buildChips() {
        LinearLayout row = findViewById(R.id.cats);
        row.removeAllViews();
        String[] keys = {"clothes", "wholesale", "jobs", "education", "sports", "other"};
        for (String key : keys) {
            TextView t = new TextView(this);
            t.setText(Catalog.label(key));
            t.setTextSize(12f);
            t.setGravity(Gravity.CENTER);
            t.setPadding(Ui.dp(this, 12), Ui.dp(this, 9), Ui.dp(this, 12), Ui.dp(this, 9));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(Ui.dp(this, 6));
            t.setLayoutParams(lp);
            t.setOnClickListener(v -> { cat = key; paintChips(); });
            chips.add(t);
            row.addView(t);
        }
        paintChips();
    }

    private void paintChips() {
        String[] keys = {"clothes", "wholesale", "jobs", "education", "sports", "other"};
        for (int i = 0; i < chips.size(); i++) {
            boolean sel = keys[i].equals(cat);
            TextView t = chips.get(i);
            t.setBackgroundResource(sel ? R.drawable.bg_chip_sel : R.drawable.bg_chip_unsel);
            t.setTextColor(getResources().getColor(sel ? R.color.white : R.color.ink_soft));
        }
    }

    private String codeOf(String text) {
        if (text == null) return null;
        Matcher m = LINK.matcher(text.trim());
        if (m.find()) return m.group(1);
        String t = text.trim();
        if (t.matches("[A-Za-z0-9]{14,30}")) return t;
        return null;
    }

    private void submit() {
        error.setVisibility(TextView.GONE);
        String code = codeOf(link.getText().toString());
        if (code == null) {
            error.setText("حط لينك دعوة واتساب صح، شكله chat.whatsapp.com/…");
            error.setVisibility(TextView.VISIBLE);
            return;
        }
        if (CatalogRepo.get(this).catalog().byCode(code) != null) {
            error.setText("الجروب ده موجود في الدليل بالفعل");
            error.setVisibility(TextView.VISIBLE);
            return;
        }
        String groupName = name.getText().toString().trim();
        if (groupName.length() < 3) {
            error.setText("اكتب اسم الجروب زي ما هو في واتساب");
            error.setVisibility(TextView.VISIBLE);
            return;
        }

        String url = "https://chat.whatsapp.com/" + code;
        CatalogRepo repo = CatalogRepo.get(this);
        repo.prefs().addSubmission();
        try {
            JSONArray arr = new JSONArray(repo.prefs().mySubmissions());
            JSONObject o = new JSONObject();
            o.put("code", code);
            o.put("name", groupName);
            o.put("cat", cat);
            o.put("note", note.getText().toString());
            o.put("at", System.currentTimeMillis() / 1000L);
            arr.put(o);
            repo.prefs().setMySubmissions(arr.toString());
        } catch (Exception ignored) { }

        String body = "جروب جديد للدليل\n"
                + "الاسم: " + groupName + "\n"
                + "القسم: " + Catalog.label(cat) + "\n"
                + "اللينك: " + url + "\n"
                + (note.getText().toString().isEmpty() ? "" : "ملاحظة: " + note.getText() + "\n")
                + "رقمي: " + repo.prefs().phone();

        new AlertDialog.Builder(this)
                .setTitle("تم استلام الجروب")
                .setMessage("هنفحص اللينك قبل ما يظهر في الدليل. تحب تبعته للإدارة على واتساب عشان يتراجع أسرع؟")
                .setPositiveButton("ابعت على واتساب", (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://wa.me/" + BuildConfig.ADMIN_WHATSAPP + "?text=" + Uri.encode(body))));
                    } catch (Exception ignored) { }
                    finish();
                })
                .setNegativeButton("بعدين", (d, w) -> finish())
                .show();
    }
}
