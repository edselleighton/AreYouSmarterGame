package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

// The weather on the game over screen: storm clouds, lightning and rain
class Storm {

    private static final BufferedImage BIG = Images.load("assets/storm_cloud_big.png");
    private static final BufferedImage SMALL = Images.load("assets/storm_cloud_small.png");
    private static final Color RAIN = new Color(138, 120, 250);
    private static final Color BOLT = new Color(248, 225, 22);
    private static final Color FLASH = new Color(138, 120, 250, 70);

    private static final double FIRST_BOLT = 1;
    private static final double BOLT_EVERY = 5;
    private static final double BOLT_LASTS = 0.25;
    private static final int[] BOLT_X = {456, 1840, 96}; // clear of the plaque and classmates

    static int boltsBy(double t) {
        return t < FIRST_BOLT ? 0 : 1 + (int) ((t - FIRST_BOLT) / BOLT_EVERY);
    }

    // Seconds since the latest bolt, negative before the first
    static double sinceBolt(double t) {
        return t < FIRST_BOLT ? -1 : (t - FIRST_BOLT) % BOLT_EVERY;
    }

    static void paint(Graphics2D g, double t) {
        boolean striking = sinceBolt(t) >= 0 && sinceBolt(t) < BOLT_LASTS;
        if (striking) {
            g.setColor(FLASH);
            g.fillRect(0, 0, 1920, 1080);
            paintBolt(g, boltsBy(t));
        }
        // The wind blows left, the way the rain slants
        WindyHills.drift(g, SMALL, 250, 230, -70, t);
        WindyHills.drift(g, SMALL, 1500, 250, -85, t);
        WindyHills.drift(g, BIG, 700, 0, -110, t);
        WindyHills.drift(g, BIG, 1700, 30, -130, t);
        WindyHills.drift(g, SMALL, 1000, 130, -150, t);
        WindyHills.drift(g, BIG, 100, 110, -180, t);
        paintSplashes(g, t);
    }

    private static void paintBolt(Graphics2D g, int number) {
        int p = ArtPanel.PIXEL;
        Random random = new Random(number);
        int x = BOLT_X[(number - 1) % BOLT_X.length];
        g.setColor(BOLT);
        for (int y = 200; y < 680; y += p * 4) {
            g.fillRect(x, y, p * 3, p * 4);
            x += (random.nextInt(5) - 2) * p;
        }
    }

    static void rain(Graphics2D g, double t) {
        int p = ArtPanel.PIXEL;
        g.setColor(RAIN);
        Random random = new Random(5);
        for (int i = 0; i < 150; i++) {
            int startY = random.nextInt(1080);
            int speed = 700 + random.nextInt(400);
            double y = (startY + t * speed) % 1080;
            double x = random.nextInt(2100) - y * 0.15;
            g.fillRect(ArtPanel.snap(x), ArtPanel.snap(y), p, p * 2);
            g.fillRect(ArtPanel.snap(x) - p, ArtPanel.snap(y) + p * 2, p, p);
        }
    }

    // Drops that hit the grass: a dot that opens into two
    private static void paintSplashes(Graphics2D g, double t) {
        int p = ArtPanel.PIXEL;
        g.setColor(RAIN);
        for (int i = 0; i < 30; i++) {
            double phase = t * 2.5 + i * 0.37;
            Random random = new Random((int) phase * 31L + i);
            int x = random.nextInt(240) * p;
            int y = 920 + random.nextInt(19) * p;
            double age = phase % 1;
            if (age < 0.3) {
                g.fillRect(x, y, p, p);
            } else if (age < 0.7) {
                g.fillRect(x - p, y - p, p, p);
                g.fillRect(x + p, y - p, p, p);
            }
        }
    }
}
