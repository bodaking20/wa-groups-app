package com.bapps.wagroups.data;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private final SharedPreferences sp;

    public Prefs(Context c) { sp = c.getApplicationContext().getSharedPreferences("wagroups", 0); }

    public String phone() { return sp.getString("phone", ""); }
    public void setPhone(String v) { sp.edit().putString("phone", v).commit(); }
    public boolean verified() { return sp.getBoolean("verified", false); }
    public void setVerified(boolean v) { sp.edit().putBoolean("verified", v).commit(); }
    public int submissions() { return sp.getInt("subs", 0); }
    public void addSubmission() { sp.edit().putInt("subs", submissions() + 1).commit(); }
    public long lastSync() { return sp.getLong("sync", 0L); }
    public void setLastSync(long v) { sp.edit().putLong("sync", v).apply(); }
    public String cache() { return sp.getString("catalog", null); }
    public void setCache(String v) { sp.edit().putString("catalog", v).apply(); }
    public String mySubmissions() { return sp.getString("my_subs", "[]"); }
    public void setMySubmissions(String v) { sp.edit().putString("my_subs", v).commit(); }
    public long lastAdShown() { return sp.getLong("last_ad", 0L); }
    public void setLastAdShown(long v) { sp.edit().putLong("last_ad", v).apply(); }
    public String knownCodes() { return sp.getString("known", ""); }
    public void setKnownCodes(String v) { sp.edit().putString("known", v).apply(); }
    public boolean notifEnabled() { return sp.getBoolean("notif", true); }
    public boolean askedNotif() { return sp.getBoolean("asked_notif", false); }
    public void setAskedNotif() { sp.edit().putBoolean("asked_notif", true).apply(); }
}
