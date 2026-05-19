package ui;

import core.GameModel;
import java.awt.*;
import javax.swing.*;
import utils.Sound;

public class ResultScreen extends JPanel {
    private static final String BACKGROUND = "assets/Background_2.png";
    private final GameWindow parent;
    private Image bgImage;
    private JLabel outcomeLabel;
    private JLabel nameLabel;
    private JLabel scoreLabel;
    private JLabel questionsLabel;

    public ResultScreen(GameWindow parent) {
        this.parent = parent;
        setOpaque(false);
        setLayout(new GridBagLayout());
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon bgIc = new ImageIcon(utils.AssetPath.path(BACKGROUND));
        if (bgIc.getIconWidth() > 0) bgImage = bgIc.getImage().getScaledInstance(screen.width, screen.height, Image.SCALE_SMOOTH);

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        outcomeLabel = label("Result", 36f);
        nameLabel = label("Player", 24f);
        scoreLabel = label("Score", 24f);
        questionsLabel = label("Questions", 24f);
        panel.add(outcomeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 18)));
        panel.add(nameLabel);
        panel.add(scoreLabel);
        panel.add(questionsLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 24)));

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        JButton retry = textButton("Retry");
        JButton menu = textButton("Menu");
        JButton highScores = textButton("High Scores");
        retry.addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            parent.switchTo(GameWindow.CARD_NAMEENTRY);
        });
        menu.addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            Sound.comingFromGame = true;
            parent.switchTo(GameWindow.CARD_MAINMENU);
        });
        highScores.addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            parent.switchTo(GameWindow.CARD_HIGHSCORES);
        });
        buttons.add(retry);
        buttons.add(menu);
        buttons.add(highScores);
        panel.add(buttons);
        add(panel);
    }

    public void showResult(GameModel model, String outcome) {
        outcomeLabel.setText(outcome);
        nameLabel.setText("Player: " + model.getPlayerName());
        scoreLabel.setText("Final winnings: " + model.getTotalWinnings());
        questionsLabel.setText("Questions answered: " + model.getAnsweredCount() + " / " + GameModel.MAX_QUESTIONS);
    }

    private JLabel label(String text, float size) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(GameWindow.customFont.deriveFont(Font.BOLD, size));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JButton textButton(String text) {
        JButton button = new JButton(text);
        button.setFont(GameWindow.customFont.deriveFont(18f));
        button.setFocusPainted(false);
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
    }
}
