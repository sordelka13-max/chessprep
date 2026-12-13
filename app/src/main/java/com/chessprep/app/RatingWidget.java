package com.chessprep.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

public class RatingWidget extends AppWidgetProvider {
    static final String ACTION_REFRESH = "com.chessprep.app.REFRESH";
    static final String[] KEYS = {"rapid", "blitz", "bullet"};
    static final String[] NAMES = {"⏱ РАПИД", "⚡ БЛИЦ", "🚀 ПУЛЯ"};
    static final int[] LABEL = {0xFF7DF9FF, 0xFFFFD66B, 0xFFFF5CAA};
    static final int[] T = {R.id.a_t, R.id.b_t, R.id.c_t}, RT = {R.id.a_r, R.id.b_r, R.id.c_r},
            D = {R.id.a_d, R.id.b_d, R.id.c_d}, G = {R.id.a_g, R.id.b_g, R.id.c_g};

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) { render(c); }

    @Override
    public void onDisabled(Context c) { alarm(c, false); }

    @Override
    public void onReceive(final Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (a == null) return;
        if (a.equals(ACTION_REFRESH) || a.equals(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                || a.equals(Intent.ACTION_BOOT_COMPLETED) || a.equals(Intent.ACTION_MY_PACKAGE_REPLACED)) {
            final PendingResult pr = goAsync();
            new Thread(() -> {
                try { fetch(c); Store.p(c).edit().remove("err").apply(); }
                catch (Exception e) { Store.p(c).edit().putString("err", "нет связи").apply(); }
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
        h.setRequestProperty("User-Agent", "ChessPrep/1.0 (Android widget)");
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
        JSONObject st = get("https://api.chess.com/pub/player/" + user + "/stats");
        Calendar d0 = Calendar.getInstance();
        d0.set(Calendar.HOUR_OF_DAY, 0); d0.set(Calendar.MINUTE, 0); d0.set(Calendar.SECOND, 0); d0.set(Calendar.MILLISECOND, 0);
        long start = d0.getTimeInMillis();
        Set<String> months = new HashSet<>();
        months.add(ym(start));
        months.add(ym(System.currentTimeMillis()));
        Map<String, long[]> day = new HashMap<>(); // режим -> {рейтинг до первой партии, число партий, время первой}
        for (String mo : months) {
            JSONArray games;
            try { games = get("https://api.chess.com/pub/player/" + user + "/games/" + mo).optJSONArray("games"); }
            catch (IOException e) { continue; }
            if (games == null) continue;
            for (int i = 0; i < games.length(); i++) {
                JSONObject g = games.getJSONObject(i);
                if (!"chess".equals(g.optString("rules"))) continue;
                long end = g.optLong("end_time") * 1000;
                if (end < start) continue;
                JSONObject w = g.getJSONObject("white"), bl = g.getJSONObject("black");
                JSONObject me = w.optString("username").equalsIgnoreCase(user) ? w : bl;
                String cls = g.optString("time_class");
                long[] a = day.get(cls);
                if (a == null) { a = new long[]{me.optInt("rating"), 0, end}; day.put(cls, a); }
                a[1]++;
                if (end < a[2]) { a[0] = me.optInt("rating"); a[2] = end; }
            }
        }
        SharedPreferences.Editor e = sp.edit();
        for (String k : KEYS) {
            JSONObject s = st.optJSONObject("chess_" + k);
            int rating = s == null || s.optJSONObject("last") == null ? -1 : s.optJSONObject("last").optInt("rating", -1);
            long[] a = day.get(k);
            e.putInt("rt_" + k, rating).putInt("gm_" + k, a == null ? 0 : (int) a[1]).putInt("dl_" + k, a == null || rating < 0 ? 0 : rating - (int) a[0]);
        }
        e.putLong("time", System.currentTimeMillis()).apply();
    }

    static String games(int n) {
        String w = (n % 10 == 1 && n % 100 != 11) ? "партия" : (n % 10 >= 2 && n % 10 <= 4 && !(n % 100 >= 12 && n % 100 <= 14)) ? "партии" : "партий";
        return n + " " + w;
    }

    static void render(Context c) {
        SharedPreferences sp = Store.p(c);
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.rating_widget);
        rv.setTextViewText(R.id.r_user, "♞ " + sp.getString("user", "xatabich01"));
        long t = sp.getLong("time", 0);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(t);
        String upd = t == 0 ? "загрузка…" : String.format(Locale.US, "обновлено %02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        if (sp.getString("err", null) != null) upd += " · ⚠ нет связи";
        rv.setTextViewText(R.id.r_upd, upd);
        for (int i = 0; i < 3; i++) {
            String k = KEYS[i];
            int r = sp.getInt("rt_" + k, -1), d = sp.getInt("dl_" + k, 0), n = sp.getInt("gm_" + k, 0);
            rv.setTextViewText(T[i], NAMES[i]);
            rv.setTextColor(T[i], LABEL[i]);
            rv.setTextViewText(RT[i], r < 0 ? "—" : String.valueOf(r));
            String dt = n == 0 ? "● без партий" : d > 0 ? "▲ +" + d + " сегодня" : d < 0 ? "▼ " + d + " сегодня" : "● 0 сегодня";
            rv.setTextViewText(D[i], dt);
            rv.setTextColor(D[i], n == 0 || d == 0 ? 0xFFA0A3AE : d > 0 ? 0xFF32D74B : 0xFFFF6B6B);
            rv.setTextViewText(G[i], games(n));
        }
        PendingIntent pi = PendingIntent.getBroadcast(c, 2, new Intent(c, RatingWidget.class).setAction(ACTION_REFRESH),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.r_root, pi);
        AppWidgetManager am = AppWidgetManager.getInstance(c);
        for (int id : am.getAppWidgetIds(new ComponentName(c, RatingWidget.class))) am.updateAppWidget(id, rv);
    }
}
