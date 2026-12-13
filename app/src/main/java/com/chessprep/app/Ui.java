package com.chessprep.app;

import android.content.Context;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int WHITE = 0xFFFFFFFF, DIM = 0xFFA0A3AE, CARD = 0xFF1E2030, ACCENT = 0xFF5CE1FF;

    static int dp(Context c, int v) { return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f); }

    static TextView label(Context c, String t, int size, int color, boolean bold) {
        TextView v = new TextView(c);
        v.setText(t); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    static Button button(Context c, String t, int bg, int fg) {
        Button b = new Button(c);
        b.setText(t); b.setAllCaps(false); b.setBackgroundColor(bg); b.setTextColor(fg);
        return b;
    }

    static Button small(Context c, String t, int bg, int fg) {
        Button b = button(c, t, bg, fg);
        b.setMinWidth(0); b.setMinimumWidth(0); b.setTextSize(12);
        b.setPadding(dp(c, 10), 0, dp(c, 10), 0);
        return b;
    }

    static EditText edit(Context c, String v, int lines) {
        EditText e = new EditText(c);
        e.setText(v); e.setTextColor(WHITE); e.setBackgroundColor(CARD); e.setTextSize(13);
        e.setPadding(dp(c, 10), dp(c, 10), dp(c, 10), dp(c, 10));
        if (lines > 1) {
            e.setTypeface(Typeface.MONOSPACE); e.setMinLines(lines); e.setGravity(Gravity.TOP | Gravity.START);
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        } else e.setSingleLine(true);
        return e;
    }

    static LinearLayout.LayoutParams lp(Context c, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, top);
        return p;
    }

    static LinearLayout page(Context c) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(c, 16), dp(c, 36), dp(c, 16), dp(c, 28));
        return r;
    }
}
