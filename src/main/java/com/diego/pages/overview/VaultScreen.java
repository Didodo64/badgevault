package com.diego.pages.overview;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;

/**
 * The full screen shared by the vault pages: the Figma design is drawn on a fixed 600 x 500 canvas, of which the
 * wall plate (600 x 345) is the visible screen. The screen is scaled to fill the available space.
 * Children are positioned absolutely in canvas coordinates (see overview.css).
 */
public class VaultScreen extends Div {

    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 345;

    public VaultScreen(Component... children) {
        addClassName("vault-screen");

        var canvas = new Div(new VaultBackground());
        canvas.addClassName("vault-canvas");
        canvas.add(children);

        var stage = new Div(canvas);
        stage.addClassName("vault-stage");
        add(stage);

        // CSS can't divide lengths, so the fit factor comes from the client
        getElement().executeJs("""
                const el = this;
                const fit = () => el.style.setProperty('--fit', Math.min(el.clientWidth / $0, el.clientHeight / $1));
                new ResizeObserver(fit).observe(el);
                fit();""", SCREEN_WIDTH, SCREEN_HEIGHT);
    }
}
