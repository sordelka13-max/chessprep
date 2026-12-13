package com.chessprep.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

public class MainActivity extends Activity {
    private static int filter = 0; // 0 все, 1 белые, 2 чёрные, 3 сицилианская
    private static final String[] FN = {"Все", "⬜ Белые", "⬛ Чёрные", "Сицилианская"};

    @Override
    protected void onResume() {
        super.onResume();
        Store.init(this);
        build();
    }

    private boolean show(Store.Op o) {
        return filter == 0 || (filter == 1 && o.white) || (filter == 2 && !o.white) || (filter == 3 && o.name.startsWith("Сицилианская"));
    }

    private void build() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        List<Store.Op> all = Store.all(this);
        root.addView(Ui.label(this, "♞ Chess Prep", 30, Ui.WHITE, true));
        root.addView(Ui.label(this, "Дебютов: " + all.size() + "  ·  выбирайте и отрабатывайте ходы", 13, Ui.DIM, false), Ui.lp(this, 2));

        LinearLayout fr = new LinearLayout(this);
        for (int i = 0; i < FN.length; i++) {
            final int k = i;
            Button f = Ui.small(this, FN[i], filter == i ? Ui.ACCENT : 0xFF2A3045, filter == i ? Color.BLACK : Ui.WHITE);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.rightMargin = Ui.dp(this, 4);
            fr.addView(f, p);
            f.setOnClickListener(v -> { filter = k; build(); });
        }
        root.addView(fr, Ui.lp(this, 14));

        for (final Store.Op o : all) {
            if (!show(o)) continue;
            LinearLayout row = Ui.card(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView badge = Ui.label(this, o.white ? "♔" : "♚", 22, o.white ? Color.BLACK : Ui.WHITE, true);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(Ui.shape(this, o.white ? 0xFFE5E7EB : 0xFF2F3650, 22, o.white ? 0 : 0x44FFFFFF));
            row.addView(badge, new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 6), 0);
            int n;
            try { n = Tree.leaves(Tree.build(o.text)); } catch (Exception e) { n = -1; }
            int d = Store.done(this, o.id);
            info.addView(Ui.label(this, o.name, 15, Ui.WHITE, true));
            info.addView(Ui.label(this, n >= 0 ? "вариантов: " + n + (d > 0 ? "  ·  ✅ пройдено: " + d : "") : "ошибка в записи", 12, Ui.DIM, false));
            row.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
            Button learn = Ui.small(this, "Учить", Ui.ACCENT, Color.BLACK);
            Button edit = Ui.small(this, "✎", 0xFF2F3650, Ui.WHITE);
            row.addView(learn);
            LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-2, -2);
            ep.leftMargin = Ui.dp(this, 6);
            row.addView(edit, ep);
            root.addView(row, Ui.lp(this, 10));
            learn.setOnClickListener(v -> startActivity(new Intent(this, TrainActivity.class).putExtra("id", o.id)));
            edit.setOnClickListener(v -> startActivity(new Intent(this, EditActivity.class).putExtra("id", o.id)));
        }
        Button add = Ui.button(this, "+ Новый дебют", 0xFFB07CFF, Color.BLACK);
        Button set = Ui.button(this, "⚙ Оформление, рейтинг и виджет", 0xFF2A3045, Ui.WHITE);
        root.addView(add, Ui.lp(this, 18));
        root.addView(set, Ui.lp(this, 8));
        add.setOnClickListener(v -> startActivity(new Intent(this, EditActivity.class)));
        set.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        setContentView(sv);
    }
}
