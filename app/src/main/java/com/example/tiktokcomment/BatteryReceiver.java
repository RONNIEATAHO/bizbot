package com.example.tiktokcomment;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;

public class BatteryReceiver extends BroadcastReceiver {
    private boolean notified = false;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BATTERY_CHANGED.equals(intent.getAction())) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            float batteryPct = level * 100 / (float) scale;

            if (batteryPct <= 15 && !notified) {
                NotificationHelper.showNotification(context, 
                    NotificationHelper.BATTERY_NOTIF_ID, 
                    "Battery Low", 
                    "Your battery is at " + (int) batteryPct + "%. Please charge your device.",
                    android.R.drawable.ic_lock_idle_low_battery);
                notified = true;
            } else if (batteryPct > 15) {
                notified = false;
            }
        }
    }
}
