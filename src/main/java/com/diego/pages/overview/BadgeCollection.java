package com.diego.pages.overview;

import java.util.List;

/** A named set of badges, created in the BadgeEditor or imported from JSON, that can be added to a game. */
record BadgeCollection(String name, List<Badge> badges) {

    record Badge(String name, String description, Tier tier) {}
}
