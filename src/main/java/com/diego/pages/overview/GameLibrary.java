package com.diego.pages.overview;

import com.vaadin.flow.spring.annotation.VaadinSessionScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** The user's games. Kept per browser session so they survive navigating to the profile and back. */
// shortcut: in-memory only, games are lost when the session ends; move to the database once games are persisted
@Component
@VaadinSessionScope
public class GameLibrary {

    final List<Game> games = new ArrayList<>();
}
