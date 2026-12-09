package com.bapps.wagroups.data;

import java.util.ArrayList;
import java.util.List;

public class Catalog {
    public static final String[] KEYS = {"all", "clothes", "wholesale", "jobs", "education", "sports", "other"};
    public static final String[] LABELS = {"الكل", "ملابس وأزياء", "جملة وبراندات", "وظائف وشغل", "تعليم وكورسات", "رياضة", "أقسام تانية"};

    public long version = 0;
    public String updated = "";
    public final List<Group> groups = new ArrayList<>();

    public static String label(String key) {
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) return LABELS[i];
        return LABELS[LABELS.length - 1];
    }

    public int count(String cat) {
        if (cat == null || cat.equals("all")) return groups.size();
        int n = 0;
        for (Group g : groups) if (cat.equals(g.cat)) n++;
        return n;
    }

    public List<Group> filter(String cat, String query) {
        List<Group> out = new ArrayList<>();
        String q = query == null ? "" : query.trim().toLowerCase();
        for (Group g : groups) {
            if (cat != null && !cat.equals("all") && !cat.equals(g.cat)) continue;
            if (q.length() > 0) {
                String hay = (g.name + " " + label(g.cat)).toLowerCase();
                if (!hay.contains(q)) continue;
            }
            out.add(g);
        }
        return out;
    }

    public Group byCode(String code) {
        for (Group g : groups) if (g.code.equals(code)) return g;
        return null;
    }
}
