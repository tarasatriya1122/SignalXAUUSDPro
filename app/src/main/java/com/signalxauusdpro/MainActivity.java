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

public class MainActivity extends AppCompatActivity {

    WebView webChart;
    TextView tvHarga, tvM15, tvM5, tvSignal, tvResult, tvTimer, tvNote;
    Button btnCari;
    Switch swAuto;
    Handler handler = new Handler();
    Runnable autoRunnable;
    CountDownTimer timer;
    boolean autoOn = false;
    String FIREBASE_URL = "https://signal-xau-default-rtdb.firebaseio.com/harga.json";
    double hargaLive = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setGravity(Gravity.CENTER_HORIZONTAL);
        lay.setBackgroundColor(Color.BLACK);
        lay.setPadding(30, 30, 30, 30);
        scroll.addView(lay);

        TextView tJudul = new TextView(this);
        tJudul.setText("SIGNAL XAUUSD PRO v6.0");
        tJudul.setTextColor(Color.parseColor("#FFD700"));
        tJudul.setTextSize(24);
        tJudul.setGravity(Gravity.CENTER);
        lay.addView(tJudul);

        TextView tSub = new TextView(this);
        tSub.setText("AUTO SIGNAL - TradingView");
        tSub.setTextColor(Color.parseColor("#00BFFF"));
        tSub.setTextSize(13);
        tSub.setGravity(Gravity.CENTER);
        lay.addView(tSub);

        swAuto = new Switch(this);
        swAuto.setText("AUTO MODE OFF");
        swAuto.setTextColor(Color.WHITE);
        lay.addView(swAuto);

        tvHarga = new TextView(this);
        tvHarga.setText("XAUUSD: -");
        tvHarga.setTextColor(Color.WHITE);
        tvHarga.setTextSize(26);
        tvHarga.setGravity(Gravity.CENTER);
        lay.addView(tvHarga);

        tvM15 = new TextView(this);
        tvM15.setText("M15 (Bos): -");
        tvM15.setTextColor(Color.parseColor("#FFD700"));
        tvM15.setTextSize(16);
        lay.addView(tvM15);

        tvM5 = new TextView(this);
        tvM5.setText("M5 (Entry): -");
        tvM5.setTextColor(Color.parseColor("#FFD700"));
        tvM5.setTextSize(16);
        lay.addView(tvM5);

        tvSignal = new TextView(this);
        tvSignal.setText("TUNGGU DULU");
        tvSignal.setTextColor(Color.RED);
        tvSignal.setTextSize(20);
        tvSignal.setGravity(Gravity.CENTER);
        lay.addView(tvSignal);

        tvTimer = new TextView(this);
        tvTimer.setText("Timer: 05:00");
        tvTimer.setTextColor(Color.LTGRAY);
        lay.addView(tvTimer);

        btnCari = new Button(this);
        btnCari.setText("CARI SIGNAL TRADINGVIEW");
        btnCari.setBackgroundColor(Color.parseColor("#FF6D00"));
        btnCari.setTextColor(Color.WHITE);
        lay.addView(btnCari);

        tvResult = new TextView(this);
        tvResult.setText("Belum ada signal.");
        tvResult.setTextColor(Color.WHITE);
        tvResult.setTextSize(15);
        lay.addView(tvResult);

        tvNote = new TextView(this);
        tvNote.setText("Menunggu Alert TradingView...");
        tvNote.setTextColor(Color.parseColor("#FFD700"));
        lay.addView(tvNote);

        TextView tChart = new TextView(this);
        tChart.setText("CHART TRADINGVIEW LIVE - XAUUSD M5");
        tChart.setTextColor(Color.WHITE);
        tChart.setTextSize(14);
        lay.addView(tChart);

        webChart = new WebView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 760);
        webChart.setLayoutParams(lp);
        lay.addView(webChart);

        setContentView(scroll);

        WebSettings ws = webChart.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        String html = "<html><head><meta name='viewport' content='width=device-width, initial-scale=1'></head><body style='margin:0;background:#000'><div id='tradingview_chart'></div><script src='https://s3.tradingview.com/tv.js'></script><script>new TradingView.widget({\"width\":\"100%\",\"height\":380,\"symbol\":\"OANDA:XAUUSD\",\"interval\":\"5\",\"timezone\":\"Asia/Makassar\",\"theme\":\"dark\",\"style\":\"1\",\"locale\":\"id\",\"toolbar_bg\":\"#000000\",\"enable_publishing\":false,\"container_id\":\"tradingview_chart\"});</script></body></html>";
        webChart.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);

        tvHarga.setText("Menunggu Alert TradingView...");
        ambilDariTradingView();
        btnCari.setOnClickListener(v -> ambilDariTradingView());
        swAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            autoOn = isChecked;
            swAuto.setText(isChecked ? "AUTO MODE ON" : "AUTO MODE OFF");
            if (autoOn) { Toast.makeText(this, "Auto ON - Cek TradingView tiap 10 detik", Toast.LENGTH_SHORT).show(); startAuto(); }
            else { Toast.makeText(this, "Auto OFF", Toast.LENGTH_SHORT).show(); stopAuto(); }
        });
    }

    void startAuto() {
        autoRunnable = new Runnable() {
            @Override public void run() { ambilDariTradingView(); if (autoOn) handler.postDelayed(this, 10000); }
        };
        handler.post(autoRunnable);
    }
    void stopAuto() { if (autoRunnable != null) handler.removeCallbacks(autoRunnable); }

    void ambilDariTradingView() {
        new Thread(() -> {
            try {
                URL url = new URL(FIREBASE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                if (sb.toString().equals("null") || sb.length() < 5) {
                    runOnUiThread(() -> tvNote.setText("Belum ada Alert dari TradingView. Pasang Alert BUY/SELL di TradingView dulu."));
                    return;
                }
                JSONObject obj = new JSONObject(sb.toString());
                double bid = obj.optDouble("bid", 0);
                String m5 = obj.optString("m5", "SIDEWAYS");
                String m15 = obj.optString("m15", "SIDEWAYS");
                String signal = obj.optString("signal", "TUNGGU");
                runOnUiThread(() -> { hargaLive = bid; updateViews(m15, m5, 0, 0, signal); });
            } catch (Exception e) {
                runOnUiThread(() -> tvNote.setText("Belum terhubung ke TradingView. Cek internet + Firebase."));
            }
        }).start();
    }

    void updateViews(String t15, String t5, double diffM15, double diffM5, String signalTV) {
        tvHarga.setText("XAUUSD TradingView: " + String.format("%.2f", hargaLive).replace(".", ","));
        tvM15.setText("M15 (Bos): " + t15);
        tvM5.setText("M5 (Entry): " + t5);
        double lot = 0.01;
        if (signalTV.equals("BUY") || (t15.equals("NAIK") && t5.equals("NAIK"))) {
            tvSignal.setText("SEARAH - SIAP BUY");
            tvSignal.setTextColor(Color.parseColor("#00FF88"));
            double sl = hargaLive - 3.50; double tp = hargaLive + 4.50;
            tvResult.setText("BUY di " + String.format("%.2f", hargaLive) + "\nSL: " + String.format("%.2f", sl) + " (-3.50)\nTP: " + String.format("%.2f", tp) + " (+4.50)\nLot: " + lot + " Tetap\nSumber: TradingView");
            tvNote.setText("Signal TradingView BUY - Entry di MT5 sekarang!");
            getar();
        } else if (signalTV.equals("SELL") || (t15.equals("TURUN") && t5.equals("TURUN"))) {
            tvSignal.setText("SEARAH - SIAP SELL");
            tvSignal.setTextColor(Color.parseColor("#00FF88"));
            double sl = hargaLive + 3.50; double tp = hargaLive - 4.50;
            tvResult.setText("SELL di " + String.format("%.2f", hargaLive) + "\nSL: " + String.format("%.2f", sl) + " (+3.50)\nTP: " + String.format("%.2f", tp) + " (-4.50)\nLot: " + lot + " Tetap\nSumber: TradingView");
            tvNote.setText("Signal TradingView SELL - Entry di MT5 sekarang!");
            getar();
        } else {
            tvSignal.setText("TIDAK SEARAH - TUNGGU DULU");
            tvSignal.setTextColor(Color.RED);
            tvResult.setText("M15: " + t15 + " | M5: " + t5 + "\nTunggu sampai searah dulu.\nHarga TradingView: " + String.format("%.2f", hargaLive));
            tvNote.setText("Menunggu Alert TradingView...");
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
