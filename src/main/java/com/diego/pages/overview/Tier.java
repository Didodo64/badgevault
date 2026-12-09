package com.diego.pages.overview;

import java.util.List;

/** Badge tier (rarity) of an achievement. */
enum Tier {
    BRONZE("Bronze"), SILVER("Silver"), GOLD("Gold"), PLATINUM("Platinum");

    /** Tiers counted in a game row; platinum badges only count towards the percentage. */
    static final List<Tier> COUNTED = List.of(BRONZE, SILVER, GOLD);

    final String label;

    Tier(String label) {
        this.label = label;
    }

    String image() {
        return this == PLATINUM
                ? "images/vault/badge-star-0.svg"
                : "images/vault/badge-" + name().toLowerCase() + ".png";
    }

    /** Coloured dot used in the rarity chips. */
    String dot() {
        return "images/add/dot-" + name().toLowerCase() + ".svg";
    }
}
