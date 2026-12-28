package in.satwik.rama;

import android.app.Activity;
import android.os.*;
import android.view.*;
import android.widget.*;

public class Focus extends Activity {
    private State state;
    private TextView title;
    private ImageView ring;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        state = new State(this);
        LinearLayout pane = new LinearLayout(this);
        pane.setGravity(Gravity.CENTER);
        pane.setOrientation(LinearLayout.VERTICAL);
        pane.setBackgroundColor(0xff000000);
        int pad = (int)(getResources().getDisplayMetrics().density*40);
        pane.setPadding(pad,pad,pad,pad);
        title = new TextView(this);
        title.setTextColor(0xfff4ead5);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        pane.addView(title);
        ring = new ImageView(this);
        ring.setContentDescription("Count one chant");
        pane.addView(ring,new LinearLayout.LayoutParams(-1,0,1));
        ring.setOnClickListener(v -> {
            state.tap(this);
            refresh();
            Mala.update(this);
        });
        Button close = new Button(this);
        close.setText("Finish session");
        close.setOnClickListener(v -> finish());
        pane.addView(close);
        setContentView(pane);
    }
    private void refresh() {
        title.setText(state.name()+"   ·   "+state.stats());
        ring.setImageBitmap(Mala.ring(state.total()));
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused) return;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController bars = getWindow().getInsetsController();
            if (bars != null) {
                bars.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                bars.hide(WindowInsets.Type.systemBars());
            }
        } else getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
    }
}
