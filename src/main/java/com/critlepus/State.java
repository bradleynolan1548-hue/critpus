package com.critlepus;

public final class State {
    public static int hits = 0;
    public static long fullAt = 0;
    public static long lepusEndsAt = 0;

    private State() {}

    public static void registerHit(int max) {
        if (hits >= max) hits = 0; // new cycle started during the short "10/10" display
        hits++;
        if (hits >= max) fullAt = System.currentTimeMillis();
    }

    public static void startLepus(int seconds) {
        long now = System.currentTimeMillis();
        if (now >= lepusEndsAt) lepusEndsAt = now + seconds * 1000L;
    }

    public static void tick(int max) {
        if (hits >= max && System.currentTimeMillis() - fullAt > 800) hits = 0;
    }

    public static void resetAll() {
        hits = 0;
        fullAt = 0;
        lepusEndsAt = 0;
    }
}
