package com.example.signalxauusdpro;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.os.Bundle;
import android.content.Context;
import android.content.pm.PackageManager;
import android.Manifest;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private EditText pricesInput;
    private TextView result, details;
    private static final String CHANNEL = "xauusd_signals";

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        createChannel();
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 22);
        }

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(28, 32, 28, 28);
        page.setBackgroundColor(Color.rgb(13, 25, 42));

        TextView title = new TextView(this);
        title.setText("SIGNAL XAUUSD PRO");
        title.setTextColor(Color.WHITE); title.setTextSize(24); title.setGravity(Gravity.CENTER);
        page.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("SCALPING M5 • EXNESS • SEMI OTOMATIS");
        subtitle.setTextColor(Color.LTGRAY); subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 24); page.addView(subtitle, matchWrap());

        TextView guide = new TextView(this);
        guide.setText("Masukkan minimal 22 harga penutupan M5 terbaru, dari yang PALING LAMA ke PALING BARU, pisahkan dengan koma.");
        guide.setTextColor(Color.WHITE); guide.setTextSize(14);
        page.addView(guide, matchWrap());

        pricesInput = new EditText(this);
        pricesInput.setHint("Contoh: 2320.1,2321.0,2320.6,...");
        pricesInput.setHintTextColor(Color.GRAY);
        pricesInput.setTextColor(Color.BLACK);
        pricesInput.setTextSize(14);
        pricesInput.setGravity(Gravity.TOP);
        pricesInput.setMinLines(4);
        pricesInput.setPadding(16, 14, 16, 14);
        pricesInput.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams ip = matchWrap(); ip.setMargins(0, 14, 0, 14);
        page.addView(pricesInput, ip);

        Button analyze = new Button(this);
        analyze.setText("ANALISIS SINYAL");
        page.addView(analyze, matchWrap());

        result = new TextView(this);
        result.setText("MENUNGGU DATA HARGA");
        result.setTextColor(Color.YELLOW); result.setTextSize(22);
        result.setGravity(Gravity.CENTER); result.setPadding(0, 26, 0, 12);
        page.addView(result, matchWrap());

        details = new TextView(this);
        details.setTextColor(Color.WHITE); details.setTextSize(15);
        details.setLineSpacing(8, 1f);
        page.addView(details, matchWrap());

        TextView note = new TextView(this);
        note.setText("\nCatatan: ini prototipe analisis manual. Harga tidak diambil otomatis dari Exness/MT5. Sinyal bukan jaminan profit; periksa spread, volatilitas, dan konfirmasi chart sebelum transaksi.");
        note.setTextColor(Color.LTGRAY); note.setTextSize(12);
        page.addView(note, matchWrap());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);

        analyze.setOnClickListener(v -> analyzePrices());
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private void analyzePrices() {
        try {
            String raw = pricesInput.getText().toString().trim();
            String[] parts = raw.split("[,;\\s]+");
            List<Double> p = new ArrayList<>();
            for (String s : parts) if (!s.trim().isEmpty()) p.add(Double.parseDouble(s.trim()));
            if (p.size() < 22) {
                result.setText("DATA BELUM CUKUP");
                details.setText("Masukkan minimal 22 harga penutupan M5.");
                return;
            }
            double e9 = ema(p, 9), e21 = ema(p, 21);
            double rsi = rsi(p, 14);
            double last = p.get(p.size()-1);
            double atrProxy = averageAbsChange(p, 14);
            String signal = "WAIT";
            String reason = "Belum ada keselarasan indikator.";
            if (e9 > e21 && rsi >= 52 && rsi <= 68 && last > e9) {
                signal = "BUY"; reason = "EMA 9 di atas EMA 21, RSI mendukung momentum naik.";
            } else if (e9 < e21 && rsi >= 32 && rsi <= 48 && last < e9) {
                signal = "SELL"; reason = "EMA 9 di bawah EMA 21, RSI mendukung momentum turun.";
            }
            double slDist = Math.max(atrProxy * 2.0, last * 0.0008);
            double sl = signal.equals("BUY") ? last - slDist : last + slDist;
            double tp1 = signal.equals("BUY") ? last + slDist : last - slDist;
            double tp2 = signal.equals("BUY") ? last + slDist*1.5 : last - slDist*1.5;
            result.setText(signal.equals("WAIT") ? "WAIT • TIDAK ADA SINYAL" : signal + " • KANDIDAT SINYAL");
            result.setTextColor(signal.equals("BUY") ? Color.rgb(74,222,128) :
                    signal.equals("SELL") ? Color.rgb(248,113,113) : Color.YELLOW);
            details.setText(String.format(Locale.US,
                "Harga terakhir: %.2f\nEMA 9: %.2f\nEMA 21: %.2f\nRSI 14: %.1f\n\n%s\n\n" +
                "Rencana level (perkiraan):\nEntry: %.2f\nStop Loss: %.2f\nTP1: %.2f\nTP2: %.2f\n\n" +
                "Konfirmasi manual wajib. Level dihitung dari volatilitas sederhana, bukan ATR broker.",
                last, e9, e21, rsi, reason, last, sl, tp1, tp2));
            if (!signal.equals("WAIT")) sendNotification(signal, last);
        } catch (Exception ex) {
            result.setText("FORMAT DATA SALAH");
            details.setText("Gunakan angka harga dipisahkan koma. Contoh: 2320.1, 2321.0, 2320.6");
        }
    }

    private double ema(List<Double> x, int period) {
        double k = 2.0 / (period + 1), value = x.get(0);
        for (int i=1; i<x.size(); i++) value = x.get(i)*k + value*(1-k);
        return value;
    }

    private double rsi(List<Double> x, int period) {
        double gain=0, loss=0;
        int start = Math.max(1, x.size()-period);
        for (int i=start; i<x.size(); i++) {
            double d=x.get(i)-x.get(i-1);
            if (d>0) gain += d; else loss -= d;
        }
        if (loss == 0) return 100;
        double rs = gain/loss;
        return 100 - (100/(1+rs));
    }

    private double averageAbsChange(List<Double> x, int period) {
        double sum=0; int count=0;
        for (int i=Math.max(1, x.size()-period); i<x.size(); i++) {
            sum += Math.abs(x.get(i)-x.get(i-1)); count++;
        }
        return count == 0 ? 0 : sum/count;
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(CHANNEL, "XAUUSD Signal", NotificationManager.IMPORTANCE_HIGH);
            ((NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(c);
        }
    }

    private void sendNotification(String signal, double price) {
        NotificationManager nm = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
        android.app.Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new android.app.Notification.Builder(this, CHANNEL)
            : new android.app.Notification.Builder(this);
        b.setSmallIcon(android.R.drawable.ic_dialog_info)
         .setContentTitle("XAUUSD " + signal + " candidate")
         .setContentText(String.format(Locale.US, "Harga terakhir %.2f — periksa konfirmasi chart", price))
         .setAutoCancel(true);
        nm.notify((int)System.currentTimeMillis(), b.build());
    }
}
