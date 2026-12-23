package ui;

import Utils.Sound;
import core.Category;
import core.GameLogic;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;

public class GameScreenPanel extends JPanel {

    private final GameWindow parent;
    private final GameLogic logic;
    private final Map<Category, JButton> subjectButtons = new EnumMap<>(Category.class);

    private static final String BACKGROUND = "assets/ChooseSub_BG.png";

    private static final String BTN_HISTORY = "assets/History.png";
    private static final String BTN_GUESS = "assets/GuessthePara.png";
    private static final String BTN_TRUEFALSE = "assets/TrueFalse.png";
    private static final String BTN_SNIPPETS = "assets/CodeSnip.png";

    private static final String BTN_BACK = "assets/BACK.png";
    private static final String CHARLIE = "assets/charlie.png";

    private Image bgImage;
    private Image charlieImage;

    public GameScreenPanel(GameWindow parent, GameLogic logic) {
        this.parent = parent;
        this.logic = logic;

        setOpaque(false);
        setLayout(new BorderLayout());

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        ImageIcon bgIc = new ImageIcon(BACKGROUND);
        if (bgIc.getIconWidth() > 0) {
            bgImage = bgIc.getImage().getScaledInstance(
                    screen.width, screen.height, Image.SCALE_SMOOTH);
        }

        // CHARLIE at 1.6x size
        ImageIcon charlieIcon = new ImageIcon(CHARLIE);
        charlieImage = charlieIcon.getImage().getScaledInstance(
                (int)(charlieIcon.getIconWidth() * 2),
                (int)(charlieIcon.getIconHeight() * 2),
                Image.SCALE_SMOOTH
        );

        // This panel centers the subject grid on the screen
        JPanel middleContainer = new JPanel(new GridBagLayout());
        middleContainer.setOpaque(false);

        middleContainer.setBorder(BorderFactory.createEmptyBorder(0, -160, -80, 0));

        // This panel contains the buttons (2×2)
        JPanel centerPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); 

        centerPanel.add(makeLargeButton(BTN_HISTORY, Category.HISTORY));
        centerPanel.add(makeLargeButton(BTN_GUESS, Category.GUESS_THE_PARADIGM));
        centerPanel.add(makeLargeButton(BTN_TRUEFALSE, Category.TRUE_OR_FALSE));
        centerPanel.add(makeLargeButton(BTN_SNIPPETS, Category.CODE_SNIPPETS));

        // Add centerPanel into the middleContainer
        middleContainer.add(centerPanel);

        // Plain text button until Random Choice has its own artwork
        JButton randomBtn = new JButton("RANDOM CHOICE");
        randomBtn.setFont(new Font(Font.MONOSPACED, Font.BOLD, 26));
        randomBtn.setFocusPainted(false);
        addSubjectAction(randomBtn, Category.RANDOM_CHOICE);
        GridBagConstraints below = new GridBagConstraints();
        below.gridy = 1;
        middleContainer.add(randomBtn, below);

        // Add middleContainer to the screen CENTER
        add(middleContainer, BorderLayout.CENTER);

        
        // BOTTOM — BACK BUTTON
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        JButton backBtn = makeSmallButton(BTN_BACK, "BACK");
        HelpersUI.addLightenOnHover(backBtn, 1.25f);
        HelpersUI.addHoverSFX(backBtn, "assets/Hover.wav");
        
        backBtn.addActionListener(e -> {
            Sound.comingFromGame = true;
            parent.switchTo(GameWindow.CARD_MAINMENU);
            HelpersUI.fadeInComponent(parent.getScreen(GameWindow.CARD_MAINMENU),
                    18, 0.06f, null);
            Sound.playSFX("assets/Clicked.wav");
            
        });

        bottom.add(backBtn, BorderLayout.WEST);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        add(bottom, BorderLayout.SOUTH);
    }

    private JButton makeLargeButton(String path, Category category) {
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(
                (int)(icon.getIconWidth() * 1.4),
                (int)(icon.getIconHeight() * 1.4),
                Image.SCALE_SMOOTH);

        JButton btn = new JButton(new ImageIcon(scaled));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);

        HelpersUI.addLightenOnHover(btn, 1.25f);

        addSubjectAction(btn, category);

        return btn;
    }

    private void addSubjectAction(JButton btn, Category category) {
        subjectButtons.put(category, btn);
        btn.addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            logic.startQuestion(category);
            parent.showQuestion();
        });
    }

    // Grey out subjects that have been used up
    public void refresh() {
        subjectButtons.forEach((category, btn) -> btn.setEnabled(logic.canUseCategory(category)));
        repaint();
    }

    private JButton makeSmallButton(String path, String actionName) {
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(
                (int)(icon.getIconWidth() * 0.55),
                (int)(icon.getIconHeight() * 0.55),
                Image.SCALE_SMOOTH);

        JButton btn = new JButton(new ImageIcon(scaled));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);

        HelpersUI.addLightenOnHover(btn, 1.25f);

        btn.addActionListener(e ->
                Sound.playSFX("assets/Clicked.wav")
        );

        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (bgImage != null)
            g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);

        // Run status, inside the blue title bar of the background art
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, getHeight() / 32));
        g.drawString(String.format("Question %d of %d   Winnings: %,d",
                logic.getQuestionNumber(), GameLogic.TOTAL_QUESTIONS, logic.getTotalWinnings()),
                (int) (getWidth() * 0.16), (int) (getHeight() * 0.13));

        if (charlieImage != null) {
            int w = charlieImage.getWidth(null);
            int h = charlieImage.getHeight(null);

            g.drawImage(charlieImage,
                    getWidth() - w - 40,
                    getHeight() - h - 0,
                    this
            );
        }
    }
}
