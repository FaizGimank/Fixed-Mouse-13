package fm;
import android.content.Context; import android.graphics.drawable.*; import android.graphics.Typeface;
import android.view.*; import android.widget.*;
class Ui{
  static final int TEXT=0xffedf2ee,MUTED=0xff9ca99f,GOOD=0xff9be3a9,PENDING=0xffd6c99b;
  static int dp(Context c,float v){return (int)(v*c.getResources().getDisplayMetrics().density+.5f);}
  static GradientDrawable bg(Context c,int radius,int line,int... col){
    GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,col.length>1?col:new int[]{col[0],col[0]});
    g.setCornerRadius(dp(c,radius));if(line!=0)g.setStroke(dp(c,1),line);return g;}
  static TextView text(ViewGroup p,String s,float size,int color,boolean bold){
    TextView t=new TextView(p.getContext());t.setText(s);t.setTextSize(size);t.setTextColor(color);
    if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);p.addView(t);return t;}
  static LinearLayout box(ViewGroup p,boolean vertical,int top){
    LinearLayout l=new LinearLayout(p.getContext());l.setOrientation(vertical?1:0);
    LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(-1,-2);q.topMargin=dp(p.getContext(),top);p.addView(l,q);return l;}
  static TextView row(ViewGroup p,String label){
    LinearLayout l=box(p,false,10);text(l,label,13,MUTED,false);TextView v=text(l,"",13,TEXT,true);
    v.setGravity(Gravity.END);v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));return v;}
  static Button button(LinearLayout row,String s,int color,int line,int fill,int fill2,final Runnable r){
    Context c=row.getContext();Button b=new Button(c);b.setText(s);b.setAllCaps(false);b.setTextSize(13);b.setTextColor(color);
    b.setTypeface(Typeface.DEFAULT_BOLD);b.setStateListAnimator(null);b.setBackground(bg(c,13,line,fill,fill2));b.setMinimumHeight(dp(c,54));
    LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(0,-2,1);q.setMargins(dp(c,4),0,dp(c,4),0);row.addView(b,q);
    b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){r.run();}});return b;}
}
