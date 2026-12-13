package com.chessprep.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private BoardView board;

    private LinearLayout.LayoutParams gap() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.rightMargin = Ui.dp(this, 6);
        return p;
    }

    private void apply() {
        RatingWidget.render(this);
        recreate();
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Оформление", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));

        board = new BoardView(this);
        board.interactive = false;
        board.theme(Store.p(this).getInt("board", 0), Store.p(this).getInt("piece", 0));
        LinearLayout card = Ui.card(this);
        card.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        card.addView(board);
        root.addView(card, Ui.lp(this, 14));

        root.addView(Ui.label(this, "Тема приложения и виджета", 14, Ui.WHITE, true), Ui.lp(this, 18));
        LinearLayout tr = new LinearLayout(this);
        Button d = Ui.button(this, "🌙 Тёмная", Ui.dark ? Ui.ACCENT : Ui.SOFT, Ui.dark ? Color.BLACK : Ui.WHITE);
        Button l = Ui.button(this, "☀ Светлая", !Ui.dark ? Ui.ACCENT : Ui.SOFT, !Ui.dark ? Color.BLACK : Ui.WHITE);
        tr.addView(d, new LinearLayout.LayoutParams(0, -2, 1));
        tr.addView(l, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(tr, Ui.lp(this, 6));
        d.setOnClickListener(v -> { Store.p(this).edit().putBoolean("dark", true).apply(); apply(); });
        l.setOnClickListener(v -> { Store.p(this).edit().putBoolean("dark", false).apply(); apply(); });

        root.addView(Ui.label(this, "Цвет акцента", 14, Ui.WHITE, true), Ui.lp(this, 16));
        LinearLayout cr = new LinearLayout(this);
        int cur = Store.p(this).getInt("accent", 0);
        for (int i = 0; i < Ui.ACCENTS.length; i++) {
            final int k = i;
            Button c = new Button(this);
            c.setBackground(Ui.shape(this, Ui.ACCENTS[i], 14));
            c.setStateListAnimator(null);
            c.setText(i == cur ? "✓" : "");
            c.setTextColor(Color.BLACK);
            Ui.press(c);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1);
            p.rightMargin = Ui.dp(this, 4);
            cr.addView(c, p);
            c.setOnClickListener(v -> { Store.p(this).edit().putInt("accent", k).apply(); apply(); });
        }
        root.addView(cr, Ui.lp(this, 6));

        root.addView(Ui.label(this, "Доска", 14, Ui.WHITE, true), Ui.lp(this, 16));
        HorizontalScrollView hs1 = new HorizontalScrollView(this);
        hs1.setHorizontalScrollBarEnabled(false);
        LinearLayout r1 = new LinearLayout(this);
        hs1.addView(r1);
        for (int i = 0; i < Store.BOARDS.length; i++) {
            final int k = i;
            Button x = Ui.small(this, Store.BOARD_NAMES[i], Store.BOARDS[i][1], Store.BOARDS[i][0]);
            r1.addView(x, gap());
            x.setOnClickListener(v -> { Store.p(this).edit().putInt("board", k).apply(); board.theme(k, Store.p(this).getInt("piece", 0)); });
        }
        root.addView(hs1, Ui.lp(this, 6));

        root.addView(Ui.label(this, "Фигуры", 14, Ui.WHITE, true), Ui.lp(this, 14));
        HorizontalScrollView hs2 = new HorizontalScrollView(this);
        hs2.setHorizontalScrollBarEnabled(false);
        LinearLayout r2 = new LinearLayout(this);
        hs2.addView(r2);
        for (int i = 0; i < Store.PIECES.length; i++) {
            final int k = i;
            Button x = Ui.small(this, Store.PIECE_NAMES[i], Store.PIECES[i][2], Store.PIECES[i][0]);
            r2.addView(x, gap());
            x.setOnClickListener(v -> { Store.p(this).edit().putInt("piece", k).apply(); board.theme(Store.p(this).getInt("board", 0), k); });
        }
        root.addView(hs2, Ui.lp(this, 6));

        root.addView(Ui.label(this, "Chess.com", 22, Ui.WHITE, true), Ui.lp(this, 28));
        root.addView(Ui.label(this, "Ник для виджета рейтинга (обновление каждые 10 минут). В виджете: нажатие на карточку переключает вид (рейтинг / сегодня / рекорд), нажатие на ник обновляет.", 12, Ui.DIM, false), Ui.lp(this, 4));
        final EditText user = Ui.edit(this, Store.p(this).getString("user", "xatabich01"), 1);
        root.addView(user, Ui.lp(this, 8));
        Button save = Ui.button(this, "Сохранить ник и обновить", Ui.ACCENT, Color.BLACK);
        Button pin = Ui.button(this, "Добавить виджет рейтинга (4×2)", Ui.SOFT, Ui.WHITE);
        root.addView(save, Ui.lp(this, 10));
        root.addView(pin, Ui.lp(this, 6));
        save.setOnClickListener(v -> {
            Store.p(this).edit().putString("user", user.getText().toString().trim()).apply();
            sendBroadcast(new Intent(this, RatingWidget.class).setAction(RatingWidget.ACTION_REFRESH));
            Toast.makeText(this, "Обновляю…", Toast.LENGTH_SHORT).show();
        });
        pin.setOnClickListener(v -> {
            try {
                AppWidgetManager am = AppWidgetManager.getInstance(this);
                if (Build.VERSION.SDK_INT >= 26 && am.isRequestPinAppWidgetSupported()) {
                    am.requestPinAppWidget(new ComponentName(this, RatingWidget.class), null, null);
                    return;
                }
            } catch (Exception ignored) { }
            Toast.makeText(this, "Удерживайте пустое место на рабочем столе → Виджеты → Chess Prep", Toast.LENGTH_LONG).show();
        });
        setContentView(sv);
    }
}
