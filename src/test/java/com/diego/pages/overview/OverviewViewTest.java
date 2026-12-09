package com.diego.pages.overview;

import com.diego.pages.profile.ProfileView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.router.RouterLink;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class OverviewViewTest extends SpringBrowserlessTest {

    @Test
    void selecting_a_side_row_centres_it_and_selecting_the_centre_opens_its_achievements() {
        var view = navigate(OverviewView.class);
        int other = view.selected + 1;

        view.select(other);
        assertThat(view.selected).isEqualTo(other);
        assertThat(view.detail).isNull();

        view.select(other);
        assertThat(view.detail).isNotNull();
        assertThat(view.detail.header.game).isSameAs(view.games.get(other));

        view.select(other);
        assertThat(view.detail).isNull();
    }

    @Test
    void carousel_always_has_seven_slots_with_the_selected_game_in_the_middle() {
        var view = navigate(OverviewView.class);

        view.select(0);

        var slots = view.carousel.getChildren().toList();
        assertThat(slots).hasSize(2 * OverviewView.VISIBLE_ROWS_PER_SIDE + 1);
        assertThat(((GameDisplay) slots.get(OverviewView.VISIBLE_ROWS_PER_SIDE)).game).isSameAs(view.games.get(0));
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
        var game = new Game("Test", java.util.List.of(
                new Game.Achievement("A", "", Tier.BRONZE, true),
                new Game.Achievement("B", "", Tier.GOLD, false)));

        assertThat(game.percent()).isEqualTo(50);
        assertThat(game.unlocked(Tier.BRONZE)).isEqualTo(1);
        assertThat(game.unlocked(Tier.GOLD)).isZero();
    }
}
