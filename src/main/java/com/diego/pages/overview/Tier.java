package com.diego.pages.overview;

/** Badge tier of an achievement. */
enum Tier {
    BRONZE("Bronze"), SILVER("Silver"), GOLD("Gold");

    final String label;

    Tier(String label) {
        this.label = label;
    }

    String image() {
        return "images/vault/badge-" + name().toLowerCase() + ".png";
    }
}
