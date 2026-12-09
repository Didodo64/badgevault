package com.diego.pages.overview;

import com.vaadin.flow.component.AbstractSinglePropertyField;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasAriaLabel;
import com.vaadin.flow.component.HasPlaceholder;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** Step 5: BadgeEditor overlay. «Save Badge» adds the badge to the collection being built; X and «Cancel» go back. */
class BadgeEditorWindow extends Div {

    final Input name = VaultUi.input("Badge Name", "badge-editor-name");
    final TextArea description = new TextArea();
    final NativeButton save = VaultUi.pill("Save Badge", "", "window-primary");
    final NativeButton cancel = VaultUi.pill("Cancel", "", "window-secondary");
    final NativeButton close = new NativeButton();
    private final Map<Tier, NativeButton> chips = new EnumMap<>(Tier.class);
    private final Image preview = new Image();
    Tier tier = Tier.GOLD;

    /** @param platinumAllowed false once the collection has its platinum badge; a game has only one */
    BadgeEditorWindow(boolean platinumAllowed, Runnable onCancel, Consumer<BadgeCollection.Badge> onSave) {
        addClassNames("vault-window", "badge-editor");
        getElement().setAttribute("role", "dialog");
        getElement().setAttribute("aria-label", "Add Badge");

        close.add(VaultUi.icon("images/add/close.svg"));
        close.addClassName("window-close");
        close.setAriaLabel("Close");
        close.addClickListener(e -> onCancel.run());

        preview.addClassName("badge-preview-image");
        var previewBox = new Div(VaultUi.withClass(VaultUi.icon("images/add/editor-glow.svg"), "badge-preview-glow"), preview);
        previewBox.addClassName("badge-preview");

        var rarity = new Div();
        rarity.addClassName("rarity-chips");
        rarity.getElement().setAttribute("role", "radiogroup");
        rarity.getElement().setAttribute("aria-label", "Rarity");
        for (var t : Tier.values()) {
            var chip = VaultUi.pill(t.label, t.dot(), "rarity-chip");
            chip.getElement().setAttribute("role", "radio");
            chip.addClickListener(e -> select(t));
            if (t == Tier.PLATINUM && !platinumAllowed) {
                chip.setEnabled(false);
                chip.getElement().setAttribute("title", "This collection already has its platinum badge");
            }
            chips.put(t, chip);
            rarity.add(chip);
        }

        description.setPlaceholder("Badge Description");
        description.setAriaLabel("Badge Description");
        description.addClassName("badge-editor-description");

        cancel.addClickListener(e -> onCancel.run());
        save.addClickListener(e -> {
            var badgeName = VaultUi.required(name);
            if (!badgeName.isEmpty()) {
                onSave.accept(new BadgeCollection.Badge(badgeName, description.getValue().strip(), tier));
            }
        });
        var actions = new Div(cancel, save);
        actions.addClassName("window-actions");

        add(VaultUi.text("Add Badge", "window-title"), close, previewBox,
                field("Name:", name), field("Rarity:", rarity), field("Description:", description), actions);
        select(tier);
    }

    void select(Tier selected) {
        tier = selected;
        chips.forEach((t, chip) -> {
            chip.setClassName("selected", t == selected);
            chip.getElement().setAttribute("aria-checked", String.valueOf(t == selected));
        });
        preview.setSrc(selected.image());
        preview.setAlt(selected.label + " badge");
    }

    private static Div field(String label, Component input) {
        var field = new Div(new Span(label), input);
        field.addClassName("window-field");
        return field;
    }

    /** Plain {@code <textarea>}, styled like the Figma description box. */
    @Tag("textarea")
    static class TextArea extends AbstractSinglePropertyField<TextArea, String>
            implements HasAriaLabel, HasPlaceholder, HasStyle {

        TextArea() {
            super("value", "", false);
            setSynchronizedEvent("input");
        }
    }
}
