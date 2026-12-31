package fm;
import android.app.*; import android.content.*; import android.content.pm.*; import android.os.*; import android.provider.Settings;
import android.view.*; import android.graphics.Typeface; import android.graphics.drawable.Drawable; import android.text.*; import android.widget.*; import java.util.*;
import rikka.shizuku.Shizuku;
public class Main extends Activity{
  TextView pill,target,rot,mouse,shz,acc,log,state; Button stop; final Handler h=new Handler();
  final Runnable tick=new Runnable(){public void run(){refresh();h.postDelayed(this,700);}};
  boolean shizuku(){return Shizuku.pingBinder()&&Shizuku.checkSelfPermission()==0;}
  String mouseName(){for(int id:InputDevice.getDeviceIds()){InputDevice d=InputDevice.getDevice(id);if(d!=null&&(d.getSources()&InputDevice.SOURCE_MOUSE)==InputDevice.SOURCE_MOUSE)return d.getName();}return null;}
  void set(TextView t,String s,boolean ok){t.setText(s);t.setTextColor(ok?Ui.GOOD:Ui.PENDING);}
  void refresh(){
    target.setText(Engine.target==null?"Not selected":Engine.target);
    rot.setText(Engine.deg+"\u00b0 "+new String[]{"normal","clockwise","upside down","counter-clockwise"}[Engine.deg/90]);
    String m=mouseName();mouse.setText(m==null?"Not connected":m);
    set(shz,shizuku()?"Granted":Shizuku.pingBinder()?"Not permitted":"Not running",shizuku());
    set(acc,Watch.on?"Enabled":"Disabled",Watch.on);
    pill.setText(Engine.proc!=null?"RUNNING":Engine.armed?"ARMED":"STOPPED");pill.setTextColor(Engine.armed?Ui.GOOD:Ui.MUTED);
    log.setText(Engine.log.trim().replaceAll("(?m)^","\u25cf  "));
    state.setText("engine state: "+(Engine.proc!=null?"running":"stopped"));
    stop.setEnabled(Engine.armed);stop.setAlpha(Engine.armed?1f:.42f);
  }
  void toast(String s){Toast.makeText(this,s,1).show();}
  int d(float v){return Ui.dp(this,v);}
  LinearLayout pair(LinearLayout p){return Ui.box(p,false,10);}
  Button plain(LinearLayout row,String s,Runnable r){return Ui.button(row,s,Ui.TEXT,0xff3a473d,0xff222c24,0xff222c24,r);}
  @Override protected void onCreate(Bundle s){
    super.onCreate(s);
    Engine.target=getPreferences(0).getString("t",null);Engine.deg=getPreferences(0).getInt("d",90);
    getWindow().setStatusBarColor(0xff1b271f);
    LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(d(15),d(22),d(15),d(24));
    LinearLayout head=Ui.box(page,false,0);head.setGravity(Gravity.CENTER_VERTICAL);
    ImageView logo=new ImageView(this);logo.setImageResource(getApplicationInfo().icon);head.addView(logo,d(62),d(62));
    LinearLayout names=new LinearLayout(this);names.setOrientation(1);names.setPadding(d(14),0,0,0);head.addView(names);
    Ui.text(names,"Fixed Mouse 13",27,Ui.TEXT,true);Ui.text(names,"Mouse axis remapping \u00b7 Android",13,Ui.MUTED,false);
    LinearLayout card=Ui.box(page,true,22);card.setPadding(d(18),d(18),d(18),d(16));card.setBackground(Ui.bg(this,19,0xff2b352e,0xff1a211c,0xff141a16));
    LinearLayout top=Ui.box(card,false,0);
    Ui.text(top,"SESSION OVERVIEW",13,0xffcbd6cd,true).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
    pill=Ui.text(top,"",10,Ui.MUTED,false);pill.setPadding(d(10),d(4),d(10),d(4));pill.setBackground(Ui.bg(this,99,0xff3b493e,0));
    target=Ui.row(card,"Target app");rot=Ui.row(card,"Rotation");mouse=Ui.row(card,"Mouse");shz=Ui.row(card,"Shizuku");acc=Ui.row(card,"Accessibility");
    set(Ui.row(card,"Game delivery"),"Not verified",false);
    LinearLayout eng=Ui.box(card,true,17);eng.setPadding(d(14),d(14),d(14),d(14));eng.setBackground(Ui.bg(this,14,0xff29362d,0xff101612));
    Ui.text(eng,"ENGINE DIAGNOSTICS",11,Ui.MUTED,false);
    log=Ui.text(eng,"",12,0xffcbd5cc,false);log.setTypeface(Typeface.MONOSPACE);log.setPadding(0,d(10),0,d(14));
    state=Ui.text(eng,"",12,0xffcbd5cc,false);state.setTypeface(Typeface.MONOSPACE);
    LinearLayout r=pair(card);
    plain(r,"Grant Shizuku",new Runnable(){public void run(){if(Shizuku.pingBinder())Shizuku.requestPermission(1);else toast("Start Shizuku first");}});
    plain(r,"Accessibility settings",new Runnable(){public void run(){startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}});
    r=pair(card);
    plain(r,"Choose game",new Runnable(){public void run(){choose();}});
    plain(r,"Change rotation",new Runnable(){public void run(){Engine.stop();Engine.deg=(Engine.deg+90)%360;getPreferences(0).edit().putInt("d",Engine.deg).apply();refresh();}});
    Ui.button(pair(card),"Start session",0xff102016,0,0xff9ee8ad,0xff62d485,new Runnable(){public void run(){
      Intent i=Engine.target==null?null:getPackageManager().getLaunchIntentForPackage(Engine.target);
      if(i==null||!shizuku()||!Watch.on){toast("Need game, Shizuku and Accessibility");return;}
      Engine.armed=true;startActivity(i);}});
    r=pair(card);
    stop=Ui.button(r,"Stop session",0xffefb7ad,0xff49312e,0xff281d1c,0xff281d1c,new Runnable(){public void run(){Engine.armed=false;Engine.stop();refresh();}});
    r.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
    TextView foot=Ui.text(page,"Credits \u00b7 FaizGimank",11,0xff7f8c82,false);foot.setGravity(Gravity.CENTER);foot.setPadding(0,d(18),0,0);
    ScrollView v=new ScrollView(this);v.setFillViewport(true);v.setBackground(Ui.bg(this,0,0,0xff1b271f,0xff0d110f,0xff0d110f));v.addView(page);setContentView(v);
  }
  void choose(){
    final PackageManager pm=getPackageManager();
    final Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
    final List<ResolveInfo> found=pm.queryIntentActivities(launcher,0);
    final LinkedHashMap<String,ResolveInfo> unique=new LinkedHashMap<String,ResolveInfo>();
    for(ResolveInfo ri:found){
      if(ri.activityInfo!=null&&!ri.activityInfo.packageName.equals(getPackageName())&&!unique.containsKey(ri.activityInfo.packageName))
        unique.put(ri.activityInfo.packageName,ri);
    }
    final ArrayList<ResolveInfo> all=new ArrayList<ResolveInfo>(unique.values());
    Collections.sort(all,new ResolveInfo.DisplayNameComparator(pm));
    final ArrayList<ResolveInfo> shown=new ArrayList<ResolveInfo>(all);
    final String[] selected={Engine.target};
    final HashMap<String,String> names=new HashMap<String,String>();
    final HashMap<String,Drawable> icons=new HashMap<String,Drawable>();
    for(ResolveInfo ri:all)names.put(ri.activityInfo.packageName,ri.loadLabel(pm).toString());

    LinearLayout root=new LinearLayout(this);root.setOrientation(1);
    root.setPadding(d(17),d(15),d(17),d(10));
    TextView title=Ui.text(root,"Pilih aplikasi",25,Ui.TEXT,true);
    title.setPadding(0,0,0,d(5));
    TextView desc=Ui.text(root,"Pilih satu aplikasi sebagai target Fixed Mouse 13",13,Ui.MUTED,false);
    desc.setPadding(0,0,0,d(5));
    final TextView count=Ui.text(root,all.size()+" aplikasi tersedia",12,0xffb2edbd,true);
    count.setPadding(0,0,0,d(12));

    final EditText search=new EditText(this);
    search.setSingleLine(true);search.setTextSize(14);
    search.setHint("Cari nama aplikasi atau package…");
    search.setHintTextColor(0xff89968c);search.setTextColor(Ui.TEXT);
    search.setPadding(d(13),d(8),d(13),d(8));
    search.setBackground(Ui.bg(this,12,0xff344137,0xff171f19));
    root.addView(search,new LinearLayout.LayoutParams(-1,d(48)));

    final ListView list=new ListView(this);
    list.setDivider(new android.graphics.drawable.ColorDrawable(0xff27332a));
    list.setDividerHeight(d(7));list.setSelector(android.R.color.transparent);
    list.setPadding(0,d(10),0,d(4));list.setClipToPadding(false);
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,(int)(getResources().getDisplayMetrics().heightPixels*.42f));
    lp.topMargin=d(3);root.addView(list,lp);

    final BaseAdapter adapter=new BaseAdapter(){
      public int getCount(){return shown.size();}
      public Object getItem(int position){return shown.get(position);}
      public long getItemId(int position){return position;}
      public View getView(int position,View convert,android.view.ViewGroup parent){
        final ResolveInfo ri=shown.get(position);
        LinearLayout row=new LinearLayout(Main.this);row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(0);row.setPadding(d(12),d(10),d(12),d(10));
        boolean active=ri.activityInfo.packageName.equals(selected[0]);
        row.setBackground(Ui.bg(Main.this,13,active?0xff70d991:0xff344137,
            active?0xff1c2b20:0xff171d19));
        ImageView icon=new ImageView(Main.this);
        Drawable drawable=icons.get(ri.activityInfo.packageName);
        if(drawable==null){drawable=ri.loadIcon(pm);icons.put(ri.activityInfo.packageName,drawable);}
        icon.setImageDrawable(drawable);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        row.addView(icon,new LinearLayout.LayoutParams(d(48),d(48)));
        LinearLayout labels=new LinearLayout(Main.this);labels.setOrientation(1);
        LinearLayout.LayoutParams textLp=new LinearLayout.LayoutParams(0,-2,1);
        textLp.leftMargin=d(13);row.addView(labels,textLp);
        TextView name=new TextView(Main.this);name.setText(names.get(ri.activityInfo.packageName));
        name.setTextSize(15);name.setTypeface(Typeface.DEFAULT,Typeface.BOLD);name.setTextColor(Ui.TEXT);
        labels.addView(name);
        TextView pkg=new TextView(Main.this);pkg.setText(ri.activityInfo.packageName);
        pkg.setTextSize(10);pkg.setTextColor(Ui.MUTED);labels.addView(pkg);
        TextView mark=new TextView(Main.this);mark.setText(active?"●":"○");
        mark.setTextSize(19);mark.setTextColor(active?0xff70d991:0xff77847a);
        row.addView(mark);return row;
      }
    };
    list.setAdapter(adapter);
    list.setOnItemClickListener(new AdapterView.OnItemClickListener(){
      public void onItemClick(AdapterView<?> p,View v,int pos,long id){
        selected[0]=shown.get(pos).activityInfo.packageName;adapter.notifyDataSetChanged();
      }
    });
    search.addTextChangedListener(new TextWatcher(){
      public void beforeTextChanged(CharSequence s,int st,int c,int a){}
      public void onTextChanged(CharSequence s,int st,int before,int countChanged){
        String q=s.toString().trim().toLowerCase(java.util.Locale.ROOT);
        shown.clear();
        for(ResolveInfo ri:all){
          String label=names.get(ri.activityInfo.packageName).toLowerCase(java.util.Locale.ROOT);
          String pkg=ri.activityInfo.packageName.toLowerCase(java.util.Locale.ROOT);
          if(label.contains(q)||pkg.contains(q))shown.add(ri);
        }
        count.setText(shown.size()+" aplikasi ditampilkan");adapter.notifyDataSetChanged();
      }
      public void afterTextChanged(Editable e){}
    });

    final AlertDialog dialog=new AlertDialog.Builder(this)
      .setView(root).setNegativeButton("Batal",null)
      .setPositiveButton("Pilih aplikasi",null).create();
    dialog.setOnShowListener(new DialogInterface.OnShowListener(){
      public void onShow(DialogInterface ignored){
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xff70d991);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(0xffb8c6ba);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener(){
          public void onClick(View v){
            if(selected[0]==null){toast("Pilih aplikasi terlebih dahulu");return;}
            Engine.stop();Engine.target=selected[0];
            getPreferences(0).edit().putString("t",Engine.target).apply();
            refresh();dialog.dismiss();
          }
        });
      }
    });
    dialog.show();
    dialog.getWindow().setBackgroundDrawable(Ui.bg(this,18,0xff344137,0xff101512));
  }
  @Override protected void onResume(){super.onResume();tick.run();}
  @Override protected void onPause(){super.onPause();h.removeCallbacks(tick);}
}
