package in.satwik.rama;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.widget.Toast;

public class Launch extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        int i = getIntent().getIntExtra("slot", -1);
        if (i>=0 && i<4) {
            try {
                startActivity(Dock.target(new State(this),i,this));
            } catch (RuntimeException e) {
                Toast.makeText(this,"App unavailable. Choose another shortcut in RAMA.",Toast.LENGTH_LONG).show();
            }
        }
        finish();
    }
}
