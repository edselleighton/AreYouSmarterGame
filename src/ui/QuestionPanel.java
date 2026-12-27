package ui;

import Utils.Sound;
import core.GameLogic;
import core.Helper;
import core.Question;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

// Classroom screen for picking a classmate and answering a question
public class QuestionPanel extends ArtPanel {

    private static final String BACKGROUND = "assets/classroom_background.png";
    private static final String QUESTION_WINDOW = "assets/question_window.png";
    private static final String PICK_WINDOW = "assets/pick_window.png";

    private static final String ANSWER = "assets/answer_normal.png";
    private static final String ANSWER_CORRECT = "assets/answer_correct.png";
    private static final String ANSWER_WRONG = "assets/answer_wrong.png";

    private static final String BTN_PICK = "assets/button_small.png";
    private static final String BTN_PEEK = "assets/button_peek.png";
    private static final String BTN_COPY = "assets/button_copy.png";
    private static final String BTN_WALK_AWAY = "assets/button_walk_away_amount.png";
    private static final String BTN_NEXT = "assets/button_next.png";
    private static final String BADGE_SAVE = "assets/button_save.png";

    private static final Map<String, String> CLASSMATES = Map.of(
            "A", "cat",
            "B", "frog",
            "C", "bunny",
            "D", "panda",
            "E", "duck");

    private static final Color INK = new Color(21, 7, 86);
    private static final Color MESSAGE = new Color(144, 3, 173);

    private static final int COPY_SOUND_MS = 400;

    private static final float USED_UP = 0.35f;

    private final GameWindow parent;
    private final GameLogic logic;

    private final JLabel statusLabel = new JLabel();
    private final JTextArea textArea = new JTextArea();
    private final JLabel messageLabel = new JLabel();
    private final List<ArtButton> answers = new ArrayList<>();
    private final List<ArtButton> actions = new ArrayList<>();
    private Picture saveBadge;

    // For the animations
    private final Map<ArtButton, Classmate> pickable = new HashMap<>();
    private Classmate helperPicture;  // null on the final question
    private ArtButton chosen;         // null until the player answers
    private boolean chosenRight;
    private double answeredAt;

    public QuestionPanel(GameWindow parent, GameLogic logic) {
        this.parent = parent;
        this.logic = logic;

        statusLabel.setForeground(Color.WHITE);
        messageLabel.setForeground(MESSAGE);

        textArea.setEditable(false);
        textArea.setFocusable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setOpaque(false);
        textArea.setForeground(INK);
    }

    private void startScreen() {
        clearScreen(BACKGROUND);
        answers.clear();
        actions.clear();
        pickable.clear();
        helperPicture = null;
        chosen = null;
    }

    public void showHelperPick() {
        startScreen();
        addPicture(PICK_WINDOW, 160, 72, 1600, 272);
        updateStatus();
        place(statusLabel, 200, 88, 1330, 96, 32);
        placeText("Pick a classmate to help you with the next 2 questions.", 296, 236, 1400, 72, 38);

        for (Helper helper : logic.getHelpers()) {
            // Each classmate keeps their own spot, so gaps show who has already helped
            int x = 320 + (helper.getName().charAt(0) - 'A') * 320;
            Runnable pick = () -> {
                Sound.playSFX("assets/pick_classmate.wav");
                logic.assignNewHelper(helper);
                parent.nextStep();
            };
            ArtButton btn = new ArtButton(BTN_PICK, helper.getName(), pick);
            place(btn, x - 120, 950, 240, 104, 48);
            pickable.put(btn, addClassmate(CLASSMATES.get(helper.getName()), x, 940));
        }
        refreshScreen();
    }

    public void showQuestion() {
        Question question = logic.getCurrentQuestion();
        boolean lifelines = !logic.isFinalQuestion();

        if (!lifelines) Sound.playSFX("assets/final_question.wav");
        startScreen();
        addPicture(QUESTION_WINDOW, 328, 56, 1264, 528);
        updateStatus();
        place(statusLabel, 368, 72, 1020, 96, 32);
        placeText(question.getQuestionText(), 456, 212, 1080, 268, 44);
        messageLabel.setText(lifelines
                ? "Classmate " + logic.getCurrentHelper().getName() + " is helping you."
                : "Final question: no lifelines!");
        place(messageLabel, 456, 492, 1080, 56, 30);

        String[] options = question.getOptions();
        for (int i = 0; i < options.length; i++) {
            int index = i;
            ArtButton btn = new ArtButton(ANSWER, options[i], () -> submit(index, 0));
            answers.add(btn);
            place(btn, 328 + (i % 2) * 640, 608 + (i / 2) * 124, 624, 112, 42);
        }

        if (lifelines) {
            helperPicture = addClassmate(CLASSMATES.get(logic.getCurrentHelper().getName()), 1764, 1020);

            ArtButton peekBtn = new ArtButton(BTN_PEEK, "", () -> {
                Sound.playSFX("assets/peek.wav");
                messageLabel.setText("Classmate " + logic.getCurrentHelper().getName()
                        + " answered: " + options[logic.peek()]);
                actions.get(0).setUsedUp(true);
                refreshScreen();
            });
            peekBtn.setUsedUp(!logic.canPeek());
            placeAction(peekBtn, 120, 910, 336, 133);

            ArtButton copyBtn = new ArtButton(BTN_COPY, "", () -> {
                Sound.playSFX("assets/copy.wav");
                submit(logic.copy(), COPY_SOUND_MS);
            });
            copyBtn.setUsedUp(!logic.canCopy());
            placeAction(copyBtn, 480, 910, 336, 133);

            // Save works by itself, so this is a badge: bright while ready, faded once used
            saveBadge = addPicture(BADGE_SAVE, 840, 910, 336, 133);
            if (!logic.canSave()) saveBadge.alpha = USED_UP;
        }
        if (logic.getTotalWinnings() > 0) {
            ArtButton walkBtn = new ArtButton(BTN_WALK_AWAY,
                    String.format("%,d", logic.getTotalWinnings()), () -> {
                logic.walkAway();
                parent.nextStep();
            });
            walkBtn.setForeground(Color.YELLOW);
            walkBtn.setTextCenterY(0.65);
            placeAction(walkBtn, 1200, 885, 420, 174);
        }
        refreshScreen();
    }

    // Placed first and filled after: text set before it is on the screen gets its lines broken
    // for the wrong display scale, and long ones are cut off
    private void placeText(String text, int x, int y, int w, int h, int fontSize) {
        place(textArea, x, y, w, h, fontSize);
        textArea.setText(text);
    }

    private void placeAction(ArtButton btn, int x, int y, int w, int h) {
        actions.add(btn);
        place(btn, x, y, w, h, 42);
    }

    // soundDelayMs lets the copy sound finish before the result is heard
    private void submit(int index, int soundDelayMs) {
        Question question = logic.getCurrentQuestion();
        GameLogic.Outcome outcome = logic.answer(index);
        String answer = question.getOptions()[index];

        String sound;
        switch (outcome) {
            case CORRECT:
                sound = "assets/correct.wav";
                messageLabel.setText("\"" + answer + "\" is correct!");
                break;
            case SAVED:
                sound = "assets/save.wav";
                saveBadge.alpha = USED_UP;
                messageLabel.setText("\"" + answer + "\" is wrong, but Save kept you in the game!");
                break;
            default:
                sound = "assets/wrong.wav";
                messageLabel.setText("\"" + answer + "\" is wrong.");
        }
        playAfter(soundDelayMs, sound);

        for (int i = 0; i < answers.size(); i++) {
            ArtButton btn = answers.get(i);
            btn.setEnabled(false);
            if (question.isCorrect(i)) btn.setArt(ANSWER_CORRECT);
            else if (i == index) btn.setArt(ANSWER_WRONG);
        }

        chosen = answers.get(index);
        chosenRight = outcome == GameLogic.Outcome.CORRECT;
        answeredAt = seconds();

        actions.forEach(this::removePlaced);
        actions.clear();
        placeAction(new ArtButton(BTN_NEXT, "", parent::nextStep), 1206, 896, 384, 152);
        statusLabel.setText(String.format("Winnings: %,d", logic.getTotalWinnings()));
        refreshScreen();
    }

    private static void playAfter(int delayMs, String sound) {
        Timer timer = new Timer(delayMs, e -> Sound.playSFX(sound));
        timer.setRepeats(false);
        timer.start();
    }

    @Override
    protected void animate(double t) {
        // The classmate you point at hops
        pickable.forEach((btn, classmate) ->
                classmate.dy = btn.getModel().isRollover() ? hop(t % 0.7, 40) : 0);

        if (chosen == null) return;
        double since = t - answeredAt;
        if (chosenRight) {
            if (helperPicture != null) helperPicture.dy = hop(since, 64) + hop(since - 0.5, 40);
        } else {
            int dx = shake(since, 32);
            nudge(chosen, dx);
            if (helperPicture != null) helperPicture.dx = dx;
        }
    }

    // Confetti bursts out from behind a right answer
    @Override
    protected void paintEffects(Graphics2D g, double t) {
        if (chosen == null || !chosenRight) return;
        double since = t - answeredAt;
        if (since > 1.2) return;
        int column = answers.indexOf(chosen) % 2;
        int row = answers.indexOf(chosen) / 2;
        Confetti.burst(g, 640 + column * 640, 664 + row * 124, since);
    }

    private void updateStatus() {
        statusLabel.setText(String.format("Question %d of %d   Playing for: %,d   Winnings: %,d",
                logic.getQuestionNumber(), GameLogic.TOTAL_QUESTIONS,
                logic.getCurrentPrize(), logic.getTotalWinnings()));
    }
}
