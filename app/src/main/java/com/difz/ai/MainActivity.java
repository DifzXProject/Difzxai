package com.difz.ai;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
package com.difz.ai;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    TextView status;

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

        status = new TextView(this);
        status.setTextColor(Color.parseColor("#8AB4FF"));
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 30, 0, 60);

        Button izin = new Button(this);
        izin.setText("PASANG TANGAN (IZIN AKSESIBILITAS)");
        izin.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        );

        Button tes = new Button(this);
        tes.setText("TES TAP DI TENGAH LAYAR");
        tes.setOnClickListener(v -> {
            if (AgentService.instance != null) {
                int w = getResources().getDisplayMetrics().widthPixels;
                int h = getResources().getDisplayMetrics().heightPixels;
                AgentService.instance.tap(w / 2f, h / 2f);
            }
        });

        layout.addView(title);
        layout.addView(status);
        layout.addView(izin);
        layout.addView(tes);
        setContentView(layout);
    }

    @Override
    protected void onResume() {
        super.onResume();
        status.setText(AgentService.instance != null
            ? "Tangan AI: TERPASANG"
            : "Tangan AI: BELUM DIPASANG");
    }
}
