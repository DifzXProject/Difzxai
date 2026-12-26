package com.difz.ai;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Intent;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.Toast;
public class AgentService extends AccessibilityService {
    public static AgentService instance;
    Button tombol;
    public void onServiceConnected(){
        instance=this;
        Toast.makeText(this,"Tangan nyambung!",Toast.LENGTH_SHORT).show();
        tampilkanPanel();
    }
    void tampilkanPanel(){
        if(tombol!=null) return;
        tombol=new Button(this);
        tombol.setText("AI");
        tombol.setOnClickListener(v->{
            Intent i=new Intent(this,MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });
        WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(
            180,180,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.END;
        p.x=20; p.y=300;
        wm.addView(tombol,p);
    }
    public void onAccessibilityEvent(AccessibilityEvent e){}
    public void onInterrupt(){}
    public boolean onUnbind(Intent i){
        instance=null;
        if(tombol!=null){ ((WindowManager)getSystemService(WINDOW_SERVICE)).removeView(tombol); tombol=null; }
        return super.onUnbind(i);
    }
    void gesture(Path p,int dur,String nama){
        GestureDescription g=new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(p,0,dur)).build();
        dispatchGesture(g,new GestureResultCallback(){
            public void onCompleted(GestureDescription g){ Toast.makeText(AgentService.this,nama+" BERHASIL",Toast.LENGTH_SHORT).show(); }
            public void onCancelled(GestureDescription g){ Toast.makeText(AgentService.this,nama+" DIBATALKAN",Toast.LENGTH_SHORT).show(); }
        },null);
    }
    public void tap(float x,float y){ Path p=new Path(); p.moveTo(x,y); gesture(p,100,"TAP"); }
    public void swipe(float x1,float y1,float x2,float y2){
        Path p=new Path(); p.moveTo(x1,y1); p.lineTo(x2,y2); gesture(p,400,"SWIPE");
    }
    public void back(){ performGlobalAction(GLOBAL_ACTION_BACK); }
    public void home(){ performGlobalAction(GLOBAL_ACTION_HOME); }
    public boolean typeText(String teks){
        AccessibilityNodeInfo n=getRootInActiveWindow();
        if(n==null) return false;
        AccessibilityNodeInfo f=n.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if(f==null) return false;
        Bundle b=new Bundle();
        b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,teks);
        return f.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b);
    }
    public String readScreen(){
        StringBuilder s=new StringBuilder();
        AccessibilityNodeInfo n=getRootInActiveWindow();
        if(n!=null) baca(n,s,0);
        return s.length()==0?"(layar kosong)":s.toString();
    }
    void baca(AccessibilityNodeInfo n,StringBuilder s,int d){
        if(n==null||d>30||s.length()>6000) return;
        CharSequence t=n.getText();
        CharSequence c=n.getContentDescription();
        String teks=t!=null?t.toString():(c!=null?c.toString():"");
        if(!teks.trim().isEmpty()){
            Rect r=new Rect(); n.getBoundsInScreen(r);
            s.append("[").append(teks.trim()).append("] di x=")
             .append(r.centerX()).append(" y=").append(r.centerY())
             .append(n.isClickable()?" (bisa ditap)":"").append("\n");
        }
        for(int i=0;i<n.getChildCount();i++) baca(n.getChild(i),s,d+1);
    }
}
