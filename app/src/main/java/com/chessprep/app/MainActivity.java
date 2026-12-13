package com.chessprep.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;

public class MainActivity extends Activity {
    @Override
    protected void onResume() {
        super.onResume();
        Store.init(this);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "♞ Chess Prep", 26, Ui.WHITE, true));
        root.addView(Ui.label(this, "Выбирайте дебют и отрабатывайте ходы на доске.", 13, Ui.DIM, false), Ui.lp(this, 4));
        for (final Store.Op o : Store.all(this)) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundColor(Ui.CARD);
            row.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10));
            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            int n;
            try { n = Tree.leaves(Tree.build(o.text)); } catch (Exception e) { n = -1; }
            info.addView(Ui.label(this, o.name, 16, Ui.WHITE, true));
            info.addView(Ui.label(this, (o.white ? "⬜ за белых" : "⬛ за чёрных") + (n >= 0 ? " · вариантов: " + n : " · ошибка в записи"), 12, Ui.DIM, false));
            row.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
            Button learn = Ui.small(this, "Учить", Ui.ACCENT, Color.BLACK);
            Button edit = Ui.small(this, "Править", 0xFF3A4C70, Ui.WHITE);
            row.addView(learn);
            row.addView(edit);
            root.addView(row, Ui.lp(this, 10));
            learn.setOnClickListener(v -> startActivity(new Intent(this, TrainActivity.class).putExtra("id", o.id)));
            edit.setOnClickListener(v -> startActivity(new Intent(this, EditActivity.class).putExtra("id", o.id)));
        }
        Button add = Ui.button(this, "+ Новый дебют", 0xFFB07CFF, Color.BLACK);
        Button set = Ui.button(this, "⚙ Оформление, рейтинг и виджет", 0xFF2B2C33, Ui.WHITE);
        root.addView(add, Ui.lp(this, 18));
        root.addView(set, Ui.lp(this, 6));
        add.setOnClickListener(v -> startActivity(new Intent(this, EditActivity.class)));
        set.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        setContentView(sv);
    }
}
