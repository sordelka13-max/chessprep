package com.chessprep.app;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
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
    private int animFrom = -1, animTo = -1;
    private float animT = 1f, pulse = 0f;
    private ValueAnimator anim, pulseAnim;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BoardView(Context c) {
        super(c);
        pulseAnim = ValueAnimator.ofFloat(0f, 1f);
        pulseAnim.setDuration(900);
        pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnim.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnim.addUpdateListener(a -> { pulse = (float) a.getAnimatedValue(); if (sel >= 0 || hintF >= 0) invalidate(); });
        pulseAnim.start();
    }

    @Override
    protected void onDetachedFromWindow() { super.onDetachedFromWindow(); pulseAnim.cancel(); if (anim != null) anim.cancel(); }

    void theme(int board, int piece) { bc = Store.BOARDS[board]; pc = Store.PIECES[piece]; invalidate(); }

    /** Плавный ход фигуры; вызывать после g.apply(). */
    void animateMove(int from, int to) {
        animFrom = from; animTo = to; animT = 0f;
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(280);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> { animT = (float) a.getAnimatedValue(); invalidate(); });
        anim.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) { animFrom = animTo = -1; invalidate(); }
        });
        anim.start();
    }

    @Override
    protected void onMeasure(int w, int h) {
        int s = MeasureSpec.getSize(w);
        setMeasuredDimension(s, s);
    }

    private float x(int sq) { int f = sq & 7; return (flipped ? 7 - f : f) * (getWidth() / 8f); }
    private float y(int sq) { int r = sq >> 3; return (flipped ? r : 7 - r) * (getWidth() / 8f); }

    private void piece(Canvas c, int v, float cx, float cy, float s) {
        boolean wh = v > 0;
        String glyph = G[Math.abs(v)];
        p.setTextSize(s * 0.88f);
        float by = cy - (p.ascent() + p.descent()) / 2f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(s * 0.045f);
        p.setColor(wh ? pc[1] : pc[3]);
        c.drawText(glyph, cx, by, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(wh ? pc[0] : pc[2]);
        p.setShadowLayer(s * 0.05f, 0, s * 0.03f, 0x66000000);
        c.drawText(glyph, cx, by, p);
        p.clearShadowLayer();
    }

    @Override
    protected void onDraw(Canvas c) {
        float s = getWidth() / 8f;
        Path clip = new Path();
        clip.addRoundRect(new RectF(0, 0, getWidth(), getWidth()), s * 0.28f, s * 0.28f, Path.Direction.CW);
        c.clipPath(clip);
        int acc = Ui.ACCENT & 0x00FFFFFF;
        for (int sq = 0; sq < 64; sq++) {
            boolean dark = ((sq & 7) + (sq >> 3)) % 2 == 0;
            p.setStyle(Paint.Style.FILL);
            p.setColor(dark ? bc[1] : bc[0]);
            c.drawRect(x(sq), y(sq), x(sq) + s, y(sq) + s, p);
            int hl = 0;
            if (sq == lastF || sq == lastT) hl = 0x66000000 | acc;
            if (sq == hintF || sq == hintT) hl = ((int) (0x55 + 0x55 * pulse) << 24) | 0x00E676;
            if (sq == sel) hl = ((int) (0x66 + 0x44 * pulse) << 24) | acc;
            if (hl != 0) { p.setColor(hl); c.drawRect(x(sq), y(sq), x(sq) + s, y(sq) + s, p); }
        }
        p.setTextSize(s * 0.2f);
        p.setTextAlign(Paint.Align.LEFT);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 8; i++) {
            int fileSq = flipped ? 7 - i : i;
            int rank = flipped ? i : 7 - i;
            p.setColor(fileSq % 2 == 0 ? bc[0] : bc[1]);
            c.drawText(String.valueOf((char) ('a' + fileSq)), x(fileSq) + s * 0.8f, getWidth() - s * 0.06f, p);
            p.setColor(rank % 2 == 0 ? bc[0] : bc[1]);
            c.drawText(String.valueOf((char) ('1' + rank)), s * 0.05f, y(rank * 8) + s * 0.25f, p);
        }
        p.setTextAlign(Paint.Align.CENTER);
        for (int sq = 0; sq < 64; sq++) {
            int v = g.b[sq];
            if (v == 0 || (sq == animTo && animFrom >= 0)) continue;
            float sc = sq == sel ? 1.1f + 0.04f * pulse : 1f;
            c.save();
            c.scale(sc, sc, x(sq) + s / 2f, y(sq) + s / 2f);
            piece(c, v, x(sq) + s / 2f, y(sq) + s / 2f, s);
            c.restore();
        }
        if (animFrom >= 0 && g.b[animTo] != 0) {
            float cx = x(animFrom) + (x(animTo) - x(animFrom)) * animT + s / 2f;
            float cy = y(animFrom) + (y(animTo) - y(animFrom)) * animT + s / 2f;
            float sc = 1f + 0.22f * (float) Math.sin(Math.PI * animT);
            c.save();
            c.scale(sc, sc, cx, cy);
            piece(c, g.b[animTo], cx, cy, s);
            c.restore();
        }
        p.setStyle(Paint.Style.FILL);
        for (int t : targets) {
            p.setColor(0x55000000);
            c.drawCircle(x(t) + s / 2f, y(t) + s / 2f, g.b[t] == 0 ? s * 0.16f : s * 0.44f, p);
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
