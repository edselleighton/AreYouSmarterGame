// End game summary class
package ui;

import Utils.Sound;
import core.GameLogic;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class ResultScreen extends ArtPanel {

    private static final String HILLS = "assets/hills_background.png";
    private static final String STORM = "assets/storm_background.png";
    private static final Color RAIN = new Color(138, 120, 250);
    private static final Color LIGHTNING = new Color(248, 225, 22);

    private final GameWindow parent;
    private final GameLogic logic;

    private final List<Picture> classmates = new ArrayList<>();
    private Picture trophy; // null unless the player won
    private boolean lightning; // a bolt is showing

    public ResultScreen(GameWindow parent, GameLogic logic) {
        this.parent = parent;
        this.logic = logic;
    }

    // highScorePlace is 0 when the run didn't make the high scores
    public void refresh(int highScorePlace) {
        classmates.clear();
        trophy = null;
        lightning = false;

        if (logic.isWon()) {
            Sound.playSFX("assets/win.wav");
            clearScreen(HILLS);
            addPicture("assets/lettering_you_win.png", 564, 70, 792, 162);
            classmates.add(addClassmate("cat", 170, 1040));
            classmates.add(addClassmate("frog", 450, 1040));
            classmates.add(addClassmate("bunny", 1470, 1040));
            classmates.add(addClassmate("duck", 1750, 1040));
            trophy = addPicture("assets/trophy.png", 824, 510, 272, 240);
        } else if (logic.hasWalkedAway()) {
            Sound.playSFX("assets/walk_away.wav");
            clearScreen(HILLS);
            addPicture("assets/lettering_you_walked_away.png", 248, 70, 1424, 144);
            classmates.add(addClassmate("bunny", 300, 1040));
            classmates.add(addClassmate("cat", 1470, 1040));
        } else {
            Sound.playSFX("assets/game_over.wav");
            clearScreen(STORM);
            addPicture("assets/lettering_game_over.png", 474, 70, 972, 162);
            classmates.add(addClassmate("frog", 300, 1040));
            classmates.add(addClassmate("panda", 1470, 1040));
        }

        addPicture("assets/winnings_plaque.png", 520, 290, 880, 192);
        JLabel winnings = new JLabel(String.format("Winnings: %,d", logic.getTotalWinnings()),
                SwingConstants.CENTER);
        winnings.setForeground(Color.YELLOW);
        place(winnings, 552, 306, 800, highScorePlace > 0 ? 96 : 144, 56);

        if (highScorePlace > 0) {
            JLabel highScore = new JLabel("New high score! #" + highScorePlace, SwingConstants.CENTER);
            highScore.setForeground(Color.WHITE);
            place(highScore, 552, 390, 800, 52, 36);
        }

        place(new ArtButton("assets/button_play_again.png", "", parent::startRun),
                725, 780, 469, 133, 40);
        place(new ArtButton("assets/button_main_menu.png", "", () -> {
            Sound.comingFromGame = true;
            parent.switchTo(GameWindow.CARD_MAINMENU);
        }), 732, 925, 455, 133, 40);
        refreshScreen();
    }

    @Override
    protected void animate(double t) {
        for (int i = 0; i < classmates.size(); i++) {
            double turn = t - i * 0.2; // one after the other
            if (logic.isWon()) {
                classmates.get(i).dy = turn < 0 ? 0 : hop(turn % 1.2, 64);
            } else if (logic.hasWalkedAway()) {
                classmates.get(i).dy = hop(turn - 0.3, 48);
            }
        }
        if (!logic.isWon() && !logic.hasWalkedAway()) {
            // A bolt every five seconds, with thunder as it appears
            boolean flash = t % 5 > 1 && t % 5 < 1.25;
            if (flash && !lightning) Sound.playSFX("assets/thunder.wav");
            lightning = flash;
        }
        if (trophy != null) trophy.dy = snap(Math.sin(t * 3) * 12);
    }

    @Override
    protected void paintSky(Graphics2D g, double t) {
        if (logic.isWon() || logic.hasWalkedAway()) Sky.paint(g, t);
    }

    @Override
    protected void paintEffects(Graphics2D g, double t) {
        if (logic.isWon()) {
            Confetti.fall(g, t);
        } else if (!logic.hasWalkedAway()) {
            paintRain(g, t);
            if (lightning) paintLightning(g);
        }
    }

    private static void paintRain(Graphics2D g, double t) {
        g.setColor(RAIN);
        Random random = new Random(5);
        for (int i = 0; i < 150; i++) {
            int startY = random.nextInt(1080);
            int speed = 700 + random.nextInt(400);
            double y = (startY + t * speed) % 1080;
            double x = random.nextInt(2100) - y * 0.15;
            g.fillRect(snap(x), snap(y), PIXEL, PIXEL * 2);
            g.fillRect(snap(x) - PIXEL, snap(y) + PIXEL * 2, PIXEL, PIXEL);
        }
    }

    private static void paintLightning(Graphics2D g) {
        g.setColor(LIGHTNING);
        int[][] blocks = {{464, 368}, {448, 400}, {464, 432}, {448, 464}, {440, 496}};
        for (int[] b : blocks) g.fillRect(b[0], b[1], PIXEL * 3, PIXEL * 4);
    }
}
