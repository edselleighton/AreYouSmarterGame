// Shows the five best runs
package ui;

import Utils.HighScores;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;

public class HighScorePanel extends HillsScreen {

    private static final Color INK = new Color(21, 7, 86);
    private static final Color BEST = new Color(144, 3, 173);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);
    private static final int ROW_HEIGHT = 88;

    private final HighScores highScores;
    private final JLabel[] winnings = new JLabel[HighScores.MAX_SCORES];
    private final JLabel[] dates = new JLabel[HighScores.MAX_SCORES];
    private final Picture trophy;
    private final Picture duck;

    public HighScorePanel(GameWindow parent, HighScores highScores) {
        super(parent);
        this.highScores = highScores;
        addPicture("assets/window_high_scores.png", 360, 130, 1200, 656);
        trophy = addPicture("assets/trophy.png", 1220, 394, 272, 240);
        duck = addClassmate("duck", 1740, 1040);

        for (int i = 0; i < HighScores.MAX_SCORES; i++) {
            Color color = i == 0 ? BEST : INK;
            int y = 294 + i * ROW_HEIGHT;
            addLabel(String.valueOf(i + 1), SwingConstants.LEFT, color, 430, y, 60, 48);
            winnings[i] = addLabel("", SwingConstants.RIGHT, color, 490, y, 290, 48);
            dates[i] = addLabel("", SwingConstants.RIGHT, color, 820, y, 340, 36);
        }
        refresh();

        addBackButton(GameWindow.CARD_MENUOPTIONS);
    }

    private JLabel addLabel(String text, int align, Color color, int x, int y, int w, int fontSize) {
        JLabel label = new JLabel(text, align);
        label.setForeground(color);
        place(label, x, y, w, ROW_HEIGHT, fontSize);
        return label;
    }

    public void refresh() {
        List<HighScores.Score> scores = highScores.getScores();
        for (int i = 0; i < HighScores.MAX_SCORES; i++) {
            boolean filled = i < scores.size();
            winnings[i].setText(filled ? String.format("%,d", scores.get(i).winnings()) : "---");
            dates[i].setText(filled ? DATE.format(scores.get(i).date()) : "");
        }
        refreshScreen();
    }

    @Override
    protected void animate(double t) {
        trophy.dy = snap(Math.sin(t * 3) * 12);
        duck.dy = hop(t % 5 - 1, 48);
    }
}
