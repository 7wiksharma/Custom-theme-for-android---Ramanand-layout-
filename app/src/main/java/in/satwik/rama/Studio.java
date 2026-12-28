package in.satwik.rama;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.time.*;
import java.time.format.*;
import java.util.*;

final class Studio {
    final Main m;
    final State s;
    Studio(Main main){m=main;s=m.s;}
    void tools(){
        m.text("S A D H A N A",14);
        m.button("Monthly calendar   ›",v->calendar(YearMonth.now()));
        m.button("Guru Vani   ·   Recordings",v->audio());
        m.button("Festivals   ·   Dates and previews",v->dates());
        m.button("Notification edge lighting",v->edge());
    }
    void audio(){
        String label=s.p.getString("audioTitle","No recording selected");
        String[] items={"Choose recording","Play / pause","Stop","Pin Guru Vani player","Forget recording"};
        new AlertDialog.Builder(m).setTitle("Guru Vani · "+label).setItems(items,(d,i)->{
            if(i==0)pick();
            else if(i==1){
                if(!s.p.contains("recording"))pick();
                else m.startForegroundService(new Intent(m,Vani.class).setAction("toggle"));
            }else if(i==2)m.stopService(new Intent(m,Vani.class));
            else if(i==3){
                AppWidgetManager mgr=AppWidgetManager.getInstance(m);
                if(!mgr.isRequestPinAppWidgetSupported()||!mgr.requestPinAppWidget(new ComponentName(m,PlayerWidget.class),null,null))
                    m.note("Home → Widgets → RAMA → Guru Vani");
            }else {
                m.stopService(new Intent(m,Vani.class));forget();
                s.p.edit().remove("recording").remove("audioTitle").apply();
                PlayerWidget.update(m);
            }
        }).show();
    }
    void pick(){
        try{
            m.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*")
                .addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),31);
        }catch(ActivityNotFoundException e){m.note("No document picker available");}
    }
    void forget(){
        String old=s.p.getString("recording",null);
        if(old!=null)try{m.getContentResolver().releasePersistableUriPermission(android.net.Uri.parse(old),1);}catch(SecurityException ignored){}
    }
    void selected(android.net.Uri uri){
        try{
            m.getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }catch(SecurityException e){m.note("Choose an audio file saved on your phone");return;}
        String name="Selected recording";
        try(android.database.Cursor cursor=m.getContentResolver().query(uri,new String[]{"_display_name"},null,null,null)){
            if(cursor!=null&&cursor.moveToFirst())name=cursor.getString(0);
        }catch(RuntimeException ignored){}
        if(!uri.toString().equals(s.p.getString("recording",null)))forget();
        s.p.edit().putString("recording",uri.toString()).putString("audioTitle",name).apply();
        m.stopService(new Intent(m,Vani.class));PlayerWidget.update(m);audio();
    }
    void edge(){
        boolean enabled=s.p.getBoolean("edge",false);
        new AlertDialog.Builder(m).setTitle("Wallpaper edge lighting")
            .setItems(new String[]{"Test on Home", "Choose alert apps ("+s.p.getStringSet("sources",Collections.emptySet()).size()+")",
                enabled?"Disable pulses":"Enable pulses","Manage Android notification access"},(d,i)->{
                if(i==0){Light.pulse();m.moveTaskToBack(true);}
                if(i==1)apps();
                if(i==2){s.p.edit().putBoolean("edge",!enabled).apply();edge();}
                if(i==3)new AlertDialog.Builder(m).setTitle("Notification access")
                    .setMessage("Android can expose all notifications to this listener. RAMA checks only app identity and the ongoing flag for wallpaper pulses. It does not save notification content. Revoke access here anytime.")
                    .setPositiveButton("Open settings",(a,b)->m.open(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)))
                    .setNegativeButton("Cancel",null).show();
            }).show();
    }
    void apps(){
        PackageManager pm=m.getPackageManager();
        List<ResolveInfo> list=pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
        list.sort(new ResolveInfo.DisplayNameComparator(pm));
        Map<String,String> names=new LinkedHashMap<>();
        for(ResolveInfo r:list)if(!m.getPackageName().equals(r.activityInfo.packageName))
            names.put(r.activityInfo.packageName,r.loadLabel(pm).toString());
        String[] keys=names.keySet().toArray(new String[0]);
        Set<String> selected=new HashSet<>(s.p.getStringSet("sources",Collections.emptySet()));
        boolean[] checked=new boolean[keys.length];
        for(int i=0;i<keys.length;i++)checked[i]=selected.contains(keys[i]);
        new AlertDialog.Builder(m).setTitle("Light up for")
            .setMultiChoiceItems(names.values().toArray(new String[0]),checked,(a,i,on)->{
                if(on)selected.add(keys[i]);else selected.remove(keys[i]);
            }).setPositiveButton("Save",(a,b)->{s.p.edit().putStringSet("sources",selected).apply();edge();}).show();
    }
    void dates(){
        new AlertDialog.Builder(m).setTitle("Festival colours")
            .setItems(new String[]{"Automatic · saved dates","Preview Ekadashi","Preview Ram Navami","Preview Hanuman Jayanti",
                "Edit dates · Indore 2027","Off"},(d,i)->{
                if(i==4){edit();return;}
                s.p.edit().putBoolean("festival",i!=5).putInt("occasion",i==5?0:i).apply();
                m.preview.invalidate();
                m.note(i>0&&i<4?"Preview stays on until you select Automatic":"Wallpaper updated");
            }).show();
    }
    void edit(){
        LinearLayout box=new LinearLayout(m);box.setOrientation(1);box.setPadding(32,16,32,16);
        ScrollView sc=new ScrollView(m);sc.addView(box);
        TextView help=new TextView(m);help.setText("Use YYYY-MM-DD separated by spaces. Adjust to your Sampraday. Add future years here.");box.addView(help);
        EditText[] fields=new EditText[3];
        for(int i=0;i<3;i++){
            TextView label=new TextView(m);label.setText(Festival.LABELS[i+1]);box.addView(label);
            fields[i]=new EditText(m);fields[i].setText(s.p.getString("dates"+i,Festival.DEFAULTS[i]));box.addView(fields[i]);
        }
        AlertDialog dialog=new AlertDialog.Builder(m).setTitle("Festival dates").setView(sc)
            .setPositiveButton("Save",null).setNegativeButton("Cancel",null).show();
        dialog.getButton(-1).setOnClickListener(v->{
            SharedPreferences.Editor e=s.p.edit();
            for(int i=0;i<3;i++){
                String value=fields[i].getText().toString().trim();
                try{Festival.parse(value);}catch(DateTimeException ex){fields[i].setError("Use YYYY-MM-DD");return;}
                e.putString("dates"+i,value);
            }
            e.putBoolean("festival",true).putInt("occasion",0).apply();m.preview.invalidate();dialog.dismiss();
        });
    }
    TextView cell(String text){
        TextView v=new TextView(m);v.setText(text);v.setTextColor(0xfff4ead5);v.setTextSize(13);v.setGravity(17);
        return v;
    }
    void calendar(YearMonth month){
        LinearLayout box=new LinearLayout(m);box.setOrientation(1);box.setPadding(14,12,14,12);
        ScrollView scroll=new ScrollView(m);scroll.addView(box);
        long sum=0;
        int start=month.atDay(1).getDayOfWeek().getValue()-1;
        for(int week=-1;week*7<month.lengthOfMonth()+start;week++){
            LinearLayout row=new LinearLayout(m);box.addView(row);
            for(int day=0;day<7;day++){
                int num=week*7+day-start+1;
                TextView v=cell(week<0?"MTWTFSS".substring(day,day+1):"");
                if(num>0&&num<=month.lengthOfMonth()){
                    LocalDate d=month.atDay(num);
                    long n=s.today(d);sum+=n;
                    v.setText(num+"\n"+(n>0?"×"+n:"·"));
                    GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(m.dp(10));
                    bg.setColor(n==0?0x14000000:n<4?0xff59441d:0xff88551c);
                    if(d.equals(LocalDate.now()))bg.setStroke(3,Dock.ink(s));
                    v.setBackground(bg);
                    v.setOnClickListener(x->m.note(d+"  ·  Ram "+s.p.getLong("ram"+d,0)+"  ·  Guru "+s.p.getLong("guru"+d,0)));
                }
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,m.dp(week<0?30:51),1);
                lp.setMargins(2,2,2,2);row.addView(v,lp);
            }
        }
        box.addView(cell(s.name()+"   ·   "+sum+" completed malas\nTap a day for both counts"));
        new AlertDialog.Builder(m).setTitle(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")))
            .setView(scroll).setNegativeButton("‹ Prev",(d,i)->calendar(month.minusMonths(1)))
            .setPositiveButton("Next ›",(d,i)->calendar(month.plusMonths(1))).setNeutralButton("Close",null).show();
    }
}
