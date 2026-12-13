package com.chessprep.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

final class Store {
    static final String[] BOARD_NAMES = {"Классика", "Зелёная", "Синяя", "Ночь", "Фиолет", "Мята", "Янтарь", "Океан", "Сакура", "Уголь"};
    static final int[][] BOARDS = {{0xFFF0D9B5, 0xFFB58863}, {0xFFEEEED2, 0xFF769656}, {0xFFDEE3E6, 0xFF8CA2AD},
            {0xFF9AA0AA, 0xFF3F4756}, {0xFFE8DDF5, 0xFF8B6BB5}, {0xFFE3F4EC, 0xFF5FB08B}, {0xFFF6E3B4, 0xFFC48A3A}, {0xFFDCEBF5, 0xFF3B7BA8}, {0xFFFBE4EC, 0xFFD98BA7}, {0xFFB8BCC4, 0xFF22252C}};
    static final String[] PIECE_NAMES = {"Классика", "Золото", "Неон", "Графит", "Изумруд", "Рубин", "Лёд", "Моно"};
    // белые: заливка, контур; чёрные: заливка, контур
    static final int[][] PIECES = {{0xFFFFFFFF, 0xFF1A1A1A, 0xFF2A2A2A, 0xFF000000}, {0xFFFFD66B, 0xFF6B4A00, 0xFF3B2A14, 0xFF1A1000},
            {0xFF7DF9FF, 0xFF003B46, 0xFFFF5CAA, 0xFF4A0028}, {0xFFE5E7EB, 0xFF374151, 0xFF4B5563, 0xFF111827},
            {0xFFE6FFF3, 0xFF0B5D3B, 0xFF0B5D3B, 0xFF032D1C}, {0xFFFFD7DC, 0xFF7A0F25, 0xFF8E1230, 0xFF2D0410},
            {0xFFEAF6FF, 0xFF2E5C85, 0xFF3E7CB1, 0xFF0D2236}, {0xFFFFFFFF, 0xFF000000, 0xFF000000, 0xFFFFFFFF}};

    static class Op { String id, name, text; boolean white; }

    static SharedPreferences p(Context c) { return c.getSharedPreferences("chessprep", Context.MODE_PRIVATE); }

    static synchronized void init(Context c) {
        SharedPreferences sp = p(c);
        if (sp.getInt("defver", 0) >= 2) return;
        java.util.Set<String> have = new java.util.HashSet<>();
        StringBuilder ids = new StringBuilder(sp.getString("ids", ""));
        for (String id : ids.toString().split(",")) if (!id.isEmpty()) have.add(sp.getString("o" + id + "_name", ""));
        int n = sp.getInt("next", 1);
        SharedPreferences.Editor e = sp.edit();
        for (String[] d : Defaults.OPS) {
            if (have.contains(d[0])) continue;
            if (ids.length() > 0) ids.append(',');
            ids.append(n);
            e.putString("o" + n + "_name", d[0]).putString("o" + n + "_side", d[1]).putString("o" + n + "_text", d[2]);
            n++;
        }
        e.putString("ids", ids.toString()).putInt("next", n).putInt("defver", 2).apply();
    }

    static int done(Context c, String id) { return p(c).getInt("o" + id + "_done", 0); }

    static void addDone(Context c, String id) { p(c).edit().putInt("o" + id + "_done", done(c, id) + 1).apply(); }

    static Op get(Context c, String id) {
        SharedPreferences sp = p(c);
        String t = sp.getString("o" + id + "_text", null);
        if (t == null) return null;
        Op o = new Op();
        o.id = id; o.text = t;
        o.name = sp.getString("o" + id + "_name", "Дебют");
        o.white = !"b".equals(sp.getString("o" + id + "_side", "w"));
        return o;
    }

    static List<Op> all(Context c) {
        init(c);
        List<Op> out = new ArrayList<>();
        for (String id : p(c).getString("ids", "").split(",")) {
            if (id.isEmpty()) continue;
            Op o = get(c, id);
            if (o != null) out.add(o);
        }
        return out;
    }

    static void save(Context c, Op o) {
        init(c);
        SharedPreferences sp = p(c);
        if (o.id == null) {
            int n = sp.getInt("next", 100);
            o.id = String.valueOf(n);
            String ids = sp.getString("ids", "");
            sp.edit().putInt("next", n + 1).putString("ids", ids.isEmpty() ? o.id : ids + "," + o.id).apply();
        }
        sp.edit().putString("o" + o.id + "_name", o.name).putString("o" + o.id + "_side", o.white ? "w" : "b")
                .putString("o" + o.id + "_text", o.text).apply();
    }

    static void delete(Context c, String id) {
        SharedPreferences sp = p(c);
        StringBuilder sb = new StringBuilder();
        for (String x : sp.getString("ids", "").split(",")) {
            if (x.isEmpty() || x.equals(id)) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(x);
        }
        sp.edit().putString("ids", sb.toString()).remove("o" + id + "_name").remove("o" + id + "_side").remove("o" + id + "_text").apply();
    }
}
