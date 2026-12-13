package com.chessprep.app;

import java.util.ArrayList;
import java.util.List;

final class Chess {
    static final int[][] KN = {{1, 2}, {2, 1}, {-1, 2}, {-2, 1}, {1, -2}, {2, -1}, {-1, -2}, {-2, -1}};
    static final int[][] DIR = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    int[] b = new int[64]; // 1..6 = P N B R Q K, белые +, чёрные -
    boolean white = true;
    int castle = 15, ep = -1;

    Chess() {
        int[] back = {4, 2, 3, 5, 6, 3, 2, 4};
        for (int f = 0; f < 8; f++) { b[f] = back[f]; b[8 + f] = 1; b[48 + f] = -1; b[56 + f] = -back[f]; }
    }

    Chess(Chess o) { b = o.b.clone(); white = o.white; castle = o.castle; ep = o.ep; }

    static String name(int s) { return "" + (char) ('a' + (s & 7)) + (char) ('1' + (s >> 3)); }

    boolean attacked(int sq, boolean by) {
        int f = sq & 7, r = sq >> 3, s = by ? 1 : -1, pr = r - s;
        for (int df = -1; df <= 1; df += 2) {
            int pf = f + df;
            if (pf >= 0 && pf < 8 && pr >= 0 && pr < 8 && b[pr * 8 + pf] == s) return true;
        }
        for (int[] k : KN) {
            int nf = f + k[0], nr = r + k[1];
            if (nf >= 0 && nf < 8 && nr >= 0 && nr < 8 && b[nr * 8 + nf] == 2 * s) return true;
        }
        for (int i = 0; i < 8; i++) {
            int nf = f + DIR[i][0], nr = r + DIR[i][1];
            if (nf >= 0 && nf < 8 && nr >= 0 && nr < 8 && b[nr * 8 + nf] == 6 * s) return true;
            while (nf >= 0 && nf < 8 && nr >= 0 && nr < 8) {
                int p = b[nr * 8 + nf];
                if (p != 0) {
                    if (p * s > 0) { int a = Math.abs(p); if (a == 5 || (a == 4 && i < 4) || (a == 3 && i >= 4)) return true; }
                    break;
                }
                nf += DIR[i][0]; nr += DIR[i][1];
            }
        }
        return false;
    }

    boolean inCheck(boolean w) {
        for (int i = 0; i < 64; i++) if (b[i] == (w ? 6 : -6)) return attacked(i, !w);
        return false;
    }

    private void add(List<Integer> mv, int f, int t, boolean promo) {
        if (promo) { for (int pr = 5; pr >= 2; pr--) mv.add(f | (t << 6) | (pr << 12)); } else mv.add(f | (t << 6));
    }

    private void step(List<Integer> mv, int i, int nf, int nr, int s) {
        if (nf < 0 || nf > 7 || nr < 0 || nr > 7) return;
        int t = nr * 8 + nf;
        if (b[t] * s > 0) return;
        mv.add(i | (t << 6));
    }

    List<Integer> pseudo() {
        List<Integer> mv = new ArrayList<>();
        int s = white ? 1 : -1;
        for (int i = 0; i < 64; i++) {
            int p = b[i];
            if (p * s <= 0) continue;
            int a = Math.abs(p), f = i & 7, r = i >> 3;
            if (a == 1) {
                int nr = r + s;
                if (nr < 0 || nr > 7) continue;
                boolean promo = nr == (white ? 7 : 0);
                if (b[nr * 8 + f] == 0) {
                    add(mv, i, nr * 8 + f, promo);
                    if (r == (white ? 1 : 6) && b[(r + 2 * s) * 8 + f] == 0) add(mv, i, (r + 2 * s) * 8 + f, false);
                }
                for (int df = -1; df <= 1; df += 2) {
                    int nf = f + df;
                    if (nf < 0 || nf > 7) continue;
                    int t = nr * 8 + nf;
                    if (b[t] * s < 0 || t == ep) add(mv, i, t, promo);
                }
            } else if (a == 2) {
                for (int[] k : KN) step(mv, i, f + k[0], r + k[1], s);
            } else if (a == 6) {
                for (int[] d : DIR) step(mv, i, f + d[0], r + d[1], s);
            } else {
                for (int d = 0; d < 8; d++) {
                    if ((a == 4 && d >= 4) || (a == 3 && d < 4)) continue;
                    int nf = f + DIR[d][0], nr = r + DIR[d][1];
                    while (nf >= 0 && nf < 8 && nr >= 0 && nr < 8) {
                        int q = b[nr * 8 + nf];
                        if (q * s > 0) break;
                        mv.add(i | ((nr * 8 + nf) << 6));
                        if (q != 0) break;
                        nf += DIR[d][0]; nr += DIR[d][1];
                    }
                }
            }
        }
        if (white && b[4] == 6) {
            if ((castle & 1) != 0 && b[5] == 0 && b[6] == 0 && b[7] == 4 && !attacked(4, false) && !attacked(5, false) && !attacked(6, false)) mv.add(4 | (6 << 6));
            if ((castle & 2) != 0 && b[3] == 0 && b[2] == 0 && b[1] == 0 && b[0] == 4 && !attacked(4, false) && !attacked(3, false) && !attacked(2, false)) mv.add(4 | (2 << 6));
        } else if (!white && b[60] == -6) {
            if ((castle & 4) != 0 && b[61] == 0 && b[62] == 0 && b[63] == -4 && !attacked(60, true) && !attacked(61, true) && !attacked(62, true)) mv.add(60 | (62 << 6));
            if ((castle & 8) != 0 && b[59] == 0 && b[58] == 0 && b[57] == 0 && b[56] == -4 && !attacked(60, true) && !attacked(59, true) && !attacked(58, true)) mv.add(60 | (58 << 6));
        }
        return mv;
    }

    List<Integer> legal() {
        List<Integer> out = new ArrayList<>();
        for (int m : pseudo()) {
            Chess c = new Chess(this);
            c.apply(m);
            if (!c.inCheck(!c.white)) out.add(m);
        }
        return out;
    }

    void apply(int m) {
        int f = m & 63, t = (m >> 6) & 63, pr = (m >> 12) & 7, p = b[f], a = Math.abs(p), s = p > 0 ? 1 : -1;
        if (a == 1 && t == ep) b[t - 8 * s] = 0;
        if (a == 6 && Math.abs(t - f) == 2) {
            if (t > f) { b[f + 1] = b[f + 3]; b[f + 3] = 0; } else { b[f - 1] = b[f - 4]; b[f - 4] = 0; }
        }
        ep = (a == 1 && Math.abs(t - f) == 16) ? (f + t) / 2 : -1;
        if (a == 6) castle &= s > 0 ? ~3 : ~12;
        if (f == 0 || t == 0) castle &= ~2;
        if (f == 7 || t == 7) castle &= ~1;
        if (f == 56 || t == 56) castle &= ~8;
        if (f == 63 || t == 63) castle &= ~4;
        b[t] = pr > 0 ? pr * s : p;
        b[f] = 0;
        white = !white;
    }

    String san(int m) {
        int f = m & 63, t = (m >> 6) & 63, pr = (m >> 12) & 7, a = Math.abs(b[f]);
        String r;
        if (a == 6 && Math.abs(t - f) == 2) {
            r = t > f ? "O-O" : "O-O-O";
        } else {
            boolean cap = b[t] != 0 || (a == 1 && t == ep);
            StringBuilder sb = new StringBuilder();
            if (a == 1) {
                if (cap) sb.append((char) ('a' + (f & 7)));
            } else {
                sb.append("?PNBRQK".charAt(a));
                boolean amb = false, sf = false, sr = false;
                for (int o : legal()) {
                    if (o != m && ((o >> 6) & 63) == t && Math.abs(b[o & 63]) == a) {
                        amb = true;
                        if ((o & 7) == (f & 7)) sf = true;
                        if (((o & 63) >> 3) == (f >> 3)) sr = true;
                    }
                }
                if (amb) {
                    if (!sf) sb.append((char) ('a' + (f & 7)));
                    else if (!sr) sb.append((char) ('1' + (f >> 3)));
                    else sb.append(name(f));
                }
            }
            if (cap) sb.append('x');
            sb.append(name(t));
            if (pr > 0) sb.append('=').append("??NBRQ".charAt(pr));
            r = sb.toString();
        }
        Chess c = new Chess(this);
        c.apply(m);
        if (c.inCheck(c.white)) r += c.legal().isEmpty() ? "#" : "+";
        return r;
    }

    private static String strip(String s) { return s.replaceAll("[+#x!?=]", ""); }

    int parseSan(String s) {
        if (s.matches("[0O]-[0O](-[0O])?")) s = s.replace('0', 'O');
        String key = strip(s);
        for (int m : legal()) if (strip(san(m)).equals(key)) return m;
        return -1;
    }
}
