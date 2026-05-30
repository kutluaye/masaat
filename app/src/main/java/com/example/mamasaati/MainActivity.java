package com.example.mamasaati;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    EditText hourInput, minuteInput, secondInput;
    TextView timerText;
    Button mainButton;
    CountDownTimer previewTimer;
    boolean running = false;
    long savedMillis, remainingMillis, endTimeMillis;
    SharedPreferences prefs;
    int green = Color.rgb(22,163,74);
    int blue = Color.rgb(37,99,235);
    int bg = Color.rgb(15,23,42);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("MamaSaatiPrefs", MODE_PRIVATE);
        savedMillis = prefs.getLong("savedMillis", 5 * 60 * 1000);
        running = prefs.getBoolean("running", false);
        endTimeMillis = prefs.getLong("endTimeMillis", 0);

        if (running) {
            remainingMillis = endTimeMillis - System.currentTimeMillis();
            if (remainingMillis <= 0) {
                running = false;
                remainingMillis = savedMillis;
            }
        } else {
            remainingMillis = savedMillis;
        }

        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
        }

        createScreen();
        fillInputsFromSaved();
        updateTimerText();

        if (running) {
            updateButton("SIFIRLA", blue);
            startPreviewTimer();
        } else {
            updateButton("BAŞLAT", green);
        }
    }

    void createScreen() {
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setGravity(Gravity.CENTER);
        main.setPadding(28,28,28,28);
        main.setBackgroundColor(bg);

        TextView title = new TextView(this);
        title.setText("MamaSaati");
        title.setTextColor(Color.WHITE);
        title.setTextSize(34);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        main.addView(title, fullWidth());

        LinearLayout inputs = new LinearLayout(this);
        inputs.setOrientation(LinearLayout.HORIZONTAL);
        inputs.setGravity(Gravity.CENTER);
        inputs.setPadding(0,35,0,20);

        hourInput = makeInput("Saat");
        minuteInput = makeInput("Dakika");
        secondInput = makeInput("Saniye");

        inputs.addView(hourInput, inputSize());
        inputs.addView(minuteInput, inputSize());
        inputs.addView(secondInput, inputSize());
        main.addView(inputs, fullWidth());

        timerText = new TextView(this);
        timerText.setTextColor(Color.WHITE);
        timerText.setTextSize(58);
        timerText.setTypeface(Typeface.DEFAULT_BOLD);
        timerText.setGravity(Gravity.CENTER);
        main.addView(timerText, fullWidth());

        mainButton = new Button(this);
        mainButton.setTextSize(16);
        mainButton.setTextColor(Color.WHITE);
        mainButton.setTypeface(Typeface.DEFAULT_BOLD);
        mainButton.setAllCaps(false);
        mainButton.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams btn = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 180);
        btn.setMargins(0,38,0,0);
        main.addView(mainButton, btn);
        setContentView(main);
        mainButton.setOnClickListener(v -> mainButtonClick());
    }

    EditText makeInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(Color.BLACK);
        e.setHintTextColor(Color.GRAY);
        e.setTextSize(18);
        e.setGravity(Gravity.CENTER);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setSingleLine(true);
        e.setBackgroundColor(Color.WHITE);
        return e;
    }

    LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    LinearLayout.LayoutParams inputSize() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,120,1);
        p.setMargins(8,8,8,8);
        return p;
    }

    void fillInputsFromSaved() {
        long t = savedMillis / 1000;
        hourInput.setText(String.valueOf(t / 3600));
        minuteInput.setText(String.valueOf((t % 3600) / 60));
        secondInput.setText(String.valueOf(t % 60));
    }

    long getNumber(EditText input) {
        try {
            String v = input.getText().toString().trim();
            if (v.isEmpty()) return 0;
            return Long.parseLong(v);
        } catch(Exception e) { return 0; }
    }

    void saveInputTime() {
        long total = (getNumber(hourInput) * 3600 + getNumber(minuteInput) * 60 + getNumber(secondInput)) * 1000;
        if (total > 0) {
            savedMillis = total;
            remainingMillis = savedMillis;
            prefs.edit().putLong("savedMillis", savedMillis).apply();
        }
    }

    void mainButtonClick() {
        if (running) resetAlarm();
        else {
            saveInputTime();
            startAlarm();
        }
    }

    void startAlarm() {
        running = true;
        endTimeMillis = System.currentTimeMillis() + savedMillis;
        remainingMillis = savedMillis;
        prefs.edit().putBoolean("running", true).putLong("endTimeMillis", endTimeMillis).apply();
        scheduleExactAlarm(endTimeMillis);
        updateButton("SIFIRLA", blue);
        startPreviewTimer();
    }

    void resetAlarm() {
        running = false;
        if (previewTimer != null) previewTimer.cancel();
        cancelExactAlarm();
        prefs.edit().putBoolean("running", false).remove("endTimeMillis").apply();
        remainingMillis = savedMillis;
        updateTimerText();
        updateButton("BAŞLAT", green);
    }

    void startPreviewTimer() {
        if (previewTimer != null) previewTimer.cancel();
        previewTimer = new CountDownTimer(Math.max(remainingMillis, 1000), 1000) {
            public void onTick(long ms) {
                remainingMillis = endTimeMillis - System.currentTimeMillis();
                if (remainingMillis < 0) remainingMillis = 0;
                updateTimerText();
            }
            public void onFinish() {
                remainingMillis = 0;
                updateTimerText();
            }
        };
        previewTimer.start();
    }

    void scheduleExactAlarm(long triggerAt) {
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(this, AlarmReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(this, 100, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (am != null) {
            try {
                am.setAlarmClock(new AlarmManager.AlarmClockInfo(triggerAt, pi), pi);
            } catch(Exception e) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            }
        }
    }

    void cancelExactAlarm() {
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(this, AlarmReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(this, 100, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (am != null) am.cancel(pi);
    }

    void updateTimerText() {
        long t = Math.max(0, remainingMillis / 1000);
        timerText.setText(String.format("%02d:%02d:%02d", t/3600, (t%3600)/60, t%60));
    }

    void updateButton(String text, int color) {
        mainButton.setText(text);
        mainButton.setBackgroundColor(color);
    }
}
