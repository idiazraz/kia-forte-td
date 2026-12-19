package com.forte.home;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.*;
import android.media.session.MediaController;
import java.util.List;

// Tracks the "current" media session (prefer one that is playing) for Home and the Dock.
// Needs notification access for com.forte.home/.Listener; without it current() stays null
// and callers fall back to TW media keys.
final class Media {
    interface OnChange { void onMediaChanged(MediaController c); }

    private final Context ctx;
    private final OnChange listener;
    private final MediaSessionManager msm;
    private MediaController current;

    Media(Context ctx, OnChange listener) {
        this.ctx = ctx;
        this.listener = listener;
        this.msm = ctx.getSystemService(MediaSessionManager.class);
    }

    private final MediaController.Callback cb = new MediaController.Callback() {
        @Override public void onMetadataChanged(MediaMetadata m) { listener.onMediaChanged(current); }
        @Override public void onPlaybackStateChanged(PlaybackState s) { listener.onMediaChanged(current); }
        @Override public void onSessionDestroyed() { pick(); }
    };

    private final MediaSessionManager.OnActiveSessionsChangedListener sessions = new MediaSessionManager.OnActiveSessionsChangedListener() {
        @Override public void onActiveSessionsChanged(List<MediaController> l) { pick(); }
    };

    void start() {
        try { msm.addOnActiveSessionsChangedListener(sessions, new ComponentName(ctx, Listener.class)); } catch (SecurityException e) { }
        pick();
    }

    void stop() {
        msm.removeOnActiveSessionsChangedListener(sessions);
        if (current != null) current.unregisterCallback(cb);
        current = null;
    }

    MediaController current() { return current; }

    private void pick() {
        if (current != null) current.unregisterCallback(cb);
        current = null;
        try {
            List<MediaController> list = msm.getActiveSessions(new ComponentName(ctx, Listener.class));
            for (MediaController c : list) if (playing(c)) { current = c; break; }
            if (current == null && !list.isEmpty()) current = list.get(0);
        } catch (SecurityException e) { /* notification access not granted */ }
        if (current != null) current.registerCallback(cb);
        listener.onMediaChanged(current);
    }

    // ---------- helpers ----------
    static boolean playing(MediaController c) {
        PlaybackState s = c == null ? null : c.getPlaybackState();
        return s != null && s.getState() == PlaybackState.STATE_PLAYING;
    }

    // Track title; falls back to the display title, then the player's app name (BT / untagged files often send no title).
    static String title(Context ctx, MediaController c) {
        if (c == null) return null;
        MediaMetadata m = c.getMetadata();
        if (m != null) {
            String t = m.getString(MediaMetadata.METADATA_KEY_TITLE);
            if (t == null || t.isEmpty()) t = m.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
            if (t != null && !t.isEmpty()) return t;
        }
        return appName(ctx, c.getPackageName());
    }

    static String appName(Context ctx, String pkg) {
        try { return ctx.getPackageManager().getApplicationLabel(ctx.getPackageManager().getApplicationInfo(pkg, 0)).toString(); }
        catch (Exception e) { return pkg; }
    }

    static String artist(MediaController c) {
        MediaMetadata m = c == null ? null : c.getMetadata();
        if (m == null) return null;
        String a = m.getString(MediaMetadata.METADATA_KEY_ARTIST);
        return a != null && !a.isEmpty() ? a : m.getString(MediaMetadata.METADATA_KEY_ALBUM);
    }

    static Bitmap art(MediaController c) {
        MediaMetadata m = c == null ? null : c.getMetadata();
        if (m == null) return null;
        Bitmap b = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (b == null) b = m.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if (b == null) b = m.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        return b;
    }

    // Position/duration as 0..1, or -1 when unknown (live radio, BT without metadata).
    static float progress(MediaController c) {
        if (c == null) return -1;
        PlaybackState s = c.getPlaybackState();
        MediaMetadata m = c.getMetadata();
        long dur = m == null ? 0 : m.getLong(MediaMetadata.METADATA_KEY_DURATION);
        if (s == null || dur <= 0) return -1;
        long pos = s.getPosition();
        if (s.getState() == PlaybackState.STATE_PLAYING)
            pos += (long) ((android.os.SystemClock.elapsedRealtime() - s.getLastPositionUpdateTime()) * s.getPlaybackSpeed());
        return Math.max(0, Math.min(1, pos / (float) dur));
    }

    // Prev / play-pause / next: through the session when we have one, else TW media keys (head unit).
    static void prev(MediaController c) { if (c != null) c.getTransportControls().skipToPrevious(); else Ui.twKey(Ui.KEY_PREV); }
    static void next(MediaController c) { if (c != null) c.getTransportControls().skipToNext(); else Ui.twKey(Ui.KEY_NEXT); }
    static void toggle(MediaController c) {
        if (c == null) { Ui.twKey(Ui.KEY_PLAY_PAUSE); return; }
        if (playing(c)) c.getTransportControls().pause(); else c.getTransportControls().play();
    }
}
