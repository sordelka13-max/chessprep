package com.chessprep.app;

import java.util.ArrayList;
import java.util.List;

final class Tree {
    static class Node {
        int move = -1;
        String san = "";
        List<Node> kids = new ArrayList<>();
    }

    /** Каждая строка текста — один вариант (ходы SAN). Номера ходов и комментарии {…} можно оставлять. */
    static Node build(String text) {
        Node root = new Node();
        String[] lines = text.split("\n");
        for (int li = 0; li < lines.length; li++) {
            String l = lines[li].trim();
            if (l.isEmpty() || l.startsWith("#")) continue;
            l = l.replaceAll("\\{[^}]*\\}", " ").replaceAll("\\d+\\.+", " ").replaceAll("(1-0|0-1|1/2-1/2|\\*)", " ").trim();
            Chess g = new Chess();
            Node cur = root;
            for (String tok : l.split("\\s+")) {
                if (tok.isEmpty()) continue;
                int m = g.parseSan(tok);
                if (m < 0) throw new IllegalArgumentException("Строка " + (li + 1) + ": ход «" + tok + "» невозможен");
                Node nx = null;
                for (Node k : cur.kids) if (k.move == m) { nx = k; break; }
                if (nx == null) { nx = new Node(); nx.move = m; nx.san = g.san(m); cur.kids.add(nx); }
                g.apply(m);
                cur = nx;
            }
        }
        return root;
    }

    static int depth(Node n) {
        int d = 0;
        for (Node k : n.kids) d = Math.max(d, 1 + depth(k));
        return d;
    }

    static int leaves(Node n) {
        if (n.kids.isEmpty()) return n.move < 0 ? 0 : 1;
        int s = 0;
        for (Node k : n.kids) s += leaves(k);
        return s;
    }
}
