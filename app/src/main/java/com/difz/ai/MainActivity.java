package com.difz.ai;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
public class MainActivity extends Activity {
    TextView status,log;
    EditText keyBox,cmdBox;
    void catat(String s){ runOnUiThread(()->log.append(s+"\n")); }
    protected void onCreate(Bundle b){
        super.onCreate(b);
        ScrollView sv=new ScrollView(this);
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(50,70,50,50);
        TextView t=new TextView(this); t.setText("Difzxai Agent"); t.setTextSize(30); l.addView(t);
        status=new TextView(this); status.setTextSize(17); l.addView(status);
        Button b1=new Button(this); b1.setText("PASANG TANGAN (AKSESIBILITAS)");
        b1.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        l.addView(b1);
        keyBox=new EditText(this); keyBox.setHint("Paste API key Gemini di sini");
        keyBox.setText(getSharedPreferences("d",0).getString("key",""));
        l.addView(keyBox);
        Button bk=new Button(this); bk.setText("SIMPAN API KEY");
        bk.setOnClickListener(v->{ getSharedPreferences("d",0).edit().putString("key",keyBox.getText().toString().trim()).apply();
            Toast.makeText(this,"API key kesimpen",Toast.LENGTH_SHORT).show(); });
        l.addView(bk);
        cmdBox=new EditText(this); cmdBox.setHint("Perintah, contoh: scroll ke bawah 2 kali");
        l.addView(cmdBox);
        Button run=new Button(this); run.setText("JALANKAN PERINTAH");
        run.setOnClickListener(v->jalankan(cmdBox.getText().toString()));
        l.addView(run);
        Button lihat=new Button(this); lihat.setText("TES MATA (BACA LAYAR)");
        lihat.setOnClickListener(v->{
            if(AgentService.instance==null){ Toast.makeText(this,"TANGAN BELUM NYAMBUNG",Toast.LENGTH_LONG).show(); return; }
            log.setText(AgentService.instance.readScreen());
        });
        l.addView(lihat);
        log=new TextView(this); log.setTextSize(14); l.addView(log);
        sv.addView(l); setContentView(sv);
    }
    protected void onResume(){ super.onResume();
        status.setText(AgentService.instance!=null?"Tangan AI: TERPASANG":"Tangan AI: BELUM TERPASANG");
    }
    void jalankan(String perintah){
        String key=getSharedPreferences("d",0).getString("key","");
        if(key.isEmpty()){ Toast.makeText(this,"Isi API key dulu",Toast.LENGTH_LONG).show(); return; }
        if(AgentService.instance==null){ Toast.makeText(this,"TANGAN BELUM NYAMBUNG",Toast.LENGTH_LONG).show(); return; }
        log.setText("Mulai: "+perintah+"\n");
        Toast.makeText(this,"Pindah ke aplikasi tujuan, mulai 5 detik lagi!",Toast.LENGTH_LONG).show();
        new Thread(()->{
            try{ Thread.sleep(5000);
                DisplayMetrics m=getResources().getDisplayMetrics();
                for(int langkah=1;langkah<=12;langkah++){
                    String layar=AgentService.instance.readScreen();
                    String prompt="Kamu agen pengendali HP Android. Ukuran layar "+m.widthPixels+"x"+m.heightPixels+
                    ".\nPerintah user: "+perintah+"\nIni langkah ke-"+langkah+
                    ".\nIsi layar sekarang:\n"+layar+
                    "\nBalas HANYA satu JSON tanpa markdown, pilih satu:\n"+
                    "{\"aksi\":\"tap\",\"x\":500,\"y\":800}\n"+
                    "{\"aksi\":\"swipe_atas\"} {\"aksi\":\"swipe_bawah\"}\n"+
                    "{\"aksi\":\"back\"} {\"aksi\":\"home\"}\n"+
                    "{\"aksi\":\"ketik\",\"teks\":\"halo\"}\n"+
                    "{\"aksi\":\"selesai\",\"pesan\":\"sudah beres\"}";
                    String jawab=tanyaGemini(key,prompt);
                    catat("Langkah "+langkah+": "+jawab);
                    JSONObject a=new JSONObject(jawab.substring(jawab.indexOf("{"),jawab.lastIndexOf("}")+1));
                    String aksi=a.getString("aksi");
                    if(aksi.equals("selesai")){ catat("SELESAI: "+a.optString("pesan")); break; }
                    else if(aksi.equals("tap")) AgentService.instance.tap(a.getInt("x"),a.getInt("y"));
                    else if(aksi.equals("swipe_atas")) AgentService.instance.swipe(m.widthPixels/2f,m.heightPixels*0.8f,m.widthPixels/2f,m.heightPixels*0.3f);
                    else if(aksi.equals("swipe_bawah")) AgentService.instance.swipe(m.widthPixels/2f,m.heightPixels*0.3f,m.widthPixels/2f,m.heightPixels*0.8f);
                    else if(aksi.equals("back")) AgentService.instance.back();
                    else if(aksi.equals("home")) AgentService.instance.home();
                    else if(aksi.equals("ketik")) AgentService.instance.typeText(a.optString("teks"));
                    Thread.sleep(2500);
                }
            }catch(Exception e){ catat("ERROR: "+e.getMessage()); }
        }).start();
    }
    String tanyaGemini(String key,String prompt)throws Exception{
        URL u=new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="+key);
        HttpURLConnection c=(HttpURLConnection)u.openConnection();
        c.setRequestMethod("POST"); c.setDoOutput(true);
        c.setRequestProperty("Content-Type","application/json");
        JSONObject body=new JSONObject();
        body.put("contents",new JSONArray().put(new JSONObject()
            .put("parts",new JSONArray().put(new JSONObject().put("text",prompt)))));
        OutputStream o=c.getOutputStream(); o.write(body.toString().getBytes("UTF-8")); o.close();
        BufferedReader r=new BufferedReader(new InputStreamReader(
            c.getResponseCode()<400?c.getInputStream():c.getErrorStream()));
        StringBuilder s=new StringBuilder(); String baris;
        while((baris=r.readLine())!=null) s.append(baris);
        JSONObject resp=new JSONObject(s.toString());
        if(resp.has("error")) throw new Exception(resp.getJSONObject("error").optString("message"));
        return resp.getJSONArray("candidates").getJSONObject(0)
            .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
    }
}
