package com.example.mamasaati;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AlarmActivity extends Activity {
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        createScreen();
    }

    void createScreen() {
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setGravity(Gravity.CENTER);
        main.setPadding(30,30,30,30);
        main.setBackgroundColor(Color.rgb(15,23,42));

        TextView title = new TextView(this);
        title.setText("MamaSaati");
        title.setTextColor(Color.WHITE);
        title.setTextSize(34);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        main.addView(title, fullWidth());

        TextView alarmText = new TextView(this);
        alarmText.setText("SÜRE DOLDU");
        alarmText.setTextColor(Color.WHITE);
        alarmText.setTextSize(46);
        alarmText.setTypeface(Typeface.DEFAULT_BOLD);
        alarmText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = fullWidth();
        tp.setMargins(0,80,0,80);
        main.addView(alarmText, tp);

        Button stop = new Button(this);
        stop.setText("ALARMI\nDURDUR");
        stop.setTextSize(16);
        stop.setTextColor(Color.WHITE);
        stop.setTypeface(Typeface.DEFAULT_BOLD);
        stop.setBackgroundColor(Color.rgb(220,38,38));
        stop.setAllCaps(false);
        stop.setGravity(Gravity.CENTER);
        main.addView(stop, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 180));
        setContentView(main);
        stop.setOnClickListener(v -> stopAlarm());
    }

    LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    void stopAlarm() {
        Intent i = new Intent(this, AlarmService.class);
        i.setAction("STOP_ALARM");
        startService(i);
        finish();
    }
}
