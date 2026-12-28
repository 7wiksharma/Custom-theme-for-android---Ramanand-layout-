package in.satwik.rama;

import android.service.notification.*;
import android.os.SystemClock;
import java.util.*;

public class Light extends NotificationListenerService {
    static long last=-10000;
    static final Set<Runnable> screens=new HashSet<>();
    static void pulse(){
        last=SystemClock.elapsedRealtime();
        for(Runnable screen:new HashSet<>(screens)) screen.run();
    }
    @Override public void onNotificationPosted(StatusBarNotification n){
        if(n==null || n.isOngoing() || n.getPackageName().equals(getPackageName())) return;
        android.content.SharedPreferences prefs=getSharedPreferences("sadhana",0);
        if(prefs.getBoolean("edge",false) &&
            prefs.getStringSet("sources",Collections.emptySet()).contains(n.getPackageName())) pulse();
    }
}
