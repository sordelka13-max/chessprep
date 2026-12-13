package com.chessprep.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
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
    private View fill;
    private LinearLayout wrap;
    private boolean counted;
    private final List<String> sans = new ArrayList<>();
    private final Random rnd = new Random();
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        op = Store.get(this, getIntent().getStringExtra("id"));
        if (op == null) { finish(); return; }
        try { root = Tree.build(op.text); } catch (Exception e) { root = new Tree.Node(); }

        LinearLayout page = Ui.page(this);
        page.addView(Ui.label(this, (op.white ? "♔ " : "♚ ") + op.name, 20, Ui.WHITE, true));
        status = Ui.label(this, "", 14, Ui.ACCENT, true);
        status.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
        page.addView(status, Ui.lp(this, 10));

        LinearLayout bar = new LinearLayout(this);
        bar.setWeightSum(100);
        bar.setBackground(Ui.shape(this, Ui.SOFT, 3));
        fill = new View(this);
        fill.setBackground(Ui.shape(this, Ui.ACCENT, 3));
        bar.addView(fill, new LinearLayout.LayoutParams(0, Ui.dp(this, 5), 0));
        page.addView(bar, Ui.lp(this, 8));

        board = new BoardView(this);
        board.theme(Store.p(this).getInt("board", 0), Store.p(this).getInt("piece", 0));
        board.userWhite = op.white;
        board.flipped = !op.white;
        board.ls = this::onMove;
        wrap = Ui.card(this);
        wrap.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        wrap.addView(board);
        page.addView(wrap, Ui.lp(this, 12));

        moves = Ui.label(this, "", 13, Ui.DIM, false);
        page.addView(moves, Ui.lp(this, 10));

        LinearLayout row = new LinearLayout(this);
        Button hint = Ui.button(this, "💡 Подсказка", Ui.SOFT, Ui.WHITE);
        Button show = Ui.button(this, "▶ Показать", Ui.SOFT, Ui.WHITE);
        Button again = Ui.button(this, "↺ Заново", Ui.ACCENT, Color.BLACK);
        for (Button x : new Button[]{hint, show, again}) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.rightMargin = Ui.dp(this, 4);
            row.addView(x, p);
        }
        page.addView(row, Ui.lp(this, 10));
        hint.setOnClickListener(v -> {
            if (board.interactive && !node.kids.isEmpty()) {
                int m = node.kids.get(0).move;
                board.hintF = m & 63; board.hintT = (m >> 6) & 63; board.invalidate();
            }
        });
        show.setOnClickListener(v -> {
            if (board.interactive && !node.kids.isEmpty()) { play(node.kids.get(0)); refresh(); schedule(); }
        });
        again.setOnClickListener(v -> restart());
        setContentView(page);
        restart();
    }

    @Override
    protected void onDestroy() { super.onDestroy(); h.removeCallbacksAndMessages(null); }

    private void restart() {
        h.removeCallbacksAndMessages(null);
        g = new Chess(); node = root; sans.clear(); counted = false;
        board.g = g; board.lastF = board.lastT = board.hintF = board.hintT = -1; board.clearSel();
        refresh();
        schedule();
    }

    private void schedule() { h.postDelayed(this::opponent, 450); }

    private void opponent() {
        if (!node.kids.isEmpty() && g.white != op.white) play(node.kids.get(rnd.nextInt(node.kids.size())));
        refresh();
    }

    private void play(Tree.Node k) {
        sans.add(k.san);
        board.lastF = k.move & 63; board.lastT = (k.move >> 6) & 63;
        board.hintF = board.hintT = -1;
        g.apply(k.move);
        node = k;
        board.animateMove(k.move & 63, (k.move >> 6) & 63);
    }

    private void refresh() {
        boolean finished = node.kids.isEmpty();
        boolean mine = !finished && g.white == op.white;
        board.interactive = mine;
        if (finished && !sans.isEmpty()) {
            status.setBackground(Ui.shape(this, 0x3332D74B, 14, 0x6632D74B));
            status.setTextColor(0xFF32D74B);
            status.setText("✅ Вариант пройден! Нажмите «Заново»");
            if (!counted) {
                counted = true;
                Store.addDone(this, op.id);
                wrap.animate().scaleX(1.04f).scaleY(1.04f).setDuration(160)
                        .withEndAction(() -> wrap.animate().scaleX(1f).scaleY(1f).setDuration(200).start()).start();
            }
        } else {
            status.setBackground(Ui.shape(this, Ui.CARD, 14, Ui.STROKE));
            status.setTextColor(mine ? Ui.ACCENT : Ui.DIM);
            status.setText(finished ? "В этом дебюте нет ходов" : mine ? "Ваш ход (" + (op.white ? "белые" : "чёрные") + ")" : "Ход соперника…");
        }
        int done = sans.size(), left = Tree.depth(node);
        ((LinearLayout.LayoutParams) fill.getLayoutParams()).weight = 100f * done / Math.max(1, done + left);
        fill.requestLayout();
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
            status.setBackground(Ui.shape(this, 0x33FF453A, 14, 0x66FF453A));
            status.setTextColor(0xFFFF6B6B);
            status.setText("❌ Не по теории. Правильно: " + sb.toString().trim());
            status.animate().translationX(14f).setDuration(60).withEndAction(() ->
                    status.animate().translationX(-14f).setDuration(80).withEndAction(() ->
                            status.animate().translationX(0f).setDuration(60).start()).start()).start();
            board.invalidate();
            return;
        }
        play(hit);
        refresh();
        if (!node.kids.isEmpty()) schedule();
    }
}
