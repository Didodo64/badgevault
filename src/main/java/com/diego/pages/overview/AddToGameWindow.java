package com.diego.pages.overview;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Step 7: «Add to Game» overlay: pick the game that receives the new collection(s). */
class AddToGameWindow extends Div {

    final NativeButton dropdown = new NativeButton();
    final Div list = new Div();
    final NativeButton add = VaultUi.pill("Add to Game", "", "window-primary");
    final NativeButton cancel = VaultUi.pill("Cancel", "", "window-secondary");
    private final List<Game> games;
    private final List<BadgeCollection> collections;
    @Nullable Game selected;

    AddToGameWindow(List<BadgeCollection> collections, List<Game> games, @Nullable Game preselected,
                    Runnable onCancel, Consumer<Game> onAdd) {
        this.games = games;
        this.collections = collections;
        addClassNames("vault-window", "add-to-game");
        getElement().setAttribute("role", "dialog");
        getElement().setAttribute("aria-label", "Add to Game");

        var names = collections.stream().map(BadgeCollection::name).collect(Collectors.joining(", "));
        var collectionName = VaultUi.text(collections.size() == 1 ? names : collections.size() + " collections",
                "collection-name");
        collectionName.getElement().setAttribute("title", names);
        var collectionRow = new Div(new Span("Collection:"), collectionName);
        collectionRow.addClassName("collection-row");

        dropdown.addClassName("game-dropdown");
        dropdown.getElement().setAttribute("aria-haspopup", "listbox");
        dropdown.addClickListener(e -> {
            list.setVisible(!list.isVisible());
            dropdown.getElement().setAttribute("aria-expanded", String.valueOf(list.isVisible()));
        });
        list.addClassName("game-list");
        list.getElement().setAttribute("role", "listbox");
        var gameField = new Div(new Span("Game:"), dropdown, list);
        gameField.addClassName("window-field");

        cancel.addClickListener(e -> onCancel.run());
        add.addClickListener(e -> {
            if (selected != null) {
                onAdd.accept(selected);
            }
        });
        var actions = new Div(cancel, add);
        actions.addClassName("window-actions");

        var hint = collections.size() == 1
                ? "The collection will be added to the selected game."
                : "The collections will be added to the selected game.";
        add(VaultUi.text("Add to Game", "window-title"), collectionRow, gameField,
                VaultUi.text(hint, "window-hint"), actions);
        // a game that would get a second platinum badge can't be chosen
        select(preselected != null && preselected.accepts(collections) ? preselected
                : games.stream().filter(g -> g.accepts(collections)).findFirst().orElse(null));
    }

    void select(@Nullable Game game) {
        selected = game;
        dropdown.removeAll();
        if (game == null) {
            dropdown.add(VaultUi.text(games.isEmpty() ? "No games yet" : "No game can take this collection",
                    "game-option-title"));
        } else {
            dropdown.add(art(game), VaultUi.text(game.title(), "game-option-title"));
        }
        dropdown.add(VaultUi.withClass(VaultUi.icon("images/add/chevron-up.svg"), "game-dropdown-chevron"));
        dropdown.getElement().setAttribute("aria-expanded", String.valueOf(list.isVisible()));

        list.removeAll();
        if (games.isEmpty()) {
            list.add(VaultUi.text("Add a game first: «+» → «Add Game».", "game-list-empty"));
        }
        for (var g : games) {
            var option = new NativeButton();
            option.addClassName("game-option");
            option.getElement().setAttribute("role", "option");
            option.getElement().setAttribute("aria-selected", String.valueOf(g == game));
            option.add(art(g), VaultUi.text(g.title(), "game-option-title"));
            if (g == game) {
                option.addClassName("selected");
                option.add(VaultUi.withClass(VaultUi.icon("images/add/check.svg"), "game-option-check"));
            }
            if (!g.accepts(collections)) {
                option.setEnabled(false);
                option.add(VaultUi.text("Has a platinum badge", "game-option-note"));
            }
            option.addClickListener(e -> select(g));
            list.add(option);
        }
        add.setEnabled(game != null);
    }

    private static Div art(Game game) {
        return VaultUi.withClass(GameDisplay.art(game, "Art"), "game-option-art");
    }
}
