package com.signalxauusdpro;

import android.os.Bundle;
import android.os.Handler;
import android.os.CountDownTimer;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    TextView tvPrice, tvSignal, tvResult, tvTimer, tvM5, tvM15, tvConfluence;
    EditText etBalance;
    double price = 3636.88;
    double priceM5 = 3636.88; // harga 5 menit lalu (simulasi M5)
    double priceM15 = 3630.00; // harga 15 menit lalu (simulasi M15)
    double price30s = 3636.88;
    Handler handler = new Handler();
    Random random = new Random();
    CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.parseColor("#0A0E17"));
        layout.setPadding(40, 100, 40, 40);

        TextView title = new TextView(this);
        title.setText("SIGNAL XAUUSD PRO v5.0");
        title.setTextSize(24f);
        title.setTextColor(Color.parseColor("#FFD700"));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView sub = new TextView(this);
        sub.setText("SCALPING M5 + KONFIRMASI M15");
        sub.setTextColor(Color.parseColor("#00E5FF"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 20);
        layout.addView(sub);

        tvPrice = new TextView(this);
        tvPrice.setText("XAUUSD: Loading...");
        tvPrice.setTextSize(32f);
        tvPrice.setTextColor(Color.WHITE);
        tvPrice.setGravity(Gravity.CENTER);
        layout.addView(tvPrice);

        // Kotak M15 - Bos
        tvM15 = new TextView(this);
        tvM15.setText("M15 (Trend Besar): Menghitung...");
        tvM15.setTextSize(16f);
        tvM15.setTextColor(Color.YELLOW);
        tvM15.setGravity(Gravity.CENTER);
        tvM15.setPadding(0, 20, 0, 5);
        layout.addView(tvM15);

        // Kotak M5 - Eksekusi
        tvM5 = new TextView(this);
        tvM5.setText("M5 (Entry): Menghitung...");
        tvM5.setTextSize(16f);
        tvM5.setTextColor(Color.YELLOW);
        tvM5.setGravity(Gravity.CENTER);
        tvM5.setPadding(0, 0, 0, 5);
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
        tvTimer.setTextSize(20f);
        tvTimer.setTextColor(Color.WHITE);
        tvTimer.setGravity(Gravity.CENTER);
        tvTimer.setPadding(0, 10, 0, 20);
        layout.addView(tvTimer);

        TextView lbBal = new TextView(this);
        lbBal.setText("Balance USD:");
        lbBal.setTextColor(Color.WHITE);
        layout.addView(lbBal);

        etBalance = new EditText(this);
        etBalance.setText("27");
        etBalance.setTextColor(Color.WHITE);
        layout.addView(etBalance);

        Button btnSignal = new Button(this);
        btnSignal.setText("🔥 CARI SIGNAL M5 + M15");
        btnSignal.setBackgroundColor(Color.parseColor("#FF6D00"));
        btnSignal.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 30, 0, 10);
        btnSignal.setLayoutParams(lp);
        layout.addView(btnSignal);

        Button btnClose = new Button(this);
        btnClose.setText("TUTUP / RESET");
        btnClose.setBackgroundColor(Color.GRAY);
        btnClose.setTextColor(Color.WHITE);
        layout.addView(btnClose);

        tvSignal = new TextView(this);
        tvSignal.setText("Klik CARI SIGNAL");
        tvSignal.setTextSize(22f);
        tvSignal.setTextColor(Color.YELLOW);
        tvSignal.setGravity(Gravity.CENTER);
        tvSignal.setPadding(0, 30, 0, 10);
        layout.addView(tvSignal);

        tvResult = new TextView(this);
        tvResult.setText("");
        tvResult.setTextSize(16f);
        tvResult.setTextColor(Color.WHITE);
        layout.addView(tvResult);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0A0E17"));
        scroll.setFillViewport(true);
        scroll.addView(layout);
        setContentView(scroll);

        btnSignal.setOnClickListener(v -> cariSignal());
        btnClose.setOnClickListener(v -> {
            if (timer != null) timer.cancel();
            tvTimer.setText("Timer: 05:00 - Belum Entry");
            tvSignal.setText("Klik CARI SIGNAL");
            tvResult.setText("Posisi ditutup. Cari signal baru.");
        });

        fetchRealPrice();
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                // Geser harga: M15 jadi harga lama, M5 jadi harga 30 detik lalu
                priceM15 = priceM5;
                priceM5 = price30s;
                price30s = price;
                fetchRealPrice();
                handler.postDelayed(this, 30000);
            }
        }, 30000);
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
        tvM15.setTextColor(t15.equals("NAIK") ? Color.parseColor("#00E676") : t15.equals("TURUN") ? Color.parseColor("#FF5252") : Color.YELLOW);

        tvM5.setText(String.format("M5 (Entry): %s (%.2f)", t5, diffM5));
        tvM5.setTextColor(t5.equals("NAIK") ? Color.parseColor("#00E676") : t5.equals("TURUN") ? Color.parseColor("#FF5252") : Color.YELLOW);

        if (t15.equals(t5) && !t15.equals("SIDEWAYS")) {
            tvConfluence.setText("✅ KONFLUENSI! M5 + M15 SEARAH - Boleh Entry");
            tvConfluence.setTextColor(Color.parseColor("#00E676"));
        } else {
            tvConfluence.setText("❌ TIDAK SEARAH - TUNGGU DULU");
            tvConfluence.setTextColor(Color.parseColor("#FF5252"));
        }
    }

    void cariSignal() {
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
            tvSignal.setText("TUNGGU ✋");
            tvSignal.setTextColor(Color.YELLOW);
            tvResult.setText(String.format("M15: %s (%.2f)\nM5: %s (%.2f)\n\nTidak searah! Jangan entry lawan arus.\nTunggu sampai M5 ikut M15.", t15, diffM15, t5, diffM5));
            return;
        }

        if (t15.equals("NAIK")) {
            sl = entry - 3.5; tp = entry + 4.5;
            tvSignal.setText("SIGNAL KUAT: BUY SCALP ▲▲");
            tvSignal.setTextColor(Color.parseColor("#00E676"));
        } else {
            sl = entry + 3.5; tp = entry - 4.5;
            tvSignal.setText("SIGNAL KUAT: SELL SCALP ▼▼");
            tvSignal.setTextColor(Color.parseColor("#FF5252"));
        }
        String hasil = String.format(
            "Entry: %.2f\nSL: %.2f (Risk $%.2f)\nTP: %.2f (Profit $%.2f)\nLot: %.2f\n\nAlasan: M15 %s + M5 %s SEARAH\nRULE: Tutup max 5 menit!",
            entry, sl, 3.5 * lot * 100, tp, 4.5 * lot * 100, lot, t15, t5);
        tvResult.setText(hasil);
        startTimer();
    }

    void startTimer() {
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(5 * 60 * 1000, 1000) {
            public void onTick(long m) {
                long s = m / 1000;
                tvTimer.setText(String.format("Timer: %02d:%02d - Posisi Jalan!", s / 60, s % 60));
                tvTimer.setTextColor(s <= 30 ? Color.RED : Color.WHITE);
            }
            public void onFinish() {
                tvTimer.setText("WAKTU HABIS! TUTUP SEKARANG!");
                tvTimer.setTextColor(Color.RED);
            }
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
