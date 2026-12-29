// target/src/com/zorx/rat/BlockNavService.java
// Accessibility yang bunuh back/home/recent selama lock aktif
package com.zorx.rat;

import android.accessibilityservice.*;
import android.content.*;
import android.view.accessibility.AccessibilityEvent;

public class BlockNavService extends AccessibilityService {
    boolean active;
    String lockedPkg;
    @Override protected void onServiceConnected() {
        refresh();
    }
    void refresh() {
        SharedPreferences sp = getSharedPreferences("zorx", MODE_PRIVATE);
        active = sp.getBoolean("locked", false);
        lockedPkg = sp.getString("lock_pkg", null);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        refresh();
        if (active) {
            performGlobalAction(GLOBAL_ACTION_HOME);
            return;
        }
        if (e.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && lockedPkg != null) {
            CharSequence p = e.getPackageName();
            if (p != null && p.toString().equals(lockedPkg)) {
                performGlobalAction(GLOBAL_ACTION_HOME);
            }
        }
    }
    @Override public void onInterrupt() {}
}
