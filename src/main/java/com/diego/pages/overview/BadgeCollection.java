package com.diego.pages.overview;

import java.util.List;

/** A named set of badges, created in the BadgeEditor or imported from JSON, that can be added to a game. */
record BadgeCollection(String name, List<Badge> badges) {

    long platinumCount() {
        return badges.stream().filter(b -> b.tier() == Tier.PLATINUM).count();
    }

    /** All collections together go to one game, which may have only one platinum badge. */
    static long platinumCount(List<BadgeCollection> collections) {
        return collections.stream().mapToLong(BadgeCollection::platinumCount).sum();
    }

    record Badge(String name, String description, Tier tier) {}
}
