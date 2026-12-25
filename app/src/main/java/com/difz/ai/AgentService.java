package com.difz.ai;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;
public class AgentService extends AccessibilityService {
    public static AgentService instance;
    public void onServiceConnected(){ instance=this; Toast.makeText(this,"Tangan nyambung!",Toast.LENGTH_SHORT).show(); }
    public void onAccessibilityEvent(AccessibilityEvent e){}
    public void onInterrupt(){}
    public boolean onUnbind(android.content.Intent i){ instance=null; return super.onUnbind(i); }
    public void tap(float x,float y){
        Path p=new Path(); p.moveTo(x,y);
        GestureDescription g=new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(p,0,100)).build();
        boolean ok=dispatchGesture(g,new GestureResultCallback(){
            public void onCompleted(GestureDescription g){ Toast.makeText(AgentService.this,"TAP BERHASIL",Toast.LENGTH_SHORT).show(); }
            public void onCancelled(GestureDescription g){ Toast.makeText(AgentService.this,"TAP DIBATALKAN",Toast.LENGTH_SHORT).show(); }
        },null);
        Toast.makeText(this,"Kirim tap: "+ok,Toast.LENGTH_SHORT).show();
    }
}
