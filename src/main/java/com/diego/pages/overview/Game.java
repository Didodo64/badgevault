package com.diego.pages.overview;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A game and its achievements. Progress and badge counts are derived from the achievements.
 *
 * @param art the game art as image URL (a data URL of the uploaded PNG), or {@code null} for the placeholder
 */
record Game(String title, @Nullable String art, List<Achievement> achievements) {

    Game(String title, @Nullable String art) {
        this(title, art, new ArrayList<>());
    }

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

    /** Adds every badge of the collection as a locked achievement. */
    void add(BadgeCollection collection) {
        for (var badge : collection.badges()) {
            achievements.add(new Achievement(badge.name(), badge.description(), badge.tier(), false));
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
}
