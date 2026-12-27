package ui;

import java.awt.*;
import java.util.Random;

// Rockets that climb and burst on both sides of the win screen
class Fireworks {

    private static final Color[] COLORS = {
        new Color(248, 225, 22), new Color(6, 228, 161), new Color(249, 87, 172)
    };
    private static final double CYCLE = 1.8; // seconds from one launch to the next
    private static final double CLIMB = 0.5;
    private static final int RAYS = 12;

    static void paint(Graphics2D g, double t) {
        rocket(g, t, 60, 0);
        rocket(g, t - CYCLE / 2, 1420, 1);
    }

    // Each launch picks its own spot within 440 of left
    private static void rocket(Graphics2D g, double t, int left, int side) {
        if (t < 0) return;
        int launch = (int) (t / CYCLE);
        double age = t % CYCLE;
        Random random = new Random(launch * 2L + side);
        int x = left + random.nextInt(440);
        int y = 110 + random.nextInt(170);
        g.setColor(COLORS[(launch + side) % COLORS.length]);
        if (age < CLIMB) {
            double height = 700 + (y - 700) * age / CLIMB;
            for (int i = 0; i < 4; i++) dot(g, x, height + i * 16, ArtPanel.PIXEL);
            return;
        }

        double p = (age - CLIMB) / (CYCLE - CLIMB);
        double reach = 170 * (1 - (1 - p) * (1 - p));
        for (int i = 0; i < RAYS; i++) {
            if (p > 0.6 && (i + (int) (p * 20)) % 2 == 0) continue; // sparkle out
            double angle = Math.PI * 2 * i / RAYS;
            for (int ring = 1; ring <= 3; ring++) {
                if (p > 0.8 && ring < 3) continue;
                dot(g, x + Math.cos(angle) * reach * ring / 3,
                        y + Math.sin(angle) * reach * ring / 3 + 60 * p * p,
                        ring == 3 && p < 0.6 ? ArtPanel.PIXEL * 2 : ArtPanel.PIXEL);
            }
        }
    }

    private static void dot(Graphics2D g, double x, double y, int size) {
        g.fillRect(ArtPanel.snap(x), ArtPanel.snap(y), size, size);
    }
}
