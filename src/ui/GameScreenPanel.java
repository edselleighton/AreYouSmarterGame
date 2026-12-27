package ui;

import Utils.Sound;
import core.Category;
import core.GameLogic;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;

// School hallway where the player chooses a subject
public class GameScreenPanel extends ArtPanel {

    private final GameLogic logic;
    private final Map<Category, ArtButton> subjectButtons = new EnumMap<>(Category.class);
    private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
    private final Picture charlie;
    private boolean leaving; // Back was pressed once, with winnings to lose

    public GameScreenPanel(GameWindow parent, GameLogic logic) {
        this.logic = logic;

        clearScreen("assets/hallway_background.png");
        addPicture("assets/window_subject.png", 400, 16, 1072, 912);
        charlie = addClassmate("charlie", 1700, 1040);

        statusLabel.setForeground(new Color(144, 3, 173));
        place(statusLabel, 424, 164, 1008, 48, 32);

        addSubject(parent, "assets/subject_history.png", Category.HISTORY);
        addSubject(parent, "assets/subject_guess_the_paradigm.png", Category.GUESS_THE_PARADIGM);
        addSubject(parent, "assets/subject_true_false.png", Category.TRUE_OR_FALSE);
        addSubject(parent, "assets/subject_code_snippets.png", Category.CODE_SNIPPETS);
        addSubject(parent, "assets/subject_random_choice.png", Category.RANDOM_CHOICE);

        place(new ArtButton("assets/button_back.png", "", () -> {
            if (logic.getTotalWinnings() > 0 && !leaving) {
                leaving = true;
                statusLabel.setText(String.format("Press Back again to leave and lose %,d",
                        logic.getTotalWinnings()));
                refreshScreen();
                return;
            }
            Sound.comingFromGame = true;
            parent.fadeTo(GameWindow.CARD_MAINMENU);
        }), 32, 915, 336, 133, 40);
    }

    private void addSubject(GameWindow parent, String art, Category category) {
        ArtButton btn = new ArtButton(art, "", () -> {
            Sound.playSFX("assets/pick_subject.wav");
            logic.startQuestion(category);
            parent.showQuestion();
        });
        place(btn, 440, 220 + subjectButtons.size() * 131, 976, 120, 40);
        subjectButtons.put(category, btn);
    }

    // Fade subjects that have been used up
    public void refresh() {
        leaving = false;
        subjectButtons.forEach((category, btn) -> btn.setUsedUp(!logic.canUseCategory(category)));
        statusLabel.setText(String.format("Question %d of %d   Winnings: %,d",
                logic.getQuestionNumber(), GameLogic.TOTAL_QUESTIONS, logic.getTotalWinnings()));
        refreshScreen();
    }

    // Charlie hops while the player points at a subject
    @Override
    protected void animate(double t) {
        boolean pointing = subjectButtons.values().stream()
                .anyMatch(btn -> btn.isEnabled() && btn.getModel().isRollover());
        charlie.dy = pointing ? hop(t % 0.7, 40) : 0;
    }
}
