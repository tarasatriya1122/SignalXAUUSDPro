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
import android.widget.Toast;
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

    // GANTI DENGAN LINK FIREBASE KAMU - INI YANG DIISI ALERT TRADINGVIEW
    String FIREBASE_URL = "https://signal-xau-default-rtdb.firebaseio.com/harga.json";

    double hargaLive = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webChart = findViewById(R.id.webChart);
        tvHarga = findViewById(R.id.tvHarga);
        tvM15 = findViewById(R.id.tvM15);
        tvM5 = findViewById(R.id.tvM5);
        tvSignal = findViewById(R.id.tvSignal);
        tvResult = findViewById(R.id.tvResult);
        tvTimer = findViewById(R.id.tvTimer);
        tvNote = findViewById(R.id.tvNote);
        btnCari = findViewById(R.id.btnCari);
        swAuto = findViewById(R.id.swAuto);

        // 1. LOAD CHART TRADINGVIEW LANGSUNG DI DALAM APLIKASI
        loadTradingViewChart();

        tvHarga.setText("Menunggu Alert TradingView...");
        tvNote.setText("Pasang Alert di TradingView dulu ya");

        // 2. CEK HARGA DARI TRADINGVIEW (LEWAT FIREBASE)
        ambilDariTradingView();

        btnCari.setOnClickListener(v -> ambilDariTradingView());

        swAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            autoOn = isChecked;
            if (autoOn) {
                Toast.makeText(this, "Auto Mode ON - Cek TradingView tiap 10 detik", Toast.LENGTH_SHORT).show();
                startAuto();
            } else {
                Toast.makeText(this, "Auto Mode OFF", Toast.LENGTH_SHORT).show();
                stopAuto();
            }
        });
    }

    // ===== CHART TRADINGVIEW XAUUSD M5 LIVE =====
    void loadTradingViewChart() {
        WebSettings ws = webChart.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        String html = "<html><head><meta name='viewport' content='width=device-width, initial-scale=1'></head><body style='margin:0;background:#000'>"
            + "<div class='tradingview-widget-container'><div id='tradingview_chart'></div>"
            + "<script src='https://s3.tradingview.com/tv.js'></script>"
            + "<script>new TradingView.widget({\"width\":\"100%\",\"height\":380,\"symbol\":\"OANDA:XAUUSD\",\"interval\":\"5\",\"timezone\":\"Asia/Makassar\",\"theme\":\"dark\",\"style\":\"1\",\"locale\":\"id\",\"toolbar_bg\":\"#000000\",\"enable_publishing\":false,\"hide_top_toolbar\":false,\"allow_symbol_change\":false,\"container_id\":\"tradingview_chart\"});</script>"
            + "</div></body></html>";
        webChart.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
    }

    void startAuto() {
        autoRunnable = new Runnable() {
            @Override
            public void run() {
                ambilDariTradingView();
                if (autoOn) handler.postDelayed(this, 10000);
            }
        };
        handler.post(autoRunnable);
    }

    void stopAuto() {
        if (autoRunnable != null) handler.removeCallbacks(autoRunnable);
    }

    // ===== AMBIL SIGNAL DARI TRADINGVIEW (VIA FIREBASE) =====
    // TradingView Alert kirim JSON: {"bid":3636.80,"m5":"NAIK","m15":"NAIK","signal":"BUY"}
    void ambilDariTradingView() {
        new Thread(() -> {
            try {
                URL url = new URL(FIREBASE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                // Kalau Firebase masih kosong (belum ada alert TradingView)
                if (sb.toString().equals("null") || sb.length() < 5) {
                    runOnUiThread(() -> {
                        tvNote.setText("Belum ada Alert dari TradingView. Pasang Alert BUY/SELL di TradingView dulu.");
                    });
                    return;
                }

                JSONObject obj = new JSONObject(sb.toString());
                double bid = obj.optDouble("bid", 0);
                String m5 = obj.optString("m5", "SIDEWAYS");
                String m15 = obj.optString("m15", "SIDEWAYS");
                String signal = obj.optString("signal", "TUNGGU");

                // Hitung diff buat tampilan (dari harga sebelumnya)
                double diffM5 = 0;
                double diffM15 = 0;
                if (hargaLive != 0) {
                    diffM5 = bid - hargaLive;
                    diffM15 = bid - hargaLive;
                }

                runOnUiThread(() -> {
                    hargaLive = bid;
                    updateViews(m15, m5, diffM15, diffM5, signal);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    tvNote.setText("Belum terhubung ke TradingView. Cek internet + Firebase. Error: " + e.getMessage());
                });
            }
        }).start();
    }

    void updateViews(String t15, String t5, double diffM15, double diffM5, String signalTV) {
        tvHarga.setText("XAUUSD TradingView: " + String.format("%.2f", hargaLive).replace(".", ","));
        tvM15.setText("M15 (Bos): " + t15 + " (" + String.format("%+.2f", diffM15) + ")");
        tvM5.setText("M5 (Entry): " + t5 + " (" + String.format("%+.2f", diffM5) + ")");

        // Balance dibuang - Lot tetap 0.01
        double lot = 0.01;

        // Prioritas: Signal dari TradingView Alert
        if (signalTV.equals("BUY") || (t15.equals("NAIK") && t5.equals("NAIK"))) {
            tvSignal.setText("✅ SEARAH - SIAP BUY");
            tvSignal.setTextColor(0xFF00FF88);
            double sl = hargaLive - 3.50;
            double tp = hargaLive + 4.50;
            tvResult.setText("BUY di " + String.format("%.2f", hargaLive) + "\nSL: " + String.format("%.2f", sl) + " (-3.50)\nTP: " + String.format("%.2f", tp) + " (+4.50)\nLot: " + lot + " Tetap\nSumber: TradingView");
            tvNote.setText("✅ Signal TradingView BUY - Entry di MT5 sekarang!");
            getar();
        } else if (signalTV.equals("SELL") || (t15.equals("TURUN") && t5.equals("TURUN"))) {
            tvSignal.setText("✅ SEARAH - SIAP SELL");
            tvSignal.setTextColor(0xFF00FF88);
            double sl = hargaLive + 3.50;
            double tp = hargaLive - 4.50;
            tvResult.setText("SELL di " + String.format("%.2f", hargaLive) + "\nSL: " + String.format("%.2f", sl) + " (+3.50)\nTP: " + String.format("%.2f", tp) + " (-4.50)\nLot: " + lot + " Tetap\nSumber: TradingView");
            tvNote.setText("✅ Signal TradingView SELL - Entry di MT5 sekarang!");
            getar();
        } else {
            tvSignal.setText("❌ TIDAK SEARAH - TUNGGU DULU");
            tvSignal.setTextColor(0xFFFF4444);
            tvResult.setText("M15: " + t15 + " | M5: " + t5 + "\nTunggu sampai searah dulu.\nHarga TradingView: " + String.format("%.2f", hargaLive));
            tvNote.setText("Menunggu Alert TradingView...");
        }
        mulaiTimer();
    }

    void mulaiTimer() {
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(300000, 1000) {
            public void onTick(long millisUntilFinished) {
                long m = millisUntilFinished / 60000;
                long d = (millisUntilFinished % 60000) / 1000;
                tvTimer.setText("Timer: " + String.format("%02d:%02d", m, d) + " - Belum Entry");
            }
            public void onFinish() {
                tvTimer.setText("Timer: 00:00 - TUTUP / CEK ULANG");
            }
        }.start();
    }

    void getar() {
        try {
            Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v != null) v.vibrate(300);
        } catch (Exception e) {}
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAuto();
        if (timer != null) timer.cancel();
    }
}
