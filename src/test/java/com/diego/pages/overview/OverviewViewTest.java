package com.diego.pages.overview;

import com.diego.pages.profile.ProfileView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.router.RouterLink;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// an in-memory database, so the tests never touch the stored games
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = "spring.datasource.url=jdbc:h2:mem:badgevault-test")
class OverviewViewTest extends SpringBrowserlessTest {

    @Autowired
    GameRepository repository;
    @Autowired
    GameLibrary library;

    @BeforeEach
    void startWithAnEmptyVault() {
        repository.deleteAll();
        // the test setup already opened the overview; leave it so navigate() builds a new one from the database
        navigate(ProfileView.class);
    }

    @Test
    void games_and_their_achievements_are_stored_and_loaded_again() {
        var game = new Game("Hollow Knight", "data:image/png;base64,AQID");
        game.add(new BadgeCollection("Bosses", List.of(
                new BadgeCollection.Badge("Hornet", "Defeat Hornet", Tier.GOLD),
                new BadgeCollection.Badge("Radiance", "", Tier.PLATINUM))));
        library.save(game);
        game.achievements().getFirst().unlocked = true;
        library.save(game);

        var loaded = library.load();

        assertThat(loaded).singleElement().satisfies(g -> {
            assertThat(g.title()).isEqualTo("Hollow Knight");
            assertThat(g.art()).isEqualTo("data:image/png;base64,AQID");
            assertThat(g.achievements()).extracting(a -> a.title).containsExactly("Hornet", "Radiance");
            assertThat(g.achievements()).extracting(a -> a.unlocked).containsExactly(true, false);
            assertThat(g.achievements().get(1).tier).isEqualTo(Tier.PLATINUM);
        });
    }

    @Test
    void the_overview_shows_the_stored_games() {
        library.save(new Game("Celeste", null));

        var view = navigate(OverviewView.class);

        assertThat(view.games).extracting(Game::title).containsExactly("Celeste");
    }

    @Test
    void the_vault_starts_empty_with_a_glowing_plus_button() {
        var view = navigate(OverviewView.class);

        assertThat(view.games).isEmpty();
        assertThat(view.carousel.getChildren()).isEmpty();
        assertThat(view.addButton.hasClassName("hint")).isTrue();
    }

    @Test
    void add_game_needs_a_name_and_puts_the_new_game_in_the_centre() {
        var view = navigate(OverviewView.class);

        click(view.addButton);
        click(layer(view, AddMenu.class).addGame);
        var window = layer(view, AddGameWindow.class);

        click(window.submit);
        assertThat(view.games).isEmpty();
        assertThat(window.name.hasClassName("invalid")).isTrue();

        window.showArt("art.png", new byte[] {1, 2, 3});
        window.name.setValue("Hollow Knight");
        click(window.submit);

        assertThat(view.layer).isNull();
        assertThat(view.games).singleElement().satisfies(game -> {
            assertThat(game.title()).isEqualTo("Hollow Knight");
            assertThat(game.art()).isEqualTo("data:image/png;base64,AQID");
        });
        assertThat(view.addButton.hasClassName("hint")).isFalse();
        var centre = view.carousel.getChildren().toList().get(OverviewView.VISIBLE_ROWS_PER_SIDE);
        assertThat(((GameDisplay) centre).game).isSameAs(view.games.getFirst());
    }

    @Test
    void a_collection_with_several_badges_from_the_editor_is_added_to_the_chosen_game() {
        var view = navigate(OverviewView.class);
        addGames(view, "First", "Second");

        click(view.addButton);
        click(layer(view, AddMenu.class).addCollection);
        var collection = layer(view, AddCollectionWindow.class);
        collection.name.setValue("Bosses");
        click(collection.addBadge);

        var editor = layer(view, BadgeEditorWindow.class);
        editor.name.setValue("Hornet");
        editor.description.setValue("Defeat Hornet");
        editor.select(Tier.PLATINUM);
        click(editor.save);

        collection = layer(view, AddCollectionWindow.class);
        assertThat(collection.name.getValue()).isEqualTo("Bosses");
        click(collection.addBadge);
        editor = layer(view, BadgeEditorWindow.class);
        editor.name.setValue("Mantis Lords");
        click(editor.save);
        click(layer(view, AddCollectionWindow.class).done);

        var addToGame = layer(view, AddToGameWindow.class);
        addToGame.select(view.games.getFirst());
        click(addToGame.add);

        assertThat(view.layer).isNull();
        assertThat(view.selected).isZero();
        var achievement = view.games.getFirst().achievements().getFirst();
        assertThat(achievement.title).isEqualTo("Hornet");
        assertThat(achievement.description).isEqualTo("Defeat Hornet");
        assertThat(achievement.tier).isEqualTo(Tier.PLATINUM);
        assertThat(achievement.unlocked).isFalse();
        assertThat(view.games.getFirst().achievements()).extracting(a -> a.title).containsExactly("Hornet", "Mantis Lords");
        assertThat(view.games.get(1).achievements()).isEmpty();
    }

    @Test
    void cancelling_the_badge_editor_keeps_the_name_and_the_badges_so_far() {
        var view = navigate(OverviewView.class);

        click(view.addButton);
        click(layer(view, AddMenu.class).addCollection);
        layer(view, AddCollectionWindow.class).name.setValue("Bosses");
        click(layer(view, AddCollectionWindow.class).addBadge);
        var editor = layer(view, BadgeEditorWindow.class);
        editor.name.setValue("Hornet");
        click(editor.save);
        click(layer(view, AddCollectionWindow.class).addBadge);
        click(layer(view, BadgeEditorWindow.class).cancel);

        var collection = layer(view, AddCollectionWindow.class);
        assertThat(collection.name.getValue()).isEqualTo("Bosses");
        click(collection.done);
        assertThat(layer(view, AddToGameWindow.class)).isNotNull();

    }

    @Test
    void imported_collections_are_added_to_the_chosen_game() {
        var view = navigate(OverviewView.class);
        addGames(view, "Celeste");

        click(view.addButton);
        click(layer(view, AddMenu.class).addCollection);
        click(layer(view, AddCollectionWindow.class).importButton);
        var importWindow = layer(view, ImportWindow.class);
        assertThat(importWindow.importButton.isEnabled()).isFalse();

        importWindow.attach("broken.json", bytes("{ nope"));
        assertThat(importWindow.importButton.isEnabled()).isFalse();

        importWindow.attach("celeste.json", bytes("""
                {"collections": [
                  {"name": "Chapters", "badges": [{"name": "Summit", "rarity": "gold"}]},
                  {"name": "Secrets", "badges": [{"name": "Moon Berry", "description": "Find it", "rarity": "Platinum"}]}
                ]}"""));
        click(importWindow.importButton);
        click(layer(view, AddToGameWindow.class).add);

        assertThat(view.games.getFirst().achievements()).extracting(a -> a.title).containsExactly("Summit", "Moon Berry");
    }

    @Test
    void escape_closes_the_open_window() {
        var view = navigate(OverviewView.class);
        click(view.addButton);
        click(layer(view, AddMenu.class).addGame);

        view.closeLayer();

        assertThat(view.layer).isNull();
    }

    @Test
    void selecting_a_side_row_centres_it_and_selecting_the_centre_opens_its_achievements() {
        var view = navigate(OverviewView.class);
        addGames(view, "A", "B", "C");
        int other = 1;

        view.select(other);
        assertThat(view.selected).isEqualTo(other);
        assertThat(view.detail).isNull();

        view.select(other);
        assertThat(view.detail).isNotNull();
        assertThat(view.detail.header.game).isSameAs(view.games.get(other));
        // the achievements drop down in place of the centred row
        assertThat(view.carousel.getChildren().toList().get(OverviewView.VISIBLE_ROWS_PER_SIDE)).isSameAs(view.detail);

        view.select(other);
        assertThat(view.detail).isNull();
    }

    @Test
    void carousel_always_has_seven_slots_with_the_selected_game_in_the_middle() {
        var view = navigate(OverviewView.class);
        addGames(view, "A", "B");

        view.select(1);

        var slots = view.carousel.getChildren().toList();
        assertThat(slots).hasSize(2 * OverviewView.VISIBLE_ROWS_PER_SIDE + 1);
        assertThat(((GameDisplay) slots.get(OverviewView.VISIBLE_ROWS_PER_SIDE)).game).isSameAs(view.games.get(1));
    }

    @Test
    void the_mouse_wheel_pages_through_the_games_but_not_past_the_ends_or_behind_a_window() {
        var view = navigate(OverviewView.class);
        addGames(view, "A", "B");

        view.scroll(120);
        assertThat(view.selected).isEqualTo(1);
        view.scroll(120);
        assertThat(view.selected).isEqualTo(1);
        view.scroll(-40);
        assertThat(view.selected).isZero();

        click(view.addButton);
        view.scroll(120);
        assertThat(view.selected).isZero();
    }

    @Test
    void closing_the_opened_game_from_outside_folds_it_up() {
        var view = navigate(OverviewView.class);
        addGames(view, "A", "B");
        view.select(view.selected);
        assertThat(view.detailOpen).isTrue();

        assertThat(view.detail.getElement().getTextRecursively()).contains("No collection added yet!");

        view.closeDetail();

        assertThat(view.detailOpen).isFalse();
        assertThat(view.detail).isNull();
    }

    @Test
    void a_game_gets_only_one_platinum_badge() {
        var platinum = new BadgeCollection("Top", List.of(new BadgeCollection.Badge("All done", "", Tier.PLATINUM)));
        var gold = new BadgeCollection("Bosses", List.of(new BadgeCollection.Badge("Hornet", "", Tier.GOLD)));
        var game = new Game("A", null);

        assertThat(game.accepts(List.of(platinum, platinum))).isFalse();
        game.add(platinum);
        assertThat(game.accepts(List.of(gold))).isTrue();
        assertThat(game.accepts(List.of(platinum))).isFalse();
        assertThatThrownBy(() -> game.add(platinum)).isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() -> CollectionImport.parse(bytes("""
                {"name": "Top", "badges": [{"name": "A", "rarity": "platinum"}, {"name": "B", "rarity": "platinum"}]}""")))
                .hasMessage("Only one platinum badge is allowed per game");
    }

    @Test
    void the_editor_and_add_to_game_keep_out_a_second_platinum_badge() {
        var view = navigate(OverviewView.class);
        addGames(view, "Taken", "Free");
        view.games.getFirst().add(new BadgeCollection("Top", List.of(new BadgeCollection.Badge("Done", "", Tier.PLATINUM))));

        click(view.addButton);
        click(layer(view, AddMenu.class).addCollection);
        layer(view, AddCollectionWindow.class).name.setValue("Extra");
        click(layer(view, AddCollectionWindow.class).addBadge);
        var editor = layer(view, BadgeEditorWindow.class);
        editor.name.setValue("Perfect");
        editor.select(Tier.PLATINUM);
        click(editor.save);

        click(layer(view, AddCollectionWindow.class).addBadge);
        assertThat(layer(view, BadgeEditorWindow.class).getChildren()
                .flatMap(c -> c.getChildren()).flatMap(c -> c.getChildren())
                .filter(c -> c.hasClassName("rarity-chip") && !c.getElement().isEnabled())).hasSize(1);
        click(layer(view, BadgeEditorWindow.class).cancel);
        click(layer(view, AddCollectionWindow.class).done);

        assertThat(layer(view, AddToGameWindow.class).selected).isSameAs(view.games.get(1));
    }

    @Test
    void an_unlocked_platinum_badge_shows_the_completed_mark_next_to_the_title() {
        var game = new Game("A", null);
        game.add(new BadgeCollection("Top", List.of(new BadgeCollection.Badge("Done", "", Tier.PLATINUM))));
        var display = new GameDisplay(game);
        var mark = display.getChildren().flatMap(c -> c.getChildren()).flatMap(c -> c.getChildren())
                .flatMap(c -> c.getChildren()).filter(c -> c.hasClassName("game-completed")).findFirst().orElseThrow();
        assertThat(mark.isVisible()).isFalse();

        game.achievements().getFirst().unlocked = true;
        display.refresh();

        assertThat(mark.isVisible()).isTrue();
    }

    @Test
    void deleting_a_game_removes_it_with_its_badges_and_keeps_a_neighbour_in_the_middle() {
        var keep = new Game("Keep", null);
        var gone = new Game("Gone", null);
        gone.add(new BadgeCollection("Bosses", List.of(new BadgeCollection.Badge("Hornet", "", Tier.GOLD))));
        library.save(keep);
        library.save(gone);
        var view = navigate(OverviewView.class);
        view.select(1);
        view.select(1); // opens «Gone»

        view.delete(view.games.get(1));

        assertThat(view.games).extracting(Game::title).containsExactly("Keep");
        assertThat(view.selected).isZero();
        assertThat(view.detailOpen).isFalse();
        assertThat(library.load()).extracting(Game::title).containsExactly("Keep");
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void profile_picture_opens_profile_and_close_returns_to_overview() {
        navigate(OverviewView.class);

        test($(RouterLink.class).withClassName("profile-avatar").single()).click();
        assertThat(getCurrentView()).isInstanceOf(ProfileView.class);

        test($(RouterLink.class).withClassName("vault-close").single()).click();
        assertThat(getCurrentView()).isInstanceOf(OverviewView.class);
    }

    @Test
    void progress_is_derived_from_unlocked_achievements() {
        var game = new Game("Test", null, List.of(
                new Game.Achievement("A", "", Tier.BRONZE, true),
                new Game.Achievement("B", "", Tier.GOLD, false)));

        assertThat(game.percent()).isEqualTo(50);
        assertThat(game.unlocked(Tier.BRONZE)).isEqualTo(1);
        assertThat(game.unlocked(Tier.GOLD)).isZero();
    }

    @Test
    void import_accepts_a_single_collection_and_rejects_bad_files() {
        var single = CollectionImport.parse(bytes("""
                {"name": "Bosses", "badges": [{"name": "Hornet"}]}"""));
        assertThat(single).singleElement().satisfies(c -> {
            assertThat(c.name()).isEqualTo("Bosses");
            assertThat(c.badges().getFirst().tier()).isEqualTo(Tier.BRONZE);
        });

        assertThatThrownBy(() -> CollectionImport.parse(bytes("[]"))).hasMessage("No collections found");
        assertThatThrownBy(() -> CollectionImport.parse(bytes("""
                {"name": "Bosses", "badges": [{"name": "Hornet", "rarity": "diamond"}]}""")))
                .hasMessageContaining("diamond");
        assertThatThrownBy(() -> CollectionImport.parse(bytes("""
                {"name": "Bosses", "badges": []}"""))).hasMessageContaining("no badges");
    }

    private static void addGames(OverviewView view, String... titles) {
        for (var title : titles) {
            view.games.add(new Game(title, null));
        }
        view.renderCarousel();
    }

    private <T extends Component> T layer(OverviewView view, Class<T> type) {
        assertThat(view.layer).isNotNull();
        return view.layer.getChildren().filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }

    private void click(NativeButton button) {
        test(button).click();
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
