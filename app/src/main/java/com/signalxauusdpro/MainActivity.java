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
        // HILANGIN JUDUL ANDROID YANG BIKIN NUMPUK DI ATAS
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFillViewport(true);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setGravity(Gravity.CENTER_HORIZONTAL);
        lay.setBackgroundColor(Color.BLACK);
        lay.setPadding(14, 50, 14, 14);
        scroll.addView(lay);

        TextView tJudul = new TextView(this);
        tJudul.setText("SIGNAL XAUUSD PRO v6.0");
        tJudul.setTextColor(Color.parseColor("#FFD700"));
        tJudul.setTextSize(19);
        tJudul.setGravity(Gravity.CENTER);
        lay.addView(tJudul);

        TextView tSub = new TextView(this);
        tSub.setText("TradingView Chart + Live Price");
        tSub.setTextColor(Color.parseColor("#00BFFF"));
        tSub.setTextSize(12);
        tSub.setGravity(Gravity.CENTER);
        lay.addView(tSub);

        swAuto = new Switch(this);
        swAuto.setText("AUTO MODE OFF");
        swAuto.setTextColor(Color.WHITE);
        lay.addView(swAuto);

        tvHarga = new TextView(this);
        tvHarga.setText("Mengambil harga LIVE...");
        tvHarga.setTextColor(Color.WHITE);
        tvHarga.setTextSize(20);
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
        tvNote.setText("Harga LIVE dari TradingView");
        tvNote.setTextColor(Color.parseColor("#FFD700"));
        tvNote.setTextSize(13);
        tvNote.setGravity(Gravity.CENTER);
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
            if (autoOn) { Toast.makeText(this, "Auto ON - Cek TradingView tiap 10 detik", Toast.LENGTH_SHORT).show(); startAuto(); }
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

    // ===== SERVER HARGA 100% TRADINGVIEW - OANDA:XAUUSD =====
    void ambilHargaLive() {
        new Thread(() -> {
            double bid = 0;
            try {
                URL url = new URL("https://scanner.tradingview.com/symbol?fields=close,change,high,low,open&no_404=true");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                String body = "{\"symbols\":[{\"s\":\"OANDA:XAUUSD\",\"f\":\"close\"}],\"columns\":[\"close\",\"change\",\"high\",\"low\",\"open\"]}";
                conn.getOutputStream().write(body.getBytes("UTF-8"));
                conn.getOutputStream().flush();
                conn.getOutputStream().close();
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                JSONObject obj = new JSONObject(sb.toString());
                bid = obj.getJSONArray("data").getJSONObject(0).getJSONArray("d").getDouble(0);
            } catch (Exception e) {
                try {
                    URL url2 = new URL("https://udf-proxy.tradingview.com/quote?symbols=OANDA:XAUUSD");
                    HttpURLConnection conn2 = (HttpURLConnection) url2.openConnection();
                    conn2.setConnectTimeout(5000);
                    BufferedReader br2 = new BufferedReader(new InputStreamReader(conn2.getInputStream()));
                    StringBuilder sb2 = new StringBuilder(); String line2;
                    while ((line2 = br2.readLine()) != null) sb2.append(line2);
                    br2.close();
                    String res = sb2.toString();
                    int idx = res.indexOf("\"lp\":");
                    if (idx != -1) {
                        int start = idx + 5;
                        int end = res.indexOf(",", start);
                        if (end == -1) end = res.indexOf("}", start);
                        bid = Double.parseDouble(res.substring(start, end).trim());
                    }
                } catch (Exception e2) { bid = 0; }
            }
            double bidFinal = bid;
            runOnUiThread(() -> {
                if (bidFinal > 0) {
                    hargaLive = bidFinal;
                    simpanHistory(bidFinal);
                    tvNote.setText("Harga LIVE dari TradingView OANDA:XAUUSD - Sama kayak chart");
                    hitungM5M15();
                } else {
                    tvNote.setText("TradingView lagi sibuk, klik CARI SIGNAL lagi.");
                }
            });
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
        updateViews(t15, t5, diffM15, diffM5
