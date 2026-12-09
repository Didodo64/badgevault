package com.diego.pages.overview;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;

import java.util.function.Consumer;

/** The opened game: its row with the achievements dropping down below it (Figma "GameDisplayOpened"). */
class GameDetail extends Div {

    static final int COLLAPSED_ROWS = 3;

    final GameDisplay header;
    private final Div list = new Div();
    private final NativeButton more = new NativeButton();
    private final Consumer<Game> onChange;
    private boolean expanded;

    /** @param onChange stores the game after an achievement was ticked or unticked */
    GameDetail(Game game, Consumer<Game> onChange) {
        this.onChange = onChange;
        addClassName("game-detail");

        header = new GameDisplay(game);
        list.addClassName("achievement-list");

        more.addClassName("achievement-more");
        more.add(new Image("images/vault/chevron-down.svg", ""));
        more.addClickListener(e -> {
            expanded = !expanded;
            render();
        });

        var body = new Div(list, more);
        body.addClassName("game-detail-body");
        add(header, body);
        render();
    }

    private void render() {
        var achievements = header.game.achievements();
        list.removeAll();
        if (achievements.isEmpty()) {
            // same height as three badges, so every opened game looks alike
            var warning = new Image("images/add/warning.svg", ""); // the text says it
            var empty = new Div(warning, new Span("No collection added yet!"),
                    new Span("Please add a new collection!"));
            empty.addClassName("achievement-empty");
            empty.getElement().setAttribute("role", "status");
            list.add(empty);
        }
        int shown = expanded ? achievements.size() : Math.min(COLLAPSED_ROWS, achievements.size());
        for (int i = 0; i < shown; i++) {
            list.add(row(achievements.get(i)));
        }
        more.setVisible(achievements.size() > COLLAPSED_ROWS);
        more.getElement().setAttribute("aria-label", expanded ? "Show fewer achievements" : "Show all achievements");
        more.getElement().setAttribute("aria-expanded", String.valueOf(expanded));
    }

    private Div row(Game.Achievement achievement) {
        var badge = new Image(achievement.tier.image(), achievement.tier.label + " badge");
        badge.addClassName("achievement-badge");

        var title = new Span(achievement.title);
        title.addClassName("achievement-title");
        var description = new Span(achievement.description);
        description.addClassName("achievement-description");
        var text = new Div(title, description);
        text.addClassName("achievement-text");

        var done = new Checkbox(achievement.unlocked);
        done.setAriaLabel(achievement.title + " unlocked");
        done.addValueChangeListener(e -> {
            achievement.unlocked = e.getValue();
            header.refresh();
            onChange.accept(header.game);
        });

        var row = new Div(badge, text, done);
        row.addClassName("achievement-row");
        return row;
    }
}
