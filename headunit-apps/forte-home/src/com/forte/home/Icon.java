package com.forte.home;

import android.graphics.*;
import android.graphics.drawable.Drawable;

// Line icons drawn on a 24x24 grid, so every tile matches regardless of what the stock apps ship.
public class Icon extends Drawable {
    public static final int MUSIC = 0, RADIO = 1, PHONE = 2, VIDEO = 3, EQ = 4, CAMERA = 5, SETTINGS = 6,
            APPS = 7, LINK = 8, PREV = 9, PLAY = 10, PAUSE = 11, NEXT = 12, CHEVRON = 13, FILES = 14,
            HOME = 15, BACK = 16, VOL_UP = 17, VOL_DOWN = 18, CAR = 19;

    private final int type;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path p = new Path();
    private final RectF r = new RectF();

    public Icon(int type, int color) {
        this.type = type;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(1.8f);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        line.setColor(color);
        fill.setColor(color);
    }

    private void rr(Canvas c, float l, float t, float rt, float b, float rad) { r.set(l, t, rt, b); c.drawRoundRect(r, rad, rad, line); }

    @Override public void draw(Canvas c) {
        Rect b = getBounds();
        c.save();
        c.translate(b.left, b.top);
        c.scale(b.width() / 24f, b.height() / 24f);
        p.reset();
        switch (type) {
            case MUSIC:
                c.drawCircle(7, 18, 2.6f, line); c.drawCircle(17, 16, 2.6f, line);
                c.drawLine(9.6f, 18, 9.6f, 6, line); c.drawLine(19.6f, 16, 19.6f, 4, line);
                c.drawLine(9.6f, 6, 19.6f, 4, line); c.drawLine(9.6f, 9.5f, 19.6f, 7.5f, line);
                break;
            case RADIO:
                rr(c, 3, 8, 21, 20, 2.5f); c.drawLine(7, 8, 17, 3.5f, line);
                c.drawCircle(15.5f, 14, 3, line); c.drawLine(6, 12, 10, 12, line); c.drawLine(6, 16, 10, 16, line);
                break;
            case PHONE:
                rr(c, 7, 2.5f, 17, 21.5f, 2.5f); c.drawLine(11, 18, 13, 18, line);
                break;
            case VIDEO:
                rr(c, 3, 5, 21, 19, 3);
                p.moveTo(10, 9); p.lineTo(15.5f, 12); p.lineTo(10, 15); p.close(); c.drawPath(p, fill);
                break;
            case EQ:
                c.drawLine(6, 4, 6, 20, line); c.drawLine(12, 4, 12, 20, line); c.drawLine(18, 4, 18, 20, line);
                c.drawCircle(6, 14, 2.4f, fill); c.drawCircle(12, 8, 2.4f, fill); c.drawCircle(18, 16, 2.4f, fill);
                break;
            case CAMERA:
                rr(c, 2.5f, 7, 15.5f, 17, 2.5f);
                p.moveTo(15.5f, 10.5f); p.lineTo(21.5f, 7.5f); p.lineTo(21.5f, 16.5f); p.lineTo(15.5f, 13.5f); p.close(); c.drawPath(p, line);
                break;
            case SETTINGS:
                c.drawCircle(12, 12, 3, line); c.drawCircle(12, 12, 6.5f, line);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    c.drawLine(12 + 6.5f * (float) Math.cos(a), 12 + 6.5f * (float) Math.sin(a),
                            12 + 9.3f * (float) Math.cos(a), 12 + 9.3f * (float) Math.sin(a), line);
                }
                break;
            case APPS:
                for (int x = 0; x < 3; x++) for (int y = 0; y < 3; y++) c.drawCircle(6 + 6 * x, 6 + 6 * y, 1.8f, fill);
                break;
            case FILES:
                p.moveTo(3, 6.5f); p.lineTo(3, 18.5f); p.quadTo(3, 20, 4.5f, 20); p.lineTo(19.5f, 20); p.quadTo(21, 20, 21, 18.5f);
                p.lineTo(21, 9.5f); p.quadTo(21, 8, 19.5f, 8); p.lineTo(12, 8); p.lineTo(10, 5); p.lineTo(4.5f, 5); p.quadTo(3, 5, 3, 6.5f);
                c.drawPath(p, line);
                break;
            case LINK: // phone with wireless arcs
                rr(c, 3, 5, 11, 20, 2); c.drawLine(6, 17, 8, 17, line);
                r.set(9, 7.5f, 19, 17.5f); c.drawArc(r, -50, 100, false, line);
                r.set(9, 3.5f, 25, 21.5f); c.drawArc(r, -45, 90, false, line);
                break;
            case PREV:
                p.moveTo(18, 5); p.lineTo(8, 12); p.lineTo(18, 19); p.close(); c.drawPath(p, fill);
                r.set(5, 5, 7.4f, 19); c.drawRoundRect(r, 1, 1, fill);
                break;
            case NEXT:
                p.moveTo(6, 5); p.lineTo(16, 12); p.lineTo(6, 19); p.close(); c.drawPath(p, fill);
                r.set(16.6f, 5, 19, 19); c.drawRoundRect(r, 1, 1, fill);
                break;
            case PLAY:
                p.moveTo(8, 4.5f); p.lineTo(19.5f, 12); p.lineTo(8, 19.5f); p.close(); c.drawPath(p, fill);
                break;
            case PAUSE:
                r.set(6.5f, 5, 10, 19); c.drawRoundRect(r, 1.2f, 1.2f, fill);
                r.set(14, 5, 17.5f, 19); c.drawRoundRect(r, 1.2f, 1.2f, fill);
                break;
            case HOME:
                p.moveTo(3.5f, 11); p.lineTo(12, 4); p.lineTo(20.5f, 11); c.drawPath(p, line);
                p.reset(); p.moveTo(6, 9.5f); p.lineTo(6, 19); p.lineTo(18, 19); p.lineTo(18, 9.5f); c.drawPath(p, line);
                break;
            case BACK:
                p.moveTo(9.5f, 6); p.lineTo(4, 11.5f); p.lineTo(9.5f, 17); c.drawPath(p, line);
                p.reset(); p.moveTo(4.5f, 11.5f); p.lineTo(14, 11.5f); p.quadTo(20, 11.5f, 20, 16); p.lineTo(20, 18); c.drawPath(p, line);
                break;
            case VOL_UP: case VOL_DOWN:
                p.moveTo(3, 9.5f); p.lineTo(6.5f, 9.5f); p.lineTo(11, 5.5f); p.lineTo(11, 18.5f); p.lineTo(6.5f, 14.5f); p.lineTo(3, 14.5f); p.close();
                c.drawPath(p, line);
                c.drawLine(14.5f, 12, 21, 12, line);
                if (type == VOL_UP) c.drawLine(17.75f, 8.75f, 17.75f, 15.25f, line);
                break;
            case CAR:
                p.moveTo(2.5f, 15.5f); p.lineTo(2.5f, 12.5f); p.quadTo(2.5f, 11, 4, 10.6f); p.lineTo(6.5f, 10); p.lineTo(9, 6.5f);
                p.quadTo(9.6f, 5.8f, 10.5f, 5.8f); p.lineTo(15.5f, 5.8f); p.quadTo(16.4f, 5.8f, 17, 6.5f); p.lineTo(19.5f, 10);
                p.lineTo(20.5f, 10.4f); p.quadTo(21.5f, 10.8f, 21.5f, 12); p.lineTo(21.5f, 15.5f); c.drawPath(p, line);
                c.drawLine(2.5f, 15.5f, 21.5f, 15.5f, line);
                c.drawCircle(7, 16.5f, 2, fill); c.drawCircle(17, 16.5f, 2, fill);
                break;
            case CHEVRON:
                p.moveTo(9, 5); p.lineTo(16, 12); p.lineTo(9, 19); c.drawPath(p, line);
                break;
        }
        c.restore();
    }

    @Override public void setAlpha(int a) { line.setAlpha(a); fill.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { line.setColorFilter(f); fill.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
