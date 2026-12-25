package com.difz.ai;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(60, 60, 60, 60);
        layout.setBackgroundColor(Color.parseColor("#0B1220"));

        TextView title = new TextView(this);
        title.setText("DIFZXAI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(36);
        title.setGravity(Gravity.CENTER);

        TextView status = new TextView(this);
        status.setText("AI Agent siap dibangun");
        status.setTextColor(Color.parseColor("#8AB4FF"));
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 30, 0, 60);

        Button start = new Button(this);
        start.setText("MULAI KERJA");
        start.setOnClickListener(v ->
            Toast.makeText(this, "Tangan AI belum dipasang", Toast.LENGTH_SHORT).show()
        );

        layout.addView(title);
        layout.addView(status);
        layout.addView(start);
        setContentView(layout);
    }
}
