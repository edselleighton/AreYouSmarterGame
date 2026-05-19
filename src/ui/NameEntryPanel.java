package ui;

import java.awt.*;
import javax.swing.*;
import utils.Sound;

public class NameEntryPanel extends JPanel {
    private static final String BACKGROUND = "assets/splash.png";

    private final GameWindow parent;
    private final JTextField nameField;
    private final JLabel statusLabel;
    private Image bgImage;

    public NameEntryPanel(GameWindow parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        setOpaque(false);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon bgIc = new ImageIcon(utils.AssetPath.path(BACKGROUND));
        if (bgIc.getIconWidth() > 0) {
            bgImage = bgIc.getImage().getScaledInstance(screen.width, screen.height, Image.SCALE_SMOOTH);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel title = new JLabel("Enter Player Name");
        title.setForeground(Color.WHITE);
        title.setFont(GameWindow.customFont.deriveFont(Font.BOLD, 32f));
        form.add(title, gbc);

        nameField = new JTextField(18);
        nameField.setFont(GameWindow.customFont.deriveFont(22f));
        nameField.addActionListener(e -> startGame());
        gbc.gridy++;
        form.add(nameField, gbc);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(255, 230, 90));
        statusLabel.setFont(GameWindow.customFont.deriveFont(16f));
        gbc.gridy++;
        form.add(statusLabel, gbc);

        JButton startButton = textButton("Start Game");
        startButton.addActionListener(e -> startGame());
        gbc.gridy++;
        gbc.gridwidth = 1;
        form.add(startButton, gbc);

        JButton backButton = textButton("Back");
        backButton.addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            statusLabel.setText(" ");
            parent.switchTo(GameWindow.CARD_MAINMENU);
        });
        gbc.gridx = 1;
        form.add(backButton, gbc);
        add(form);
    }

    private JButton textButton(String text) {
        JButton button = new JButton(text);
        button.setFont(GameWindow.customFont.deriveFont(18f));
        button.setFocusPainted(false);
        return button;
    }

    private void startGame() {
        String playerName = nameField.getText().trim();
        if (playerName.isEmpty()) {
            statusLabel.setText("Please enter your name before starting.");
            nameField.requestFocusInWindow();
            return;
        }

        Sound.playSFX("assets/Clicked.wav");
        statusLabel.setText(" ");
        parent.startGameWithPlayer(playerName);
        nameField.setText("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) {
            g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
