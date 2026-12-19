package com.forte.home;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

// Toggle what the dock shows. Changes apply live (the Dock listens to the same prefs).
public class DockSettings extends Activity {
    private SharedPreferences prefs;
    private LinearLayout list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setBackgroundDrawable(Ui.background());
        prefs = getSharedPreferences(Dock.PREFS, MODE_PRIVATE);
        ScrollView sv = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(24, 22, 24, 140);
        sv.addView(list);
        setContentView(sv);
    }

    @Override protected void onResume() {
        super.onResume();
        list.removeAllViews();
        list.addView(Ui.text(this, "Dock", 40, Ui.TEXT, "sans-serif-light"));
        list.addView(gap(6));
        list.addView(Ui.text(this, "Choose what the floating dock shows.", 18, Ui.TEXT2, "sans-serif"));
        list.addView(gap(22));

        LinearLayout card = group();
        card.addView(toggle("Home button", Dock.K_HOME));
        card.addView(line());
        card.addView(toggle("Back button", Dock.K_BACK));
        card.addView(line());
        card.addView(toggle("Volume buttons", Dock.K_VOL));
        card.addView(line());
        card.addView(toggle("Now playing", Dock.K_MEDIA));
        list.addView(card);
        list.addView(gap(18));

        LinearLayout card2 = group();
        card2.addView(toggle("Hide in Android Auto", Dock.K_HIDE_AA));
        list.addView(card2);
        list.addView(gap(8));
        list.addView(Ui.text(this, "Swipe up from the bottom edge to peek while it's hidden.", 15, Ui.TEXT3, "sans-serif"));
        list.addView(gap(26));

        LinearLayout card3 = group();
        card3.addView(status("Dock service", enabled(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, ".Dock"),
                new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        card3.addView(line());
        card3.addView(status("Now-playing access", enabled("enabled_notification_listeners", ".Listener"),
                new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")));
        list.addView(card3);
    }

    private boolean enabled(String key, String cls) {
        String v = Settings.Secure.getString(getContentResolver(), key);
        return v != null && v.contains(getPackageName()) && v.contains(cls);
    }

    private LinearLayout group() {
        LinearLayout g = new LinearLayout(this);
        g.setOrientation(LinearLayout.VERTICAL);
        g.setBackground(Ui.glass(26));
        g.setPadding(24, 6, 18, 6);
        return g;
    }

    private View gap(int px) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1, px)); return v; }

    private View line() {
        View v = new View(this);
        v.setBackgroundColor(0x14FFFFFF);
        v.setLayoutParams(new LinearLayout.LayoutParams(-1, 1));
        return v;
    }

    private View row(String label) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(76);
        r.addView(Ui.text(this, label, 21, Ui.TEXT, "sans-serif"), new LinearLayout.LayoutParams(0, -2, 1));
        return r;
    }

    private View toggle(String label, final String key) {
        LinearLayout r = (LinearLayout) row(label);
        final Switch s = new Switch(this);
        s.setChecked(prefs.getBoolean(key, Dock.def(key)));
        s.setScaleX(1.25f); s.setScaleY(1.25f);
        s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean on) { prefs.edit().putBoolean(key, on).apply(); }
        });
        r.addView(s);
        r.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { s.toggle(); } });
        return r;
    }

    private View status(String label, boolean ok, final Intent fix) {
        LinearLayout r = (LinearLayout) row(label);
        TextView t = Ui.text(this, ok ? "On" : "Turn on  ›", 18, ok ? 0xFF4ADE80 : 0xFFFBBF24, "sans-serif-medium");
        r.addView(t);
        if (!ok) r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { try { startActivity(fix); } catch (Exception ignored) {} }
        });
        return r;
    }
}
