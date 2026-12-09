package com.bapps.wagroups.data;

import org.json.JSONObject;

public class Group {
    public String code = "";
    public String name = "";
    public String cat = "other";
    public long verified = 0L;

    public static Group from(JSONObject o) {
        Group g = new Group();
        g.code = o.optString("code", "");
        g.name = o.optString("name", "");
        g.cat = o.optString("cat", "other");
        g.verified = o.optLong("verified", 0L);
        return g;
    }

    public String url() { return "https://chat.whatsapp.com/" + code; }

    public String letter() {
        String n = name == null ? "" : name.trim();
        for (int i = 0; i < n.length(); i++) {
            char c = n.charAt(i);
            if (Character.isLetterOrDigit(c)) return String.valueOf(Character.toUpperCase(c));
        }
        return "؟";
    }
}
