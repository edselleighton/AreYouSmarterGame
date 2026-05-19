package ui;

import core.ScoreEntry;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import utils.Sound;

public class HighScorePanel extends JPanel {
    private final GameWindow parent;
    private static final String BACKGROUND = "assets/Background_2.png";
    private static final String BTN_BACK = "assets/BACK.png";
    private Image bgImage;
    private JPanel scoresPanel;

    public HighScorePanel(GameWindow parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setOpaque(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon bgIc = new ImageIcon(utils.AssetPath.path(BACKGROUND));
        if (bgIc.getIconWidth() > 0) bgImage = bgIc.getImage().getScaledInstance(screen.width, screen.height, Image.SCALE_SMOOTH);

        JLabel title = new JLabel("High Scores", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(GameWindow.customFont.deriveFont(Font.BOLD, 34f));
        title.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        scoresPanel = new JPanel();
        scoresPanel.setOpaque(false);
        scoresPanel.setLayout(new BoxLayout(scoresPanel, BoxLayout.Y_AXIS));
        add(scoresPanel, BorderLayout.CENTER);

        JButton backBtn = makeImageButton(BTN_BACK);
        HelpersUI.addLightenOnHover(backBtn, 1.25f);
        HelpersUI.addHoverSFX(backBtn, "assets/Hover.wav");
        backBtn.addActionListener(e -> {
            parent.switchTo(GameWindow.CARD_MENUOPTIONS);
            JComponent menu = parent.getScreen(GameWindow.CARD_MENUOPTIONS);
            HelpersUI.fadeInComponent(menu, 18, 0.06f, null);
            Sound.playSFX("assets/Clicked.wav");
        });

        JPanel bottomLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        bottomLeft.setOpaque(false);
        bottomLeft.add(backBtn);
        add(bottomLeft, BorderLayout.SOUTH);
        refreshScores();
    }

    public void refreshScores() {
        scoresPanel.removeAll();
        List<ScoreEntry> scores = parent.getHighScoreRepository().getHighscores();
        if (scores.isEmpty()) {
            scoresPanel.add(scoreLabel("No scores yet."));
        } else {
            for (int i = 0; i < scores.size(); i++) {
                ScoreEntry score = scores.get(i);
                scoresPanel.add(scoreLabel((i + 1) + ". " + score.getName() + " - " + score.getScore()));
            }
        }
        scoresPanel.revalidate();
        scoresPanel.repaint();
    }

    private JLabel scoreLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(GameWindow.customFont.deriveFont(24f));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        return label;
    }

    private JButton makeImageButton(String imagePath) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon rawIcon = new ImageIcon(utils.AssetPath.path(imagePath));
        int newWidth = (int) (screen.width * 0.15);
        int newHeight = (int)((double) rawIcon.getIconHeight() / rawIcon.getIconWidth() * newWidth);
        Image scaled = rawIcon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        JButton btn = new JButton(new ImageIcon(scaled));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
        else {
            g.setColor(Color.GRAY);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
