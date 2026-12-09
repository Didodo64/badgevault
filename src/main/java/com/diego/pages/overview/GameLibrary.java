package com.diego.pages.overview;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** The user's games with their achievements, kept in the database so they survive restarts and new versions. */
// shortcut: one library for everyone (there are no user accounts yet); add an owner to Game once users log in
@Service
public class GameLibrary {

    private final GameRepository repository;

    GameLibrary(GameRepository repository) {
        this.repository = repository;
    }

    /** All games in the order they were added. */
    List<Game> load() {
        return new ArrayList<>(repository.findAll(Sort.by("id")));
    }

    /** Deletes the game together with all its achievements (badges). */
    void delete(Game game) {
        if (game.id != null) {
            repository.deleteById(game.id);
        }
    }

    /** Stores the game with its achievements; call after every change. */
    void save(Game game) {
        var saved = repository.save(game);
        // save() returns a copy for games stored before; the UI keeps using its own objects, so they get the ids
        game.id = saved.id;
        for (int i = 0; i < game.achievements().size(); i++) {
            game.achievements().get(i).id = saved.achievements().get(i).id;
        }
    }
}
