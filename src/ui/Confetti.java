package ui;

import java.awt.*;
import java.util.Random;

// Blocky particles, placed by formula from the time so nothing has to be stored
class Confetti {

    private static final Color[] COLORS = {
        new Color(249, 1, 124), new Color(248, 225, 22), new Color(6, 228, 161),
        new Color(138, 120, 250), new Color(239, 152, 13)
    };

    // Falls over the whole 1920x1080 canvas, forever
    static void fall(Graphics2D g, double t) {
        Random random = new Random(7);
        for (int i = 0; i < 90; i++) {
            double x = random.nextInt(1920) + Math.sin(t * 2 + i) * 24;
            double y = (random.nextInt(1160) + t * (120 + random.nextInt(140))) % 1160 - 40;
            block(g, i, x, y, ArtPanel.PIXEL);
        }
    }

    // Flies out from one spot, then drops
    static void burst(Graphics2D g, int x, int y, double t) {
        Random random = new Random(3);
        for (int i = 0; i < 90; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 500 + random.nextInt(700);
            block(g, i, x + Math.cos(angle) * speed * t,
                    y + Math.sin(angle) * speed * 0.6 * t + 500 * t * t, ArtPanel.PIXEL * 2);
        }
    }

    private static void block(Graphics2D g, int i, double x, double y, int size) {
        g.setColor(COLORS[i % COLORS.length]);
        g.fillRect(ArtPanel.snap(x), ArtPanel.snap(y), size * (1 + i % 2),
                size * (1 + i / 2 % 2));
    }
}
