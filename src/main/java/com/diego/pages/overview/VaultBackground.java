package com.diego.pages.overview;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/**
 * Static vault illustration (Figma "VaultBG"): wall plate, round vault room with deposit boxes,
 * a pile of badges on the floor and the riveted doorway frame. Pure decoration, so it is
 * absolutely positioned like the illustration it is.
 */
class VaultBackground extends Div {

    private static final int BOX_COLUMNS = 9;
    private static final int BOX_ROWS = 5;

    /** kind: B/S/G = badge tier, 0-9 = star placeholder index; left/top/box = rotated bounding box in the room. */
    private record PileBadge(String kind, double left, double top, double box, double rotation, double size) {}

    private static final PileBadge[] PILE = {
            new PileBadge("S", 52.21, 331.91, 157.274, -60.32, 115.307),
            new PileBadge("G", 126.06, 350.7, 123.001, 8.37, 108.385),
            new PileBadge("S", 165.8, 342.08, 152.649, 67.46, 116.8),
            new PileBadge("0", 214.07, 350.24, 150.947, -21.63, 116.27),
            new PileBadge("G", 253.04, 351.33, 142.387, 21.42, 109.857),
            new PileBadge("B", 1.18, 305.56, 141.568, -75.67, 116.383),
            new PileBadge("1", 37.88, 309.45, 154.515, -66.71, 117.599),
            new PileBadge("B", 84.4, 306.26, 160.445, 27.96, 118.66),
            new PileBadge("S", 157.3, 310.64, 143.991, 21.76, 110.804),
            new PileBadge("S", 212.19, 302.93, 153.526, -30.56, 112.103),
            new PileBadge("G", 261.79, 305.33, 168.427, -34.72, 121.039),
            new PileBadge("B", 309.03, 305.99, 160.006, 59.54, 116.883),
            new PileBadge("2", -47.9, 266.68, 162.544, -60.43, 119.232),
            new PileBadge("B", 15.84, 277.15, 144.843, -20.7, 112.374),
            new PileBadge("3", 84.23, 283.26, 137.459, 73.69, 110.804),
            new PileBadge("G", 131.49, 270.28, 158.824, 47.26, 112.393),
            new PileBadge("G", 181.14, 263.79, 170.138, -41.23, 120.566),
            new PileBadge("4", 255.79, 284.65, 125.268, -7.46, 111.711),
            new PileBadge("S", 302.37, 274.83, 148.138, -15.16, 120.762),
            new PileBadge("S", 345.51, 265.56, 166.414, -47.95, 117.829),
            new PileBadge("5", -13.88, 251.85, 130.646, -12.73, 109.251),
            new PileBadge("G", 15.71, 244.21, 146.53, 48.31, 103.786),
            new PileBadge("B", 72.4, 245.56, 137.414, 74.58, 111.723),
            new PileBadge("B", 136.4, 256.22, 114.962, -4.72, 106.548),
            new PileBadge("B", 178.82, 228.79, 152.664, -26.5, 113.832),
            new PileBadge("S", 227.39, 235, 143.329, 18.73, 113.02),
            new PileBadge("B", 287.33, 250.55, 127.965, -7.81, 113.588),
            new PileBadge("6", 333.31, 243.18, 151.054, -62.06, 111.73),
            new PileBadge("G", -4.73, 211.21, 129.725, 74.62, 105.522),
            new PileBadge("7", 57.38, 208.1, 134.774, -62.74, 100.055),
            new PileBadge("G", 128.33, 214.67, 115.258, 12.7, 96.421),
            new PileBadge("S", 156.17, 194.98, 150.352, -35.86, 107.684),
            new PileBadge("S", 214.85, 201.26, 138.165, 22.72, 105.579),
            new PileBadge("G", 267.82, 208.33, 141.908, -32.23, 102.889),
            new PileBadge("G", 313.93, 199.17, 146.767, 58.71, 106.825),
            new PileBadge("8", 44.98, 181.23, 132.411, -42.96, 93.688),
            new PileBadge("S", 118.98, 204.53, 100.681, -5.49, 92.282),
            new PileBadge("B", 188.63, 202.32, 107.219, -76.42, 88.84),
            new PileBadge("B", 224.41, 191.32, 123.179, 63.31, 91.744),
            new PileBadge("9", 284.18, 182.13, 119.722, 41.03, 84.86),
            new PileBadge("B", 108.3, 177.7, 101.576, -20.24, 79.098),
            new PileBadge("G", 197.72, 176.88, 88.655, 6.02, 80.642),
            new PileBadge("B", 248.14, 171.72, 106.312, -29.4, 78.05),
    };

    VaultBackground() {
        addClassName("vault-bg");
        getElement().setAttribute("aria-hidden", "true");

        var plate = div("vault-wall-plate");
        var wallDesign = img("vault-wall-design", "images/vault/vault-wall-design.svg");

        var boxes = div("vault-boxes");
        for (int i = 0; i < BOX_COLUMNS * BOX_ROWS; i++) {
            boxes.add(div("vault-box"));
        }

        var floor = div("vault-floor");
        var pile = div("vault-pile");
        for (var b : PILE) {
            pile.add(pileBadge(b));
        }

        var room = new Div(boxes, floor,
                img("vault-glow", "images/vault/room-glow.svg"),
                pile,
                img("vault-vignette", "images/vault/room-vignette.svg"));
        room.addClassName("vault-room");

        add(plate, wallDesign, room, img("vault-doorway", "images/vault/doorway-frame.svg"));
    }

    private static Div pileBadge(PileBadge b) {
        boolean star = Character.isDigit(b.kind().charAt(0));
        var src = star
                ? "images/vault/badge-star-" + b.kind() + ".svg"
                : switch (b.kind()) {
                    case "B" -> Tier.BRONZE.image();
                    case "S" -> Tier.SILVER.image();
                    default -> Tier.GOLD.image();
                };
        var badge = new Div(new Image(src, ""));
        badge.addClassName(star ? "vault-pile-star" : "vault-pile-badge");
        double offset = (b.box() - b.size()) / 2;
        badge.getStyle()
                .setLeft((b.left() + offset) + "px")
                .setTop((b.top() + offset) + "px")
                .setWidth(b.size() + "px")
                .setHeight(b.size() + "px")
                .set("rotate", b.rotation() + "deg");
        return badge;
    }

    private static Div div(String className) {
        var div = new Div();
        div.addClassName(className);
        return div;
    }

    private static Image img(String className, String src) {
        var image = new Image(src, "");
        image.addClassName(className);
        return image;
    }
}
