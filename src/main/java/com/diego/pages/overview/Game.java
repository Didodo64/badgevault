package com.diego.pages.overview;

import java.util.ArrayList;
import java.util.List;

/** A game and its achievements. Progress and badge counts are derived from the achievements. */
record Game(String title, List<Achievement> achievements) {

    static final class Achievement {
        final String title;
        final String description;
        final Tier tier;
        boolean unlocked;

        Achievement(String title, String description, Tier tier, boolean unlocked) {
            this.title = title;
            this.description = description;
            this.tier = tier;
            this.unlocked = unlocked;
        }
    }

    int percent() {
        if (achievements.isEmpty()) {
            return 0;
        }
        long unlocked = achievements.stream().filter(a -> a.unlocked).count();
        return Math.round(100f * unlocked / achievements.size());
    }

    long unlocked(Tier tier) {
        return achievements.stream().filter(a -> a.unlocked && a.tier == tier).count();
    }

    // shortcut: hard-coded sample data until games come from a real backend
    static List<Game> samples() {
        return List.of(
                sample("Starfall", 17, 6, 4, 18),
                sample("Iron Harbor", 24, 12, 8, 8),
                sample("Moss & Mire", 16, 10, 9, 0),
                sample("Neon Drift", 13, 6, 2, 2),
                sample("Quiet Peaks", 19, 6, 0, 35),
                sample("Rune Keeper", 19, 12, 7, 43),
                sample("Tidebound", 14, 14, 1, 33));
    }

    private static Game sample(String title, int bronze, int silver, int gold, int locked) {
        var list = new ArrayList<Achievement>();
        int n = 1;
        for (var tier : Tier.values()) {
            int count = switch (tier) {
                case BRONZE -> bronze;
                case SILVER -> silver;
                case GOLD -> gold;
            };
            for (int i = 0; i < count; i++, n++) {
                list.add(new Achievement("Achievement " + n, tier.label + " achievement", tier, true));
            }
        }
        for (int i = 0; i < locked; i++, n++) {
            list.add(new Achievement("Achievement " + n, "Not unlocked yet", Tier.GOLD, false));
        }
        return new Game(title, list);
    }
}
