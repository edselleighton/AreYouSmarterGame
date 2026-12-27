package ui;

import java.awt.*;
import java.awt.image.BufferedImage;

// Wind over the hills of the win and walk away screens: fast clouds and a waving castle flag
class WindyHills {

    private static final BufferedImage BIG = Images.load("assets/cloud_big.png");
    private static final BufferedImage SMALL = Images.load("assets/cloud_small.png");
    private static final Color SKY = new Color(74, 15, 125);
    private static final Color FLAG = new Color(249, 1, 124);
    private static final Color FLAG_FOLD = new Color(166, 32, 140);

    static void paint(Graphics2D g, double t) {
        drift(g, SMALL, 300, 20, 60, t);
        drift(g, SMALL, 1300, 170, 75, t);
        drift(g, BIG, 60, 60, 110, t);
        drift(g, BIG, 1100, 130, 130, t);
        drift(g, SMALL, 1700, 100, 170, t);
        paintFlag(g, t);
    }

    // Glides sideways and comes back in on the other side. A negative speed goes left.
    static void drift(Graphics2D g, BufferedImage image, int x, int y, int speed, double t) {
        int w = image.getWidth();
        int range = 1920 + w;
        double moved = ((x + w + t * speed) % range + range) % range;
        Images.draw(g, image, moved - w, y, w, image.getHeight());
    }

    // Covers the still flag in the background picture with one that waves
    private static void paintFlag(Graphics2D g, double t) {
        int p = ArtPanel.PIXEL;
        int left = 1672;
        int top = 304;
        g.setColor(SKY);
        g.fillRect(left, top - 4, 9 * p + 4, 7 * p + 8);
        for (int i = 0; i < 9; i++) {
            double wave = Math.sin(t * 8 - i * 0.6);
            g.setColor(wave < -0.4 ? FLAG_FOLD : FLAG);
            int lift = i < 2 ? 0 : ArtPanel.snap(wave * p); // held still at the pole
            g.fillRect(left + i * p, top + lift, p, 7 * p);
        }
    }
}
