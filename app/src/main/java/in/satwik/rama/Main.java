package in.satwik.rama;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.net.*;
import android.os.*;
import android.content.pm.*;
import java.util.*;
import android.view.*;
import android.widget.*;
public class Main extends Activity {
 State s;LinearLayout root;TextView stats;ImageView ring;View preview;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView text(String line,int size){
  TextView v=new TextView(this);v.setText(line);v.setTextColor(0xfff4ead5);v.setTextSize(size);v.setGravity(17);v.setPadding(0,dp(10),0,dp(10));root.addView(v,-1,-2);return v;
 }
 TextView button(String line,View.OnClickListener f){
  TextView b=text(line,16);b.setTextColor(0xffffcf83);b.setBackgroundResource(R.drawable.card);b.setMinHeight(dp(52));b.setOnClickListener(f);return b;
 }
 void note(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
 void open(Intent i){try{startActivity(i);}catch(Exception e){note("Unable to open this on your device");}}
 void refresh(){
  stats.setText(s.name()+"  ·  Malas\n"+s.stats());
  ring.setImageBitmap(Mala.ring(s.total()));preview.invalidate();
  Mala.update(this);
 }
 protected void onResume(){super.onResume();refresh();}
 protected void onCreate(Bundle b){
  super.onCreate(b);s=new State(this);
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xff080709);
  root=new LinearLayout(this);root.setOrientation(1);root.setGravity(1);
  scroll.addView(root);setContentView(scroll);
  scroll.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(dp(19),i.getSystemWindowInsetTop()+dp(14),dp(19),i.getSystemWindowInsetBottom()+dp(24));return i;});
  scroll.requestApplyInsets();
  text("S A R A Y U    /    R A M A",13).setTextColor(0xffd4af37);
  preview=new View(this){protected void onDraw(Canvas c){Sky.drawSky(c,s,getWidth(),getHeight());}};
  root.addView(preview,dp(153),dp(340));
  String[] labels={"Automatic","Dawn","Day","Sandhya","Ratri"};
  TextView phase=button("Sky  ·  "+labels[s.p.getInt("phase",0)],v->{
   int n=(s.p.getInt("phase",0)+1)%5;s.p.edit().putInt("phase",n).apply();
   ((TextView)v).setText("Sky  ·  "+labels[n]);preview.invalidate();
  });
  option("Battery halo","meter",1,new String[]{"Off","Ring","Ring + percent","108 beads"});
  option("Accent","accent",0,new String[]{"Temple gold","Saffron","Cream","Tulsi"});
  toggle("Charging glow","glow",true);
  toggle("Camera activity pill","pill",true);
  option("Pill position","offset",0,new String[]{"Top","Lower","Below status bar"});
  new Studio(this).tools();
  toggle("Show verse on wallpaper","verseVisible",true);
  button("Enter full-screen Jap",v->startActivity(new Intent(this,Focus.class)));
  if(Build.VERSION.SDK_INT>=33)button("Add Naam Jap to Quick Settings",v->{
   getSystemService(android.app.StatusBarManager.class).requestAddTileService(
    new ComponentName(this,JapTile.class),"Naam Jap",android.graphics.drawable.Icon.createWithResource(this,R.drawable.tilak),
    getMainExecutor(),result->note(result==2||result==1?"Tile available":"Open Quick Settings → Edit to add Naam Jap"));
  });
  else text("Quick Settings → Edit → Naam Jap",14);
  button("1    Apply live wallpaper",v->open(new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(this,Sky.class))));
  button("2    Add Mala to home screen",v->{
   AppWidgetManager m=AppWidgetManager.getInstance(this);
   if(!m.isRequestPinAppWidgetSupported()||!m.requestPinAppWidget(new ComponentName(this,Mala.class),null,null))note("Long press Home → Widgets → RAMA");
  });
  text("Place the widget just above the dock. Tap the ring to count, the name to switch and the totals to return here.",14);
  text("Shortcut bar",22);
  text("Tap an icon to choose its app. Long press to restore the default.",14);
  LinearLayout row=new LinearLayout(this);
  root.addView(row,-1,dp(88));
  for(int i=0;i<4;i++){
   final int slot=i;
   icons[i]=new ImageView(this);
   row.addView(icons[i],new LinearLayout.LayoutParams(0,-1,1));
   icons[i].setOnClickListener(v->choose(slot));
   icons[i].setOnLongClickListener(v->{reset(slot);return true;});
  }
  updateStyles();
  option("Icon frame","shape",0,new String[]{"Circle","Rounded square","None"});
  option("Icon style","style",s.p.getBoolean("letters",false)?1:2,new String[]{"Original","Initials","Line art"});
  button("3    Add shortcut bar to Home",v->{
   AppWidgetManager m=AppWidgetManager.getInstance(this);
   if(!m.isRequestPinAppWidgetSupported()||!m.requestPinAppWidget(new ComponentName(this,Dock.class),null,null))note("Long press Home → Widgets → RAMA → Shortcuts");
  });
  text("Jap counter",22);
  stats=text("",18);ring=new ImageView(this);ring.setContentDescription("Count one chant");
  root.addView(ring,dp(200),dp(200));ring.setOnClickListener(v->{s.tap(this);refresh();});
  button("राम नाम   ⇄   गुरु मंत्र",v->{s.toggle();refresh();});
  Switch pulse=new Switch(this);pulse.setText("Haptic feedback     ");pulse.setChecked(s.p.getBoolean("pulse",true));pulse.setMinHeight(dp(56));root.addView(pulse);
  pulse.setOnCheckedChangeListener((v,on)->s.p.edit().putBoolean("pulse",on).apply());
  text("Wallpaper verse",21);
  text("Leave blank for daily rotation. This text may be visible while locked.",14);
  EditText input=new EditText(this);input.setText(s.p.getString("vani",""));input.setHint("One or two short lines");input.setMaxLines(2);root.addView(input,-1,-2);
  button("Save verse",v->{String str=input.getText().toString().trim();if(str.length()>120||str.split("\n").length>2){note("Use up to 120 characters and two lines");return;}s.p.edit().putString("vani",str).apply();preview.invalidate();note("Saved");});
  button("Open Drik Panchang in browser  ↗",v->open(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.drikpanchang.com/"))));
 }

 @Override protected void onActivityResult(int req,int result,Intent data){
  super.onActivityResult(req,result,data);
  if(req==31&&result==RESULT_OK&&data!=null&&data.getData()!=null)new Studio(this).selected(data.getData());
 }
 final ImageView[] icons=new ImageView[4];
 void updateStyles(){
  preview.invalidate();
  for(int i=0;i<4;i++){
   icons[i].setImageBitmap(Dock.icon(this,s,i));
   icons[i].setContentDescription("Choose app for slot "+(i+1)+", currently "+Dock.name(s,i));
  }
  Dock.update(this);
 }
 void option(String label,String key,int fallback,String[] choices){
  button(label+"  ·  "+choices[s.p.getInt(key,fallback)],v->{
   new AlertDialog.Builder(this).setTitle(label).setItems(choices,(dialog,n)->{
    s.p.edit().putInt(key,n).apply();
    ((TextView)v).setText(label+"  ·  "+choices[n]);
    updateStyles();
   }).show();
  });
 }
 void toggle(String label,String key,boolean fallback){
  Switch sw=new Switch(this);
  sw.setText(label+"   ");
  sw.setMinHeight(dp(54));
  sw.setChecked(s.p.getBoolean(key,fallback));
  root.addView(sw);
  sw.setOnCheckedChangeListener((v,on)->{s.p.edit().putBoolean(key,on).apply();updateStyles();});
 }
 void reset(int slot){
  s.p.edit().remove("app"+slot).remove("label"+slot).apply();
  updateStyles();
 }
 void choose(int slot){
  PackageManager pm=getPackageManager();
  List<ResolveInfo> apps=pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
  String[] labels=new String[apps.size()];
  for(int i=0;i<labels.length;i++)labels[i]=apps.get(i).loadLabel(pm).toString();
  new AlertDialog.Builder(this).setTitle("Shortcut "+(slot+1)).setItems(labels,(dialog,index)->{
   ActivityInfo a=apps.get(index).activityInfo;
   s.p.edit().putString("label"+slot,labels[index]).putString("app"+slot,new ComponentName(a.packageName,a.name).flattenToString()).apply();
   updateStyles();
  }).setNeutralButton("Restore "+Dock.NAMES[slot],(dialog,which)->reset(slot)).show();
 }
}
