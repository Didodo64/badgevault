package com.diego.pages.overview;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.diego.pages.profile.ProfileView;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Overview page (Figma "OverviewPage"): the vault with a carousel of games. Clicking a game moves it
 * to the centre; clicking the centred game opens its achievements next to the vault.
 */
@Route("")
@PageTitle("Overview")
@StyleSheet("overview.css")
public class OverviewView extends Div {

    /** Rows shown above and below the centred game. */
    static final int VISIBLE_ROWS_PER_SIDE = 3;

    final List<Game> games = Game.samples();
    final Div carousel = new Div();
    @Nullable GameDetail detail;
    int selected = games.size() / 2;

    public OverviewView() {
        addClassName("overview");

        carousel.addClassName("vault-carousel");
        carousel.getElement().setAttribute("role", "list");
        carousel.getElement().setAttribute("aria-label", "Games");

        setSizeFull();
        add(new VaultScreen(
                comingSoon(iconButton("vault-add", "images/vault/plus-square.svg", "Add game"), "Adding games"),
                profile(),
                carousel));
        renderCarousel();
    }

    void select(int index) {
        if (index == selected) {
            toggleDetail();
            return;
        }
        selected = index;
        renderCarousel();
        if (detail != null) {
            showDetail();
        }
    }

    private void toggleDetail() {
        if (detail != null) {
            remove(detail);
            detail = null;
        } else {
            showDetail();
        }
        renderCarousel();
    }

    private void showDetail() {
        if (detail != null) {
            remove(detail);
        }
        detail = new GameDetail(games.get(selected), this::renderCarousel);
        add(detail);
    }

    private void renderCarousel() {
        carousel.removeAll();
        for (int offset = -VISIBLE_ROWS_PER_SIDE; offset <= VISIBLE_ROWS_PER_SIDE; offset++) {
            int index = selected + offset;
            Component slot;
            if (index < 0 || index >= games.size()) {
                slot = new Div(); // keeps the selected game centred at the ends of the list
                slot.addClassName("game-slot-empty");
            } else {
                var row = new GameDisplay(games.get(index)).onActivate(() -> select(index));
                if (offset == 0) {
                    row.getElement().setAttribute("aria-expanded", String.valueOf(detail != null));
                }
                slot = row;
            }
            slot.getElement().setAttribute("data-depth", String.valueOf(Math.abs(offset)));
            carousel.add(slot);
        }
    }

    private static Div profile() {
        var avatar = new RouterLink(ProfileView.class);
        avatar.add(new Image("images/vault/profile.png", "Open profile"));
        avatar.addClassName("profile-avatar");

        var name = new Span("Diego");
        name.addClassName("profile-name");

        var edit = comingSoon(labelButton("Edit Profile", "icon-edit"), "Edit Profile");
        var log = comingSoon(labelButton("Badge Log", "icon-log"), "Badge Log");

        var profile = new Div(avatar, name, edit, log);
        profile.addClassName("vault-profile");
        return profile;
    }

    private static NativeButton labelButton(String text, String iconClass) {
        var icon = new Span();
        icon.addClassNames("vault-button-icon", iconClass);
        var button = new NativeButton();
        button.add(icon, new Span(text));
        button.addClassName("vault-button");
        return button;
    }

    private static NativeButton iconButton(String className, String src, String label) {
        var button = new NativeButton();
        button.add(new Image(src, ""));
        button.addClassName(className);
        button.getElement().setAttribute("aria-label", label);
        return button;
    }

    // shortcut: these screens don't exist yet
    private static NativeButton comingSoon(NativeButton button, String feature) {
        button.addClickListener(e -> Notification.show(feature + " is not available yet"));
        return button;
    }
}
