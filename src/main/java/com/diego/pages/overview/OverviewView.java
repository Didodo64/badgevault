package com.diego.pages.overview;

import com.diego.pages.profile.ProfileView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Overview page (Figma "OverviewPage – überarbeitet"): the vault with a carousel of games. Clicking a game moves it
 * to the centre; clicking the centred game opens its achievements next to the vault.
 * <p>
 * «+» opens the add menu; its windows open as overlays over the dimmed overview
 * (Figma "Idee – CollectionPage entfällt", steps 1–7).
 */
@Route("")
@PageTitle("Overview")
@StyleSheet("overview.css")
@StyleSheet("add.css")
public class OverviewView extends Div {

    /** Rows shown above and below the centred game. */
    static final int VISIBLE_ROWS_PER_SIDE = 3;

    final List<Game> games;
    final Div carousel = new Div();
    final NativeButton addButton = new NativeButton();
    private final VaultScreen screen;
    @Nullable GameDetail detail;
    int selected;
    /** The open add menu or overlay window, with its backdrop. */
    @Nullable Div layer;

    public OverviewView(GameLibrary library) {
        games = library.games;
        selected = games.size() / 2;
        addClassName("overview");

        carousel.addClassName("vault-carousel");
        carousel.getElement().setAttribute("role", "list");
        carousel.getElement().setAttribute("aria-label", "Games");

        addButton.add(new Image("images/vault/plus-square.svg", ""));
        addButton.addClassName("vault-add");
        addButton.setAriaLabel("Add a Collection or a Game");
        Tooltip.forComponent(addButton).setText("Add a Collection or a Game");
        addButton.addClickListener(e -> toggleMenu());

        setSizeFull();
        screen = new VaultScreen(addButton, profile(), carousel);
        add(screen);
        Shortcuts.addShortcutListener(this, this::closeLayer, Key.ESCAPE);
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

    // ---------- Add flow (steps 1–7) ----------

    /** Steps 1–2: «+» opens the small menu; a click elsewhere closes it. */
    void toggleMenu() {
        if (layer != null && layer.getChildren().anyMatch(AddMenu.class::isInstance)) {
            closeLayer();
            return;
        }
        open(new AddMenu(this::openAddCollection, this::openAddGame), false);
    }

    /** Step 3. */
    void openAddCollection() {
        openAddCollection("");
    }

    private void openAddCollection(String name) {
        open(new AddCollectionWindow(name, this::openBadgeEditor, this::openImport), true);
    }

    /** Step 4. */
    void openAddGame() {
        open(new AddGameWindow(game -> {
            games.add(game);
            closeLayer();
            selected = games.size() - 1;
            renderCarousel();
        }), true);
    }

    /** Step 5: X and «Cancel» return to step 3 with the name kept. */
    private void openBadgeEditor(String collectionName) {
        open(new BadgeEditorWindow(collectionName, () -> openAddCollection(collectionName),
                collection -> openAddToGame(List.of(collection))), true);
    }

    /** Step 6: «Cancel» returns to step 3. */
    private void openImport() {
        open(new ImportWindow(this::openAddCollection, this::openAddToGame), true);
    }

    /** Step 7: the collections become locked achievements of the chosen game. */
    private void openAddToGame(List<BadgeCollection> collections) {
        var current = games.isEmpty() ? null : games.get(Math.min(selected, games.size() - 1));
        open(new AddToGameWindow(collections, games, current, this::closeLayer, game -> {
            collections.forEach(game::add);
            closeLayer();
            selected = games.indexOf(game);
            renderCarousel();
            if (detail != null) {
                showDetail();
            }
            Notification.show(collections.size() == 1
                    ? "«" + collections.getFirst().name() + "» added to " + game.title()
                    : collections.size() + " collections added to " + game.title());
        }), true);
    }

    /** Shows the menu or a window on the vault; windows get the dimmed backdrop, the menu an invisible one. */
    private void open(Component content, boolean dimmed) {
        closeLayer();
        var backdrop = new Div();
        backdrop.addClassName(dimmed ? "vault-dim" : "vault-backdrop");
        backdrop.addClickListener(e -> closeLayer());
        layer = new Div(backdrop, content);
        layer.addClassName("vault-layer");
        screen.canvas.add(layer);
        addButton.getElement().setAttribute("aria-expanded", String.valueOf(content instanceof AddMenu));
    }

    void closeLayer() {
        if (layer != null) {
            layer.removeFromParent();
            layer = null;
            addButton.getElement().setAttribute("aria-expanded", "false");
        }
    }

    // ---------- Carousel and opened game ----------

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

    void renderCarousel() {
        carousel.removeAll();
        // the glowing «+» shows where to start while the vault is empty
        addButton.setClassName("hint", games.isEmpty());
        if (games.isEmpty()) {
            return;
        }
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

    // shortcut: these screens don't exist yet
    private static NativeButton comingSoon(NativeButton button, String feature) {
        button.addClickListener(e -> Notification.show(feature + " is not available yet"));
        return button;
    }
}
