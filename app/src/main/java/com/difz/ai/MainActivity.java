package com.difz.ai;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.widget.*;
public class MainActivity extends Activity {
    TextView status;
    protected void onCreate(Bundle b){
        super.onCreate(b);
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(60,80,60,60);
        TextView t=new TextView(this); t.setText("Difzxai Agent"); t.setTextSize(32); l.addView(t);
        status=new TextView(this); status.setTextSize(18); l.addView(status);
        Button b1=new Button(this); b1.setText("PASANG TANGAN (IZIN AKSESIBILITAS)");
        b1.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        l.addView(b1);
        Button b2=new Button(this); b2.setText("TES TAP DI TENGAH LAYAR (3 DETIK)");
        b2.setOnClickListener(v->{
            if(AgentService.instance==null){ Toast.makeText(this,"TANGAN BELUM NYAMBUNG",Toast.LENGTH_LONG).show(); return; }
            Toast.makeText(this,"Tap dalam 3 detik, pencet Home sekarang!",Toast.LENGTH_LONG).show();
            new Handler(getMainLooper()).postDelayed(()->{
                DisplayMetrics m=getResources().getDisplayMetrics();
                AgentService.instance.tap(m.widthPixels/2f,m.heightPixels/2f);
            },3000);
        });
        l.addView(b2);
        setContentView(l);
    }
    protected void onResume(){ super.onResume();
        status.setText(AgentService.instance!=null?"Tangan AI: TERPASANG":"Tangan AI: BELUM TERPASANG");
    }
}
