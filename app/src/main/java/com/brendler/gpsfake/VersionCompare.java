package com.brendler.gpsfake;

import java.util.ArrayList;
import java.util.List;

/** Compara versões do tipo "v1.6", "1.10.2" (só números separados por ponto). */
public final class VersionCompare {

    private VersionCompare() { }

    /** true se {@code remote} é mais nova que {@code local}. */
    public static boolean isNewer(String remote, String local) {
        return compare(remote, local) > 0;
    }

    public static int compare(String a, String b) {
        List<Integer> pa = parts(a);
        List<Integer> pb = parts(b);
        int n = Math.max(pa.size(), pb.size());
        for (int i = 0; i < n; i++) {
            int x = i < pa.size() ? pa.get(i) : 0;
            int y = i < pb.size() ? pb.get(i) : 0;
            if (x != y) return x < y ? -1 : 1;
        }
        return 0;
    }

    private static List<Integer> parts(String v) {
        List<Integer> out = new ArrayList<Integer>();
        if (v == null) return out;
        String s = v.trim();
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1);
        for (String p : s.split("[^0-9]+")) {
            if (p.isEmpty()) continue;
            try {
                out.add(Integer.parseInt(p));
            } catch (NumberFormatException e) {
                out.add(0);
            }
        }
        return out;
    }
}
