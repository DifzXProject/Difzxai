package com.difz.ai;
import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.*;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
public class MainActivity extends Activity {
    TextView status,log;
    EditText keyBox,cmdBox;
    Spinner targetBox;
    ImageView fotoView;
    String fotoBase64="";
    void catat(String s){ runOnUiThread(()->log.append(s+"\n")); }
    GradientDrawable kotak(int isi,int garis){
        GradientDrawable g=new GradientDrawable();
        g.setColor(isi); g.setStroke(3,garis); g.setCornerRadius(18);
        return g;
    }
    Button tombol(String teks){
        Button b=new Button(this); b.setText(teks);
        b.setTextColor(Color.WHITE); b.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);
        b.setBackground(kotak(Color.BLACK,Color.WHITE));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,140);
        p.setMargins(0,12,0,12); b.setLayoutParams(p);
        return b;
    }
    EditText isian(String hint){
        EditText e=new EditText(this); e.setHint(hint);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.GRAY);
        e.setTypeface(Typeface.MONOSPACE);
        e.setBackground(kotak(Color.rgb(18,18,18),Color.WHITE));
        e.setPadding(35,35,35,35);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,12,0,12); e.setLayoutParams(p);
        return e;
    }
    TextView tulisan(String teks,int ukuran){
        TextView t=new TextView(this); t.setText(teks); t.setTextSize(ukuran);
        t.setTextColor(Color.WHITE); t.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);
        return t;
    }
    protected void onCreate(Bundle b){
        super.onCreate(b);
        ScrollView sv=new ScrollView(this);
        sv.setBackgroundColor(Color.BLACK);
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(50,70,50,50);
        l.addView(tulisan("DIFZXAI",38));
        l.addView(tulisan("// AGENT // SKETCHWARE BUILDER",14));
        status=tulisan("",16); l.addView(status);
        Button b1=tombol("[ PASANG TANGAN ]");
        b1.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        l.addView(b1);
        keyBox=isian("API KEY GEMINI");
        keyBox.setText(getSharedPreferences("d",0).getString("key",""));
        l.addView(keyBox);
        Button bk=tombol("[ SIMPAN API KEY ]");
        bk.setOnClickListener(v->{ getSharedPreferences("d",0).edit().putString("key",keyBox.getText().toString().trim()).apply();
            Toast.makeText(this,"API KEY KESIMPEN",Toast.LENGTH_SHORT).show(); });
        l.addView(bk);
        l.addView(tulisan("BUAT APK PAKAI:",15));
        targetBox=new Spinner(this);
        targetBox.setBackground(kotak(Color.WHITE,Color.WHITE));
        targetBox.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
            new String[]{"Sketchware","Sketchware Pro","AIDE","Lainnya"}));
        l.addView(targetBox);
        Button bf=tombol("[ PILIH FOTO REFERENSI ]");
        bf.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("image/*"); startActivityForResult(i,1);
        });
        l.addView(bf);
        fotoView=new ImageView(this);
        fotoView.setLayoutParams(new LinearLayout.LayoutParams(-1,500));
        fotoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        l.addView(fotoView);
        cmdBox=isian("PERINTAH: buatkan tampilan kayak foto referensi");
        l.addView(cmdBox);
        Button run=tombol("[ JALANKAN PERINTAH ]");
        run.setTextColor(Color.BLACK); run.setBackground(kotak(Color.WHITE,Color.WHITE));
        run.setOnClickListener(v->jalankan(cmdBox.getText().toString()));
        l.addView(run);
        Button lihat=tombol("[ TES MATA ]");
        lihat.setOnClickListener(v->{
            if(AgentService.instance==null){ Toast.makeText(this,"TANGAN BELUM NYAMBUNG",Toast.LENGTH_LONG).show(); return; }
            log.setText(AgentService.instance.readScreen());
        });
        l.addView(lihat);
        log=tulisan("",13); l.addView(log);
        sv.addView(l); setContentView(sv);
    }
    protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(req==1&&res==RESULT_OK&&data!=null){
            try{
                Uri u=data.getData();
                InputStream in=getContentResolver().openInputStream(u);
                Bitmap bm=BitmapFactory.decodeStream(in); in.close();
                fotoView.setImageBitmap(bm);
                Bitmap kecil=Bitmap.createScaledBitmap(bm,800,bm.getHeight()*800/bm.getWidth(),true);
                ByteArrayOutputStream o=new ByteArrayOutputStream();
                kecil.compress(Bitmap.CompressFormat.JPEG,80,o);
                fotoBase64=Base64.encodeToString(o.toByteArray(),Base64.NO_WRAP);
                Toast.makeText(this,"FOTO REFERENSI MASUK",Toast.LENGTH_SHORT).show();
            }catch(Exception e){ Toast.makeText(this,"Gagal baca foto: "+e.getMessage(),Toast.LENGTH_LONG).show(); }
        }
    }
    protected void onResume(){ super.onResume();
        status.setText(AgentService.instance!=null?"> TANGAN: TERPASANG":"> TANGAN: BELUM TERPASANG");
    }
    void jalankan(String perintah){
        String key=getSharedPreferences("d",0).getString("key","");
        String target=targetBox.getSelectedItem().toString();
        if(key.isEmpty()){ Toast.makeText(this,"ISI API KEY DULU",Toast.LENGTH_LONG).show(); return; }
        if(AgentService.instance==null){ Toast.makeText(this,"TANGAN BELUM NYAMBUNG",Toast.LENGTH_LONG).show(); return; }
        log.setText("Mulai di "+target+": "+perintah+"\n");
        Toast.makeText(this,"Buka "+target+", mulai 5 detik lagi!",Toast.LENGTH_LONG).show();
        new Thread(()->{
            try{ Thread.sleep(5000);
                DisplayMetrics m=getResources().getDisplayMetrics();
                for(int langkah=1;langkah<=30;langkah++){
                    String layar=AgentService.instance.readScreen();
                    String prompt="Kamu agen pengendali HP Android untuk membuat APK memakai aplikasi "+target+
                    ". Ukuran layar "+m.widthPixels+"x"+m.heightPixels+
                    ".\nPerintah user: "+perintah+"\nIni langkah ke-"+langkah+
                    (fotoBase64.isEmpty()?"":"\nFoto yang dilampirkan adalah referensi tampilan target yang harus dibuat.")+
                    "\nIsi layar sekarang:\n"+layar+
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
        URL u=new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key="+key);
        HttpURLConnection c=(HttpURLConnection)u.openConnection();
        c.setRequestMethod("POST"); c.setDoOutput(true);
        c.setRequestProperty("Content-Type","application/json");
        JSONArray parts=new JSONArray();
        parts.put(new JSONObject().put("text",prompt));
        if(!fotoBase64.isEmpty())
            parts.put(new JSONObject().put("inline_data",new JSONObject()
                .put("mime_type","image/jpeg").put("data",fotoBase64)));
        JSONObject body=new JSONObject();
        body.put("contents",new JSONArray().put(new JSONObject().put("parts",parts)));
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
