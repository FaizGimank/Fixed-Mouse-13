package fm;
import android.content.Context;
import java.io.*;
import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;
class Engine{
  static String target, log="idle"; static int deg=90; static boolean armed; static Process proc;
  static synchronized void start(Context c){
    if(proc!=null)return;
    try{
      Method m=Shizuku.class.getDeclaredMethod("newProcess",String[].class,String[].class,String.class);
      m.setAccessible(true);
      final Process p=(Process)m.invoke(null,new String[]{c.getApplicationInfo().nativeLibraryDir+"/libfmouse.so","3600",""+deg},null,null);
      proc=p; log="starting";
      new Thread(){public void run(){
        try{BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream()));
          String l,all="";while((l=r.readLine())!=null){all+=l+"\n";log=all;}
        }catch(Exception e){log+="\n"+e;}
        synchronized(Engine.class){if(proc==p)proc=null;}
      }}.start();
    }catch(Exception e){log="start failed: "+e;}
  }
  static synchronized void stop(){if(proc!=null){try{proc.destroy();}catch(Exception e){log+="\n"+e;}proc=null;log+="\nstopped";}}
}
