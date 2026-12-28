package in.satwik.rama;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.*;
public class Mala extends AppWidgetProvider {
 static PendingIntent action(Context c,String op){
  return PendingIntent.getBroadcast(c,0,new Intent(c,Mala.class).setAction(op),PendingIntent.FLAG_IMMUTABLE);
 }
 @Override public void onReceive(Context c, Intent i){
  super.onReceive(c,i);
  if(AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(i.getAction()))return;
  State s=new State(c);
  if("count".equals(i.getAction()))s.tap(c);
  if("switch".equals(i.getAction()))s.toggle();
  update(c);
 }
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){update(c);}
 static void update(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  ComponentName comp=new ComponentName(c,Mala.class);
  if(m.getAppWidgetIds(comp).length==0)return;
  State s=new State(c);
  RemoteViews r=new RemoteViews(c.getPackageName(),R.layout.mala);
  r.setTextViewText(R.id.mode,s.name()+"   ⇄");
  r.setTextViewText(R.id.stats,s.stats());
  r.setImageViewBitmap(R.id.ring,ring(s.total()));
  r.setContentDescription(R.id.ring,(s.total()%108)+" of 108. Count one chant");
  r.setOnClickPendingIntent(R.id.ring,action(c,"count"));
  r.setOnClickPendingIntent(R.id.mode,action(c,"switch"));
  r.setOnClickPendingIntent(R.id.stats,PendingIntent.getActivity(c,0,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE));
  m.updateAppWidget(comp,r);
 }
 static Bitmap ring(long n){
  Bitmap b=Bitmap.createBitmap(360,360,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(b);
  Paint p=new Paint(3);
  int progress=(int)(n%108);
  boolean done=progress==0&&n>0;
  for(int i=0;i<108;i++){
   double a=i*Math.PI/54;
   p.setColor(i<progress||done?0xffffcc66:0xff574939);
   c.drawCircle(180+161*(float)Math.sin(a),180-161*(float)Math.cos(a),i%27==0?5:3.2f,p);
  }
  p.setTextAlign(Paint.Align.CENTER);p.setColor(0xfff4ead5);
  p.setTypeface(Typeface.SERIF);p.setTextSize(101);
  c.drawText(done?"108":""+progress,180,202,p);
  p.setTextSize(25);p.setColor(0xffedc380);
  c.drawText(done?"माला पूर्ण":"/ 108",180,248,p);
  return b;
 }
}
