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
    void tunda(Runnable r){
        if(AgentService.instance==null){ Toast.makeText(this,"TANGAN BELUM NYAMBUNG",Toast.LENGTH_LONG).show(); return; }
        Toast.makeText(this,"Jalan dalam 3 detik, pindah aplikasi sekarang!",Toast.LENGTH_LONG).show();
        new Handler(getMainLooper()).postDelayed(r,3000);
    }
    Button tombol(LinearLayout l,String teks,Runnable r){
        Button b=new Button(this); b.setText(teks);
        b.setOnClickListener(v->tunda(r)); l.addView(b); return b;
    }
    protected void onCreate(Bundle b){
        super.onCreate(b);
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(60,80,60,60);
        TextView t=new TextView(this); t.setText("Difzxai Agent"); t.setTextSize(32); l.addView(t);
        status=new TextView(this); status.setTextSize(18); l.addView(status);
        Button b1=new Button(this); b1.setText("PASANG TANGAN (IZIN AKSESIBILITAS)");
        b1.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        l.addView(b1);
        DisplayMetrics m=getResources().getDisplayMetrics();
        int W=m.widthPixels,H=m.heightPixels;
        tombol(l,"TES TAP TENGAH",()->AgentService.instance.tap(W/2f,H/2f));
        tombol(l,"TES SWIPE KE ATAS (SCROLL)",()->AgentService.instance.swipe(W/2f,H*0.8f,W/2f,H*0.3f));
        tombol(l,"TES SWIPE KE BAWAH",()->AgentService.instance.swipe(W/2f,H*0.3f,W/2f,H*0.8f));
        tombol(l,"TES TOMBOL BACK",()->AgentService.instance.back());
        tombol(l,"TES TOMBOL HOME",()->AgentService.instance.home());
        tombol(l,"TES NGETIK: Halo dari Difzxai",()->
            Toast.makeText(this,"Ngetik: "+AgentService.instance.typeText("Halo dari Difzxai"),Toast.LENGTH_SHORT).show());
        setContentView(l);
    }
    protected void onResume(){ super.onResume();
        status.setText(AgentService.instance!=null?"Tangan AI: TERPASANG":"Tangan AI: BELUM TERPASANG");
    }
}
