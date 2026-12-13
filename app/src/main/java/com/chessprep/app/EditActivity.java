package com.chessprep.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class EditActivity extends Activity {
    private Store.Op op;
    private boolean white = true;
    private EditText nameEt, textEt;
    private TextView msg;
    private Button side;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        String id = getIntent().getStringExtra("id");
        if (id != null) op = Store.get(this, id);
        if (op != null) white = op.white;
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, op == null ? "Новый дебют" : "Правка дебюта", 22, Ui.WHITE, true));
        root.addView(Ui.label(this, "Название", 14, Ui.WHITE, true), Ui.lp(this, 16));
        nameEt = Ui.edit(this, op == null ? "Мой дебют" : op.name, 1);
        root.addView(nameEt, Ui.lp(this, 6));
        side = Ui.button(this, "", Ui.SOFT, Ui.WHITE);
        root.addView(side, Ui.lp(this, 10));
        side.setOnClickListener(v -> { white = !white; upd(); });
        upd();
        root.addView(Ui.label(this, "Ходы: каждая строка — один вариант (нотация SAN). Можно вставлять из PGN с номерами ходов: 1. e4 e5 2. Nf3 Nc6. Общие начала веток объединяются сами.", 12, Ui.DIM, false), Ui.lp(this, 12));
        textEt = Ui.edit(this, op == null ? "e4 e5 Nf3 Nc6 Bc4 Bc5\ne4 e5 Nf3 Nc6 Bc4 Nf6" : op.text, 12);
        root.addView(textEt, Ui.lp(this, 6));
        msg = Ui.label(this, "", 13, 0xFFFF6B6B, true);
        root.addView(msg, Ui.lp(this, 8));
        Button save = Ui.button(this, "Проверить и сохранить", Ui.ACCENT, Color.BLACK);
        root.addView(save, Ui.lp(this, 10));
        save.setOnClickListener(v -> save());
        if (op != null) {
            Button del = Ui.button(this, "Удалить дебют", 0xFF4A2B2B, Ui.WHITE);
            root.addView(del, Ui.lp(this, 8));
            del.setOnClickListener(v -> { Store.delete(this, op.id); finish(); });
        }
        setContentView(sv);
    }

    private void upd() { side.setText(white ? "Играю за: ⬜ белых (нажмите, чтобы сменить)" : "Играю за: ⬛ чёрных (нажмите, чтобы сменить)"); }

    private void save() {
        String text = textEt.getText().toString();
        int n;
        try { n = Tree.leaves(Tree.build(text)); } catch (Exception e) { msg.setText(e.getMessage()); return; }
        if (n == 0) { msg.setText("Нет ни одного хода"); return; }
        if (op == null) op = new Store.Op();
        op.name = nameEt.getText().toString().trim().isEmpty() ? "Дебют" : nameEt.getText().toString().trim();
        op.white = white;
        op.text = text;
        Store.save(this, op);
        Toast.makeText(this, "Сохранено, вариантов: " + n, Toast.LENGTH_SHORT).show();
        finish();
    }
}
