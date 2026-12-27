package com.signalxauusdpro;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Vibrator;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import android.view.Gravity;
import android.graphics.Color;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    WebView webChart;
    TextView tvHarga, tvM15, tvM5, tvSignal, tvResult, tvTimer, tvNote;
    Button btnCari;
    Switch swAuto;
    Handler handler = new Handler();
    Runnable autoRunnable;
    CountDownTimer timer;
    boolean autoOn = false;
    double hargaLive = 0;
    ArrayList<Double> historyHarga = new ArrayList<>();
    ArrayList<Long> historyWaktu = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFillViewport(true);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setGravity(Gravity.CENTER_HORIZONTAL);
        lay.setBackgroundColor(Color.BLACK);
        lay.setPadding(12, 12, 12, 12);
        scroll.addView(lay);

        TextView tJudul = new TextView(this);
        tJudul.setText("SIGNAL XAUUSD PRO v6.0");
        tJudul.setTextColor(Color.parseColor("#FFD700"));
        tJudul.setTextSize(20);
        tJudul.setGravity(Gravity.CENTER);
        lay.addView(tJudul);

        TextView tSub = new TextView(this);
        tSub.setText("AUTO SIGNAL - TradingView Chart + Live Price");
        tSub.setTextColor(Color.parseColor("#00BFFF"));
        tSub.setTextSize(12);
        tSub.setGravity(Gravity.CENTER);
        lay.addView(tSub);

        swAuto = new Switch(this);
        swAuto.setText("AUTO MODE OFF");
        swAuto.setTextColor(Color.WHITE);
        lay.addView(swAuto);

        tvHarga = new TextView(this);
        tvHarga.setText("XAUUSD: Mengambil harga LIVE...");
        tvHarga.setTextColor(Color.WHITE);
        tvHarga.setTextSize(22);
        tvHarga.setGravity(Gravity.CENTER);
        lay.addView(tvHarga);

        tvM15 = new TextView(this);
        tvM15.setText("M15 (Bos): -");
        tvM15.setTextColor(Color.parseColor("#FFD700"));
        tvM15.setTextSize(15);
        lay.addView(tvM15);

        tvM5 = new TextView(this);
        tvM5.setText("M5 (Entry): -");
        tvM5.setTextColor(Color.parseColor("#FFD700"));
        tvM5.setTextSize(15);
        lay.addView(tvM5);

        tvSignal = new TextView(this);
        tvSignal.setText("TUNGGU DULU");
        tvSignal.setTextColor(Color.RED);
        tvSignal.setTextSize(19);
        tvSignal.setGravity(Gravity.CENTER);
        lay.addView(tvSignal);

        tvTimer = new TextView(this);
        tvTimer.setText("Timer: 05:00");
        tvTimer.setTextColor(Color.LTGRAY);
        tvTimer.setTextSize(13);
        lay.addView(tvTimer);

        btnCari = new Button(this);
        btnCari.setText("CARI SIGNAL LIVE");
        btnCari.setBackgroundColor(Color.parseColor("#FF6D00"));
        btnCari.setTextColor(Color.WHITE);
        lay.addView(btnCari);

        tvResult = new TextView(this);
        tvResult.setText("Belum ada signal.");
        tvResult.setTextColor(Color.WHITE);
        tvResult.setTextSize(14);
        lay.addView(tvResult);

        tvNote = new TextView(this);
        tvNote.setText("Harga LIVE aktif - Chart dari TradingView");
        tvNote.setTextColor(Color.parseColor("#FFD700"));
        tvNote.setTextSize(13);
        lay.addView(tvNote);

        TextView tChart = new TextView(this);
        tChart.setText("CHART TRADINGVIEW LIVE - XAUUSD M5");
        tChart.setTextColor(Color.WHITE);
        tChart.setTextSize(13);
        tChart.setGravity(Gravity.CENTER);
        lay.addView(tChart);

        webChart = new WebView(this);
        webChart.setBackgroundColor(Color.BLACK);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 430);
        lp.setMargins(0, 8, 0, 0);
        webChart.setLayoutParams(lp);
        lay.addView(webChart);

        setContentView(scroll);

        WebSettings ws = webChart.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        String html = "<html><head><meta name='viewport' content='width=device-width, initial-scale=1'><style>html,body{margin:0;padding:0;background:#000;overflow:hidden} #tradingview_chart{height:420px !important;}</style></head><body style='margin:0;background:#000'><div id='tradingview_chart' style='background:#000'></div><script src='https://s3.tradingview.com/tv.js'></script><script>new TradingView.widget({\"width\":\"100%\",\"height\":420,\"symbol\":\"OANDA:XAUUSD\",\"interval\":\"5\",\"timezone\":\"Asia/Makassar\",\"theme\":\"dark\",\"style\":\"1\",\"locale\":\"id\",\"toolbar_bg\":\"#000000\",\"enable_publishing\":false,\"container_id\":\"tradingview_chart\"});</script></body></html>";
        webChart.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);

        ambilHargaLive();
        btnCari.setOnClickListener(v -> ambilHargaLive());
        swAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            autoOn = isChecked;
            swAuto.setText(isChecked ? "AUTO MODE ON" : "AUTO MODE OFF");
            if (autoOn) { Toast.makeText(this, "Auto ON - Cek harga tiap 10 detik", Toast.LENGTH_SHORT).show(); startAuto(); }
            else { Toast.makeText(this, "Auto OFF", Toast.LENGTH_SHORT).show(); stopAuto(); }
        });
    }

    void startAuto() {
        autoRunnable = new Runnable() {
            @Override public void run() { ambilHargaLive(); if (autoOn) handler.postDelayed(this, 10000); }
        };
        handler.post(autoRunnable);
    }
    void stopAuto() { if (autoRunnable != null) handler.removeCallbacks(autoRunnable); }

    void ambilHargaLive() {
        new Thread(() -> {
            try {
                URL url = new URL("https://data-asg.goldprice.org/dbXRates/USD");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                JSONObject obj = new JSONObject(sb.toString());
                double bid = obj.getJSONArray("items").getJSONObject(0).getDouble("currPrice");
                runOnUiThread(() -> { hargaLive = bid; simpanHistory(bid); hitungM5M15(); });
            } catch (Exception e) {
                runOnUiThread(() -> tvNote.setText("Gagal ambil harga live, cek internet."));
            }
        }).start();
    }
    void simpanHistory(double harga) {
        long now = System.currentTimeMillis();
        historyHarga.add(harga); historyWaktu.add(now);
        while (!historyWaktu.isEmpty() && now - historyWaktu.get(0) > 20 * 60 * 1000) { historyHarga.remove(0); historyWaktu.remove(0); }
    }
    double cariHargaLalu(int menit) {
        long target = System.currentTimeMillis() - menit * 60 * 1000;
        for (int i = historyHarga.size() - 1; i >= 0; i--) { if (historyWaktu.get(i) <= target) return historyHarga.get(i); }
        if (!historyHarga.isEmpty()) return historyHarga.get(0);
        return hargaLive;
    }
    void hitungM5M15() {
        double harga5 = cariHargaLalu(5); double harga15 = cariHargaLalu(15);
        double diffM5 = hargaLive - harga5; double diffM15 = hargaLive - harga15;
        String t5 = "SIDEWAYS"; String t15 = "SIDEWAYS";
        if (historyHarga.size() >= 2) {
            if (diffM5 > 0.30) t5 = "NAIK"; else if (diffM5 < -0.30) t5 = "TURUN";
            if (diffM15 > 0.80) t15 = "NAIK"; else if (diffM15 < -0.80) t15 = "TURUN";
        }
        updateViews(t15, t5, diffM15, diffM5);
    }
    void updateViews(String t15, String t5, double diffM15, double diffM5) {
        tvHarga.setText("XAUUSD LIVE: " + String.format("%.2f", hargaLive).replace(".", ","));
        tvM15.setText("M15 (Bos): " + t15 + " (" + String.format("%+.2f", diffM15) + ")");
        tvM5.setText("M5 (Entry): " + t5 + " (" + String.format("%+.2f", diffM5) + ")");
        double lot = 0.01;
        if (t15.equals("NAIK") && t5.equals("NAIK")) {
            tvSignal.setText("SEARAH - SIAP BUY");
            tvSignal.setTextColor(Color.parseColor("#00FF88"));
            double sl = hargaLive - 3.50; double tp = hargaLive + 4.50;
            tvResult.setText("BUY di " + String.format("%.2f", hargaLive) + "\nSL: " + String.format("%.2f", sl) + " (-3.50)\nTP: " + String.format("%.2f", tp) + " (+4.50)\nLot: " + lot + " Tetap\nChart: TradingView | Harga: Live");
            tvNote.setText("SEARAH BUY - Entry di MT5 sekarang!");
            getar();
        } else if (t15.equals("TURUN") && t5.equals("TURUN")) {
            tvSignal.setText("SEARAH - SIAP SELL");
            tvSignal.setTextColor(Color.parseColor("#00FF88"));
            double sl = hargaLive + 3.50; double tp = hargaLive - 4.50;
            tvResult.setText("SELL di " + String.format("%.2f", hargaLive) + "\nSL: " + String.format("%.2f", sl) + " (+3.50)\nTP: " + String.format("%.2f", tp) + " (-4.50)\nLot: " + lot + " Tetap\nChart: TradingView | Harga: Live");
            tvNote.setText("SEARAH SELL - Entry di MT5 sekarang!");
            getar();
        } else {
            tvSignal.setText("TIDAK SEARAH - TUNGGU DULU");
            tvSignal.setTextColor(Color.RED);
            tvResult.setText("M15: " + t15 + " | M5: " + t5 + "\nTunggu sampai searah dulu.\nHarga LIVE: " + String.format("%.2f", hargaLive));
            tvNote.setText("Harga LIVE aktif - Nyalakan AUTO MODE");
        }
        mulaiTimer();
    }
    void mulaiTimer() {
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(300000, 1000) {
            public void onTick(long millisUntilFinished) { long m = millisUntilFinished / 60000; long d = (millisUntilFinished % 60000) / 1000; tvTimer.setText("Timer: " + String.format("%02d:%02d", m, d) + " - Belum Entry"); }
            public void onFinish() { tvTimer.setText("Timer: 00:00 - TUTUP / CEK ULANG"); }
        }.start();
    }
    void getar() { try { Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE); if (v != null) v.vibrate(300); } catch (Exception e) {} }
    @Override protected void onDestroy() { super.onDestroy(); stopAuto(); if (timer != null) timer.cancel(); }
}
