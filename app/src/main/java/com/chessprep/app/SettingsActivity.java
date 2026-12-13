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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private BoardView board;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Оформление", 22, Ui.WHITE, true));
        board = new BoardView(this);
        board.interactive = false;
        board.theme(Store.p(this).getInt("board", 0), Store.p(this).getInt("piece", 0));
        root.addView(board, Ui.lp(this, 12));

        root.addView(Ui.label(this, "Доска", 14, Ui.WHITE, true), Ui.lp(this, 14));
        LinearLayout r1 = new LinearLayout(this);
        for (int i = 0; i < Store.BOARDS.length; i++) {
            final int k = i;
            Button x = Ui.small(this, Store.BOARD_NAMES[i], Store.BOARDS[i][1], Color.WHITE);
            r1.addView(x, new LinearLayout.LayoutParams(0, -2, 1));
            x.setOnClickListener(v -> { Store.p(this).edit().putInt("board", k).apply(); board.theme(k, Store.p(this).getInt("piece", 0)); });
        }
        root.addView(r1, Ui.lp(this, 6));
        root.addView(Ui.label(this, "Фигуры", 14, Ui.WHITE, true), Ui.lp(this, 12));
        LinearLayout r2 = new LinearLayout(this);
        for (int i = 0; i < Store.PIECES.length; i++) {
            final int k = i;
            Button x = Ui.small(this, Store.PIECE_NAMES[i], Store.PIECES[i][2], Store.PIECES[i][0]);
            r2.addView(x, new LinearLayout.LayoutParams(0, -2, 1));
            x.setOnClickListener(v -> { Store.p(this).edit().putInt("piece", k).apply(); board.theme(Store.p(this).getInt("board", 0), k); });
        }
        root.addView(r2, Ui.lp(this, 6));

        root.addView(Ui.label(this, "Chess.com", 22, Ui.WHITE, true), Ui.lp(this, 28));
        root.addView(Ui.label(this, "Ник для виджета рейтинга (обновляется каждые 10 минут)", 12, Ui.DIM, false), Ui.lp(this, 4));
        final EditText user = Ui.edit(this, Store.p(this).getString("user", "xatabich01"), 1);
        root.addView(user, Ui.lp(this, 6));
        Button save = Ui.button(this, "Сохранить ник и обновить", Ui.ACCENT, Color.BLACK);
        Button pin = Ui.button(this, "Добавить виджет рейтинга (2×4)", 0xFF3A4C70, Ui.WHITE);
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
