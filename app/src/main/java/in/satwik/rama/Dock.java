package in.satwik.rama;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.provider.*;
import android.widget.*;
import java.util.*;

public class Dock extends AppWidgetProvider {
    static final int[] IDS = {R.id.slot0,R.id.slot1,R.id.slot2,R.id.slot3};
    static final int[] INKS = {0xffeac371,0xffff9049,0xfff4ead5,0xff9edac7};
    static final String[] NAMES = {"Phone","Messages","Camera","Naam Jap"};
    static int ink(State s) { return INKS[s.p.getInt("accent",0)]; }
    static String name(State s,int i) { return s.p.getString("label"+i,NAMES[i]); }
    static Intent target(State s,int i,Context c) {
        String chosen = s.p.getString("app"+i,null);
        if (chosen != null) return Intent.makeMainActivity(ComponentName.unflattenFromString(chosen));
        switch (i) {
            case 0: return new Intent(Intent.ACTION_DIAL);
            case 1: return Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_MESSAGING);
            case 2: return new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
            default: return new Intent(c,Focus.class);
        }
    }
    static Bitmap icon(Context c,State s,int i) {
        Bitmap b=Bitmap.createBitmap(180,180,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(b);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        int color=ink(s);
        p.setColor(color);
        int shape=s.p.getInt("shape",0);
        if (shape!=2) {
            p.setAlpha(25);
            float radius=shape==0?76:30;
            canvas.drawRoundRect(14,14,166,166,radius,radius,p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2);
            p.setAlpha(125);
            canvas.drawRoundRect(14,14,166,166,radius,radius,p);
        }
        String title=name(s,i);
        int style=s.p.getInt("style",s.p.getBoolean("letters",false)?1:2);
        if(style==2 && Glyph.draw(canvas,p,s.p.getString("app"+i,title)))return b;
        if (style==0) {
            try {
                Drawable d;
                if (i==3 && !s.p.contains("app3")) {
                    d=c.getDrawable(R.drawable.tilak);
                    d.setTint(color);
                } else {
                    ResolveInfo ri=c.getPackageManager().resolveActivity(target(s,i,c),PackageManager.MATCH_DEFAULT_ONLY);
                    d=ri==null?null:ri.loadIcon(c.getPackageManager());
                }
                if (d!=null) {
                    d.setBounds(41,41,139,139);
                    d.draw(canvas);
                    return b;
                }
            } catch (RuntimeException ignored) { /* Missing app falls back to its initial. */ }
        }
        p.setColor(color);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.SERIF);
        p.setTextSize(82);
        canvas.drawText(title.isEmpty()?"·":title.substring(0,title.offsetByCodePoints(0,1)).toUpperCase(Locale.ROOT),90,116,p);
        return b;
    }
    static void update(Context c) {
        State s=new State(c);
        RemoteViews views=new RemoteViews(c.getPackageName(),R.layout.dock);
        for (int i=0;i<4;i++) {
            views.setImageViewBitmap(IDS[i],icon(c,s,i));
            views.setContentDescription(IDS[i],name(s,i));
            Intent tap=new Intent(c,Launch.class).putExtra("slot",i);
            views.setOnClickPendingIntent(IDS[i],PendingIntent.getActivity(c,i,tap,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        }
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c,Dock.class),views);
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids) { update(c); }
}
