package com.forte.audio;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

// One screen, two tabs: the car's analog pre-amp (PT2313, via the TW MCU) and the ViPER4Android DSP.
// PT2313 protocol is what the stock com.tw.eq PT2313Activity does (decompiled):
//   write(257, 255)          request state  -> msg 257, obj = byte[] state
//   write(257, 0, mode)      preset 0..8 (0 = User; band sliders only apply in User)
//   write(257, 5, 0|2)       loudness off/on
//   write(257, 6, y) + write(257, 7, x)   fader / balance, 0..18, 9 = centre
//   write(257, 10 + i, v)    band i (0..11), 0..14, 7 = flat
//   write(266, 255)          request amp type -> msg 266, type 3 = PT2313
public class Main extends Activity {
    private static final String TAG = "ForteAudio";
    private static final String[] MODES = {"User", "Normal", "Jazz", "Pop", "Classical", "Rock", "Soft", "Vocal", "Heavy metal"};
    private static final String[] AMP_HZ = {"60 Hz", "80 Hz", "100 Hz", "120 Hz", "500 Hz", "1 kHz", "1.5 kHz", "2 kHz", "7.5 kHz", "10 kHz", "12.5 kHz", "15 kHz"};
    private static final String[] DSP_HZ = {"31 Hz", "62 Hz", "125 Hz", "250 Hz", "500 Hz", "1 kHz", "2 kHz", "4 kHz", "8 kHz", "16 kHz"};

    private Object tw;
    private Method write2, write3;
    private int x = 9, y = 9, mode = -1;
    private TextView ampStatus;
    private Spinner modeSpin;
    private Switch loud;
    private SeekBar bal, fad;
    private final SeekBar[] bands = new SeekBar[12];
    private SharedPreferences p;

    private final Handler h = new Handler(Looper.getMainLooper()) {
        @Override public void handleMessage(Message m) {
            if (m.what == 257 && m.obj instanceof byte[]) sync((byte[]) m.obj);
            else if (m.what == 266 && m.arg1 == 0) {
                Log.i(TAG, "amp type reply " + m.obj);
                try { // same parse as the stock app
                    int type = Integer.parseInt(((String) m.obj).split("-")[3].substring(3, 4), 16);
                    ampStatus.setText(type == 3 ? "PT2313 pre-amp connected"
                            : "Amp type " + type + " is not a PT2313 — these controls may not match this car");
                } catch (Exception e) { Log.w(TAG, "amp type reply: " + m.obj, e); }
            }
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = Dsp.prefs(this);
        Dsp.init(this);
        startForegroundService(new Intent(this, Dsp.class));

        LinearLayout root = col();
        LinearLayout tabs = new LinearLayout(this);
        Button ampTab = new Button(this), dspTab = new Button(this);
        ampTab.setText("Car amplifier"); dspTab.setText("ViPER DSP");
        tabs.addView(ampTab, new LinearLayout.LayoutParams(0, 72, 1));
        tabs.addView(dspTab, new LinearLayout.LayoutParams(0, 72, 1));
        root.addView(tabs);
        final View amp = scroll(ampPage()), dsp = scroll(dspPage());
        root.addView(amp); root.addView(dsp);
        dsp.setVisibility(View.GONE);
        ampTab.setOnClickListener(v -> { amp.setVisibility(View.VISIBLE); dsp.setVisibility(View.GONE); });
        dspTab.setOnClickListener(v -> { dsp.setVisibility(View.VISIBLE); amp.setVisibility(View.GONE); });
        setContentView(root);
        openTw();
    }

    // ---------- Car amplifier (PT2313) ----------
    private View ampPage() {
        LinearLayout g = col();
        ampStatus = text(g, "Car amplifier not found (not a TW head unit)", 16);

        LinearLayout row = row(g, "Preset");
        modeSpin = new Spinner(this);
        modeSpin.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, MODES));
        modeSpin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> a, View v, int pos, long id) {
                if (pos == mode) return; // programmatic selection from sync()
                mode = pos;
                amp(0, pos);
                enableBands();
            }
            @Override public void onNothingSelected(AdapterView<?> a) { }
        });
        row.addView(modeSpin, new LinearLayout.LayoutParams(0, -2, 1));

        loud = new Switch(this);
        loud.setText("Loudness");
        loud.setTextSize(20);
        loud.setOnClickListener(v -> amp(5, loud.isChecked() ? 2 : 0));
        g.addView(loud, new LinearLayout.LayoutParams(-1, 64));

        bal = slider(g, "Balance", 0, 18, 9, v -> v == 9 ? "Centre" : v < 9 ? "L " + (9 - v) : "R " + (v - 9), v -> { x = v; zone(); });
        fad = slider(g, "Fader", 0, 18, 9, v -> v == 9 ? "Centre" : v < 9 ? "Front " + (9 - v) : "Rear " + (v - 9), v -> { y = v; zone(); });

        text(g, "Equalizer (User preset only)", 16);
        for (int i = 0; i < 12; i++) {
            final int band = i;
            bands[i] = slider(g, AMP_HZ[i], 0, 14, 7, v -> signed(v - 7), v -> amp(10 + band, v));
        }
        return g;
    }

    private void zone() { amp(6, y); amp(7, x); }

    private void enableBands() { for (SeekBar s : bands) s.setEnabled(mode <= 0); }

    // State frame from the MCU. Offsets follow the stock app's reader; x is stored mirrored there.
    // ponytail: offsets unverified on the car — if balance/fader come back swapped or mirrored, fix them here only.
    private void sync(byte[] s) {
        Log.i(TAG, "amp state " + java.util.Arrays.toString(s)); // raw frame, for checking offsets on the car
        if (s.length < 8) return;
        mode = Math.max(0, Math.min(MODES.length - 1, s[0]));
        modeSpin.setSelection(mode);
        enableBands();
        loud.setChecked(s[5] != 0);
        x = 18 - s[6]; y = s[7];
        if (!bal.isPressed()) bal.setProgress(x);
        if (!fad.isPressed()) fad.setProgress(y);
        for (int i = 0; i < 12 && i + 11 < s.length; i++)
            if (!bands[i].isPressed()) bands[i].setProgress(s[i + 11]);
    }

    private void openTw() {
        try {
            Class<?> c = Class.forName("android.tw.john.TWUtil");
            Constructor<?> k = c.getDeclaredConstructor(); // stock EQ uses the no-arg constructor
            k.setAccessible(true);
            Object o = k.newInstance();
            if ((Integer) c.getMethod("open", short[].class).invoke(o, (Object) new short[]{257, 266}) != 0) {
                ampStatus.setText("Car amplifier channel failed to open");
                return;
            }
            c.getMethod("start").invoke(o);
            write2 = c.getMethod("write", int.class, int.class);
            write3 = c.getMethod("write", int.class, int.class, int.class);
            c.getMethod("addHandler", String.class, Handler.class).invoke(o, "forteaudio", h);
            tw = o;
            ampStatus.setText("Car amplifier connected");
            write2.invoke(tw, 266, 255);
            write2.invoke(tw, 257, 255);
        } catch (ClassNotFoundException e) {
            // not a TW unit (plain emulator build): status text already says so
        } catch (Exception e) {
            Log.e(TAG, "TWUtil open", e);
        }
    }

    private void amp(int sub, int val) {
        if (tw == null) return;
        try { write3.invoke(tw, 257, sub, val); } catch (Exception e) { Log.e(TAG, "amp write " + sub, e); }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (tw == null) return;
        try {
            Class<?> c = tw.getClass();
            c.getMethod("removeHandler", String.class).invoke(tw, "forteaudio");
            c.getMethod("stop").invoke(tw);
            c.getMethod("close").invoke(tw);
        } catch (Exception e) { Log.e(TAG, "TWUtil close", e); }
    }

    // ---------- ViPER DSP ----------
    private View dspPage() {
        LinearLayout g = col();
        text(g, Dsp.status, 16);
        toggle(g, "Master power", Dsp.MASTER);

        toggle(g, "ViPER Bass", Dsp.BASS_ON);
        choice(g, "Bass mode", Dsp.BASS_MODE, "Natural", "Pure", "Subwoofer");
        dsp(g, "Bass frequency", "" + Dsp.BASS_FREQ, 4, 40, 5, v -> v + " Hz");
        dsp(g, "Bass gain", "" + Dsp.BASS_GAIN, 1, 12, 50, v -> "" + v / 50);

        toggle(g, "ViPER Clarity", Dsp.CLARITY_ON);
        choice(g, "Clarity mode", Dsp.CLARITY_MODE, "Natural", "OZone+", "XHiFi");
        dsp(g, "Clarity gain", "" + Dsp.CLARITY_GAIN, 0, 9, 50, v -> "" + v / 50);

        toggle(g, "Dynamic System", Dsp.DYN_ON);
        dsp(g, "Dynamic bass", "" + Dsp.DYN_STRENGTH, 1, 21, 100, v -> "" + v / 100);

        toggle(g, "Tube simulator (6N1J)", Dsp.TUBE_ON);

        toggle(g, "10-band equalizer", Dsp.EQ_ON);
        for (int i = 0; i < 10; i++) dsp(g, DSP_HZ[i], "eq" + i, -12, 12, 100, v -> signed(v / 100) + " dB");
        return g;
    }

    private void toggle(ViewGroup g, String label, final int param) {
        final Switch s = new Switch(this);
        s.setText(label);
        s.setTextSize(20);
        int defVal = (param == Dsp.MASTER) ? 1 : Dsp.def(param);
        s.setChecked(p.getInt("" + param, defVal) == 1);
        s.setOnClickListener(v -> Dsp.put(this, "" + param, s.isChecked() ? 1 : 0));
        g.addView(s, new LinearLayout.LayoutParams(-1, 64));
    }

    private void choice(ViewGroup g, String label, final int param, String... names) {
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
        int defVal = Dsp.def(param);
        s.setSelection(p.getInt("" + param, defVal));
        s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> a, View v, int pos, long id) {
                if (pos != p.getInt("" + param, defVal)) Dsp.put(Main.this, "" + param, pos);
            }
            @Override public void onNothingSelected(AdapterView<?> a) { }
        });
        row(g, label).addView(s, new LinearLayout.LayoutParams(0, -2, 1));
    }

    // Slider over value/scale; stores and sends value (slider position * scale).
    private void dsp(ViewGroup g, String label, final String key, int min, int max, final int scale, final IntFunction<String> fmt) {
        int def = key.startsWith("eq") ? Dsp.defEq(Integer.parseInt(key.substring(2))) : Dsp.def(Integer.parseInt(key));
        slider(g, label, min, max, p.getInt(key, def) / scale, v -> fmt.apply(v * scale), v -> Dsp.put(this, key, v * scale));
    }

    // ---------- UI helpers ----------
    private static String signed(int v) { return v > 0 ? "+" + v : "" + v; }

    private LinearLayout col() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(24, 16, 24, 120); // bottom clears the Forte Home dock overlay
        return l;
    }

    private View scroll(View v) {
        ScrollView s = new ScrollView(this);
        s.addView(v);
        return s;
    }

    private TextView text(ViewGroup g, String s, int sp) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setPadding(0, 16, 0, 8);
        g.addView(t);
        return t;
    }

    private LinearLayout row(ViewGroup g, String label) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(20);
        r.addView(t, new LinearLayout.LayoutParams(200, -2));
        g.addView(r, new LinearLayout.LayoutParams(-1, 64));
        return r;
    }

    private SeekBar slider(ViewGroup g, String label, int min, int max, int val, final IntFunction<String> fmt, final IntConsumer onUser) {
        LinearLayout r = row(g, label);
        SeekBar s = new SeekBar(this);
        final TextView value = new TextView(this);
        value.setTextSize(18);
        value.setGravity(Gravity.END);
        s.setMin(min); s.setMax(max);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int v, boolean fromUser) {
                value.setText(fmt.apply(v));
                if (fromUser) onUser.accept(v);
            }
            @Override public void onStartTrackingTouch(SeekBar b) { }
            @Override public void onStopTrackingTouch(SeekBar b) { }
        });
        s.setProgress(val);
        value.setText(fmt.apply(val));
        r.addView(s, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(value, new LinearLayout.LayoutParams(110, -2));
        return s;
    }
}
