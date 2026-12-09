package com.diego.pages.profile;

import com.diego.pages.overview.OverviewView;
import com.diego.pages.overview.VaultScreen;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/**
 * Profile page (Figma "ProfilePage – überarbeitet"): the dimmed vault with the profile card in the middle.
 * The close button leads back to the overview; the other buttons have no function yet.
 */
@Route("profile")
@PageTitle("Profile")
@StyleSheet("overview.css")
@StyleSheet("profile.css")
public class ProfileView extends Div {

    // shortcut: sample data until profiles come from a real backend
    public ProfileView() {
        addClassName("profile-page");
        setSizeFull();

        var close = new RouterLink(OverviewView.class);
        close.addClassName("vault-close");
        close.getElement().setAttribute("aria-label", "Close profile");

        add(new VaultScreen(image("profile-room-dim", "images/vault/room-dim.svg", ""), card(), close));
    }

    private static Div card() {
        var avatar = new Div(image("", "images/vault/profile-avatar.png", "Profile picture"));
        avatar.addClassName("profile-card-avatar");

        var editProfile = pill("Edit Profile");
        editProfile.addClassName("profile-card-edit");

        var favorite = new Div(
                image("favorite-glow", "images/vault/rarity-glow.svg", ""),
                image("favorite-image", "images/vault/badge-gold.png", "Gold badge"));
        favorite.addClassName("favorite-badge");

        var counts = new Div(
                count("images/vault/badge-bronze.png", "Bronze badges", "31"),
                count("images/vault/badge-silver.png", "Silver badges", "14"),
                count("images/vault/badge-gold.png", "Gold badges", "06"));
        counts.addClassName("profile-card-counts");

        var card = new Div(avatar,
                editProfile,
                span("profile-card-name", "Diego"),
                span("profile-card-label", "Favorite Badge"),
                favorite,
                span("profile-card-title", "Perfect Run"),
                span("profile-card-earned", "Gold  ·  06.11.2026 10:42:17"),
                counts,
                pill("Badge Log  ·  51 earned"));
        card.addClassName("profile-card");
        return card;
    }

    private static Div count(String src, String alt, String value) {
        var count = new Div(new Image(src, alt), new Span(value));
        count.addClassName("profile-card-count");
        return count;
    }

    private static NativeButton pill(String text) {
        var button = new NativeButton(text);
        button.addClassName("vault-pill");
        return button;
    }

    private static Span span(String className, String text) {
        var span = new Span(text);
        span.addClassName(className);
        return span;
    }

    private static Image image(String className, String src, String alt) {
        var image = new Image(src, alt);
        if (!className.isEmpty()) {
            image.addClassName(className);
        }
        return image;
    }
}
