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

    /** A game has at most one platinum badge: the one for 100 %. */
    boolean hasPlatinum() {
        return achievements.stream().anyMatch(a -> a.tier == Tier.PLATINUM);
    }

    /** The platinum badge is unlocked: shown as 100 % mark next to the title. */
    boolean platinumUnlocked() {
        return achievements.stream().anyMatch(a -> a.tier == Tier.PLATINUM && a.unlocked);
    }

    /** Whether the collections can be added without giving this game a second platinum badge. */
    boolean accepts(List<BadgeCollection> collections) {
        return (hasPlatinum() ? 1 : 0) + BadgeCollection.platinumCount(collections) <= 1;
    }

    /** Adds every badge of the collection as a locked achievement. */
    void add(BadgeCollection collection) {
        if (!accepts(List.of(collection))) {
            throw new IllegalStateException(title + " already has a platinum badge");
        }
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
