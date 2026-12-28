package in.satwik.rama;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.net.Uri;
import android.os.*;
import android.widget.*;

public class Vani extends Service {
    static volatile boolean playing;
    private MediaPlayer player;
    private MediaSession session;
    private AudioManager audio;
    private AudioFocusRequest focus;
    private boolean ready;
    private final BroadcastReceiver unplug=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){if(playing)pause();}
    };
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable timeout=this::stopSelf;
    static PendingIntent command(Context c,String action){
        return PendingIntent.getForegroundService(c,0,new Intent(c,Vani.class).setAction(action),PendingIntent.FLAG_IMMUTABLE);
    }
    static AudioAttributes attributes(){
        return new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
    }
    @Override public void onCreate(){
        super.onCreate();
        audio=getSystemService(AudioManager.class);
        focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes()).setWillPauseWhenDucked(true)
            .setOnAudioFocusChangeListener(change->{if(change<0&&playing)pause();}).build();
        session=new MediaSession(this,"Guru Vani");
        session.setCallback(new MediaSession.Callback(){
            public void onPause(){pause();}
            public void onPlay(){if(ready)play();}
            public void onStop(){stopSelf();}
        });
        session.setActive(true);
        getSystemService(NotificationManager.class).createNotificationChannel(
            new NotificationChannel("vani","Guru Vani",NotificationManager.IMPORTANCE_LOW));
        IntentFilter f=new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
        if(Build.VERSION.SDK_INT>=33)registerReceiver(unplug,f,RECEIVER_NOT_EXPORTED);
        else registerReceiver(unplug,f);
    }
    void status(){
        int state=!ready?PlaybackState.STATE_BUFFERING:playing?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED;
        session.setPlaybackState(new PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY|PlaybackState.ACTION_STOP|PlaybackState.ACTION_PLAY_PAUSE)
            .setState(state,ready?player.getCurrentPosition():0,playing?1:0).build());
        Notification n=new Notification.Builder(this,"vani").setSmallIcon(R.drawable.tilak)
            .setContentTitle("Guru Vani").setContentText(!ready?"Loading…":playing?"Playing":"Paused")
            .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1))
            .addAction(playing?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,
                playing?"Pause":"Play",command(this,"toggle"))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel,"Stop",command(this,"stop")).build();
        startForeground(42,n);
        PlayerWidget.update(this);
        for(Runnable r:new java.util.HashSet<>(Light.screens))r.run();
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        status();
        String action=intent==null?"stop":intent.getAction();
        if("stop".equals(action)){stopSelf();return START_NOT_STICKY;}
        if(player!=null && !"new".equals(action)){
            if(ready){if(playing)pause();else play();}
            return START_NOT_STICKY;
        }
        release();
        String path=new State(this).p.getString("recording",null);
        if(path==null){fail();return START_NOT_STICKY;}
        try{
            player=new MediaPlayer();
            player.setAudioAttributes(attributes());
            player.setDataSource(this,Uri.parse(path));
            player.setOnPreparedListener(mp->{if(mp==player){ready=true;play();}});
            player.setOnCompletionListener(mp->stopSelf());
            player.setOnErrorListener((mp,w,e)->{fail();return true;});
            player.prepareAsync();
        }catch(Exception e){fail();}
        return START_NOT_STICKY;
    }
    void fail(){
        Toast.makeText(this,"Choose an accessible audio file in RAMA",Toast.LENGTH_LONG).show();
        stopSelf();
    }
    void play(){
        handler.removeCallbacks(timeout);
        if(audio.requestAudioFocus(focus)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){stopSelf();return;}
        player.start();playing=true;status();
    }
    void pause(){
        if(!ready||!playing)return;
        player.pause();playing=false;audio.abandonAudioFocusRequest(focus);status();
        handler.postDelayed(timeout,300000);
    }
    void release(){
        handler.removeCallbacks(timeout);
        ready=false;playing=false;
        if(player!=null){player.setOnErrorListener(null);player.setOnPreparedListener(null);player.setOnCompletionListener(null);player.release();player=null;}
        audio.abandonAudioFocusRequest(focus);
    }
    @Override public void onDestroy(){
        unregisterReceiver(unplug);release();session.release();stopForeground(true);
        PlayerWidget.update(this);
        for(Runnable r:new java.util.HashSet<>(Light.screens))r.run();
        super.onDestroy();
    }
    public IBinder onBind(Intent i){return null;}
}
