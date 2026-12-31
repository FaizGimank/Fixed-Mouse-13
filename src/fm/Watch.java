package fm;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.*;
public class Watch extends AccessibilityService{
  static boolean on;
  @Override protected void onServiceConnected(){on=true;}
  @Override public void onAccessibilityEvent(AccessibilityEvent e){
    AccessibilityNodeInfo n=getRootInActiveWindow(); if(n==null||n.getPackageName()==null)return;
    if(Engine.armed&&n.getPackageName().toString().equals(Engine.target))Engine.start(this);else Engine.stop();
  }
  @Override public void onInterrupt(){Engine.stop();}
  @Override public void onDestroy(){on=false;Engine.stop();super.onDestroy();}
}
