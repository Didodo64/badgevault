package com.diego.pages.overview;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.upload.UploadButton;
import com.vaadin.flow.component.upload.UploadManager;
import com.vaadin.flow.server.streams.UploadHandler;
import org.jspecify.annotations.Nullable;

import java.util.Base64;
import java.util.function.Consumer;

/** Step 4: «Add Game» overlay with name and PNG art; the «+ Add Game» title pill adds the game. */
class AddGameWindow extends Div {

    static final long MAX_ART_SIZE = 2L * 1024 * 1024;

    final Input name = VaultUi.input("Game Name", "add-game-name");
    final NativeButton submit = VaultUi.pill("Add Game", VaultUi.PLUS, "window-title window-title-action");
    final UploadButton artButton;
    @Nullable String art;

    AddGameWindow(Consumer<Game> onAdd) {
        addClassNames("vault-window", "add-game-window");
        getElement().setAttribute("role", "dialog");
        getElement().setAttribute("aria-label", "Add Game");

        var ui = UI.getCurrentOrThrow();
        var manager = new UploadManager(this, UploadHandler.inMemory((meta, bytes) ->
                ui.access(() -> showArt(meta.fileName(), bytes))));
        manager.setMaxFiles(1);
        manager.setMaxFileSize(MAX_ART_SIZE);
        manager.setAcceptedMimeTypes("image/png");
        manager.setAcceptedFileExtensions(".png");
        artButton = VaultUi.uploadButton("Add PNG", "", manager, "add-game-art");
        manager.addFileRejectedListener(e -> {
            artButton.setText("PNG up to 2 MB");
            artButton.addClassName("invalid");
        });

        submit.addClickListener(e -> submit(onAdd));
        Shortcuts.addShortcutListener(name, () -> submit(onAdd), Key.ENTER).listenOn(name);

        add(submit,
                VaultUi.text("Name:", "window-label add-game-name-label"), name,
                VaultUi.text("Art:", "window-label add-game-art-label"), artButton,
                VaultUi.withClass(VaultUi.icon(VaultUi.PLUS), "add-game-art-icon"));
    }

    void showArt(String fileName, byte[] png) {
        art = "data:image/png;base64," + Base64.getEncoder().encodeToString(png);
        artButton.setText(fileName);
        artButton.removeClassName("invalid");
        artButton.getUploadManager().clearFileList(); // lets the user pick another PNG
    }

    private void submit(Consumer<Game> onAdd) {
        var title = VaultUi.required(name);
        if (!title.isEmpty()) {
            onAdd.accept(new Game(title, art));
        }
    }
}
