package com.diego.pages.overview;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reads badge collections from an imported JSON file. Accepted shapes:
 * <pre>
 * { "collections": [ { "name": "...", "badges": [ { "name": "...", "description": "...", "rarity": "gold" } ] } ] }
 * [ { "name": "...", "badges": [...] } ]
 * { "name": "...", "badges": [...] }
 * </pre>
 * {@code rarity} is one of bronze, silver, gold, platinum and defaults to bronze; {@code description} is optional.
 */
final class CollectionImport {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private CollectionImport() {
    }

    /** @throws IllegalArgumentException with a message for the user when the file isn't a valid collection file */
    static List<BadgeCollection> parse(byte[] json) {
        JsonNode root;
        try {
            root = JSON.readTree(json);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("Not a valid JSON file");
        }
        JsonNode list = root.isArray() ? root : root.has("collections") ? root.get("collections") : null;
        var collections = new ArrayList<BadgeCollection>();
        if (list == null && root.isObject()) {
            collections.add(collection(root));
        } else if (list != null && list.isArray()) {
            for (var node : list) {
                collections.add(collection(node));
            }
        }
        if (collections.isEmpty()) {
            throw new IllegalArgumentException("No collections found");
        }
        if (BadgeCollection.platinumCount(collections) > 1) {
            throw new IllegalArgumentException("Only one platinum badge is allowed per game");
        }
        return collections;
    }

    private static BadgeCollection collection(JsonNode node) {
        var name = text(node, "name");
        if (name.isEmpty()) {
            throw new IllegalArgumentException("A collection has no name");
        }
        var badges = new ArrayList<BadgeCollection.Badge>();
        for (var badge : node.path("badges")) {
            var badgeName = text(badge, "name");
            if (badgeName.isEmpty()) {
                throw new IllegalArgumentException("A badge in «" + name + "» has no name");
            }
            badges.add(new BadgeCollection.Badge(badgeName, text(badge, "description"), tier(badge, name)));
        }
        if (badges.isEmpty()) {
            throw new IllegalArgumentException("«" + name + "» has no badges");
        }
        return new BadgeCollection(name, badges);
    }

    private static Tier tier(JsonNode badge, String collection) {
        var rarity = text(badge, "rarity");
        if (rarity.isEmpty()) {
            return Tier.BRONZE;
        }
        try {
            return Tier.valueOf(rarity.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown rarity «" + rarity + "» in «" + collection + "»");
        }
    }

    private static String text(JsonNode node, String field) {
        var value = node.path(field);
        return value.isString() ? value.asString().strip() : "";
    }
}
