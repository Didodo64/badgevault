package com.diego.pages.overview;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A game and its achievements, stored in the database. Progress and badge counts are derived from the achievements.
 */
@Entity
class Game {

    @Id
    @GeneratedValue
    @Nullable Long id;

    private String title;

    /** The game art as image URL (a data URL of the uploaded PNG), or {@code null} for the placeholder. */
    @Lob
    private @Nullable String art;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "game_id")
    @OrderColumn(name = "position")
    private List<Achievement> achievements = new ArrayList<>();

    protected Game() {
        // for JPA
        title = "";
    }

    Game(String title, @Nullable String art) {
        this.title = title;
        this.art = art;
    }

    Game(String title, @Nullable String art, List<Achievement> achievements) {
        this(title, art);
        this.achievements.addAll(achievements);
    }

    String title() {
        return title;
    }

    @Nullable String art() {
        return art;
    }

    List<Achievement> achievements() {
        return achievements;
    }

    @Entity
    static class Achievement {

        @Id
        @GeneratedValue
        @Nullable Long id;

        String title;
        @Column(length = 2000)
        String description;
        @Enumerated(EnumType.STRING)
        Tier tier;
        boolean unlocked;

        protected Achievement() {
            // for JPA
            title = "";
            description = "";
            tier = Tier.BRONZE;
        }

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
