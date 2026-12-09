package com.bapps.wagroups.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import com.bapps.wagroups.R;

public class Ui {
    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static int[] catColors(Context c, String cat) {
        int a, b;
        if ("clothes".equals(cat)) { a = R.color.cat_clothes_1; b = R.color.cat_clothes_2; }
        else if ("wholesale".equals(cat)) { a = R.color.cat_wholesale_1; b = R.color.cat_wholesale_2; }
        else if ("jobs".equals(cat)) { a = R.color.cat_jobs_1; b = R.color.cat_jobs_2; }
        else if ("education".equals(cat)) { a = R.color.cat_education_1; b = R.color.cat_education_2; }
        else if ("sports".equals(cat)) { a = R.color.cat_sports_1; b = R.color.cat_sports_2; }
        else { a = R.color.cat_other_1; b = R.color.cat_other_2; }
        return new int[]{c.getResources().getColor(a), c.getResources().getColor(b)};
    }

    public static void paintAvatar(Context c, TextView v, String cat, String letter) {
        int[] cols = catColors(c, cat);
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
        d.setShape(GradientDrawable.OVAL);
        v.setBackground(d);
        v.setText(letter);
    }

    public static void paintAvatarOnDark(Context c, View v, String cat) {
        int[] cols = catColors(c, cat);
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
        d.setShape(GradientDrawable.OVAL);
        v.setBackground(d);
    }

    public static String ago(long epochSeconds) {
        if (epochSeconds <= 0) return "—";
        long diff = System.currentTimeMillis() / 1000L - epochSeconds;
        if (diff < 0) diff = 0;
        if (diff < 3600) return "قبل " + Math.max(1, diff / 60) + " د";
        if (diff < 86400) return "قبل " + (diff / 3600) + " س";
        long d = diff / 86400;
        if (d == 1) return "امبارح";
        if (d < 30) return "قبل " + d + " يوم";
        return "قبل " + (d / 30) + " شهر";
    }

    public static void animateIn(View v, int position) {
        v.setAlpha(0f);
        v.setTranslationY(dp(v.getContext(), 18));
        v.animate().alpha(1f).translationY(0f)
                .setStartDelay(Math.min(position, 8) * 40L)
                .setDuration(320)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    public static void tint(int color) {
        Color.valueOf(color);
    }
}
