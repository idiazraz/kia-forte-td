package com.forte.home;

import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.AudioManager;
import android.view.*;
import android.widget.*;
import java.lang.reflect.Method;

// Design tokens (BYD-style glossy dark), shared view helpers, app launching and TW keys.
final class Ui {
    // ---------- tokens ----------
    // Restrained: blue-tinted near-black neutrals + one accent (cyan), used only for the primary action,
    // playback and progress. Scene: quick glances at a 9.7" portrait screen, harsh daylight or night driving.
    static final int BG_TOP = 0xFF06090F, BG_BOTTOM = 0xFF0B1019;
    static final int SURFACE = 0xFF121823, SURFACE_HI = 0xFF1A2230, HAIRLINE = 0x1FFFFFFF;
    static final int TEXT = 0xFFF2F5F9, TEXT2 = 0xB3F2F5F9, TEXT3 = 0x80F2F5F9;   // 2nd/3rd tiers still >= 4.5:1 on BG
    static final int ACCENT = 0xFF38D1F2, ON_ACCENT = 0xFF04121A;
    static final int CYAN = ACCENT, BLUE = 0xFF3B82F6;
    static final int RADIUS = 28;

    // Near-black with a soft lift toward the middle where the car sits; no decorative blobs.
    static Drawable background() {
        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{BG_TOP, BG_BOTTOM, BG_TOP});
        GradientDrawable lift = new GradientDrawable();
        lift.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        lift.setGradientCenter(0.5f, 0.32f);
        lift.setGradientRadius(520);
        lift.setColors(new int[]{0x14A9C7E8, 0x00000000});
        return new LayerDrawable(new Drawable[]{base, lift});
    }

    // Solid surface with a hairline: for panels that need separation (dock, settings groups, drawer).
    static Drawable glass(float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(SURFACE);
        d.setCornerRadius(radius);
        d.setStroke(1, HAIRLINE);
        return d;
    }

    static GradientDrawable gradient(int a, int b, float radius) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a, b});
        g.setCornerRadius(radius);
        return g;
    }

    static GradientDrawable circle(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    static TextView text(Context c, String s, float px, int color, String family) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, px);
        t.setTextColor(color);
        t.setTypeface(Typeface.create(family, Typeface.NORMAL));
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setIncludeFontPadding(false);
        return t;
    }

    static void round(View v, final float radius) {
        v.setClipToOutline(true);
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline o) { o.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius); }
        });
    }

    static void pressable(View v, View.OnClickListener l) {
        v.setOnClickListener(l);
        v.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View view, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) view.animate().scaleX(.94f).scaleY(.94f).setDuration(90).start();
                else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL)
                    view.animate().scaleX(1).scaleY(1).setDuration(180).start();
                return false;
            }
        });
    }

    static ImageView iconButton(Context c, int iconType, int size, int bg, int fg, View.OnClickListener l) {
        ImageView v = new ImageView(c);
        v.setImageDrawable(new Icon(iconType, fg));
        int pad = size * 27 / 100;
        v.setPadding(pad, pad, pad, pad);
        if (bg != 0) v.setBackground(circle(bg));
        v.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        pressable(v, l);
        return v;
    }

    static int blend(int a, int b, float t) {
        return Color.rgb((int) (Color.red(a) * (1 - t) + Color.red(b) * t),
                (int) (Color.green(a) * (1 - t) + Color.green(b) * t),
                (int) (Color.blue(a) * (1 - t) + Color.blue(b) * t));
    }

    // ---------- apps ----------
    static boolean installed(Context c, ComponentName cn) {
        try { c.getPackageManager().getActivityInfo(cn, 0); return true; } catch (Exception e) { return false; }
    }

    static void launch(Context c, ComponentName cn) {
        try { c.startActivity(new Intent(Intent.ACTION_MAIN).setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)); }
        catch (Exception e) { Toast.makeText(c, "Can't open " + cn.getPackageName(), Toast.LENGTH_SHORT).show(); }
    }

    // Android Auto receivers, in order of preference. Used by the AA card and to hide the dock.
    static final ComponentName[] AA = {
            new ComponentName("com.andrerinas.headunitrevived", "com.andrerinas.openheadunit.main.MainActivity"),
            new ComponentName("com.zjinnova.zlink", "com.zjinnova.android.zlink.features.main.MainActivity"),
    };

    static ComponentName aaApp(Context c) {
        for (ComponentName cn : AA) if (installed(c, cn)) return cn;
        return null;
    }

    // ---------- TW keys / volume ----------
    // TW function key, the same call the dock buttons and steering wheel use: write(513, 1, id).
    static final int KEY_VOL_UP = 0x01, KEY_VOL_DOWN = 0x02, KEY_NEXT = 0x13, KEY_PLAY_PAUSE = 0x14, KEY_PREV = 0x15, KEY_RADIO = 0x21;
    private static Object tw;
    private static Method write;
    private static boolean twMissing;

    static boolean twKey(int id) {
        if (twMissing) return false;
        try {
            if (tw == null) {
                Class<?> c = Class.forName("android.tw.john.TWUtil");
                Object o = c.getConstructor(int.class).newInstance(17);
                if ((Integer) c.getMethod("open", short[].class).invoke(o, (Object) new short[]{513}) != 0) return false;
                write = c.getMethod("write", int.class, int.class, int.class, Object.class);
                tw = o;
            }
            write.invoke(tw, 513, 1, id, null);
            return true;
        } catch (ClassNotFoundException e) { twMissing = true; return false; } // not a TW unit (emulator)
        catch (Exception e) { return false; }
    }

    // On the head unit volume lives in the MCU (TW keys); elsewhere fall back to Android's music volume.
    static void volume(Context c, boolean up) {
        if (twKey(up ? KEY_VOL_UP : KEY_VOL_DOWN)) return;
        c.getSystemService(AudioManager.class).adjustStreamVolume(AudioManager.STREAM_MUSIC,
                up ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
    }

    private Ui() {}
}
