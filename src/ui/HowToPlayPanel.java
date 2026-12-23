package ui;

import java.awt.*;
import javax.swing.*;

public class HowToPlayPanel extends HillsScreen {

    private static final Color INK = new Color(21, 7, 86);
    private static final int WINDOW_X = 200;
    private static final int WINDOW_Y = 60;
    private static final int ROW_HEIGHT = 86;

    private int row = 0;

    public HowToPlayPanel(GameWindow parent) {
        super(parent);
        addPicture("assets/window_how_to_play.png", WINDOW_X, WINDOW_Y, 1520, 816);

        addRow("assets/trophy.png", 82, "Answer 10 questions and a final one to reach 1,000,000!");
        addRow("assets/icon_subject.png", 76, "Pick a subject for each question. Each works twice.");
        addRow("assets/icon_classmate.png", 76, "Pick a new classmate to help you every 2 questions.");
        addRow("assets/button_peek.png", 192, "See your classmate's answer, then choose your own.");
        addRow("assets/button_copy.png", 192, "Lock in your classmate's answer.");
        addRow("assets/button_save.png", 192, "Forgives your first miss, except on the final question.");
        addRow("assets/button_walk_away.png", 248, "Leave with your winnings. A miss loses them all!");

        addBackButton(GameWindow.CARD_MENUOPTIONS);
    }

    private void addRow(String picture, int width, String text) {
        int y = WINDOW_Y + 164 + row++ * ROW_HEIGHT;
        addPicture(picture, WINDOW_X + 160 - width / 2, y, width, 72);
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        place(label, WINDOW_X + 310, y, 1160, 72, 36);
    }
}
