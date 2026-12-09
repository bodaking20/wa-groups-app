package com.bapps.wagroups;

import android.app.Application;

import com.bapps.wagroups.data.CatalogRepo;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        CatalogRepo.get(this).loadLocal();
        CatalogRepo.get(this).refreshAsync();
        // One SDK init for the whole process, and one ad kept warm from here on.
        Ads.init(this);
    }
}
