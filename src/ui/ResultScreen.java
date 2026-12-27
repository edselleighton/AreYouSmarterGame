// End game summary class
package ui;

import Utils.Sound;
import core.GameLogic;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class ResultScreen extends ArtPanel {

    private static final String HILLS = "assets/hills_background.png";
    private static final String STORM = "assets/storm_background.png";

    private final GameWindow parent;
    private final GameLogic logic;

    private final List<Picture> classmates = new ArrayList<>();
    private Picture lettering;
    private Picture trophy; // null unless the player won
    private int bolts; // lightning strikes so far

    public ResultScreen(GameWindow parent, GameLogic logic) {
        this.parent = parent;
        this.logic = logic;
    }

    // highScorePlace is 0 when the run didn't make the high scores
    public void refresh(int highScorePlace) {
        classmates.clear();
        trophy = null;
        bolts = 0;

        if (logic.isWon()) {
            Sound.playSFX("assets/win.wav");
            clearScreen(HILLS);
            lettering = addPicture("assets/lettering_you_win.png", 564, 70, 792, 162);
            classmates.add(addClassmate("cat", 170, 1040));
            classmates.add(addClassmate("frog", 450, 1040));
            classmates.add(addClassmate("bunny", 1470, 1040));
            classmates.add(addClassmate("duck", 1750, 1040));
            trophy = addPicture("assets/trophy.png", 824, 510, 272, 240);
        } else if (logic.hasWalkedAway()) {
            Sound.playSFX("assets/walk_away.wav");
            clearScreen(HILLS);
            lettering = addPicture("assets/lettering_you_walked_away.png", 248, 70, 1424, 144);
            classmates.add(addClassmate("bunny", 300, 1040));
            classmates.add(addClassmate("cat", 1470, 1040));
        } else {
            Sound.playSFX("assets/game_over.wav");
            clearScreen(STORM);
            lettering = addPicture("assets/lettering_game_over.png", 474, 70, 972, 162);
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
        if (logic.isWon() || logic.hasWalkedAway()) animateParty(t);
        else animateStorm(t);
    }

    private void animateParty(double t) {
        double pause = logic.isWon() ? 1.2 : 3; // between hops
        for (int i = 0; i < classmates.size(); i++) {
            double turn = t - 0.3 - i * 0.2; // one after the other
            classmates.get(i).dy = turn < 0 ? 0 : hop(turn % pause, logic.isWon() ? 64 : 48);
        }
        lettering.dy = snap(Math.sin(t * 2) * 12);
        if (trophy != null) trophy.dy = snap(Math.sin(t * 3) * 12);
    }

    // Thunder shakes the lettering and makes the classmates jump
    private void animateStorm(double t) {
        if (Storm.boltsBy(t) > bolts) {
            bolts = Storm.boltsBy(t);
            Sound.playSFX("assets/thunder.wav");
        }
        double sinceBolt = Storm.sinceBolt(t);
        lettering.dx = shake(sinceBolt, 24);
        for (Picture classmate : classmates) classmate.dy = hop(sinceBolt, 32);
    }

    @Override
    protected void paintSky(Graphics2D g, double t) {
        if (!logic.isWon() && !logic.hasWalkedAway()) {
            Storm.paint(g, t);
            return;
        }
        Sky.stars(g, t);
        if (logic.isWon()) Fireworks.paint(g, t);
        WindyHills.paint(g, t);
    }

    @Override
    protected void paintEffects(Graphics2D g, double t) {
        if (logic.isWon()) Confetti.fall(g, t);
        else if (!logic.hasWalkedAway()) Storm.rain(g, t);
    }
}
