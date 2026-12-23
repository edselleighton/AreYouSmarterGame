package ui;

import Utils.Sound;
import core.GameLogic;
import core.Helper;
import core.Question;
import java.awt.*;
import javax.swing.*;

// Plain screen for picking a classmate and answering a question
public class QuestionPanel extends JPanel {

    private static final Color PURPLE = new Color(72, 14, 125);
    private static final Color CORRECT = new Color(0, 150, 70);
    private static final Color WRONG = new Color(200, 0, 0);

    private final GameWindow parent;
    private final GameLogic logic;

    private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JTextArea textArea = new JTextArea();
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel choices = new JPanel();
    private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

    public QuestionPanel(GameWindow parent, GameLogic logic) {
        this.parent = parent;
        this.logic = logic;

        setBackground(PURPLE);
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 100, 40, 100));

        statusLabel.setFont(font(26));
        statusLabel.setForeground(Color.WHITE);
        messageLabel.setFont(font(24));
        messageLabel.setForeground(Color.WHITE);

        textArea.setEditable(false);
        textArea.setFocusable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(font(28));
        textArea.setBackground(Color.LIGHT_GRAY);
        textArea.setMargin(new Insets(30, 30, 30, 30));

        choices.setOpaque(false);
        actions.setOpaque(false);

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setOpaque(false);
        bottom.add(messageLabel, BorderLayout.NORTH);
        bottom.add(choices, BorderLayout.CENTER);
        bottom.add(actions, BorderLayout.SOUTH);

        add(statusLabel, BorderLayout.NORTH);
        add(textArea, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void showHelperPick() {
        clear("Pick a classmate to help you with the next 2 questions.");
        choices.setLayout(new GridLayout(1, 0, 15, 15));
        for (Helper helper : logic.getHelpers()) {
            choices.add(makeButton("Classmate " + helper.getName(), () -> {
                logic.assignNewHelper(helper);
                parent.nextStep();
            }));
        }
        refresh();
    }

    public void showQuestion() {
        Question question = logic.getCurrentQuestion();
        clear(question.getQuestionText());
        messageLabel.setText(logic.isFinalQuestion()
                ? "Final question: no lifelines!"
                : "Classmate " + logic.getCurrentHelper().getName() + " is helping you."
                    + (logic.canSave() ? " Save is ready." : ""));

        choices.setLayout(new GridLayout(0, 2, 15, 15));
        String[] options = question.getOptions();
        for (int i = 0; i < options.length; i++) {
            int index = i;
            choices.add(makeButton(options[i], () -> submit(index)));
        }

        if (!logic.isFinalQuestion()) {
            JButton peekBtn = makeButton("PEEK", null);
            peekBtn.setEnabled(logic.canPeek());
            peekBtn.addActionListener(e -> {
                peekBtn.setEnabled(false);
                messageLabel.setText("Classmate " + logic.getCurrentHelper().getName()
                        + " answered: " + options[logic.peek()]);
            });
            JButton copyBtn = makeButton("COPY", () -> submit(logic.copy()));
            copyBtn.setEnabled(logic.canCopy());
            actions.add(peekBtn);
            actions.add(copyBtn);
        }
        if (logic.getTotalWinnings() > 0) {
            actions.add(makeButton(String.format("WALK AWAY WITH %,d", logic.getTotalWinnings()), () -> {
                logic.walkAway();
                parent.nextStep();
            }));
        }
        refresh();
    }

    private void submit(int index) {
        Question question = logic.getCurrentQuestion();
        GameLogic.Outcome outcome = logic.answer(index);
        String answer = question.getOptions()[index];

        switch (outcome) {
            case CORRECT:
                messageLabel.setText("\"" + answer + "\" is correct!");
                break;
            case SAVED:
                messageLabel.setText("\"" + answer + "\" is wrong, but Save kept you in the game!");
                break;
            default:
                messageLabel.setText("\"" + answer + "\" is wrong.");
        }

        for (int i = 0; i < choices.getComponentCount(); i++) {
            Component button = choices.getComponent(i);
            button.setEnabled(false);
            if (question.isCorrect(i)) button.setBackground(CORRECT);
            else if (i == index) button.setBackground(WRONG);
        }

        actions.removeAll();
        actions.add(makeButton("NEXT", parent::nextStep));
        statusLabel.setText(String.format("Winnings: %,d", logic.getTotalWinnings()));
        refresh();
    }

    private void clear(String text) {
        statusLabel.setText(String.format("Question %d of %d   Playing for: %,d   Winnings: %,d",
                logic.getQuestionNumber(), GameLogic.TOTAL_QUESTIONS,
                logic.getCurrentPrize(), logic.getTotalWinnings()));
        textArea.setText(text);
        messageLabel.setText(" ");
        choices.removeAll();
        actions.removeAll();
    }

    private void refresh() {
        revalidate();
        repaint();
    }

    private static Font font(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }

    private static JButton makeButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(font(22));
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(12, 20, 12, 20));
        btn.addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            if (action != null) action.run();
        });
        return btn;
    }
}
