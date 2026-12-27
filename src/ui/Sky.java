package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

// Twinkling stars and drifting clouds, for the top of the outdoor screens
class Sky {

    private static final BufferedImage BIG = Images.load("assets/cloud_big.png");
    private static final BufferedImage SMALL = Images.load("assets/cloud_small.png");
    private static final Color[] STARS = {
        Color.WHITE, new Color(138, 120, 250), new Color(248, 225, 22)
    };

    static void paint(Graphics2D g, double t) {
        stars(g, t);
        cloud(g, BIG, 60, 60, 14, t);
        cloud(g, SMALL, 620, 190, 22, t);
        cloud(g, BIG, 1180, 120, 18, t);
        cloud(g, SMALL, 1650, 30, 26, t);
    }

    static void stars(Graphics2D g, double t) {
        Random random = new Random(11);
        for (int i = 0; i < 60; i++) {
            int x = random.nextInt(240) * ArtPanel.PIXEL;
            int y = random.nextInt(36) * ArtPanel.PIXEL;
            if ((t + i * 0.7) % 5 < 0.5) continue; // twinkle
            g.setColor(STARS[i % STARS.length]);
            g.fillRect(x, y, ArtPanel.PIXEL, ArtPanel.PIXEL);
        }
    }

    // Drifts right and comes back in on the left
    private static void cloud(Graphics2D g, BufferedImage image, int x, int y, int speed, double t) {
        int w = image.getWidth();
        Images.draw(g, image, ArtPanel.snap((x + w + t * speed) % (1920 + w)) - w, y, w, image.getHeight());
    }
}
