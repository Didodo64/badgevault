package com.diego.pages.overview;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;

/** Step 2: the small menu under «+» (Figma "Plus-Menü"). */
class AddMenu extends Div {

    final NativeButton addCollection;
    final NativeButton addGame;

    AddMenu(Runnable onAddCollection, Runnable onAddGame) {
        addClassName("add-menu");
        getElement().setAttribute("role", "menu");

        addCollection = item("Add Collection", onAddCollection);
        addGame = item("Add Game", onAddGame);
        add(addCollection, addGame);
    }

    private static NativeButton item(String text, Runnable action) {
        var item = VaultUi.pill(text, VaultUi.PLUS, "add-menu-item");
        item.getElement().setAttribute("role", "menuitem");
        item.addClickListener(e -> action.run());
        return item;
    }
}
