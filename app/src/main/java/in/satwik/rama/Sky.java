package in.satwik.rama;
import android.service.wallpaper.*;
import android.view.*;
import android.graphics.*;
import android.os.*;
import android.content.*;
import java.util.Random;
public class Sky extends WallpaperService {
 public Engine onCreateEngine(){return new River();}
 class River extends Engine implements Runnable, SharedPreferences.OnSharedPreferenceChangeListener{
  final Handler h=new Handler(Looper.getMainLooper());
  final State s=new State(Sky.this);
  boolean visible;
  final BroadcastReceiver power=new BroadcastReceiver(){
   public void onReceive(Context c,Intent i){run();}
  };
  public void onCreate(SurfaceHolder holder){super.onCreate(holder);s.p.registerOnSharedPreferenceChangeListener(this);setOffsetNotificationsEnabled(false);
   IntentFilter f=new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
   if(Build.VERSION.SDK_INT>=33)registerReceiver(power,f,Context.RECEIVER_NOT_EXPORTED);
   else registerReceiver(power,f);
  }
  public void onVisibilityChanged(boolean v){visible=v;if(v)Light.screens.add(this);else Light.screens.remove(this);run();}
  public void onSurfaceChanged(SurfaceHolder sh,int fmt,int w,int height){run();}
  public void onSurfaceDestroyed(SurfaceHolder sh){visible=false;h.removeCallbacks(this);super.onSurfaceDestroyed(sh);}
  public void onDestroy(){unregisterReceiver(power);Light.screens.remove(this);h.removeCallbacks(this);s.p.unregisterOnSharedPreferenceChangeListener(this);super.onDestroy();}
  public void onSharedPreferenceChanged(SharedPreferences p,String key){if(key!=null&&!key.startsWith("ram")&&!key.startsWith("guru"))run();}
  public void run(){
   h.removeCallbacks(this);
   if(!visible)return;
   SurfaceHolder sh=getSurfaceHolder();
   if(sh.getSurface().isValid()){
    Canvas c=null;
    try{c=sh.lockCanvas();if(c!=null)drawSky(c,s,c.getWidth(),c.getHeight());}
    finally{if(c!=null)sh.unlockCanvasAndPost(c);}
   }
   boolean pulse=SystemClock.elapsedRealtime()-Light.last<3600;
   boolean glow=s.p.getBoolean("glow",true)&&s.battery!=null&&s.battery.isCharging();
   h.postDelayed(this,pulse?80:glow?150:60100-System.currentTimeMillis()%60000);
  }
 }
 static void drawSky(Canvas c,State state,float w,float h){
  int t=state.phase();
  int[][] colors={{0xff100f2c,0xff464277,0xfff79a62,0xff17132b},{0xfff8eed9,0xfff4d7a4,0xffffae44,0xff402318},{0xff29101e,0xff872631,0xfffa762f,0xff200b14},{0xff000000,0xff060812,0xff49301f,0xff000000}};
  int date=Aura.festival(state);
  int[] a=colors[t].clone();
  if(date!=0){a[2]=Festival.COLORS[date];a[1]=new int[]{0,0xff164339,0xff924922,0xff851f19}[date];}
  if(date!=0 && t==1)a[0]=0xff241622;
  c.save();c.scale(w/1080,h/2400);
  Paint p=new Paint(3);
  p.setShader(new LinearGradient(0,0,0,1650,new int[]{a[0],a[1],a[2],a[3]},new float[]{0,.36f,.55f,1},Shader.TileMode.CLAMP));
  c.drawRect(0,0,1080,2400,p);p.setShader(null);
  Random r=new Random(24);
  if(t!=1)for(int i=0;i<170;i++){
   p.setColor(0x88ffdfa1);c.drawCircle(r.nextInt(1080),r.nextInt(820),r.nextFloat()*2.4f,p);
  }
  int y=880-(int)(22*Math.sin(System.currentTimeMillis()/900000.0));
  p.setShader(new RadialGradient(540,y,365,0x99ffb54a,0x00ffba56,Shader.TileMode.CLAMP));
  c.drawCircle(540,y,365,p);p.setShader(null);
  p.setColor(t==3?0xffffdaa2:0xffffedbf);c.drawCircle(540,y,105,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);
  for(int j=0;j<3;j++){p.setColor(0x65fff2c3);c.drawCircle(540,y,132+j*23,p);}
  p.setStyle(Paint.Style.FILL);
  for(int j=0;j<3;j++){
   Path land=new Path();land.moveTo(0,1040);
   for(int x=0;x<=1080;x+=6)land.lineTo(x,952+j*24-Math.abs(x-540)*.28f+25*(float)Math.sin(x*.016+j*4)+7*(float)Math.cos(x*.043));
   land.lineTo(1080,1040);land.close();p.setColor(a[3]);p.setAlpha(85+j*78);c.drawPath(land,p);
  }
  p.setColor(a[3]);c.drawRect(0,1040,1080,2400,p);
  for(int i=0;i<235;i++){
   float v=r.nextFloat(),x=540+(r.nextFloat()-.5f)*(145+550*v);
   p.setColor(0xffffcc77);p.setAlpha((int)(185*(1-v)));p.setStrokeWidth(1+r.nextFloat()*4);
   c.drawLine(x-20,1040+v*216,x+20,1040+v*216,p);
  }
  int level=state.battery==null?-1:state.battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
  int meter=state.p.getInt("meter",1);
  boolean day=t==1&&date==0;
  if(meter==3 && level>=0 && level<=100){
   for(int i=0;i<108;i++){
    double angle=i*Math.PI/54;
    p.setColor(i<Festival.beads(level)?(day?0xff784416:Dock.ink(state)):0x66847b70);
    c.drawCircle(540+114*(float)Math.sin(angle),327-114*(float)Math.cos(angle),2.55f,p);
   }
  }else if(meter!=0 && level>=0 && level<=100){
   p.setStyle(Paint.Style.STROKE);
   p.setStrokeWidth(8);
   p.setStrokeCap(Paint.Cap.ROUND);
   p.setColor(0x55312823);
   c.drawCircle(540,327,108,p);
   p.setColor(day?0xff784416:Dock.ink(state));
   c.drawArc(432,219,648,435,-90,3.6f*level,false,p);
   if(meter==2){
    p.setStyle(Paint.Style.FILL);
    p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(36);
    c.drawText(level+"%",540,479,p);
   }
  }
  int ink=day?0xff552e19:0xfff4ead5;
  Aura.render(c,state,level,Dock.ink(state),date);
  p.setColor(ink);p.setStrokeWidth(10);p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);
  Path m=new Path();m.moveTo(500,267);m.lineTo(500,328);m.quadTo(500,370,540,387);m.quadTo(580,370,580,328);m.lineTo(580,267);c.drawPath(m,p);
  p.setColor(0xffe86a1c);c.drawLine(540,272,540,345,p);
  p.setStyle(Paint.Style.FILL);p.setColor(ink);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(125);p.setTypeface(Typeface.SERIF);
  c.drawText("श्री सीताराम",540,600,p);
  p.setColor(0xfff4ead5);
  int i=0;
  if(state.p.getBoolean("verseVisible",true))for(String line:state.verse().split("\n")){
   p.setTextSize(i==0?55:36);
   if(p.measureText(line)>938)p.setTextSize(p.getTextSize()*938/p.measureText(line));
   c.drawText(line,540,1330+70*i++,p);if(i==2)break;
  }
  c.restore();
 }
}
