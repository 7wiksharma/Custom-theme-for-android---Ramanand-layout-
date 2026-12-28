package in.satwik.rama;

import android.graphics.*;
import android.os.*;
import java.time.*;

final class Aura {
    private static LocalDate previousDay;
    private static String[] previousLists;
    private static int cached;
    static int festival(State s){
        if(!s.p.getBoolean("festival",true))return 0;
        int preview=s.p.getInt("occasion",0);
        if(preview>0)return preview;
        String[] lists=Festival.DEFAULTS.clone();
        for(int i=0;i<3;i++)lists[i]=s.p.getString("dates"+i,lists[i]);
        LocalDate day=LocalDate.now();
        if(!day.equals(previousDay)||!java.util.Arrays.equals(lists,previousLists)){
            cached=Festival.find(lists,day);previousDay=day;previousLists=lists;
        }
        return cached;
    }
    static void render(Canvas c,State s,int level,int ink,int date){
        long t=SystemClock.elapsedRealtime();
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean charging=s.battery!=null&&s.battery.isCharging();
        if(charging && s.p.getBoolean("glow",true)){
            float r=155+24*(float)Math.sin(t*.002);
            p.setShader(new RadialGradient(540,327,r,0x8aff9a23,0x00ff9832,Shader.TileMode.CLAMP));
            c.drawCircle(540,327,r,p);
            p.setShader(null);
        }
        if(s.p.getBoolean("pill",true)){
            int y=s.p.getInt("offset",0);
            c.save();c.translate(0,y*32);
            p.setColor(Color.BLACK);c.drawRoundRect(342,0,738,107,54,54,p);
            p.setColor(Dock.ink(s));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(31);
            c.drawText(level<0?"—":level+"%",422,68,p);
            c.drawText(Vani.playing?"♫":charging?"⚡":date!=0?"✦":"ॐ",658,68,p);
            c.restore();
        }
        if(date!=0){
            p.setColor(0xed201610);c.drawRoundRect(261,1126,819,1220,47,47,p);
            p.setColor(Festival.COLORS[date]);
            p.setTextAlign(Paint.Align.CENTER);p.setTextSize(44);
            c.drawText("✦   "+Festival.LABELS[date]+"   ✦",540,1190,p);
        }
        long elapsed=t-Light.last;
        if(elapsed>=0 && elapsed<3600){
            float strength=(float)Math.sin(Math.PI*elapsed/3600);
            for(int side=0;side<2;side++){
                int x=side*1080,dx=side==0?1:-1;
                p.setShader(new LinearGradient(x,0,x+dx*72,0,ink,ink&0x00ffffff,Shader.TileMode.CLAMP));
                p.setAlpha((int)(230*strength));c.drawRect(0,0,1080,2400,p);
            }
        }
    }
}
