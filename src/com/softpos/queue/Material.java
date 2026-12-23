package com.softpos.queue;

import java.awt.Color;
import java.awt.Graphics2D;

/** Material-style drawing shared by the queue board and the call card. */
final class Material {

    private Material() {
    }

    /** A rounded card floating on a soft drop shadow; depth is how far the shadow spreads, in pixels. */
    static void card(Graphics2D g2, int x, int y, int w, int h, int arc, Color fill, int depth) {
        // stacked translucent layers, denser towards the card, look like a blur
        g2.setColor(new Color(13, 71, 161, Math.max(3, 60 / Math.max(1, depth))));
        for (int i = depth; i > 0; i--) {
            g2.fillRoundRect(x - i / 2, y - i / 2 + depth / 2, w + i, h + i, arc + i, arc + i);
        }
        g2.setColor(fill);
        g2.fillRoundRect(x, y, w, h, arc, arc);
    }
}
