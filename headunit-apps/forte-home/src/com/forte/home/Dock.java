package com.forte.home;

import android.accessibilityservice.AccessibilityService;
import android.animation.LayoutTransition;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.os.*;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.widget.*;
import java.util.*;

// "Dynamic island" dock: a floating pill at the bottom of every screen, replacing the TW nav bar.
// Runs as an accessibility service: always-on-top overlay without extra permissions, real Home/Back,
// and it knows the foreground app so it can get out of the way in Android Auto.
public class Dock extends AccessibilityService implements Media.OnChange, SharedPreferences.OnSharedPreferenceChangeListener {
    static final String PREFS = "dock";
    static final String K_HOME = "home", K_BACK = "back", K_VOL = "vol", K_MEDIA = "media", K_HIDE_AA = "hideAA";

    private WindowManager wm;
    private SharedPreferences prefs;
    private Media media;
    private final Handler h = new Handler(Looper.getMainLooper());

    private LinearLayout root, pill, panel, mediaSeg;
    private View homeBtn, backBtn, volGroup, div1, div2, peek, stripBg;
    private ImageView segArt, segPlay, pArt, pPlay;
    private TextView segTitle, pTitle, pArtist;
    private boolean inAA, inRadio, peeking;

    private final AudioManager.OnAudioFocusChangeListener radioFocus = new AudioManager.OnAudioFocusChangeListener() {
        @Override public void onAudioFocusChange(int focusChange) {}
    };

    private void handleRadio(boolean radio) {
        if (radio == inRadio) return;
        inRadio = radio;
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (radio) {
            if (am != null) am.requestAudioFocus(radioFocus, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
            MediaController c = media != null ? media.current() : null;
            if (c != null) {
                try { c.getTransportControls().pause(); } catch (Exception ignored) {}
            }
            if (am != null) {
                long now = SystemClock.uptimeMillis();
                am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
                am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            }
        } else {
            if (am != null) am.abandonAudioFocus(radioFocus);
        }
    }
    // Height of the bottom strip reserved with `adb shell wm overscan 0,0,0,84`: apps lay out above it and the
    // dock sits inside it. 0 when no overscan is set, and the dock then floats over apps as before.
    private int strip;

    static volatile boolean running;

    // The head unit force-stops apps (boot / ACC sleep), and Android then drops a force-stopped accessibility
    // service from enabled_accessibility_services, so the dock never comes back on its own. Home (the launcher,
    // always started at boot) calls this to re-enable it. Needs, once:
    //   adb shell pm grant com.forte.home android.permission.WRITE_SECURE_SETTINGS
    static void ensureRunning(Context c) {
        if (running) return;
        String me = c.getPackageName() + "/" + Dock.class.getName();
        ContentResolver r = c.getContentResolver();
        try {
            String s = android.provider.Settings.Secure.getString(r, "enabled_accessibility_services");
            String others = s == null ? "" : s.replace(me, "").replace("::", ":").replaceAll("^:|:$", "");
            // Write it without us, then with us: an unchanged value would not make Android rebind.
            android.provider.Settings.Secure.putString(r, "enabled_accessibility_services", others);
            android.provider.Settings.Secure.putString(r, "enabled_accessibility_services", others.isEmpty() ? me : others + ":" + me);
            android.provider.Settings.Secure.putInt(r, "accessibility_enabled", 1);
            android.util.Log.i("ForteDock", "dock was not running, re-enabled");
        } catch (SecurityException e) {
            android.util.Log.e("ForteDock", "dock down and WRITE_SECURE_SETTINGS not granted", e);
        }
    }

    // Headunit Revived's own "start on Bluetooth" only fires while its process is alive; after a cold boot this
    // firmware won't start a non-running app for a broadcast. The dock is always up, so it launches AA instead.
    private final BroadcastReceiver btConnect = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { launchAA(); }
    };

    private void launchAA() {
        ComponentName aa = Ui.aaApp(this);
        if (aa != null) Ui.launch(this, aa);
    }

    private static boolean phoneConnected() {
        android.bluetooth.BluetoothAdapter bt = android.bluetooth.BluetoothAdapter.getDefaultAdapter();
        if (bt == null || !bt.isEnabled()) return false;
        // 11 = A2DP_SINK, 16 = HEADSET_CLIENT (hidden constants): the head unit plays the phone's media / calls.
        return bt.getProfileConnectionState(11) == android.bluetooth.BluetoothProfile.STATE_CONNECTED
                || bt.getProfileConnectionState(16) == android.bluetooth.BluetoothProfile.STATE_CONNECTED;
    }

    @Override protected void onServiceConnected() {
        running = true;
        registerReceiver(btConnect, new IntentFilter(android.bluetooth.BluetoothDevice.ACTION_ACL_CONNECTED));
        if (phoneConnected()) launchAA(); // phone often connects before the dock is up at boot
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.registerOnSharedPreferenceChangeListener(this);
        try {
            Rect r = new Rect();
            Display.class.getMethod("getOverscanInsets", Rect.class).invoke(wm.getDefaultDisplay(), r); // hidden API, fine on 8.1
            strip = r.bottom;
        } catch (Exception ignored) { }
        // The strip is dropped while Android Auto is fullscreen; if the dock restarts then, remember the real size.
        if (strip > 0) prefs.edit().putInt("strip", strip).apply(); else strip = prefs.getInt("strip", 0);
        if (strip > 0) { // opaque backing so the strip reads as a bar
            stripBg = new View(this);
            stripBg.setBackgroundColor(0xFF000000);
            wm.addView(stripBg, overlay(WindowManager.LayoutParams.MATCH_PARENT, strip, 0));
        }
        buildDock();
        buildPeek();
        media = new Media(this, this);
        media.start();
        applyPrefs();
    }

    // ---------- views ----------
    private WindowManager.LayoutParams overlay(int w, int hgt, int y) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, hgt,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        p.y = y - strip; // negative = below the app area, i.e. inside the reserved strip
        return p;
    }

    private Drawable pillBg(float r) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0xF5121823);       // Ui.SURFACE, nearly opaque so it reads over any app
        d.setCornerRadius(r);
        d.setStroke(1, 0x29FFFFFF);
        return d;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(0x26FFFFFF);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(1, 30);
        p.leftMargin = p.rightMargin = 8;
        v.setLayoutParams(p);
        return v;
    }

    private void buildDock() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(16, 16, 16, 4);                       // room for the shadow
        root.setLayoutTransition(new LayoutTransition());

        // expanded mini player, shown above the pill when the track is tapped
        panel = new LinearLayout(this);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setPadding(16, 16, 20, 16);
        panel.setBackground(pillBg(30));
        panel.setElevation(18);
        pArt = new ImageView(this);
        pArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Ui.round(pArt, 18);
        panel.addView(pArt, new LinearLayout.LayoutParams(96, 96));
        LinearLayout pInfo = new LinearLayout(this);
        pInfo.setOrientation(LinearLayout.VERTICAL);
        pInfo.setPadding(18, 0, 0, 0);
        pTitle = Ui.text(this, "", 22, Ui.TEXT, "sans-serif-medium");
        pArtist = Ui.text(this, "", 16, Ui.TEXT2, "sans-serif");
        pInfo.addView(pTitle, new LinearLayout.LayoutParams(330, -2));
        pInfo.addView(pArtist, new LinearLayout.LayoutParams(330, -2));
        LinearLayout ctl = new LinearLayout(this);
        ctl.setGravity(Gravity.CENTER_VERTICAL);
        ctl.setPadding(0, 10, 0, 0);
        ctl.addView(Ui.iconButton(this, Icon.PREV, 46, 0, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View v) { Media.prev(media.current()); poke(); }
        }));
        pPlay = Ui.iconButton(this, Icon.PLAY, 52, Ui.TEXT, Ui.BG_TOP, new View.OnClickListener() {
            public void onClick(View v) { Media.toggle(media.current()); poke(); }
        });
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(52, 52); pp.leftMargin = pp.rightMargin = 10;
        ctl.addView(pPlay, pp);
        ctl.addView(Ui.iconButton(this, Icon.NEXT, 46, 0, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View v) { Media.next(media.current()); poke(); }
        }));
        pInfo.addView(ctl);
        panel.addView(pInfo);
        panel.setVisibility(View.GONE);
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(-2, -2);
        panelLp.bottomMargin = 10;
        root.addView(panel, panelLp);

        // the pill
        pill = new LinearLayout(this);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(10, 8, 10, 8);
        pill.setBackground(pillBg(38));
        pill.setElevation(18);
        pill.setLayoutTransition(new LayoutTransition());

        homeBtn = Ui.iconButton(this, Icon.HOME, 58, 0, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View v) { collapse(); performGlobalAction(GLOBAL_ACTION_HOME); }
        });
        backBtn = Ui.iconButton(this, Icon.BACK, 58, 0, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View v) { collapse(); performGlobalAction(GLOBAL_ACTION_BACK); }
        });
        pill.addView(homeBtn);
        pill.addView(backBtn);
        div1 = divider();
        pill.addView(div1);

        mediaSeg = new LinearLayout(this);
        mediaSeg.setGravity(Gravity.CENTER_VERTICAL);
        segArt = new ImageView(this);
        segArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Ui.round(segArt, 21);
        mediaSeg.addView(segArt, new LinearLayout.LayoutParams(42, 42));
        segTitle = Ui.text(this, "", 17, Ui.TEXT, "sans-serif-medium");
        segTitle.setEllipsize(android.text.TextUtils.TruncateAt.MARQUEE);
        segTitle.setMarqueeRepeatLimit(-1);
        segTitle.setSelected(true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(190, -2);
        tp.leftMargin = 12; tp.rightMargin = 4;
        mediaSeg.addView(segTitle, tp);
        segPlay = Ui.iconButton(this, Icon.PLAY, 46, 0x1FFFFFFF, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View v) { Media.toggle(media.current()); }
        });
        mediaSeg.addView(segPlay);
        mediaSeg.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (panel.getVisibility() == View.VISIBLE) collapse(); else expand(); }
        });
        pill.addView(mediaSeg);
        div2 = divider();
        pill.addView(div2);

        LinearLayout vol = new LinearLayout(this);
        vol.addView(Ui.iconButton(this, Icon.VOL_DOWN, 58, 0, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View v) { Ui.volume(Dock.this, false); }
        }));
        vol.addView(Ui.iconButton(this, Icon.VOL_UP, 58, 0, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View v) { Ui.volume(Dock.this, true); }
        }));
        volGroup = vol;
        pill.addView(vol);

        root.addView(pill, new LinearLayout.LayoutParams(-2, -2));  // keep its own width when the panel opens
        wm.addView(root, overlay(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, 6));
    }

    // Invisible strip along the bottom edge while the dock is hidden: swipe up to peek.
    private void buildPeek() {
        peek = new View(this);
        peek.setOnTouchListener(new View.OnTouchListener() {
            float y0;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) y0 = e.getRawY();
                else if (e.getAction() == MotionEvent.ACTION_MOVE && y0 - e.getRawY() > 30) {
                    peeking = true; updateVisibility();
                    h.removeCallbacks(endPeek); h.postDelayed(endPeek, 5000);
                }
                return true;
            }
        });
        peek.setVisibility(View.GONE);
        wm.addView(peek, overlay(WindowManager.LayoutParams.MATCH_PARENT, 22, 0));
    }

    private final Runnable endPeek = new Runnable() { public void run() { peeking = false; updateVisibility(); } };
    private final Runnable autoCollapse = new Runnable() { public void run() { collapse(); } };

    private void expand() { panel.setVisibility(View.VISIBLE); poke(); }
    private void collapse() { panel.setVisibility(View.GONE); h.removeCallbacks(autoCollapse); }
    private void poke() { h.removeCallbacks(autoCollapse); h.postDelayed(autoCollapse, 8000); if (peeking) { h.removeCallbacks(endPeek); h.postDelayed(endPeek, 5000); } }

    // ---------- state ----------
    // Everything defaults on except hiding in Android Auto: the dock has its own reserved strip now.
    static boolean def(String k) { return !K_HIDE_AA.equals(k); }
    private boolean on(String k) { return prefs.getBoolean(k, def(k)); }

    private void applyPrefs() {
        homeBtn.setVisibility(on(K_HOME) ? View.VISIBLE : View.GONE);
        backBtn.setVisibility(on(K_BACK) ? View.VISIBLE : View.GONE);
        volGroup.setVisibility(on(K_VOL) ? View.VISIBLE : View.GONE);
        onMediaChanged(media == null ? null : media.current());
        updateVisibility();
    }

    @Override public void onMediaChanged(MediaController c) {
        String title = Media.title(this, c);
        boolean show = on(K_MEDIA) && title != null;
        mediaSeg.setVisibility(show ? View.VISIBLE : View.GONE);
        if (!show) collapse();
        boolean nav = on(K_HOME) || on(K_BACK);
        div1.setVisibility(show && nav ? View.VISIBLE : View.GONE);
        div2.setVisibility(show && on(K_VOL) ? View.VISIBLE : View.GONE);
        if (!show) div1.setVisibility(nav && on(K_VOL) ? View.VISIBLE : View.GONE);
        if (title == null) return;
        String artist = Media.artist(c);
        segTitle.setText(artist != null ? title + "  ·  " + artist : title);
        pTitle.setText(title);
        pArtist.setText(artist != null ? artist : "");
        Bitmap art = Media.art(c);
        if (art != null) { segArt.setImageBitmap(art); pArt.setImageBitmap(art); segArt.setBackground(null); pArt.setBackground(null); segArt.setPadding(0, 0, 0, 0); pArt.setPadding(0, 0, 0, 0); }
        else {
            segArt.setImageDrawable(new Icon(Icon.MUSIC, Ui.TEXT2)); segArt.setBackground(Ui.circle(Ui.SURFACE_HI)); segArt.setPadding(10, 10, 10, 10);
            pArt.setImageDrawable(new Icon(Icon.MUSIC, Ui.TEXT3)); pArt.setBackground(Ui.circle(Ui.SURFACE_HI)); pArt.setPadding(26, 26, 26, 26);
        }
        boolean playing = Media.playing(c);
        segPlay.setImageDrawable(new Icon(playing ? Icon.PAUSE : Icon.PLAY, playing ? Ui.ON_ACCENT : Ui.TEXT)); segPlay.setBackground(Ui.circle(playing ? Ui.ACCENT : Ui.SURFACE_HI));
        pPlay.setImageDrawable(new Icon(playing ? Icon.PAUSE : Icon.PLAY, playing ? Ui.ON_ACCENT : Ui.BG_TOP)); pPlay.setBackground(Ui.circle(playing ? Ui.ACCENT : Ui.TEXT));
    }

    private boolean fullscreen;

    // Android Auto gets the whole screen: drop the reserved strip (needs WRITE_SECURE_SETTINGS, already granted)
    // and move the dock windows down by the same amount so the peek edge stays on the screen's bottom edge.
    private void setFullscreen(boolean full) {
        if (strip == 0 || full == fullscreen) return;
        fullscreen = full;
        try {
            Object iwm = Class.forName("android.view.WindowManagerGlobal").getMethod("getWindowManagerService").invoke(null);
            iwm.getClass().getMethod("setOverscan", int.class, int.class, int.class, int.class, int.class)
                    .invoke(iwm, Display.DEFAULT_DISPLAY, 0, 0, 0, full ? 0 : strip);
        } catch (Exception e) { android.util.Log.e("ForteDock", "setOverscan", e); }
        int shift = full ? strip : 0;
        for (View v : new View[]{root, peek}) {
            WindowManager.LayoutParams p = (WindowManager.LayoutParams) v.getLayoutParams();
            p.y = (v == root ? 6 : 0) - strip + shift;
            wm.updateViewLayout(v, p);
        }
        if (stripBg != null) stripBg.setVisibility(full ? View.GONE : View.VISIBLE);
    }

    private void updateVisibility() {
        setFullscreen(inAA && on(K_HIDE_AA));
        boolean hidden = inAA && on(K_HIDE_AA) && !peeking;
        root.setVisibility(hidden ? View.GONE : View.VISIBLE);
        peek.setVisibility(inAA && on(K_HIDE_AA) ? View.VISIBLE : View.GONE);
        if (hidden) collapse();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || e.getPackageName() == null) return;
        String pkg = e.getPackageName().toString();
        if (pkg.equals("com.android.systemui")) return;    // shade, volume popups: not an app switch
        // Our own overlay windows (dock showing/hiding) also fire this, as android.view/widget classes; reading those
        // as "left Android Auto" made the dock reappear over AA. Only activities count as app switches.
        CharSequence cls = e.getClassName();
        if (cls != null && (cls.toString().startsWith("android.widget.") || cls.toString().startsWith("android.view."))) return;
        handleRadio("com.tw.radio".equals(pkg));
        boolean aa = false;
        for (ComponentName cn : Ui.AA) if (cn.getPackageName().equals(pkg)) aa = true;
        if (aa != inAA) { inAA = aa; peeking = false; updateVisibility(); }
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences p, String key) { if (!"strip".equals(key)) applyPrefs(); }

    @Override public void onInterrupt() {}

    @Override public void onDestroy() {
        running = false;
        setFullscreen(false); // never leave the car without the strip
        try { unregisterReceiver(btConnect); } catch (Exception ignored) {}
        if (media != null) media.stop();
        if (prefs != null) prefs.unregisterOnSharedPreferenceChangeListener(this);
        try { wm.removeView(root); wm.removeView(peek); } catch (Exception ignored) {}
        try { if (stripBg != null) wm.removeView(stripBg); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
