package com.smoothrefresh;

import java.util.Arrays;

/** Escolhe o multiplo da taxa do monitor que o PC sustenta. 0 = sem limite. Nao aloca por frame. */
final class PacingGovernor {
    static final int WINDOW = 120;
    private final long[] samples = new long[WINDOW];
    private final int max;
    private int count, multiplier, goodWindows;

    PacingGovernor(int max) { this.max = max; }

    int multiplier() { return multiplier; }

    void reset() { count = 0; multiplier = 0; goodWindows = 0; }

    void sample(long workNanos, int hz) {
        samples[count++] = workNanos;
        if (count < WINDOW) return;
        count = 0;
        Arrays.sort(samples); // primitivos, menos de 286 itens: ordena no lugar
        long p95 = samples[WINDOW * 95 / 100];
        if (multiplier > 0 && p95 > period(hz, multiplier) * 95 / 100) {
            multiplier = best(p95, hz, 95); // descer: imediato
            goodWindows = 0;
        } else if (best(p95, hz, 80) > multiplier) {
            if (++goodWindows >= 3) {       // subir: so com folga sustentada
                multiplier = best(p95, hz, 80);
                goodWindows = 0;
            }
        } else {
            goodWindows = 0;
        }
    }

    private int best(long work, int hz, int percent) {
        for (int n = max; n > 0; n--) {
            if (work <= period(hz, n) * percent / 100) return n;
        }
        return 0;
    }

    static long period(int hz, int n) { return 1000000000L / ((long) hz * n); }
}
