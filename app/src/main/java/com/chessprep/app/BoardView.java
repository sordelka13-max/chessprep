package com.chessprep.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class BoardView extends View {
    interface Listener { void onMove(int from, int to); }

    static final String[] G = {"", "♟\uFE0E", "♞\uFE0E", "♝\uFE0E", "♜\uFE0E", "♛\uFE0E", "♚\uFE0E"};
    Chess g = new Chess();
    boolean flipped, interactive = true, userWhite = true;
    int sel = -1, lastF = -1, lastT = -1, hintF = -1, hintT = -1;
    List<Integer> targets = new ArrayList<>();
    Listener ls;
    int[] bc = Store.BOARDS[0], pc = Store.PIECES[0];
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BoardView(Context c) { super(c); }

    void theme(int board, int piece) { bc = Store.BOARDS[board]; pc = Store.PIECES[piece]; invalidate(); }

    @Override
    protected void onMeasure(int w, int h) {
        int s = MeasureSpec.getSize(w);
        setMeasuredDimension(s, s);
    }

    private float x(int sq) { int f = sq & 7; return (flipped ? 7 - f : f) * (getWidth() / 8f); }
    private float y(int sq) { int r = sq >> 3; return (flipped ? r : 7 - r) * (getWidth() / 8f); }

    @Override
    protected void onDraw(Canvas c) {
        float s = getWidth() / 8f;
        Path clip = new Path();
        clip.addRoundRect(new RectF(0, 0, getWidth(), getWidth()), s * 0.28f, s * 0.28f, Path.Direction.CW);
        c.clipPath(clip);
        for (int sq = 0; sq < 64; sq++) {
            boolean dark = ((sq & 7) + (sq >> 3)) % 2 == 0;
            p.setStyle(Paint.Style.FILL);
            p.setColor(dark ? bc[1] : bc[0]);
            c.drawRect(x(sq), y(sq), x(sq) + s, y(sq) + s, p);
            int hl = (sq == lastF || sq == lastT) ? 0x77FFEB3B : (sq == hintF || sq == hintT) ? 0x9900E676 : (sq == sel) ? 0x8800B0FF : 0;
            if (hl != 0) { p.setColor(hl); c.drawRect(x(sq), y(sq), x(sq) + s, y(sq) + s, p); }
        }
        p.setTextSize(s * 0.2f);
        p.setTextAlign(Paint.Align.LEFT);
        for (int i = 0; i < 8; i++) {
            int fileSq = flipped ? 7 - i : i;
            int rankSq = (flipped ? i : 7 - i) * 8;
            p.setColor(((fileSq + 0) % 2 == 0) ? bc[0] : bc[1]);
            c.drawText(String.valueOf((char) ('a' + fileSq)), x(fileSq) + s * 0.8f, getWidth() - s * 0.06f, p);
            p.setColor(((rankSq >> 3) % 2 == 0) ? bc[0] : bc[1]);
            c.drawText(String.valueOf((char) ('1' + (rankSq >> 3))), s * 0.05f, y(rankSq) + s * 0.25f, p);
        }
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(s * 0.88f);
        for (int sq = 0; sq < 64; sq++) {
            int v = g.b[sq];
            if (v == 0) continue;
            boolean wh = v > 0;
            String glyph = G[Math.abs(v)];
            float cx = x(sq) + s / 2f, cy = y(sq) + s / 2f - (p.ascent() + p.descent()) / 2f;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(s * 0.045f);
            p.setColor(wh ? pc[1] : pc[3]);
            c.drawText(glyph, cx, cy, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(wh ? pc[0] : pc[2]);
            c.drawText(glyph, cx, cy, p);
        }
        p.setStyle(Paint.Style.FILL);
        for (int t : targets) {
            p.setColor(0x66000000);
            c.drawCircle(x(t) + s / 2f, y(t) + s / 2f, g.b[t] == 0 ? s * 0.16f : s * 0.42f, p);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!interactive) return false;
        if (e.getAction() == MotionEvent.ACTION_DOWN) return true;
        if (e.getAction() == MotionEvent.ACTION_UP) {
            float s = getWidth() / 8f;
            int col = (int) (e.getX() / s), row = (int) (e.getY() / s);
            if (col < 0 || col > 7 || row < 0 || row > 7) return true;
            tap((flipped ? row : 7 - row) * 8 + (flipped ? 7 - col : col));
        }
        return true;
    }

    private void tap(int sq) {
        int v = g.b[sq];
        if (sel >= 0 && targets.contains(sq)) {
            int f = sel;
            sel = -1; targets.clear(); invalidate();
            if (ls != null) ls.onMove(f, sq);
            return;
        }
        sel = -1; targets.clear();
        if (v != 0 && (v > 0) == userWhite && g.white == userWhite) {
            sel = sq;
            for (int m : g.legal()) if ((m & 63) == sq) targets.add((m >> 6) & 63);
        }
        invalidate();
    }

    void clearSel() { sel = -1; targets.clear(); }
}
