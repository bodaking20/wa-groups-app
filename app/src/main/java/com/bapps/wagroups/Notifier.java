package com.bapps.wagroups;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

/** Local notification for new groups in the user's section. No server push involved. */
public class Notifier {

    private static final String CHANNEL_ID = "new_groups";

    public static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null) return;
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "جروبات جديدة",
                    NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("إشعار لما ينزل جروب جديد في القسم اللي بتتابعه");
            nm.createNotificationChannel(ch);
        }
    }

    public static void postNewGroups(Context c, int count, String firstName) {
        try {
            ensureChannel(c);
            Intent open = new Intent(c, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getActivity(c, 0, open, flags);

            String title = count == 1 ? "جروب جديد في الدليل" : count + " جروبات جديدة في الدليل";
            String body = count == 1 ? firstName : "منها: " + firstName;

            NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_bubble_green)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                    .setAutoCancel(true)
                    .setContentIntent(pi)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT);

            NotificationManagerCompat.from(c).notify(1001, b.build());
        } catch (Exception ignored) {
            // notifications are a nicety; never let them break the app
        }
    }
}
