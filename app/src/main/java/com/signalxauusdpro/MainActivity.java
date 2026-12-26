package com.signalxauusdpro;

import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    TextView tvPrice, tvSignal, tvResult;
    EditText etBalance, etEntry;
    double price = 3636.88;
    Handler handler = new Handler();
    Random random = new Random();

        @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.parseColor("#0A0E17"));
        layout.setPadding(40, 100, 40, 40);

        TextView title = new TextView(this);
        title.setText("SIGNAL XAUUSD PRO v2.0");
        title.setTextSize(24f);
        title.setTextColor(Color.parseColor("#FFD700"));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 20);
        layout.addView(title);

        tvPrice = new TextView(this);
        tvPrice.setText("XAUUSD: 3636.88");
        tvPrice.setTextSize(32f);
        tvPrice.setTextColor(Color.WHITE);
        tvPrice.setGravity(Gravity.CENTER);
        tvPrice.setPadding(0, 20, 0, 5);
        layout.addView(tvPrice);

        TextView tvLive = new TextView(this);
        tvLive.setText("● LIVE - Update tiap detik");
        tvLive.setTextColor(Color.GREEN);
        tvLive.setGravity(Gravity.CENTER);
        tvLive.setPadding(0, 0, 0, 30);
        layout.addView(tvLive);

        // Input Balance
        TextView lbBal = new TextView(this);
        lbBal.setText("Balance USD:");
        lbBal.setTextColor(Color.WHITE);
        layout.addView(lbBal);

        etBalance = new EditText(this);
        etBalance.setText("27");
        etBalance.setTextColor(Color.WHITE);
        etBalance.setHintTextColor(Color.GRAY);
        layout.addView(etBalance);

        // Input Entry
        TextView lbEntry = new TextView(this);
        lbEntry.setText("Harga Entry:");
        lbEntry.setTextColor(Color.WHITE);
        layout.addView(lbEntry);

        etEntry = new EditText(this);
        etEntry.setText("3636.88");
        etEntry.setTextColor(Color.WHITE);
        layout.addView(etEntry);

        // Tombol BUY / SELL
        LinearLayout rowBtn = new LinearLayout(this);
        rowBtn.setOrientation(LinearLayout.HORIZONTAL);
        rowBtn.setPadding(0, 30, 0, 20);

        Button btnBuy = new Button(this);
        btnBuy.setText("BUY ▲");
        btnBuy.setBackgroundColor(Color.parseColor("#00C853"));
        btnBuy.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p1.setMargins(0, 0, 10, 0);
        btnBuy.setLayoutParams(p1);

        Button btnSell = new Button(this);
        btnSell.setText("SELL ▼");
        btnSell.setBackgroundColor(Color.parseColor("#D50000"));
        btnSell.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p2.setMargins(10, 0, 0, 0);
        btnSell.setLayoutParams(p2);

        rowBtn.addView(btnBuy);
        rowBtn.addView(btnSell);
        layout.addView(rowBtn);

        // Hasil Signal
        tvSignal = new TextView(this);
        tvSignal.setText("Klik BUY atau SELL");
        tvSignal.setTextSize(20f);
        tvSignal.setTextColor(Color.YELLOW);
        tvSignal.setGravity(Gravity.CENTER);
        tvSignal.setPadding(0, 20, 0, 10);
        layout.addView(tvSignal);

        tvResult = new TextView(this);
        tvResult.setText("");
        tvResult.setTextSize(16f);
        tvResult.setTextColor(Color.WHITE);
        tvResult.setPadding(0, 10, 0, 0);
        layout.addView(tvResult);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0A0E17"));
        scroll.setFillViewport(true);
        scroll.addView(layout);
        setContentView(scroll);
        
        btnBuy.setOnClickListener(v -> showSignal(true));
        btnSell.setOnClickListener(v -> showSignal(false));

        // Harga jalan tiap 1 detik
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                price += (random.nextDouble() - 0.48) * 1.5;
                tvPrice.setText(String.format("XAUUSD: %.2f", price));
                handler.postDelayed(this, 1000);
            }
        }, 1000);
    }

    void showSignal(boolean isBuy) {
        try {
            double bal = Double.parseDouble(etBalance.getText().toString());
            double entry = Double.parseDouble(etEntry.getText().toString());
            double sl, tp1, tp2;
            double lot = 0.01;
            if (bal >= 100) lot = 0.02;
            if (bal >= 500) lot = 0.05;
            if (bal >= 1000) lot = 0.10;

            if (isBuy) {
                sl = entry - 8;
                tp1 = entry + 10;
                tp2 = entry + 18;
                tvSignal.setText("SIGNAL: BUY ▲");
                tvSignal.setTextColor(Color.parseColor("#00E676"));
            } else {
                sl = entry + 8;
                tp1 = entry - 10;
                tp2 = entry - 18;
                tvSignal.setText("SIGNAL: SELL ▼");
                tvSignal.setTextColor(Color.parseColor("#FF5252"));
            }
            String hasil = String.format(
                "Entry: %.2f\nSL: %.2f (Risk $%.2f)\nTP1: %.2f\nTP2: %.2f\n\nLot Aman: %.2f\nBalance: $%.2f\n\nAturan: Geser SL ke Entry kalau profit $5",
                entry, sl, 8 * lot * 100, tp1, tp2, lot, bal);
            tvResult.setText(hasil);
        } catch (Exception e) {
            tvResult.setText("Isi Balance & Entry dulu!");
        }
    }
}
