package com.az.phonelock;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    private DevicePolicyManager dpm;
    private ComponentName admin;
    private LinearLayout root;
    private TextView status;
    private CountDownTimer timer;

    private final String SUPPORT = "01339855772";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dpm = (DevicePolicyManager)
            getSystemService(Context.DEVICE_POLICY_SERVICE);

        admin = new ComponentName(this, AdminReceiver.class);

        showHome();
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(25);
        return d;
    }

    private void setup() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(25, 25, 25, 25);
        root.setBackgroundColor(Color.rgb(20, 8, 25));
        setContentView(root);
    }

    private TextView makeText(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private Button makeButton(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setBackground(shape(Color.rgb(220, 35, 115)));
        return b;
    }

    private void addButton(String value, Runnable action) {
        Button b = makeButton(value);
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, 60);
        p.setMargins(0, 10, 0, 10);
        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void showHome() {
        setup();

        root.addView(makeText("🔥 AZ PHONE LOCK", 28));
        root.addView(makeText("PERSONAL DEVICE SECURITY", 13));

        status = makeText("", 14);
        root.addView(status);

        addButton("1. DEVICE ADMIN PERMISSION",
            this::requestAdmin);

        addButton("2. NOTIFICATION SETTINGS",
            this::notificationSettings);

        addButton("3. BATTERY SETTINGS",
            this::batterySettings);

        addButton("JOIN - ACTIVATE LOCK",
            this::startCountdown);

        addButton("FORGOT PASSWORD / SUPPORT",
            this::support);

        addButton("EMERGENCY HELP",
            this::showRecovery);
    }

    private void requestAdmin() {
        if (dpm.isAdminActive(admin)) {
            status.setText("Device Admin already active.");
            return;
        }

        Intent i = new Intent(
            DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN
        );

        i.putExtra(
            DevicePolicyManager.EXTRA_DEVICE_ADMIN,
            admin
        );

        i.putExtra(
            DevicePolicyManager.EXTRA_ADD_EXPLANATION,
            "Allow AZ PHONE LOCK to lock this device when requested."
        );

        startActivity(i);
    }

    private void notificationSettings() {
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            Intent i = new Intent(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS
            );
            i.putExtra(
                Settings.EXTRA_APP_PACKAGE,
                getPackageName()
            );
            startActivity(i);
        }
    }

    private void batterySettings() {
        Intent i = new Intent(
            Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
        );
        startActivity(i);
    }

    private void startCountdown() {
        if (!dpm.isAdminActive(admin)) {
            status.setText("Please enable Device Admin first.");
            return;
        }

        new android.app.AlertDialog.Builder(this)
            .setTitle("AZ PHONE LOCK")
            .setMessage(
                "Your phone's Android lock screen will activate " +
                "in 10 seconds. Cancel if you do not want to lock now."
            )
            .setNegativeButton("CANCEL", (dialog, which) -> {})
            .setPositiveButton("CONTINUE", (dialog, which) -> {
                runCountdown();
            })
            .show();
    }

    private void runCountdown() {
        setup();

        TextView countdown = makeText("10", 65);
        root.addView(countdown);

        root.addView(makeText(
            "DEVICE LOCK COUNTDOWN", 18
        ));

        timer = new CountDownTimer(10000, 1000) {
            public void onTick(long millis) {
                countdown.setText(
                    String.valueOf((millis + 999) / 1000)
                );
            }

            public void onFinish() {
                if (dpm.isAdminActive(admin)) {
                    dpm.lockNow();
                } else {
                    showHome();
                }
            }
        }.start();

        addButton("CANCEL LOCK", () -> {
            timer.cancel();
            showHome();
        });
    }

    private void support() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("FORGOT PASSWORD?")
            .setMessage(
                "পাসওয়ার্ড ভুলে গেলে যোগাযোগ করুন:\n\n" +
                SUPPORT
            )
            .setPositiveButton("CALL", (dialog, which) -> {
                Intent i = new Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:" + SUPPORT)
                );
                startActivity(i);
            })
            .setNegativeButton("CLOSE", null)
            .show();
    }

    private void showRecovery() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("EMERGENCY RECOVERY")
            .setMessage(
                "ফোনের আসল Android PIN ব্যবহার করে " +
                "ফোন আনলক করুন। প্রয়োজন হলে Device Admin " +
                "সেটিংস থেকে অ্যাপের অনুমতি বন্ধ করুন।"
            )
            .setPositiveButton("OPEN SETTINGS",
                (dialog, which) -> {
                    Intent i = new Intent(
                        Settings.ACTION_SECURITY_SETTINGS
                    );
                    startActivity(i);
                })
            .setNegativeButton("CLOSE", null)
            .show();
    }

    @Override
    protected void onDestroy() {
        if (timer != null) {
            timer.cancel();
        }
        super.onDestroy();
    }
}
