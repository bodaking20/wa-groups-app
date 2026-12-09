package com.bapps.wagroups.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.bapps.wagroups.BuildConfig;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Reads the app-config document straight from Firestore over REST (no Firebase SDK).
 * Fails open: any network or parse problem simply reports "no update".
 */
public class UpdateChecker {

    public static class Info {
        public int versionCode;
        public int minVersionCode;
        public String versionName = "";
        public String updateUrl = "";
    }

    public interface Callback { void onResult(Info info); }

    public static void check(Context ctx, Callback cb) {
        final Context app = ctx.getApplicationContext();
        new Thread(() -> {
            Info info = null;
            HttpURLConnection conn = null;
            try {
                String url = BuildConfig.UPDATE_DOC_URL + "?key=" + BuildConfig.FIREBASE_API_KEY;
                conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("User-Agent", "WAGroups/1.0");
                if (conn.getResponseCode() == 200) {
                    BufferedReader r = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line);
                    r.close();
                    JSONObject fields = new JSONObject(sb.toString()).optJSONObject("fields");
                    if (fields != null) {
                        Info i = new Info();
                        i.versionCode = intOf(fields, "versionCode");
                        i.minVersionCode = intOf(fields, "minVersionCode");
                        i.versionName = strOf(fields, "versionName");
                        i.updateUrl = strOf(fields, "updateUrl");
                        if (i.versionCode > 0) info = i;
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
            final Info result = info;
            new Handler(Looper.getMainLooper()).post(() -> cb.onResult(result));
        }, "update-check").start();
    }

    private static int intOf(JSONObject fields, String key) {
        JSONObject o = fields.optJSONObject(key);
        if (o == null) return 0;
        String v = o.optString("integerValue", "0");
        try { return Integer.parseInt(v); } catch (Exception e) { return 0; }
    }

    private static String strOf(JSONObject fields, String key) {
        JSONObject o = fields.optJSONObject(key);
        return o == null ? "" : o.optString("stringValue", "");
    }
}
