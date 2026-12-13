package com.chessprep.app;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int WHITE = 0xFFFFFFFF, DIM = 0xFF9AA0B5, CARD = 0xFF1C2133, ACCENT = 0xFF5CE1FF;

    static int dp(Context c, int v) { return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f); }

    static GradientDrawable shape(Context c, int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    static GradientDrawable shape(Context c, int color, int radiusDp, int strokeColor) {
        GradientDrawable g = shape(c, color, radiusDp);
        g.setStroke(dp(c, 1), strokeColor);
        return g;
    }

    static TextView label(Context c, String t, int size, int color, boolean bold) {
        TextView v = new TextView(c);
        v.setText(t); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    static Button button(Context c, String t, int bg, int fg) {
        Button b = new Button(c);
        b.setText(t); b.setAllCaps(false); b.setTextColor(fg); b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(shape(c, bg, 14));
        b.setStateListAnimator(null);
        return b;
    }

    static Button small(Context c, String t, int bg, int fg) {
        Button b = button(c, t, bg, fg);
        b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0);
        b.setTextSize(12);
        b.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
        return b;
    }

    static EditText edit(Context c, String v, int lines) {
        EditText e = new EditText(c);
        e.setText(v); e.setTextColor(WHITE); e.setTextSize(13);
        e.setBackground(shape(c, CARD, 14, 0x22FFFFFF));
        e.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        if (lines > 1) {
            e.setTypeface(Typeface.MONOSPACE); e.setMinLines(lines); e.setGravity(Gravity.TOP | Gravity.START);
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        } else e.setSingleLine(true);
        return e;
    }

    static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(shape(c, CARD, 20, 0x22FFFFFF));
        l.setPadding(dp(c, 12), dp(c, 12), dp(c, 12), dp(c, 12));
        return l;
    }

    static LinearLayout.LayoutParams lp(Context c, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, top);
        return p;
    }

    static LinearLayout page(Context c) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(c, 16), dp(c, 40), dp(c, 16), dp(c, 28));
        return r;
    }
}
