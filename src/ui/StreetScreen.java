package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

// The neon street behind the splash screen and the main menu
abstract class StreetScreen extends ArtPanel {

    private static final String[] CAST = {"cat", "frog", "bunny", "charlie", "panda", "duck"};

    // Start and width of each title letter, in pixels of the original drawing
    private static final int[][] LETTERS = {
        {0, 7}, {9, 9}, {17, 6}, {22, 7}, {28, 7}, {34, 6}, {39, 7},
        {45, 7}, {51, 5}, {55, 7}, {61, 7}, {67, 7}, {73, 7}, {79, 7}
    };
    private static final int LETTER_HEIGHT = 9;
    private static final int TITLE_PIXEL = 20; // size of those pixels in the image file

    protected final GameWindow parent;
    private final List<BufferedImage> letters = new ArrayList<>();
    private final int titleX;
    private final int titleY;
    private final int titleSize;
    private final Picture lights;
    private final List<Picture> cast = new ArrayList<>();

    // castX holds where each of the six characters stands
    StreetScreen(GameWindow parent, int titleX, int titleY, int titleSize, int[] castX) {
        this.parent = parent;
        this.titleX = titleX;
        this.titleY = titleY;
        this.titleSize = titleSize;
        clearScreen("assets/street_background.png");
        lights = addPicture("assets/street_lights.png", 0, 0, 1920, 1080);
        BufferedImage title = Images.load("assets/lettering_title.png");
        for (int[] letter : LETTERS) {
            letters.add(title.getSubimage(letter[0] * TITLE_PIXEL, 0,
                    letter[1] * TITLE_PIXEL, LETTER_HEIGHT * TITLE_PIXEL));
        }
        for (int i = 0; i < CAST.length; i++) {
            cast.add(addClassmate(CAST[i], castX[i], 1008, 0.5));
        }
    }

    @Override
    protected void animate(double t) {
        // The neon stutters now and then
        double cycle = t % 6;
        lights.alpha = cycle > 4 && cycle < 4.1 || cycle > 4.25 && cycle < 4.4 ? 0.3f : 1f;

        // A hop runs along the line every four seconds
        for (int i = 0; i < cast.size(); i++) {
            cast.get(i).dy = hop(t % 4 - 1 - i * 0.15, 40);
        }
    }

    @Override
    protected void paintSky(Graphics2D g, double t) {
        Sky.paint(g, t);
    }

    @Override
    protected void paintEffects(Graphics2D g, double t) {
        for (int i = 0; i < LETTERS.length; i++) {
            int y = titleY + snap(Math.sin(t * 3 - i * 0.5) * 12);
            Images.draw(g, letters.get(i), titleX + LETTERS[i][0] * titleSize, y,
                    LETTERS[i][1] * titleSize, LETTER_HEIGHT * titleSize);
        }
    }
}
