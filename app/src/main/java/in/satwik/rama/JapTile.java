package in.satwik.rama;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.TileService;

public class JapTile extends TileService {
    @Override public void onStartListening() {
        android.service.quicksettings.Tile tile = getQsTile();
        if (tile != null) {
            tile.setState(android.service.quicksettings.Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }
    @Override public void onClick() {
        Runnable launch = () -> {
            Intent intent = new Intent(this, Focus.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (Build.VERSION.SDK_INT >= 34) {
                startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE));
            } else {
                startActivityAndCollapse(intent);
            }
        };
        if (isLocked()) unlockAndRun(launch); else launch.run();
    }
}
