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
    /** Part of the screen that is always visible: the plus button, the profile and the carousel. */
    static final int SAFE_WIDTH = 584; // the profile buttons reach x = 590
    static final int SAFE_HEIGHT = 315;

    /** Holds everything drawn on the design canvas; overlays are added here later on. */
    final Div canvas = new Div(new VaultBackground());

    public VaultScreen(Component... children) {
        addClassName("vault-screen");

        canvas.addClassName("vault-canvas");
        canvas.add(children);

        var stage = new Div(canvas);
        stage.addClassName("vault-stage");
        add(stage);

        // fills the window (cover); only the screen edges may be cut, never the buttons in the safe area.
        // CSS can't divide lengths, so the fit factor comes from the client
        getElement().executeJs("""
                const el = this;
                const fit = () => {
                    const w = el.clientWidth, h = el.clientHeight;
                    el.style.setProperty('--fit', Math.min(Math.max(w / $0, h / $1), w / $2, h / $3));
                };
                new ResizeObserver(fit).observe(el);
                fit();""", SCREEN_WIDTH, SCREEN_HEIGHT, SAFE_WIDTH, SAFE_HEIGHT);
    }
}
