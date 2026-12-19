package com.forte.audio;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.audiofx.AudioEffect;
import android.os.IBinder;
import android.util.Log;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Holds ONE ViPER4Android effect on the global output mix (session 0), like ViPER's own "compatibility mode".
// Do not also attach to per-app sessions: AudioFlinger suspends session-0 effects while an app-session
// effect is enabled, so the sound flipped between "global ViPER" and "per-app ViPER" (or got processed twice)
// every time a player opened or closed a session.
// Parameter IDs and encodings are taken from the decompiled ViPER4Android app (headset profile).
public class Dsp extends Service {
    private static final String TAG = "ForteDsp";
    static final int MASTER = 36868, EQ_ON = 65551, EQ_BAND = 65552,
            DYN_ON = 65569, DYN_STRENGTH = 65573,
            BASS_ON = 65574, BASS_MODE = 65575, BASS_FREQ = 65576, BASS_GAIN = 65577,
            CLARITY_ON = 65578, CLARITY_MODE = 65579, CLARITY_GAIN = 65580, TUBE_ON = 65583,
            OUT_GAIN = 65586, LIMITER = 65588; // ViPER app scales: gain 100 = 0 dB, 150 = +3.5 dB; limiter 100 = 0 dB, 90 = -1 dB

    // {param, default}. Gentle on purpose: the pipeline is 16-bit with no headroom and the PT2313 stage
    // is already hot, so stacked boosts (Dynamic System 100 + bass 60 + clarity 50 + EQ +3 dB) distorted.
    private static final int[][] PARAMS = {
            {EQ_ON, 1}, {DYN_ON, 0}, {DYN_STRENGTH, 50},
            {BASS_ON, 1}, {BASS_MODE, 0}, {BASS_FREQ, 60}, {BASS_GAIN, 50},
            {CLARITY_ON, 1}, {CLARITY_MODE, 0}, {CLARITY_GAIN, 50}, {TUBE_ON, 0},
            {OUT_GAIN, 150}, {LIMITER, 90} // louder, with the limiter catching peaks instead of the DAC clipping
    };
    private static final int[] DEFAULT_EQ = {200, 100, 0, -200, -100, 0, 0, 100, 200, 100}; // centi-dB, 31 Hz..16 kHz; 250/500 Hz cut = less mud

    private static final UUID TYPE_NULL = UUID.fromString("ec7178ec-e5e1-4432-a3f4-4657e6795210");
    private static final UUID UUID_V4A = UUID.fromString("41d3c987-e6cf-11e3-a88a-11aba5d5c51b");

    private static final Map<Integer, AudioEffect> sessions = new ConcurrentHashMap<>();
    private static Method setParameter;
    static String status = "ViPER service not started";
    private static Context appContext;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("dsp", 0); }

    static int def(int param) {
        for (int[] p : PARAMS) if (p[0] == param) return p[1];
        return 0;
    }

    static int defEq(int band) {
        if (band >= 0 && band < DEFAULT_EQ.length) return DEFAULT_EQ[band];
        return 0;
    }

    // Key is a param id ("65577"), or "eq0".."eq9" holding centi-dB.
    static void put(Context c, String key, int value) {
        prefs(c).edit().putInt(key, value).apply();
        if (key.startsWith("eq")) send(EQ_BAND, Integer.parseInt(key.substring(2)), value);
        else if (key.equals("" + MASTER)) master(value == 1, prefs(c));
        else send(Integer.parseInt(key), value);
    }

    private static void sendTo(AudioEffect fx, int param, int... values) {
        if (fx == null || setParameter == null) return;
        try {
            ByteBuffer v = ByteBuffer.allocate(values.length * 4).order(ByteOrder.nativeOrder());
            for (int x : values) v.putInt(x);
            Object res = setParameter.invoke(fx, ByteBuffer.allocate(4).order(ByteOrder.nativeOrder()).putInt(param).array(), v.array());
            Log.d(TAG, "send fx=" + fx.getId() + " param=" + param + " -> res=" + res);
        } catch (Exception e) {
            Log.e(TAG, "setParameter " + param, e);
        }
    }

    private static void send(int param, int... values) {
        for (AudioEffect fx : sessions.values()) {
            sendTo(fx, param, values);
        }
    }

    private static void master(boolean on, SharedPreferences p) {
        for (Map.Entry<Integer, AudioEffect> entry : sessions.entrySet()) {
            AudioEffect fx = entry.getValue();
            sendTo(fx, MASTER, on ? 1 : 0);
            int ret = fx.setEnabled(on);
            Log.i(TAG, "master session=" + entry.getKey() + " on=" + on + " setEnabled=" + ret + " isEnabled=" + fx.getEnabled());
            sendTo(fx, TUBE_ON, p.getInt("" + TUBE_ON, def(TUBE_ON)));
        }
    }

    private static void applyAllTo(AudioEffect fx, SharedPreferences p) {
        sendTo(fx, 65537, 1); // profile: 1 = headset/line-out, 2 = phone speaker
        for (int[] x : PARAMS) sendTo(fx, x[0], p.getInt("" + x[0], x[1]));
        for (int i = 0; i < 10; i++) sendTo(fx, EQ_BAND, i, p.getInt("eq" + i, defEq(i)));
        // Dynamic System device coefficients
        sendTo(fx, 65570, 100, 5600);
        sendTo(fx, 65571, 40, 80);
        sendTo(fx, 65572, 50, 50);
        sendTo(fx, 36867, 1); // reset
        boolean masterOn = p.getInt("" + MASTER, 1) == 1;
        sendTo(fx, MASTER, masterOn ? 1 : 0);
        fx.setEnabled(masterOn);
        sendTo(fx, TUBE_ON, p.getInt("" + TUBE_ON, def(TUBE_ON)));
    }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("d", "Forte Audio DSP", NotificationManager.IMPORTANCE_MIN));
        startForeground(2, new Notification.Builder(this, "d")
                .setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("ViPER DSP active").build());
        init(this);
    }

    @Override public void onDestroy() {
        for (AudioEffect fx : sessions.values()) {
            try { fx.release(); } catch (Exception ignored) {}
        }
        sessions.clear();
        super.onDestroy();
    }

    // Idempotent; also called by the activity
    static synchronized void init(Context c) {
        appContext = c.getApplicationContext();
        if (setParameter == null) {
            try {
                setParameter = AudioEffect.class.getMethod("setParameter", byte[].class, byte[].class);
            } catch (Exception e) {
                Log.e(TAG, "Reflection for setParameter failed", e);
            }
        }
        if (!sessions.containsKey(0)) {
            try {
                AudioEffect fx = AudioEffect.class.getConstructor(UUID.class, UUID.class, int.class, int.class).newInstance(
                        TYPE_NULL, UUID_V4A, 0, 0);
                sessions.put(0, fx);
                status = "ViPER driver loaded";
                // Another app (stock EQ, ViPER app) creating the same effect can take control; our setParameter
                // calls then silently fail. Re-push everything when control comes back.
                fx.setControlStatusListener((effect, control) -> {
                    status = control ? "ViPER driver loaded" : "ViPER control taken by another app";
                    Log.w(TAG, "control=" + control);
                    if (control) applyAllTo(effect, prefs(appContext));
                });
                Log.i(TAG, "Global session 0 initialized: id=" + fx.getId() + " desc=" + fx.getDescriptor().name);
                applyAllTo(fx, prefs(c));
            } catch (Exception e) {
                status = "ViPER driver not installed — settings are saved but not applied";
                Log.w(TAG, status, e);
            }
        }
    }

    @Override public int onStartCommand(Intent i, int flags, int id) { return START_STICKY; }
    @Override public IBinder onBind(Intent i) { return null; }
}
