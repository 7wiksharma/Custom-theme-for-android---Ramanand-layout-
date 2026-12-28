package in.satwik.rama;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.*;

public class PlayerWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){update(c);}
    static void update(Context c){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.vani);
        boolean has=new State(c).p.contains("recording");
        PendingIntent setup=PendingIntent.getActivity(c,8,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.vTitle,setup);
        v.setTextViewText(R.id.vPlay,!has?"Choose audio":Vani.playing?"Ⅱ   Pause":"▶   Play");
        v.setOnClickPendingIntent(R.id.vPlay,has?Vani.command(c,"toggle"):setup);
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c,PlayerWidget.class),v);
    }
}
