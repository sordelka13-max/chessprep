package com.chessprep.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

public class RatingWidget extends AppWidgetProvider {
    static final String ACTION_REFRESH = "com.chessprep.app.REFRESH";
    static final String ACTION_CYCLE = "com.chessprep.app.CYCLE";
    static final String[] KEYS = {"rapid", "blitz", "bullet"};
    static final String[] NAMES = {"⏱ РАПИД", "⚡ БЛИЦ", "🚀 ПУЛЯ"};
    static final int[] LABEL_DARK = {0xFF7DF9FF, 0xFFFFD66B, 0xFFFF5CAA}, LABEL_LIGHT = {0xFF0A8FA3, 0xFFB07F00, 0xFFD6307F};
    static final int[] BOX = {R.id.a_box, R.id.b_box, R.id.c_box}, T = {R.id.a_t, R.id.b_t, R.id.c_t}, RT = {R.id.a_r, R.id.b_r, R.id.c_r},
            D = {R.id.a_d, R.id.b_d, R.id.c_d}, G = {R.id.a_g, R.id.b_g, R.id.c_g}, S = {R.id.a_s, R.id.b_s, R.id.c_s};
    static String UA_USER = "xatabich01";
    static final Set<String> DRAWS = new HashSet<>(Arrays.asList("agreed", "repetition", "stalemate", "insufficient", "50move", "timevsinsufficient"));

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) { render(c); }

    @Override
    public void onDisabled(Context c) { alarm(c, false); }

    @Override
    public void onReceive(final Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (a == null) return;
        if (a.equals(ACTION_CYCLE)) {
            int k = i.getIntExtra("i", 0);
            SharedPreferences sp = Store.p(c);
            sp.edit().putInt("vw_" + KEYS[k], (sp.getInt("vw_" + KEYS[k], 0) + 1) % 3).putLong("vwt_" + KEYS[k], System.currentTimeMillis()).apply();
            render(c);
            return;
        }
        if (a.equals(ACTION_REFRESH) || a.equals(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                || a.equals(Intent.ACTION_BOOT_COMPLETED) || a.equals(Intent.ACTION_MY_PACKAGE_REPLACED)) {
            final PendingResult pr = goAsync();
            Store.p(c).edit().putBoolean("busy", true).apply();
            render(c);
            new Thread(() -> {
                try { fetch(c); Store.p(c).edit().remove("err").apply(); }
                catch (Exception e) { Store.p(c).edit().putString("err", "нет связи").apply(); }
                Store.p(c).edit().putBoolean("busy", false).apply();
                render(c);
                alarm(c, true);
                pr.finish();
            }).start();
        }
    }

    static void alarm(Context c, boolean on) {
        Intent i = new Intent(c, RatingWidget.class).setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        if (on) am.setAndAllowWhileIdle(AlarmManager.RTC, System.currentTimeMillis() + 10 * 60 * 1000, pi);
        else am.cancel(pi);
    }

    static JSONObject get(String url) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setRequestProperty("User-Agent", "ChessPrep/1.0 (Android widget; username: " + UA_USER + ")");
        h.setRequestProperty("Accept", "application/json");
        h.setConnectTimeout(8000);
        h.setReadTimeout(8000);
        if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
        InputStream in = h.getInputStream();
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
        in.close();
        return new JSONObject(o.toString("UTF-8"));
    }

    static String ym(long ms) {
        Calendar u = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        u.setTimeInMillis(ms);
        return String.format(Locale.US, "%04d/%02d", u.get(Calendar.YEAR), u.get(Calendar.MONTH) + 1);
    }

    static void fetch(Context c) throws Exception {
        SharedPreferences sp = Store.p(c);
        String user = sp.getString("user", "xatabich01").trim().toLowerCase(Locale.ROOT);
        UA_USER = user;
        String base = "https://api.chess.com/pub/player/" + user;
        JSONObject st = get(base + "/stats");
        Calendar d0 = Calendar.getInstance();
        d0.set(Calendar.HOUR_OF_DAY, 0); d0.set(Calendar.MINUTE, 0); d0.set(Calendar.SECOND, 0); d0.set(Calendar.MILLISECOND, 0);
        long start = d0.getTimeInMillis();
        String gerr = null;
        java.util.List<String> urls = new java.util.ArrayList<>();
        try {
            JSONArray arc = get(base + "/games/archives").optJSONArray("archives");
            if (arc != null && arc.length() > 0) {
                String last = arc.getString(arc.length() - 1);
                urls.add(last);
                if (arc.length() > 1 && !last.endsWith(ym(start))) urls.add(arc.getString(arc.length() - 2));
            }
        } catch (Exception e) { gerr = "архивы: " + e.getMessage(); }
        if (urls.isEmpty()) {
            urls.add(base + "/games/" + ym(System.currentTimeMillis()));
            if (!ym(start).equals(ym(System.currentTimeMillis()))) urls.add(base + "/games/" + ym(start));
        }
        Map<String, long[]> day = new HashMap<>();   // режим -> {рейтинг до первой партии, число партий, время первой}
        Map<String, StringBuilder> res = new HashMap<>();
        int inArchive = 0, today = 0;
        for (String url : urls) {
            JSONArray games;
            try { games = get(url).optJSONArray("games"); }
            catch (Exception e) { gerr = "партии: " + e.getMessage(); continue; }
            if (games == null) continue;
            for (int i = 0; i < games.length(); i++) {
                JSONObject g = games.getJSONObject(i);
                inArchive++;
                if (!"chess".equals(g.optString("rules"))) continue;
                long end = g.optLong("end_time") * 1000;
                if (end < start) continue;
                JSONObject w = g.optJSONObject("white"), bl = g.optJSONObject("black");
                if (w == null || bl == null) continue;
                JSONObject me = w.optString("username").equalsIgnoreCase(user) ? w : bl;
                String cls = g.optString("time_class");
                today++;
                long[] a = day.get(cls);
                if (a == null) { a = new long[]{me.optInt("rating"), 0, end}; day.put(cls, a); res.put(cls, new StringBuilder()); }
                a[1]++;
                if (end < a[2]) { a[0] = me.optInt("rating"); a[2] = end; }
                String r = me.optString("result");
                res.get(cls).append(r.equals("win") ? 'W' : DRAWS.contains(r) ? 'D' : 'L');
            }
        }
        SharedPreferences.Editor e = sp.edit();
        for (String k : KEYS) {
            JSONObject s = st.optJSONObject("chess_" + k);
            int rating = -1, best = -1, total = 0;
            if (s != null) {
                if (s.optJSONObject("last") != null) rating = s.optJSONObject("last").optInt("rating", -1);
                if (s.optJSONObject("best") != null) best = s.optJSONObject("best").optInt("rating", -1);
                JSONObject rec = s.optJSONObject("record");
                if (rec != null) total = rec.optInt("win") + rec.optInt("loss") + rec.optInt("draw");
            }
            long[] a = day.get(k);
            e.putInt("rt_" + k, rating).putInt("bs_" + k, best).putInt("tg_" + k, total)
                    .putInt("gm_" + k, a == null ? 0 : (int) a[1]).putInt("dl_" + k, a == null || rating < 0 ? 0 : rating - (int) a[0])
                    .putString("rs_" + k, a == null ? "" : res.get(k).toString());
        }
        String dbg = gerr != null ? "⚠ " + gerr : (today == 0 ? "в архиве " + inArchive + ", сегодня 0" : "");
        e.putString("dbg", dbg).putLong("time", System.currentTimeMillis()).apply();
    }

    static String games(int n) {
        String w = (n % 10 == 1 && n % 100 != 11) ? "партия" : (n % 10 >= 2 && n % 10 <= 4 && !(n % 100 >= 12 && n % 100 <= 14)) ? "партии" : "партий";
        return n + " " + w;
    }

    static Bitmap strip(String r) {
        Bitmap b = Bitmap.createBitmap(240, 24, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        String s = r.length() > 10 ? r.substring(r.length() - 10) : r;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            p.setColor(ch == 'W' ? 0xFF32D74B : ch == 'L' ? 0xFFFF6B6B : 0xFF9AA0B5);
            cv.drawRoundRect(new RectF(i * 24, 2, i * 24 + 18, 22), 8, 8, p);
        }
        return b;
    }

    static void render(Context c) {
        Ui.load(c);
        SharedPreferences sp = Store.p(c);
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.rating_widget);
        rv.setInt(R.id.r_root, "setBackgroundResource", Ui.dark ? R.drawable.bg_widget : R.drawable.bg_widget_light);
        rv.setTextViewText(R.id.r_user, "♞ " + sp.getString("user", "xatabich01") + "  ⟳");
        rv.setTextColor(R.id.r_user, Ui.ACCENT);
        long t = sp.getLong("time", 0);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(t);
        String upd = sp.getBoolean("busy", false) ? "обновляю…" : t == 0 ? "загрузка…"
                : String.format(Locale.US, "обновлено %02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        if (!sp.getBoolean("busy", false) && sp.getString("err", null) != null) upd += " · ⚠ нет связи";
        else if (!sp.getBoolean("busy", false) && !sp.getString("dbg", "").isEmpty()) upd += " · " + sp.getString("dbg", "");
        rv.setTextViewText(R.id.r_upd, upd);
        rv.setTextColor(R.id.r_upd, Ui.DIM);
        PendingIntent refresh = PendingIntent.getBroadcast(c, 2, new Intent(c, RatingWidget.class).setAction(ACTION_REFRESH),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.r_user, refresh);
        rv.setOnClickPendingIntent(R.id.r_upd, refresh);
        int[] label = Ui.dark ? LABEL_DARK : LABEL_LIGHT;
        for (int i = 0; i < 3; i++) {
            String k = KEYS[i];
            int r = sp.getInt("rt_" + k, -1), d = sp.getInt("dl_" + k, 0), n = sp.getInt("gm_" + k, 0), best = sp.getInt("bs_" + k, -1), total = sp.getInt("tg_" + k, 0);
            String rs = sp.getString("rs_" + k, "");
            int view = sp.getInt("vw_" + k, 0), w = 0, l = 0, dr = 0;
            if (view != 0 && System.currentTimeMillis() - sp.getLong("vwt_" + k, 0) > 60000) { view = 0; sp.edit().putInt("vw_" + k, 0).apply(); }
            for (char ch : rs.toCharArray()) { if (ch == 'W') w++; else if (ch == 'L') l++; else dr++; }
            String head = NAMES[i] + "  " + (view == 0 ? "●○○" : view == 1 ? "○●○" : "○○●"), big, l2, l3;
            int c2 = Ui.DIM;
            if (view == 1) {
                big = n == 0 ? "—" : w + "-" + l + "-" + dr;
                l2 = n == 0 ? "нет партий" : "винрейт " + Math.round(100f * w / n) + "%";
                c2 = Ui.ACCENT;
                l3 = "сегодня В-П-Н";
            } else if (view == 2) {
                big = best < 0 ? "—" : String.valueOf(best);
                l2 = "лучший рейтинг";
                c2 = Ui.ACCENT;
                l3 = "рекорд · " + total + " всего";
            } else {
                big = r < 0 ? "—" : String.valueOf(r);
                l2 = n == 0 ? "● без партий" : d > 0 ? "▲ +" + d + " сегодня" : d < 0 ? "▼ " + d + " сегодня" : "● 0 сегодня";
                c2 = n == 0 || d == 0 ? Ui.DIM : d > 0 ? 0xFF32D74B : 0xFFFF6B6B;
                l3 = games(n);
            }
            rv.setInt(BOX[i], "setBackgroundResource", Ui.dark ? R.drawable.card_widget : R.drawable.card_widget_light);
            rv.setTextViewText(T[i], head); rv.setTextColor(T[i], label[i]);
            rv.setTextViewText(RT[i], big); rv.setTextColor(RT[i], Ui.WHITE);
            rv.setTextViewText(D[i], l2); rv.setTextColor(D[i], c2);
            rv.setTextViewText(G[i], l3); rv.setTextColor(G[i], Ui.DIM);
            rv.setImageViewBitmap(S[i], strip(rs));
            rv.setOnClickPendingIntent(BOX[i], PendingIntent.getBroadcast(c, 10 + i,
                    new Intent(c, RatingWidget.class).setAction(ACTION_CYCLE).putExtra("i", i).setData(Uri.parse("chess://cycle/" + i)),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        AppWidgetManager am = AppWidgetManager.getInstance(c);
        for (int id : am.getAppWidgetIds(new ComponentName(c, RatingWidget.class))) am.updateAppWidget(id, rv);
    }
}
