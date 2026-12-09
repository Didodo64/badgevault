package com.diego.pages.overview;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;

import java.util.function.Consumer;

/** Step 3: «Add Collection» overlay: name the collection, then add a badge (step 5) or import (step 6). */
class AddCollectionWindow extends Div {

    final Input name = VaultUi.input("Collection Name", "add-collection-name");
    final NativeButton addBadge = VaultUi.pill("Add Badge", VaultUi.PLUS, "add-collection-badge");
    final NativeButton importButton = VaultUi.pill("Import", VaultUi.UPLOAD, "add-collection-import");

    AddCollectionWindow(String collectionName, Consumer<String> onAddBadge, Runnable onImport) {
        addClassNames("vault-window", "add-collection-window");
        getElement().setAttribute("role", "dialog");
        getElement().setAttribute("aria-label", "Add Collection");

        var title = new Span(VaultUi.icon(VaultUi.PLUS), new Span("Add Collection"));
        title.addClassNames("window-title", "add-collection-title");

        name.setValue(collectionName);
        addBadge.addClickListener(e -> {
            var value = VaultUi.required(name);
            if (!value.isEmpty()) {
                onAddBadge.accept(value);
            }
        });
        // imported files carry their own collection names
        importButton.addClickListener(e -> onImport.run());

        add(title, VaultUi.text("Name:", "window-label add-collection-name-label"), name, addBadge, importButton);
    }
}
