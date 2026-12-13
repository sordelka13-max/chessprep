package com.chessprep.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TrainActivity extends Activity {
    private Store.Op op;
    private Tree.Node root, node;
    private Chess g;
    private BoardView board;
    private TextView status, moves;
    private final List<String> sans = new ArrayList<>();
    private final Random rnd = new Random();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        op = Store.get(this, getIntent().getStringExtra("id"));
        if (op == null) { finish(); return; }
        try { root = Tree.build(op.text); } catch (Exception e) { root = new Tree.Node(); }

        LinearLayout page = Ui.page(this);
        page.addView(Ui.label(this, op.name, 20, Ui.WHITE, true));
        status = Ui.label(this, "", 14, Ui.ACCENT, true);
        page.addView(status, Ui.lp(this, 6));
        board = new BoardView(this);
        board.theme(Store.p(this).getInt("board", 0), Store.p(this).getInt("piece", 0));
        board.userWhite = op.white;
        board.flipped = !op.white;
        board.ls = this::onMove;
        page.addView(board, Ui.lp(this, 10));
        moves = Ui.label(this, "", 13, Ui.DIM, false);
        page.addView(moves, Ui.lp(this, 10));

        LinearLayout row = new LinearLayout(this);
        Button hint = Ui.button(this, "💡 Подсказка", 0xFF3A4C70, Ui.WHITE);
        Button show = Ui.button(this, "▶ Показать ход", 0xFF3A4C70, Ui.WHITE);
        Button again = Ui.button(this, "↺ Заново", 0xFF2B2C33, Ui.WHITE);
        for (Button x : new Button[]{hint, show, again}) row.addView(x, new LinearLayout.LayoutParams(0, -2, 1));
        page.addView(row, Ui.lp(this, 10));
        hint.setOnClickListener(v -> {
            if (!node.kids.isEmpty() && g.white == op.white) {
                int m = node.kids.get(0).move;
                board.hintF = m & 63; board.hintT = (m >> 6) & 63; board.invalidate();
            }
        });
        show.setOnClickListener(v -> {
            if (!node.kids.isEmpty() && g.white == op.white) { play(node.kids.get(0)); after(); }
        });
        again.setOnClickListener(v -> restart());
        setContentView(page);
        restart();
    }

    private void restart() {
        g = new Chess(); node = root; sans.clear();
        board.g = g; board.lastF = board.lastT = board.hintF = board.hintT = -1; board.clearSel();
        after();
    }

    private void play(Tree.Node k) {
        sans.add(k.san);
        board.lastF = k.move & 63; board.lastT = (k.move >> 6) & 63;
        board.hintF = board.hintT = -1;
        g.apply(k.move);
        node = k;
    }

    // компьютер ходит за соперника, пока не наступит очередь пользователя или не кончится вариант
    private void after() {
        while (!node.kids.isEmpty() && g.white != op.white) play(node.kids.get(rnd.nextInt(node.kids.size())));
        board.interactive = !node.kids.isEmpty();
        if (node.kids.isEmpty()) {
            status.setTextColor(0xFF32D74B);
            status.setText(sans.isEmpty() ? "В этом дебюте нет ходов" : "✅ Вариант пройден! Нажмите «Заново»");
        } else {
            status.setTextColor(Ui.ACCENT);
            status.setText("Ваш ход (" + (op.white ? "белые" : "чёрные") + ")");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sans.size(); i++) {
            if (i % 2 == 0) sb.append(i / 2 + 1).append(". ");
            sb.append(sans.get(i)).append(' ');
        }
        moves.setText(sb.toString());
        board.invalidate();
    }

    private void onMove(int f, int t) {
        int mv = -1;
        for (int m : g.legal()) if ((m & 63) == f && ((m >> 6) & 63) == t && (((m >> 12) & 7) == 0 || ((m >> 12) & 7) == 5)) mv = m;
        if (mv < 0) return;
        Tree.Node hit = null;
        for (Tree.Node k : node.kids) if (k.move == mv) hit = k;
        if (hit == null) {
            StringBuilder sb = new StringBuilder();
            for (Tree.Node k : node.kids) sb.append(k.san).append("  ");
            status.setTextColor(0xFFFF6B6B);
            status.setText("❌ Не по теории. Правильно: " + sb.toString().trim());
            board.invalidate();
            return;
        }
        play(hit);
        after();
    }
}
