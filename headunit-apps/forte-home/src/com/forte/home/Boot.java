package com.forte.home;

import android.content.*;

public class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        try {
            c.startForegroundService(new Intent(c, KeyService.class));
        } catch (Exception ignored) { }
    }
}
