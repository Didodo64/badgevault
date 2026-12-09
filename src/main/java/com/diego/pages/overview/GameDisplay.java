package com.diego.pages.overview;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;

/** One game row: art, title, bronze/silver/gold counts, progress bar and percentage (Figma "GameDisplay"). */
class GameDisplay extends Div {

    final Game game;
    private final Span percent = new Span();
    private final Div fill = new Div();
    private final Span[] counts = new Span[Tier.values().length];
    /** Small platinum badge next to the title once the game is completed (its platinum badge unlocked). */
    private final Image completed = new Image(Tier.PLATINUM.image(), "100 % completed");
    private final Div art;

    GameDisplay(Game game) {
        this.game = game;
        addClassName("game-display");

        art = art(game, "Game Art");
        art.addClassName("game-art");

        completed.addClassName("game-completed");
        completed.getElement().setAttribute("title", "100 % - platinum badge unlocked");
        var title = new Span(new Span(game.title()), completed);
        title.addClassName("game-title");

        var header = new Div(title);
        header.addClassName("game-header");
        for (var tier : Tier.COUNTED) {
            var count = new Span();
            count.addClassName("game-count");
            counts[tier.ordinal()] = count;
            header.add(new Image(tier.image(), tier.label + " badges"), count);
        }

        fill.addClassName("game-progress-fill");
        var bar = new Div(fill);
        bar.addClassName("game-progress");

        var middle = new Div(header, bar);
        middle.addClassName("game-main");

        percent.addClassName("game-percent");

        add(art, middle, percent);
        refresh();
    }

    /** The game art, or the placeholder text while the game has none. */
    static Div art(Game game, String placeholder) {
        var src = game.art();
        if (src == null) {
            return new Div(placeholder);
        }
        var art = new Div(new Image(src, ""));
        art.addClassName("has-art");
        return art;
    }

    /** Puts a trash button over the game art; it fades in on hover and deletes the game on click. */
    GameDisplay onDelete(Runnable action) {
        var trash = new NativeButton();
        trash.add(new Image("images/vault/trash.svg", ""));
        trash.addClassName("game-delete");
        trash.setAriaLabel("Delete " + game.title());
        trash.getElement().setAttribute("title", "Delete game");
        // the click and Enter/Space belong to the trash, not to the row (which would open or select the game)
        trash.getElement().addEventListener("click", e -> action.run()).stopPropagation();
        trash.getElement().addEventListener("keydown", e -> {
        }).setFilter("event.key === 'Enter' || event.key === ' '").stopPropagation();
        art.add(trash);
        art.addClassName("deletable");
        return this;
    }

    /** Makes the row focusable and activatable by click, Enter or Space. */
    GameDisplay onActivate(Runnable action) {
        getElement().setAttribute("tabindex", "0");
        getElement().setAttribute("role", "button");
        addClickListener(e -> action.run());
        Shortcuts.addShortcutListener(this, action::run, Key.ENTER).listenOn(this);
        Shortcuts.addShortcutListener(this, action::run, Key.SPACE).listenOn(this);
        return this;
    }

    void refresh() {
        int p = game.percent();
        percent.setText(p + "%");
        completed.setVisible(game.platinumUnlocked());
        fill.setWidth(p + "%");
        for (var tier : Tier.COUNTED) {
            counts[tier.ordinal()].setText(String.format("%02d", game.unlocked(tier)));
        }
        getElement().setAttribute("aria-label", game.title() + ", " + p + "% complete");
    }
}
