package com.diego.pages.overview;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.upload.UploadButton;
import com.vaadin.flow.component.upload.UploadManager;
import com.vaadin.flow.data.value.ValueChangeMode;

/** Small building blocks shared by the add menu and its overlay windows (styles in add.css). */
final class VaultUi {

    static final String PLUS = "images/add/plus.svg";
    static final String UPLOAD = "images/add/upload.svg";

    private VaultUi() {
    }

    /** Decorative icon; the button or label next to it carries the meaning. */
    static Image icon(String src) {
        var icon = new Image(src, "");
        icon.addClassName("vault-icon");
        return icon;
    }

    static Span text(String text, String className) {
        var span = new Span(text);
        span.addClassNames(className.split(" "));
        return span;
    }

    /** Dark pill button with an optional leading icon. */
    static NativeButton pill(String text, String iconSrc, String className) {
        var button = new NativeButton();
        if (!iconSrc.isEmpty()) {
            button.add(icon(iconSrc));
        }
        button.add(new Span(text));
        button.addClassName("vault-pill-button");
        button.addClassNames(className.split(" "));
        return button;
    }

    /** Text field without Vaadin chrome, styled like the Figma input boxes. */
    static Input input(String placeholder, String className) {
        var input = new Input(ValueChangeMode.EAGER);
        input.setPlaceholder(placeholder);
        input.setAriaLabel(placeholder);
        input.addClassNames("vault-input", className);
        // a value typed again clears the error mark
        input.addValueChangeListener(e -> input.removeClassName("invalid"));
        return input;
    }

    /** Returns the trimmed value, or marks the field as invalid and returns an empty string. */
    static String required(Input input) {
        var value = input.getValue().strip();
        input.setClassName("invalid", value.isEmpty());
        if (value.isEmpty()) {
            input.focus();
        }
        return value;
    }

    static UploadButton uploadButton(String text, String iconSrc, UploadManager manager, String className) {
        var button = new UploadButton(text, manager);
        if (!iconSrc.isEmpty()) {
            button.setIcon(icon(iconSrc));
        }
        button.addClassNames("vault-upload-button", className);
        return button;
    }

    static <T extends Component> T withClass(T component, String className) {
        component.addClassName(className);
        return component;
    }
}
