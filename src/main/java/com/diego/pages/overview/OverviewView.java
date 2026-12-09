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

import java.util.ArrayList;
import java.util.List;

/**
 * Overview page (Figma "OverviewPage – überarbeitet"): the vault with a carousel of games. Clicking a game moves it
 * to the centre; clicking the centred game drops its achievements down below it.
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
    /** Distance between two rows (row height + gap), used for the slide animation. */
    static final int ROW_STEP = 58;
    /** Matches the closing animation of the achievements in overview.css. */
    static final int DETAIL_CLOSE_MS = 200;

    final List<Game> games;
    private final GameLibrary library;
    final Div carousel = new Div();
    final NativeButton addButton = new NativeButton();
    private final VaultScreen screen;
    /** The opened game, shown in place of the centred row while {@link #detailOpen}. */
    @Nullable GameDetail detail;
    boolean detailOpen;
    int selected;
    /** Rows the carousel moved since the last render; the new rows slide in from there. */
    private int slide;
    /** The open add menu or overlay window, with its backdrop. */
    @Nullable Div layer;

    public OverviewView(GameLibrary library) {
        this.library = library;
        games = library.load();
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
        Shortcuts.addShortcutListener(this, this::escape, Key.ESCAPE);
        // a click anywhere outside the opened game folds its achievements up again
        getElement().addEventListener("click", e -> closeDetail())
                .setFilter("!event.target.closest('.game-detail, .game-display, .vault-layer')");
        // the mouse wheel pages through the games, except over a window or over achievements that scroll themselves
        screen.getElement().addEventListener("wheel", e -> scroll(e.getEventData().get("event.deltaY").asDouble()))
                .addEventData("event.deltaY")
                .setFilter("!event.target.closest('.vault-layer') && !(b => b && b.scrollHeight > b.clientHeight)"
                        + "(event.target.closest('.game-detail-body'))")
                .throttle(250);
        renderCarousel();
    }

    void select(int index) {
        if (index == selected) {
            toggleDetail();
            return;
        }
        slide = index - selected;
        selected = index;
        renderCarousel();
    }

    /** Esc closes the open window, otherwise the opened game. */
    private void escape() {
        if (layer != null) {
            closeLayer();
        } else {
            closeDetail();
        }
    }

    void closeDetail() {
        if (detailOpen) {
            toggleDetail();
        }
    }

    /** Removes the game and its badges for good; the neighbour moves into the middle. */
    void delete(Game game) {
        int index = games.indexOf(game);
        if (index < 0) {
            return;
        }
        if (index == selected) {
            detailOpen = false; // the opened game is gone
        }
        games.remove(index);
        library.delete(game);
        if (index < selected || selected >= games.size()) {
            selected = Math.max(0, selected - 1);
        }
        renderCarousel();
        Notification.show("«" + game.title() + "» deleted");
    }

    /** Wheel down shows the next game, wheel up the previous one. */
    void scroll(double deltaY) {
        int next = selected + (int) Math.signum(deltaY);
        if (layer == null && deltaY != 0 && next >= 0 && next < games.size()) {
            select(next);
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
        openAddCollection("", new ArrayList<>());
    }

    /** The collection being built keeps its name and badges while the user switches between steps 3, 5 and 6. */
    private void openAddCollection(String name, List<BadgeCollection.Badge> badges) {
        open(new AddCollectionWindow(name, badges, n -> openBadgeEditor(n, badges), n -> openImport(n, badges),
                collection -> openAddToGame(List.of(collection))), true);
    }

    /** Step 4. */
    void openAddGame() {
        open(new AddGameWindow(game -> {
            games.add(game);
            library.save(game);
            closeLayer();
            selected = games.size() - 1;
            renderCarousel();
        }), true);
    }

    /** Step 5: «Save Badge» adds the badge and returns to step 3; X and «Cancel» return without it. */
    private void openBadgeEditor(String name, List<BadgeCollection.Badge> badges) {
        open(new BadgeEditorWindow(badges.stream().noneMatch(b -> b.tier() == Tier.PLATINUM),
                () -> openAddCollection(name, badges), badge -> {
            badges.add(badge);
            openAddCollection(name, badges);
        }), true);
    }

    /** Step 6: «Cancel» returns to step 3. */
    private void openImport(String name, List<BadgeCollection.Badge> badges) {
        open(new ImportWindow(() -> openAddCollection(name, badges), this::openAddToGame), true);
    }

    /** Step 7: the collections become locked achievements of the chosen game. */
    private void openAddToGame(List<BadgeCollection> collections) {
        var current = games.isEmpty() ? null : games.get(Math.min(selected, games.size() - 1));
        open(new AddToGameWindow(collections, games, current, this::closeLayer, game -> {
            collections.forEach(game::add);
            library.save(game);
            closeLayer();
            selected = games.indexOf(game);
            renderCarousel();
            Notification.show(collections.size() == 1
                    ? "«" + collections.getFirst().name() + "» added to " + game.title()
                    : collections.size() + " collections added to " + game.title());
        }), true);
    }

    /** Shows the menu or a window on the vault; windows get the dimmed backdrop, the menu an invisible one. */
    private void open(Component content, boolean dimmed) {
        if (dimmed && layer != null && layer.getChildren().anyMatch(c -> c.hasClassName("vault-dim"))) {
            // next step of the same flow: keep the dim (so it doesn't fade in again), swap only the window
            layer.getChildren().filter(c -> !c.hasClassName("vault-dim")).toList().forEach(layer::remove);
            layer.add(content);
            return;
        }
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
        detailOpen = !detailOpen;
        if (detailOpen || detail == null) {
            renderCarousel();
            return;
        }
        // let the achievements fold up before the row replaces them
        var closing = detail;
        detail = null;
        closing.addClassName("closing"); // the carousel keeps «detail-open» until the fold is done
        closing.getElement().executeJs("return new Promise(done => setTimeout(done, $0))", DETAIL_CLOSE_MS)
                .then(ignored -> {
                    if (!detailOpen) {
                        renderCarousel();
                    }
                });
    }

    void renderCarousel() {
        carousel.removeAll();
        detail = null;
        // the glowing «+» shows where to start while the vault is empty
        addButton.setClassName("hint", games.isEmpty());
        if (games.isEmpty()) {
            return;
        }
        carousel.setClassName("detail-open", detailOpen);
        carousel.getStyle().set("--slide", slide * ROW_STEP + "px");
        carousel.getElement().setAttribute("data-slide", slide != 0);
        slide = 0;
        for (int offset = -VISIBLE_ROWS_PER_SIDE; offset <= VISIBLE_ROWS_PER_SIDE; offset++) {
            int index = selected + offset;
            Component slot;
            if (index < 0 || index >= games.size()) {
                slot = new Div(); // keeps the selected game centred at the ends of the list
                slot.addClassName("game-slot-empty");
            } else {
                if (offset == 0 && detailOpen) {
                    // the achievements drop down under the selected game
                    detail = new GameDetail(games.get(index), library::save);
                    detail.header.onActivate(() -> select(index)).onDelete(() -> delete(games.get(index)));
                    detail.header.getElement().setAttribute("aria-expanded", "true");
                    slot = detail;
                } else {
                    var game = games.get(index);
                    var row = new GameDisplay(game).onActivate(() -> select(index)).onDelete(() -> delete(game));
                    if (offset == 0) {
                        row.getElement().setAttribute("aria-expanded", "false");
                    }
                    slot = row;
                }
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
