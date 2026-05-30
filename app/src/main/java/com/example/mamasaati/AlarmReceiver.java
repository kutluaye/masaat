package com.example.mamasaati;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        context.getSharedPreferences("MamaSaatiPrefs", Context.MODE_PRIVATE).edit().putBoolean("running", false).apply();

        Intent serviceIntent = new Intent(context, AlarmService.class);
        serviceIntent.setAction("START_ALARM");

        if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(serviceIntent);
        else context.startService(serviceIntent);

        Intent activityIntent = new Intent(context, AlarmActivity.class);
        activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        context.startActivity(activityIntent);
    }
}
