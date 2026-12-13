package com.chessprep.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int[] ACCENTS = {0xFF5CE1FF, 0xFF4DA3FF, 0xFFFFD66B, 0xFFFF5CAA, 0xFF32D74B, 0xFFB07CFF, 0xFFFF9F0A, 0xFFFF453A};
    static int WHITE = 0xFFFFFFFF, DIM = 0xFF9AA0B5, CARD = 0xFF1C2133, SOFT = 0xFF2A3045, ACCENT = ACCENTS[0], BG1, BG2, STROKE = 0x22FFFFFF;
    static boolean dark = true;

    static void load(Context c) {
        android.content.SharedPreferences p = Store.p(c);
        dark = p.getBoolean("dark", true);
        int a = p.getInt("accent", 0);
        ACCENT = ACCENTS[a < 0 || a >= ACCENTS.length ? 0 : a];
        if (dark) { WHITE = 0xFFFFFFFF; DIM = 0xFF9AA0B5; CARD = 0xFF1C2133; SOFT = 0xFF2A3045; BG1 = 0xFF0B0C12; BG2 = 0xFF1F2638; STROKE = 0x22FFFFFF; }
        else { WHITE = 0xFF14161F; DIM = 0xFF6B7288; CARD = 0xFFFFFFFF; SOFT = 0xFFE3E7F1; BG1 = 0xFFF4F6FB; BG2 = 0xFFD9E0F0; STROKE = 0x1A000000; }
    }

    static void init(Activity a) {
        load(a);
        a.getWindow().setBackgroundDrawable(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{BG1, BG2}));
        a.getWindow().setStatusBarColor(BG1);
        a.getWindow().setNavigationBarColor(BG2);
    }

    static int dp(Context c, int v) { return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f); }

    static GradientDrawable shape(Context c, int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    static GradientDrawable shape(Context c, int color, int radiusDp, int stroke) {
        GradientDrawable g = shape(c, color, radiusDp);
        g.setStroke(dp(c, 1), stroke);
        return g;
    }

    static void press(View v) {
        v.setOnTouchListener((x, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) x.animate().scaleX(0.94f).scaleY(0.94f).setDuration(90).start();
            else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) x.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
            return false;
        });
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
        b.setBackground(shape(c, bg, 16));
        b.setStateListAnimator(null);
        press(b);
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
        e.setBackground(shape(c, CARD, 14, STROKE));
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
        l.setBackground(shape(c, CARD, 22, STROKE));
        l.setPadding(dp(c, 12), dp(c, 12), dp(c, 12), dp(c, 12));
        l.setElevation(dp(c, 2));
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

    static View accentBar(Context c) {
        View v = new View(c);
        v.setBackground(shape(c, ACCENT, 3));
        return v;
    }
}
