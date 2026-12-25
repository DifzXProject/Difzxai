package com.difz.ai;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
public class AgentService extends AccessibilityService {
    public static AgentService instance;
    public void onServiceConnected(){ instance=this; Toast.makeText(this,"Tangan nyambung!",Toast.LENGTH_SHORT).show(); }
    public void onAccessibilityEvent(AccessibilityEvent e){}
    public void onInterrupt(){}
    public boolean onUnbind(android.content.Intent i){ instance=null; return super.onUnbind(i); }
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
    public void recents(){ performGlobalAction(GLOBAL_ACTION_RECENTS); }
    public boolean typeText(String teks){
        AccessibilityNodeInfo n=getRootInActiveWindow();
        if(n==null) return false;
        AccessibilityNodeInfo f=n.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if(f==null) return false;
        Bundle b=new Bundle();
        b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,teks);
        return f.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b);
    }
}
