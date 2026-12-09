package com.bapps.wagroups.data;

import android.content.Context;

import com.bapps.wagroups.BuildConfig;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CatalogRepo {
    private static CatalogRepo instance;

    public static synchronized CatalogRepo get(Context c) {
        if (instance == null) instance = new CatalogRepo(c.getApplicationContext());
        return instance;
    }

    private final Context ctx;
    private final Prefs prefs;
    private final Catalog catalog = new Catalog();
    private final List<Runnable> listeners = new ArrayList<>();
    private boolean loaded = false;

    private CatalogRepo(Context c) { ctx = c; prefs = new Prefs(c); }

    public Catalog catalog() { return catalog; }
    public Prefs prefs() { return prefs; }
    public void addListener(Runnable r) { if (!listeners.contains(r)) listeners.add(r); }
    public void removeListener(Runnable r) { listeners.remove(r); }

    private void notifyListeners() {
        for (Runnable r : new ArrayList<>(listeners)) {
            try { r.run(); } catch (Exception ignored) { }
        }
    }

    public void loadLocal() {
        if (loaded) return;
        loaded = true;
        String json = prefs.cache();
        if (json == null) json = readAsset();
        if (json != null) parse(json, false);
        notifyListeners();
    }

    private String readAsset() {
        try (InputStream in = ctx.getAssets().open("catalog.json")) {
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            return sb.toString();
        } catch (Exception e) { return null; }
    }

    private boolean parse(String json, boolean remote) {
        try {
            JSONObject o = new JSONObject(json);
            long v = o.optLong("version", 0L);
            if (remote && v <= catalog.version && !catalog.groups.isEmpty()) return false;
            JSONArray arr = o.optJSONArray("groups");
            List<Group> parsed = new ArrayList<>();
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    Group g = Group.from(arr.getJSONObject(i));
                    if (g.code.length() > 10 && g.name.length() > 0) parsed.add(g);
                }
            }
            catalog.version = v;
            catalog.updated = o.optString("updated", "");
            catalog.groups.clear();
            catalog.groups.addAll(parsed);
            if (remote) { prefs.setCache(json); prefs.setLastSync(System.currentTimeMillis()); }
            return true;
        } catch (Exception e) { return false; }
    }

    public void refreshAsync() {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(BuildConfig.CATALOG_URL).openConnection();
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(15000);
                conn.setRequestProperty("User-Agent", "WAGroups/1.0");
                if (conn.getResponseCode() != 200) return;
                BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
                r.close();
                if (parse(sb.toString(), true)) notifyListeners();
            } catch (Exception ignored) {
            } finally { if (conn != null) conn.disconnect(); }
        }, "catalog-refresh").start();
    }
}
