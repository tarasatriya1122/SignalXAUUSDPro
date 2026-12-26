package com.signalxauusdpro;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView textView = new TextView(this);
        textView.setText("Signal XAUUSD Pro\n\nBUY / SELL Signal\n\nVersi 1.0 - Siap Build");
        textView.setTextSize(24f);
        textView.setPadding(50, 100, 50, 50);
        setContentView(textView);
    }
}
