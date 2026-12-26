package com.signalxauusdpro;

import android.os.Bundle;
import android.os.Handler;
import android.os.CountDownTimer;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import android.content.pm.PackageManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    TextView tvPrice, tvSignal, tvResult, tvTimer, tvM5, tvM15, tvConfluence, tvAutoStatus;
    EditText etBalance;
    Switch swAuto;
    double price = 3636.88;
    double priceM5 = 3636.88;
    double priceM15 = 3630.00;
    double price30s = 3636.88;
    Handler handler = new Handler();
    Random random = new Random();
    CountDownTimer timer;
    boolean autoMode = false;
    long lastNotifTime = 0;
    String lastSignalType = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        createNotifChannel();
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.parseColor("#0A0E17"));
        layout.setPadding(40, 100, 40, 40);

        TextView title = new TextView(this);
        title.setText("SIGNAL XAUUSD PRO v6.0");
        title.setTextSize(24f);
        title.setTextColor(Color.parseColor("#FFD700"));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView sub = new TextView(this);
        sub.setText("AUTO SIGNAL + NOTIFIKASI");
        sub.setTextColor(Color.parseColor("#00E5FF"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 20);
        layout.addView(sub);

        // AUTO MODE SWITCH
        LinearLayout rowAuto = new LinearLayout(this);
        rowAuto.setOrientation(LinearLayout.HORIZONTAL);
        rowAuto.setGravity(Gravity.CENTER);
        TextView lbAuto = new TextView(this);
        lbAuto.setText("AUTO MODE: ");
        lbAuto.setTextColor(Color.WHITE);
        lbAuto.setTextSize(18f);
        swAuto = new Switch(this);
        swAuto.setTextColor(Color.WHITE);
        rowAuto.addView(lbAuto);
        rowAuto.addView(swAuto);
        layout.addView(rowAuto);

        tvAutoStatus = new TextView(this);
        tvAutoStatus.setText("Auto Mode OFF - Nyalakan untuk notif otomatis");
        tvAutoStatus.setTextColor(Color.GRAY);
        tvAutoStatus.setGravity(Gravity.CENTER);
        tvAutoStatus.setPadding(0, 5, 0, 20);
        layout.addView(tvAutoStatus);

        tvPrice = new TextView(this);
        tvPrice.setText("XAUUSD: Loading...");
        tvPrice.setTextSize(32f);
        tvPrice.setTextColor(Color.WHITE);
        tvPrice.setGravity(Gravity.CENTER);
        layout.addView(tvPrice);

        tvM15 = new TextView(this);
        tvM15.setText("M15 (Bos): Menghitung...");
        tvM15.setTextColor(Color.YELLOW);
        tvM15.setGravity(Gravity.CENTER);
        tvM15.setPadding(0, 20, 0, 5);
        layout.addView(tvM15);

        tvM5 = new TextView(this);
        tvM5.setText("M5 (Entry): Menghitung...");
        tvM5.setTextColor(Color.YELLOW);
        tvM5.setGravity(Gravity.CENTER);
        layout.addView(tvM5);

        tvConfluence = new TextView(this);
        tvConfluence.setText("Konfirmasi: -");
        tvConfluence.setTextSize(18f);
        tvConfluence.setTextColor(Color.WHITE);
        tvConfluence.setGravity(Gravity.CENTER);
        tvConfluence.setPadding(0, 10, 0, 10);
        layout.addView(tvConfluence);

        tvTimer = new TextView(this);
        tvTimer.setText("Timer: 05:00 - Belum Entry");
        tvTimer.setTextColor(Color.WHITE);
        tvTimer.setGravity(Gravity.CENTER);
        layout.addView(tvTimer);

        TextView lbBal = new TextView(this);
        lbBal.setText("Balance USD:");
        lbBal.setTextColor(Color.WHITE);
        lbBal.setPadding(0, 20, 0, 0);
        layout.addView(lbBal);

        etBalance = new EditText(this);
        etBalance.setText("27");
        etBalance.setTextColor(Color.WHITE);
        layout.addView(etBalance);

        Button btnSignal = new Button(this);
        btnSignal.setText("🔥 CARI SIGNAL MANUAL");
        btnSignal.setBackgroundColor(Color.parseColor("#FF6D00"));
        btnSignal.setTextColor(Color.WHITE);
        layout.addView(btnSignal);

        tvSignal = new TextView(this);
        tvSignal.setText("Nyalakan AUTO MODE untuk signal otomatis");
        tvSignal.setTextSize(20f);
        tvSignal.setTextColor(Color.YELLOW);
        tvSignal.setGravity(Gravity.CENTER);
        tvSignal.setPadding(0, 20, 0, 10);
        layout.addView(tvSignal);

        tvResult = new TextView(this);
        tvResult.setText("");
        tvResult.setTextColor(Color.WHITE);
        layout.addView(tvResult);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0A0E17"));
        scroll.setFillViewport(true);
        scroll.addView(layout);
        setContentView(scroll);

        swAuto.setOnCheckedChangeListener((b, isChecked) -> {
            autoMode = isChecked;
            if (isChecked) {
                tvAutoStatus.setText("✅ AUTO MODE ON - Aplikasi pantau market, tunggu notifikasi!");
                tvAutoStatus.setTextColor(Color.parseColor("#00E676"));
            } else {
                tvAutoStatus.setText("Auto Mode OFF - Nyalakan untuk notif otomatis");
                tvAutoStatus.setTextColor(Color.GRAY);
            }
        });

        btnSignal.setOnClickListener(v -> cariSignal(false));

        fetchRealPrice();
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                priceM15 = priceM5;
                priceM5 = price30s;
                price30s = price;
                fetchRealPrice();
                handler.postDelayed(this, 30000);
            }
        }, 30000);
    }

    void createNotifChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("signal_channel", "Signal XAUUSD", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Notifikasi signal trading");
            ch.enableVibration(true);
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(ch);
        }
    }

    void sendNotif(String title, String msg) {
        try {
            Intent intent = new Intent(this, MainActivity.class);
            PendingIntent pi = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
            NotificationCompat.Builder b = new NotificationCompat.Builder(this, "signal_channel")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(msg)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(msg))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVibrate(new long[]{0, 500, 200, 500})
                .setAutoCancel(true)
                .setContentIntent(pi);
            NotificationManagerCompat.from(this).notify(1, b.build());
        } catch (Exception e) {}
    }

    String getTrend(double diff) {
        if (diff > 1.5) return "NAIK";
        if (diff < -1.5) return "TURUN";
        return "SIDEWAYS";
    }

    void updateViews() {
        double diffM15 = price - priceM15;
        double diffM5 = price - priceM5;
        String t15 = getTrend(diffM15);
        String t5 = getTrend(diffM5);
        tvM15.setText(String.format("M15 (Bos): %s (%.2f)", t15, diffM15));
        tvM5.setText(String.format("M5 (Entry): %s (%.2f)", t5, diffM5));
        if (t15.equals(t5) && !t15.equals("SIDEWAYS")) {
            tvConfluence.setText("✅ KONFLUENSI! M5 + M15 SEARAH");
            tvConfluence.setTextColor(Color.parseColor("#00E676"));
            // AUTO MODE: kasih signal otomatis kalau belum pernah kasih signal yang sama dalam 15 menit
            if (autoMode) {
                long now = System.currentTimeMillis();
                if (!t15.equals(lastSignalType) || (now - lastNotifTime) > 15*60*1000) {
                    lastSignalType = t15;
                    lastNotifTime = now;
                    cariSignal(true);
                }
            }
        } else {
            tvConfluence.setText("❌ TIDAK SEARAH - TUNGGU DULU");
            tvConfluence.setTextColor(Color.parseColor("#FF5252"));
        }
    }

    void cariSignal(boolean isAuto) {
        double diffM15 = price - priceM15;
        double diffM5 = price - priceM5;
        String t15 = getTrend(diffM15);
        String t5 = getTrend(diffM5);
        double bal = 27;
        try { bal = Double.parseDouble(etBalance.getText().toString()); } catch (Exception e) {}
        double lot = 0.01;
        double entry = price;
        double sl, tp;
        if (!t15.equals(t5) || t15.equals("SIDEWAYS")) {
            if (!isAuto) {
                tvSignal.setText("TUNGGU ✋");
                tvResult.setText(String.format("M15: %s\nM5: %s\nTidak searah!", t15, t5));
            }
            return;
        }
        if (t15.equals("NAIK")) {
            sl = entry - 3.5; tp = entry + 4.5;
            tvSignal.setText((isAuto ? "[AUTO] " : "") + "SIGNAL KUAT: BUY SCALP ▲▲");
            tvSignal.setTextColor(Color.parseColor("#00E676"));
        } else {
            sl = entry + 3.5; tp = entry - 4.5;
            tvSignal.setText((isAuto ? "[AUTO] " : "") + "SIGNAL KUAT: SELL SCALP ▼▼");
            tvSignal.setTextColor(Color.parseColor("#FF5252"));
        }
        String hasil = String.format("Entry: %.2f\nSL: %.2f\nTP: %.2f\nLot: %.2f\n\nRULE: Tutup max 5 menit!", entry, sl, tp, lot);
        tvResult.setText(hasil);
        if (isAuto) {
            sendNotif(tvSignal.getText().toString(), hasil);
        }
        startTimer();
    }

    void startTimer() {
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(5 * 60 * 1000, 1000) {
            public void onTick(long m) {
                long s = m / 1000;
                tvTimer.setText(String.format("Timer: %02d:%02d - Posisi Jalan!", s / 60, s % 60));
            }
            public void onFinish() { tvTimer.setText("WAKTU HABIS! TUTUP SEKARANG!"); tvTimer.setTextColor(Color.RED); }
        }.start();
    }

    void fetchRealPrice() {
        new Thread(() -> {
            try {
                URL url = new URL("https://data-asg.goldprice.org/dbXRates/USD");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
                r.close();
                String json = sb.toString();
                int idx = json.indexOf("xauPrice");
                if (idx != -1) {
                    int start = json.indexOf(":", idx) + 1;
                    int end = json.indexOf(",", start);
                    if (end == -1) end = json.indexOf("}", start);
                    double real = Double.parseDouble(json.substring(start, end).trim());
                    runOnUiThread(() -> { price = real; tvPrice.setText(String.format("XAUUSD: %.2f", price)); updateViews(); });
                    return;
                }
            } catch (Exception e) {}
            runOnUiThread(() -> {
                price += (random.nextDouble() - 0.48) * 1.5;
                tvPrice.setText(String.format("XAUUSD: %.2f (Sim)", price));
                updateViews();
            });
        }).start();
    }
}
