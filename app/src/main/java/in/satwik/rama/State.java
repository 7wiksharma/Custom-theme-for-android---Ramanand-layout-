package in.satwik.rama;
import android.content.*;
import android.os.*;
import java.time.*;
class State {
 final SharedPreferences p;
 final BatteryManager battery;
 State(Context c){battery=c.getSystemService(BatteryManager.class);p=c.getSharedPreferences("sadhana",0);}
 String key(){return p.getBoolean("selectedGuru",false)?"guru":"ram";}
 String name(){return key().equals("guru")?"गुरु मंत्र":"राम नाम";}
 void toggle(){p.edit().putBoolean("selectedGuru",key().equals("ram")).apply();}
 long total(){return p.getLong(key(),0);}
 long today(LocalDate d){return p.getLong(key()+d,0);}
 String stats(){
  LocalDate d=LocalDate.now();
  long week=0;
  for(int i=0;i<d.getDayOfWeek().getValue();i++)week+=today(d.minusDays(i));
  return "Today "+today(d)+"  ·  Week "+week+"\nLifetime "+total()/108;
 }
 void tap(Context c){
  LocalDate d=LocalDate.now();
  long n=total()+1;
  SharedPreferences.Editor e=p.edit().putLong(key(),n);
  if(n%108==0)e.putLong(key()+d,today(d)+1);
  e.apply();
  if(p.getBoolean("pulse",true)){
   Vibrator v=c.getSystemService(Vibrator.class);
   if(v!=null && v.hasVibrator())v.vibrate(VibrationEffect.createOneShot(n%108==0?135:18,-1));
  }
 }
 int phase(){
  int choice=p.getInt("phase",0);
  int t=LocalTime.now().toSecondOfDay()/60;
  return choice!=0?choice-1:t<240?3:t<360?0:t<1020?1:t<1170?2:3;
 }
 String verse(){
  String custom=p.getString("vani","").trim();
  if(!custom.isEmpty())return custom;
  String[] lines={"रामहि केवल प्रेम पिआरा।\nLove alone is dear to Ram.",
   "सिय राममय सब जग जानी।\nSee Sita and Ram in all creation.",
   "परहित सरिस धरम नहिं भाई।\nThere is no higher duty than helping others.",
   "मंगल भवन अमंगल हारी।\nSource of joy, remover of sorrow."};
  return lines[(int)(LocalDate.now().toEpochDay()%lines.length)];
 }
}
