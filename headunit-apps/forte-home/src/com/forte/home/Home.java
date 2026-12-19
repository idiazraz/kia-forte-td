package com.forte.home;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.session.MediaController;
import android.os.*;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.io.InputStream;

// Home: the owner's car is the stage (no card), clock above it, then a media band,
// Android Auto as the single primary action, and five core shortcuts.
// Sized for the TS7's 768x1024 portrait screen; the floating dock owns the bottom ~110 px.
public class Home extends Activity implements Media.OnChange {
    private static final int SIDE = 28;

    private Media media;
    private final Handler h = new Handler(Looper.getMainLooper());

    private ImageView mArt, mPlay;
    private TextView mTitle, mSub;
    private View mFill;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setBackgroundDrawable(Ui.background());

        FrameLayout stage = new FrameLayout(this);
        stage.addView(carStage(), new FrameLayout.LayoutParams(-1, 480, Gravity.TOP));
        stage.addView(clock(), new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START));
        ImageView gear = Ui.iconButton(this, Icon.SETTINGS, 52, 0, Ui.TEXT2, new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(Home.this, DockSettings.class)); }
        });
        FrameLayout.LayoutParams gp = new FrameLayout.LayoutParams(52, 52, Gravity.TOP | Gravity.END);
        gp.topMargin = 22; gp.rightMargin = SIDE - 10;
        stage.addView(gear, gp);

        LinearLayout lower = new LinearLayout(this);
        lower.setOrientation(LinearLayout.VERTICAL);
        lower.setPadding(SIDE, 0, SIDE, 0);
        lower.addView(mediaBand(), new LinearLayout.LayoutParams(-1, -2));
        lower.addView(aaButton(), lp(-1, 88, 26));
        lower.addView(shortcuts(), lp(-1, -2, 28));
        FrameLayout.LayoutParams lowerLp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        lowerLp.topMargin = 490;
        stage.addView(lower, lowerLp);

        setContentView(stage);
        media = new Media(this, this);
        startPanelKeys();
    }

    private static LinearLayout.LayoutParams lp(int w, int hgt, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, hgt);
        p.topMargin = top;
        return p;
    }

    // ---------- clock ----------
    private View clock() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(SIDE, 18, 0, 0);
        TextClock time = new TextClock(this);
        time.setFormat24Hour("HH:mm"); time.setFormat12Hour("h:mm");
        time.setTextSize(TypedValue.COMPLEX_UNIT_PX, 104);
        time.setTextColor(Ui.TEXT);
        time.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        time.setIncludeFontPadding(false);
        time.setSingleLine(true);
        TextClock date = new TextClock(this);
        date.setFormat24Hour("EEEE, d MMMM"); date.setFormat12Hour("EEEE, d MMMM");
        date.setTextSize(TypedValue.COMPLEX_UNIT_PX, 22);
        date.setTextColor(Ui.TEXT2);
        date.setPadding(4, 0, 0, 0);
        box.addView(time, new LinearLayout.LayoutParams(380, -2)); // fixed: TextClock under-measures light weights
        box.addView(date);
        return box;
    }

    // ---------- car stage: render, floor shadow, faint reflection ----------
    private View carStage() {
        FrameLayout f = new FrameLayout(this);
        Bitmap car = null;
        try (InputStream in = getAssets().open("car.png")) { car = BitmapFactory.decodeStream(in); } catch (Exception e) { }
        if (car == null) return f;

        ImageView iv = new ImageView(this);
        iv.setImageBitmap(car);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1, 340, Gravity.BOTTOM);
        f.addView(iv, cp);
        return f;
    }

    // ---------- media band ----------
    private View mediaBand() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        mArt = new ImageView(this);
        mArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Ui.round(mArt, 16);
        row.addView(mArt, new LinearLayout.LayoutParams(84, 84));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(20, 0, 12, 0);
        mTitle = Ui.text(this, "", 24, Ui.TEXT, "sans-serif-medium");
        mSub = Ui.text(this, "", 18, Ui.TEXT2, "sans-serif");
        info.addView(mTitle);
        info.addView(mSub, lp(-1, -2, 6));
        row.addView(info, new LinearLayout.LayoutParams(0, -2, 1));

        row.addView(Ui.iconButton(this, Icon.PREV, 56, 0, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View x) { Media.prev(media.current()); }
        }));
        mPlay = Ui.iconButton(this, Icon.PLAY, 64, Ui.SURFACE_HI, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View x) { Media.toggle(media.current()); }
        });
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(64, 64); pp.leftMargin = pp.rightMargin = 6;
        row.addView(mPlay, pp);
        row.addView(Ui.iconButton(this, Icon.NEXT, 56, 0, Ui.TEXT, new View.OnClickListener() {
            public void onClick(View x) { Media.next(media.current()); }
        }));
        v.addView(row);

        FrameLayout track = new FrameLayout(this);           // thin progress line under the band
        track.setBackgroundColor(Ui.HAIRLINE);
        mFill = new View(this);
        mFill.setBackgroundColor(Ui.ACCENT);
        mFill.setPivotX(0);
        track.addView(mFill, new FrameLayout.LayoutParams(-1, -1));
        v.addView(track, lp(-1, 2, 18));
        onMediaChanged(null);
        return v;
    }

    @Override public void onMediaChanged(MediaController c) {
        boolean playing = Media.playing(c);
        if (c == null) {
            mTitle.setText("Nothing playing");
            mSub.setText("Play from your phone or the radio");
        } else {
            String title = Media.title(this, c), artist = Media.artist(c), app = Media.appName(this, c.getPackageName());
            mTitle.setText(title);
            String state = playing ? "Playing" : "Paused";
            mSub.setText(artist != null ? artist : title.equals(app) ? state : state + " on " + app);
        }
        mPlay.setImageDrawable(new Icon(playing ? Icon.PAUSE : Icon.PLAY, playing ? Ui.ON_ACCENT : Ui.TEXT));
        mPlay.setBackground(Ui.circle(playing ? Ui.ACCENT : Ui.SURFACE_HI));
        Bitmap art = Media.art(c);
        if (art != null) {
            mArt.setImageBitmap(art); mArt.setBackground(null); mArt.setPadding(0, 0, 0, 0);
        } else {
            mArt.setImageDrawable(new Icon(Icon.MUSIC, Ui.TEXT3));
            mArt.setBackground(Ui.glass(16));
            mArt.setPadding(24, 24, 24, 24);
        }
        updateProgress();
    }

    private void updateProgress() {
        float p = Media.progress(media == null ? null : media.current());
        mFill.setVisibility(p < 0 ? View.INVISIBLE : View.VISIBLE);
        mFill.setScaleX(Math.max(0, p));
    }

    private final Runnable tick = new Runnable() {
        public void run() { updateProgress(); h.postDelayed(this, 1000); }
    };

    // ---------- Android Auto: the one primary action ----------
    private View aaButton() {
        LinearLayout v = new LinearLayout(this);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setPadding(28, 0, 24, 0);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Ui.ACCENT);
        bg.setCornerRadius(44);
        v.setBackground(bg);
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(new Icon(Icon.LINK, Ui.ON_ACCENT));
        v.addView(icon, new LinearLayout.LayoutParams(40, 40));
        TextView t = Ui.text(this, "Android Auto", 26, Ui.ON_ACCENT, "sans-serif-medium");
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1); tp.leftMargin = 18;
        v.addView(t, tp);
        ImageView chev = new ImageView(this);
        chev.setImageDrawable(new Icon(Icon.CHEVRON, Ui.ON_ACCENT));
        v.addView(chev, new LinearLayout.LayoutParams(28, 28));
        Ui.pressable(v, new View.OnClickListener() {
            public void onClick(View view) {
                ComponentName aa = Ui.aaApp(Home.this);
                if (aa != null) Ui.launch(Home.this, aa);
                else Toast.makeText(Home.this, "Install Headunit Revived to use Android Auto", Toast.LENGTH_LONG).show();
            }
        });
        return v;
    }

    // ---------- shortcuts: five uniform round buttons ----------
    private View shortcuts() {
        // Sound opens Forte Audio; falls back to the stock EQ until that is installed.
        ComponentName sound = new ComponentName(this, "com.forte.audio.Main"); // built into this APK
        if (!Ui.installed(this, sound)) sound = new ComponentName("com.tw.eq", "com.tw.eq.EQActivity");
        Object[][] items = {
                {"Music", Icon.MUSIC, new ComponentName("com.tw.media", "com.tw.music.MusicActivity")},
                {"Radio", Icon.RADIO, "radio"},
                {"Phone", Icon.PHONE, new ComponentName("com.tw.bt", "com.tw.bt.ATBluetoothActivity")},
                {"Sound", Icon.EQ, sound},
                {"Apps", Icon.APPS, "apps"},
        };
        LinearLayout row = new LinearLayout(this);
        for (Object[] it : items) {
            final Object action = it[2];
            boolean available = !(action instanceof ComponentName) || Ui.installed(this, (ComponentName) action);
            if ("radio".equals(action)) available = Ui.installed(this, new ComponentName("com.tw.radio", "com.tw.radio.netradio.view.CloudRadioActivity"));
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            ImageView ic = new ImageView(this);
            ic.setImageDrawable(new Icon((Integer) it[1], available ? Ui.TEXT : Ui.TEXT3));
            ic.setBackground(Ui.glass(36));
            ic.setPadding(21, 21, 21, 21);
            cell.addView(ic, new LinearLayout.LayoutParams(72, 72));
            TextView t = Ui.text(this, (String) it[0], 16, available ? Ui.TEXT2 : Ui.TEXT3, "sans-serif");
            t.setGravity(Gravity.CENTER);
            cell.addView(t, lp(-1, -2, 10));
            if (available) Ui.pressable(cell, new View.OnClickListener() {
                public void onClick(View v) {
                    if (action instanceof ComponentName) Ui.launch(Home.this, (ComponentName) action);
                    else if ("apps".equals(action)) startActivity(new Intent(Home.this, Apps.class));
                    else if ("radio".equals(action) && !Ui.twKey(Ui.KEY_RADIO))
                        Ui.launch(Home.this, new ComponentName("com.tw.radio", "com.tw.radio.netradio.view.CloudRadioActivity"));
                }
            });
            row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return row;
    }

    // ---------- lifecycle ----------
    @Override protected void onResume() {
        super.onResume();
        startPanelKeys();
        media.start();
        h.post(tick);
        h.postDelayed(dockCheck, 4000); // give Android time to bind the dock after boot first
    }
    private final Runnable dockCheck = new Runnable() { public void run() { Dock.ensureRunning(Home.this); } };
    @Override protected void onPause() { super.onPause(); media.stop(); h.removeCallbacks(tick); }
    @Override public void onBackPressed() { /* home stays home */ }

    private void startPanelKeys() {
        try {
            startForegroundService(new Intent(this, KeyService.class));
        } catch (Exception ignored) { }
        // com.tw.service force-stops us at ACC off, which drops ViPER. The DSP lives in this APK (sources from
        // ../forte-audio) because the Sprd firmware silently blocks starting another app's service.
        try {
            startForegroundService(new Intent(this, com.forte.audio.Dsp.class));
        } catch (Exception ignored) { }
    }
}
