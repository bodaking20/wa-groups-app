package com.bapps.wagroups;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bapps.wagroups.data.Catalog;
import com.bapps.wagroups.data.CatalogRepo;
import com.bapps.wagroups.data.Group;
import com.bapps.wagroups.ui.GroupAdapter;
import com.bapps.wagroups.ui.Ui;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private CatalogRepo repo;
    private Catalog catalog;
    private GroupAdapter adapter;
    private LinearLayout chips;
    private View empty;
    private TextView statTotal, statSync, avatarLetter;
    private String currentCat = "all";
    private String query = "";
    private final List<TextView> chipViews = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repo = CatalogRepo.get(this);
        catalog = repo.catalog();

        chips = findViewById(R.id.chips);
        empty = findViewById(R.id.empty);
        statTotal = findViewById(R.id.statTotal);
        statSync = findViewById(R.id.statSync);
        avatarLetter = findViewById(R.id.avatarLetter);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GroupAdapter(this::openGroup);
        list.setAdapter(adapter);

        EditText search = findViewById(R.id.search);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) {
                query = s.toString();
                render();
            }
        });

        findViewById(R.id.fab).setOnClickListener(v -> {
            if (repo.prefs().phone().isEmpty()) {
                startActivity(new Intent(this, PhoneActivity.class));
            } else {
                startActivity(new Intent(this, AddGroupActivity.class));
            }
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
        findViewById(R.id.btnProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        buildChips();
        repo.addListener(this::render);
        render();
        repo.refreshAsync();
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        repo.removeListener(this::render);
    }

    private void buildChips() {
        chips.removeAllViews();
        chipViews.clear();
        for (int i = 0; i < Catalog.KEYS.length; i++) {
            final String key = Catalog.KEYS[i];
            TextView t = new TextView(this);
            t.setText(Catalog.LABELS[i]);
            t.setTextSize(13f);
            t.setTypeface(getResources().getFont(R.font.tajawal_medium));
            t.setPadding(Ui.dp(this, 16), Ui.dp(this, 9), Ui.dp(this, 16), Ui.dp(this, 9));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(Ui.dp(this, 8));
            t.setLayoutParams(lp);
            t.setOnClickListener(v -> {
                currentCat = key;
                t.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80).withEndAction(() ->
                        t.animate().scaleX(1f).scaleY(1f).setDuration(120).start()).start();
                render();
            });
            chipViews.add(t);
            chips.addView(t);
        }
    }

    private void render() {
        if (catalog == null) return;
        List<Group> shown = catalog.filter(currentCat, query);
        adapter.submit(shown, true);
        empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        statTotal.setText(catalog.groups.size() + " جروب متأكد منه");
        long sync = repo.prefs().lastSync();
        statSync.setText(sync > 0 ? "آخر تحديث " + Ui.ago(sync / 1000L) : "بيتم التحديث…");
        String phone = repo.prefs().phone();
        avatarLetter.setText(phone.isEmpty() ? "؟" : phone.substring(Math.max(0, phone.length() - 2)));
        for (int i = 0; i < chipViews.size(); i++) {
            boolean sel = Catalog.KEYS[i].equals(currentCat);
            TextView t = chipViews.get(i);
            t.setBackgroundResource(sel ? R.drawable.bg_chip_sel : R.drawable.bg_chip_unsel);
            t.setTextColor(getResources().getColor(sel ? R.color.white : R.color.ink_soft));
        }
    }

    private void openGroup(Group g) {
        Intent i = new Intent(this, GroupActivity.class);
        i.putExtra("code", g.code);
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
