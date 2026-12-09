package com.diego.pages.overview;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;

import java.util.List;
import java.util.function.Consumer;

/**
 * Step 3: «Add Collection» overlay. Name the collection, then add badges one by one (step 5) or import a file
 * (step 6). The badges added so far are listed below; «Add to Game» finishes the collection.
 */
class AddCollectionWindow extends Div {

    final Input name = VaultUi.input("Collection Name", "add-collection-name");
    final NativeButton addBadge = VaultUi.pill("Add Badge", VaultUi.PLUS, "add-collection-badge");
    final NativeButton importButton = VaultUi.pill("Import", VaultUi.UPLOAD, "add-collection-import");
    final NativeButton done = VaultUi.pill("Add to Game", "", "window-primary add-collection-done");
    private final List<BadgeCollection.Badge> badges;
    private final Div badgeSection = new Div();
    private final Span badgeCount = VaultUi.text("", "badge-count");
    private final Div badgeList = new Div();

    /** @param badges the badges of the collection being built; the window adds and removes in this list */
    AddCollectionWindow(String collectionName, List<BadgeCollection.Badge> badges, Consumer<String> onAddBadge,
                        Consumer<String> onImport, Consumer<BadgeCollection> onDone) {
        this.badges = badges;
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
        importButton.addClickListener(e -> onImport.accept(name.getValue().strip()));
        done.addClickListener(e -> {
            var value = VaultUi.required(name);
            if (!value.isEmpty() && !badges.isEmpty()) {
                onDone.accept(new BadgeCollection(value, List.copyOf(badges)));
            }
        });

        badgeList.addClassName("badge-list");
        badgeList.getElement().setAttribute("role", "list");
        badgeSection.addClassName("badge-section");
        badgeSection.add(badgeCount, badgeList, done);

        add(title, VaultUi.text("Name:", "window-label add-collection-name-label"), name, addBadge, importButton,
                badgeSection);
        renderBadges();
    }

    private void renderBadges() {
        badgeSection.setVisible(!badges.isEmpty());
        badgeCount.setText(badges.size() == 1 ? "1 badge in this collection" : badges.size() + " badges in this collection");
        badgeList.removeAll();
        for (var badge : badges) {
            var remove = new NativeButton();
            remove.add(VaultUi.icon("images/add/remove.svg"));
            remove.addClassName("badge-item-remove");
            remove.setAriaLabel("Remove " + badge.name());
            remove.addClickListener(e -> {
                badges.remove(badge);
                renderBadges();
            });
            var item = new Div(VaultUi.icon(badge.tier().dot()), VaultUi.text(badge.name(), "badge-item-name"),
                    VaultUi.text(badge.tier().label, "badge-item-tier"), remove);
            item.addClassName("badge-item");
            item.getElement().setAttribute("role", "listitem");
            badgeList.add(item);
        }
    }
}
