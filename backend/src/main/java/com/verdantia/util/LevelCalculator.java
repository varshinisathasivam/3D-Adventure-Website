package com.verdantia.util;

public final class LevelCalculator {
    public static final int[] LEVEL_THRESHOLDS = {0, 150, 350, 600, 900, 1250, 1650, 2100};

    private LevelCalculator() {}

    public static int calculateLevel(int xp) {
        int level = 1;
        for (int i = 0; i < LEVEL_THRESHOLDS.length; i++) {
            if (xp >= LEVEL_THRESHOLDS[i]) {
                level = i + 1;
            } else {
                break;
            }
        }
        return level;
    }

    public static int progressPercent(int xp) {
        int level = calculateLevel(xp);
        int floor = LEVEL_THRESHOLDS[level - 1];
        int ceil = level < LEVEL_THRESHOLDS.length ? LEVEL_THRESHOLDS[level] : floor + 500;
        int span = Math.max(1, ceil - floor);
        return Math.min(100, Math.round(((float) (xp - floor) / span) * 100f));
    }
}
