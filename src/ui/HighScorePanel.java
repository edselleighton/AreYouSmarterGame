// Shows the high scores (saving and loading them is still to do)
package ui;

import java.awt.*;
import javax.swing.*;

public class HighScorePanel extends HillsScreen {

    private final Picture trophy;
    private final Picture duck;

    public HighScorePanel(GameWindow parent) {
        super(parent);
        addPicture("assets/window_high_scores.png", 360, 130, 1200, 656);
        trophy = addPicture("assets/trophy.png", 824, 330, 272, 240);
        duck = addClassmate("duck", 1740, 1040);

        JLabel message = new JLabel("Coming soon!", SwingConstants.CENTER);
        message.setForeground(new Color(21, 7, 86));
        place(message, 440, 620, 1030, 90, 52);

        addBackButton(GameWindow.CARD_MENUOPTIONS);
    }

    @Override
    protected void animate(double t) {
        trophy.dy = snap(Math.sin(t * 3) * 12);
        duck.dy = hop(t % 5 - 1, 48);
    }
}
