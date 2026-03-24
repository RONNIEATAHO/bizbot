package com.example.tiktokcomment;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class NotificationHelper {
    public static final String CHANNEL_ID = "app_notifications_v2";
    public static final int BATTERY_NOTIF_ID = 101;
    public static final int NETWORK_NOTIF_ID = 102;

    public static void showNotification(Context context, int id, String title, String message, int icon) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.CONNECTIVITY_SERVICE != null ? Context.NOTIFICATION_SERVICE : Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Use IMPORTANCE_HIGH for heads-up notification (pops up on screen)
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "App Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notifications for battery and network status");
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH) // Set priority to High
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true);

        notificationManager.notify(id, builder.build());
    }
}
