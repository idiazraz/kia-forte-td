package android.tw.john;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.util.Log;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Emulator stand-in for the TS7 hardware bus. Compiled in only by `MOCK=1 ./build.sh`;
 * on the car the framework's real class wins anyway (boot classpath loads first).
 *
 * Writes are logged under tag MockTWUtil. Inject car inputs from the laptop:
 *   adb shell am broadcast -a tw.sim --ei key 0x13     # channel 513 TW key (steering wheel)
 *   adb shell am broadcast -a tw.sim --ei knob 0x12    # channel 1293 raw panel code (dash knobs)
 */
public class TWUtil {
    private static final String TAG = "MockTWUtil";
    private static final ConcurrentHashMap<String, Handler> handlers = new ConcurrentHashMap<>();
    private static boolean listening;

    // Fake PT2313 state frame, laid out the way the stock EQ app reads it:
    // [0]=preset [5]=loudness [6]=18-balance [7]=fader [11..22]=bands. Starts flat and centred.
    private static final byte[] amp = new byte[23];
    static { amp[6] = 9; amp[7] = 9; for (int i = 11; i < 23; i++) amp[i] = 7; }

    public TWUtil() { Log.i(TAG, "new TWUtil()"); }
    public TWUtil(int moduleId) { Log.i(TAG, "new TWUtil(" + moduleId + ")"); }

    private static void sendAmp() {
        for (Handler h : handlers.values()) h.obtainMessage(257, amp.clone()).sendToTarget();
    }

    public int open(short[] channels) {
        Log.i(TAG, "open " + java.util.Arrays.toString(channels));
        return 0;
    }

    public void start() { Log.i(TAG, "start"); }
    public void stop() { Log.i(TAG, "stop"); }
    public void close() { Log.i(TAG, "close"); }

    public void addHandler(String key, Handler handler) {
        handlers.put(key, handler);
        Log.i(TAG, "addHandler " + key);
        listen();
    }

    public void removeHandler(String key) { handlers.remove(key); }

    public int write(int channel, int val) {
        Log.i(TAG, String.format("WRITE ch=%d val=0x%02X", channel, val));
        if (channel == 257 && val == 255) sendAmp();
        // Amp-type reply. Real string format is unknown; this is shaped only so the stock parse
        // (split("-")[3].substring(3, 4), hex) yields 3 = PT2313.
        if (channel == 266 && val == 255)
            for (Handler h : handlers.values()) h.obtainMessage(266, 0, 0, "mock-0-0-0003").sendToTarget();
        return 0;
    }

    public int write(int channel, int a, int b) {
        Log.i(TAG, String.format("WRITE ch=%d a=0x%02X b=%d", channel, a, b));
        if (channel == 257) {
            if (a == 0 || a == 5) amp[a] = (byte) b;
            else if (a == 6) amp[7] = (byte) b;
            else if (a == 7) amp[6] = (byte) (18 - b);
            else if (a >= 10 && a < 22) amp[a + 1] = (byte) b;
            sendAmp();
        }
        return 0;
    }

    public int write(int channel, int a, int b, Object extra) {
        Log.i(TAG, String.format("WRITE ch=%d a=%d b=0x%02X extra=%s", channel, a, b, extra));
        return 0;
    }

    public static void simulateSteeringWheelKey(int keyId) {
        for (Handler h : handlers.values()) h.obtainMessage(513, 1, keyId).sendToTarget();
    }

    public static void simulateKnobRotate(int code) {
        // RX frame as the MCU monitor delivers it: [1=RX] 50 02 <code> 01
        for (Handler h : handlers.values())
            h.obtainMessage(1293, new byte[]{1, 0x50, 2, (byte) code, 1}).sendToTarget();
    }

    // ponytail: unprotected receiver, anything on the emulator can send tw.sim. Fine for a mock; never ships to the car.
    private static synchronized void listen() {
        if (listening) return;
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            app.registerReceiver(new BroadcastReceiver() {
                @Override public void onReceive(Context c, Intent i) {
                    if (i.hasExtra("key")) simulateSteeringWheelKey(i.getIntExtra("key", 0));
                    if (i.hasExtra("knob")) simulateKnobRotate(i.getIntExtra("knob", 0));
                }
            }, new IntentFilter("tw.sim"));
            listening = true;
        } catch (Exception e) {
            Log.e(TAG, "tw.sim receiver not registered", e);
        }
    }
}
