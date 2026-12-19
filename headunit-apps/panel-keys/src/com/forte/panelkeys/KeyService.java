package com.forte.panelkeys;

import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.*;
import android.util.Log;
import android.view.KeyEvent;
import java.lang.reflect.Method;

// Maps the frame panel's raw MCU codes (RX 2e 50 02 <code> 01) and TW keys to:
// 1) TW keys via TWUtil.write(513, 1, <id>) for hardware radio/DSP/MCU
// 2) Android KeyEvents (KEYCODE_MEDIA_NEXT/PREV/PLAY_PAUSE and volume) so Android Auto / HUR responds directly
public class KeyService extends Service {
    private static final String TAG = "KeyService";
    private Object tw;
    private Method write3, write4;
    private final Handler h = new Handler(Looper.getMainLooper());
    private AudioManager am;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("k", "Panel keys", NotificationManager.IMPORTANCE_MIN));
        startForeground(1, new Notification.Builder(this, "k")
                .setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("Panel keys active").build());
        if (tw == null) start();
        return START_STICKY;
    }

    private void start() {
        try {
            Class<?> c = Class.forName("android.tw.john.TWUtil");
            tw = c.getConstructor(int.class).newInstance(17);
            // Open BOTH channel 513 (TW function keys) and 1293 (raw MCU traffic monitor)
            if ((Integer) c.getMethod("open", short[].class).invoke(tw, (Object) new short[]{513, 1293}) != 0) {
                Log.e(TAG, "Failed to open TWUtil channels 513/1293");
                tw = null; stopSelf(); return;
            }
            c.getMethod("start").invoke(tw);
            write3 = c.getMethod("write", int.class, int.class, int.class);
            write4 = c.getMethod("write", int.class, int.class, int.class, Object.class);

            c.getMethod("addHandler", String.class, Handler.class).invoke(tw, "panelkeys", new Handler(Looper.getMainLooper()) {
                @Override public void handleMessage(Message m) {
                    if (m.what == 513) {
                        Log.i(TAG, "TW 513 key received: arg1=" + m.arg1 + " arg2=" + m.arg2);
                        handleTwKey(m.arg1, m.arg2);
                        return;
                    }
                    if (m.what != 1293 || !(m.obj instanceof byte[])) return;
                    byte[] b = (byte[]) m.obj;
                    if (b.length < 1 || b[0] != 1) return; // 1 = RX from MCU
                    for (int i = 1; i + 3 < b.length; i++) {
                        if ((b[i] & 0xff) == 0x50 && b[i + 1] == 2 && b[i + 3] == 1) {
                            handle(b[i + 2] & 0xff);
                            return;
                        }
                    }
                }
            });

            // Turn on the MCU traffic copy and keep re-asserting it: the MCU debug screen turns it off when it closes.
            h.post(new Runnable() { public void run() {
                try {
                    write3.invoke(tw, 1293, 1, 1);
                    write3.invoke(tw, 1293, 2, 1);
                } catch (Exception e) {
                    Log.e(TAG, "Error asserting MCU debug channel", e);
                }
                h.postDelayed(this, 3000);
            }});
        } catch (Exception e) {
            Log.e(TAG, "Error starting KeyService", e);
            stopSelf();
        }
    }

    private void key(int id) {
        try {
            if (write4 != null && tw != null) write4.invoke(tw, 513, 1, id, null);
        } catch (Exception e) {
            Log.e(TAG, "Error writing TW key " + id, e);
        }
    }

    private void mediaKey(int keyCode) {
        try {
            if (am == null) am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
            Log.i(TAG, "Dispatched media key: " + keyCode);
        } catch (Exception e) {
            Log.e(TAG, "Error dispatching media key " + keyCode, e);
        }
    }

    private void volumeKey(int direction) {
        try {
            if (am == null) am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            am.adjustSuggestedStreamVolume(direction, AudioManager.USE_DEFAULT_STREAM_TYPE, AudioManager.FLAG_SHOW_UI);
        } catch (Exception e) {
            Log.e(TAG, "Error adjusting volume", e);
        }
    }

    // Handles TW 513 broadcasts (from steering wheel, dock buttons, or other apps)
    private void handleTwKey(int type, int id) {
        // When steering wheel sends NEXT/PREV, also send Android media key so HUR/Android Auto reacts
        if (id == 0x13) mediaKey(KeyEvent.KEYCODE_MEDIA_NEXT);
        else if (id == 0x15) mediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        else if (id == 0x14) mediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
        else if (id == 0x01) volumeKey(AudioManager.ADJUST_RAISE);
        else if (id == 0x02) volumeKey(AudioManager.ADJUST_LOWER);
    }

    // Handles frame panel raw MCU codes
    private void handle(int c) {
        Log.i(TAG, "Panel key raw code: 0x" + Integer.toHexString(c));
        switch (c) {
            case 0x10: // left knob CW -> VOL+
                key(0x01);
                volumeKey(AudioManager.ADJUST_RAISE);
                break;
            case 0x11: // left knob CCW -> VOL-
                key(0x02);
                volumeKey(AudioManager.ADJUST_LOWER);
                break;
            case 0x09: // left push -> MUTE
                key(0x03);
                volumeKey(AudioManager.ADJUST_TOGGLE_MUTE);
                break;
            case 0x12: // right knob CW -> NEXT
                key(0x13);
                mediaKey(KeyEvent.KEYCODE_MEDIA_NEXT);
                break;
            case 0x13: // right knob CCW -> PREV
                key(0x15);
                mediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
                break;
            case 0x2c: // right push -> PLAY/PAUSE
                key(0x14);
                mediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
                break;
            case 0x03: // MENU -> HOME
                key(0x10);
                break;
            case 0x0c: // BACK -> BACK
                key(0x12);
                break;
            case 0x05: // BAND -> RADIO
                key(0x21);
                break;
            case 0x04: // MODE -> MODE
                key(0x25);
                break;
            case 0x0a: // NAVI -> Headunit Revived (Android Auto)
                Intent i = new Intent().setClassName("com.andrerinas.headunitrevived", "com.andrerinas.openheadunit.main.MainActivity");
                try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception e) { Log.e(TAG, "Error starting HUR", e); }
                break;
        }
    }
}
