package com.bapps.wagroups.data;

import com.bapps.wagroups.BuildConfig;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Phone verification client.
 *
 * The whole SMS provider sits behind one URL: set OTP_BASE_URL in build.gradle to a
 * small service exposing POST /otp/request {phone} and POST /otp/verify {phone, code}.
 * The service owns the SMS gateway (Twilio, Unifonic, SMSMisr...), so swapping the
 * provider never touches the app. While OTP_BASE_URL is empty the app records the
 * phone number and marks the account unverified instead of pretending to verify it.
 */
public class OtpClient {

    public static class Result {
        public boolean ok;
        public boolean unavailable;
        public String message = "";
    }

    public static boolean configured() {
        String base = BuildConfig.OTP_BASE_URL;
        return base != null && base.startsWith("http");
    }

    public static Result request(String phone) {
        return post("/otp/request", phone, null);
    }

    public static Result verify(String phone, String code) {
        return post("/otp/verify", phone, code);
    }

    private static Result post(String path, String phone, String code) {
        Result r = new Result();
        if (!configured()) {
            r.unavailable = true;
            r.message = "خدمة الرسائل مش متصلة";
            return r;
        }
        HttpURLConnection conn = null;
        try {
            JSONObject body = new JSONObject();
            body.put("phone", phone);
            if (code != null) body.put("code", code);
            conn = (HttpURLConnection) new URL(BuildConfig.OTP_BASE_URL + path).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(15000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            int status = conn.getResponseCode();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(
                    status >= 400 ? conn.getErrorStream() : conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            if (status >= 200 && status < 300) {
                JSONObject o = new JSONObject(sb.toString());
                r.ok = o.optBoolean("ok", true);
                r.message = o.optString("message", "");
            } else if (status == 404 || status == 405) {
                r.unavailable = true;
                r.message = "خدمة الرسائل مش متصلة";
            } else {
                r.message = "مقدرناش نتحقق دلوقتي، جرّب تاني";
            }
        } catch (Exception e) {
            r.unavailable = true;
            r.message = "مفيش اتصال بالإنترنت";
        } finally {
            if (conn != null) conn.disconnect();
        }
        return r;
    }
}
