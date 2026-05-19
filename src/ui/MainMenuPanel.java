package ui;

import utils.Sound;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MainMenuPanel extends JPanel {
    private final GameWindow parent;
    private static final String BACKGROUND = "assets/splash.png";
    private static final String BTN_START = "assets/START.png";
    private static final String BTN_MENU = "assets/MENU.png";
    private static final String BTN_EXIT = "assets/EXIT.png";
    private static final String CLOUD = "assets/Cloud.png";
    private Image bgImage;
    private Image cloudImage;

    public MainMenuPanel(GameWindow parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        setOpaque(false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        ImageIcon bgIc = new ImageIcon(utils.AssetPath.path(BACKGROUND));
        if (bgIc.getIconWidth() > 0) bgImage = bgIc.getImage().getScaledInstance(screen.width, screen.height, Image.SCALE_SMOOTH);

        ImageIcon cloudIc = new ImageIcon(utils.AssetPath.path(CLOUD));
        if (cloudIc.getIconWidth() > 0) {
            int cloudWidth = (int) (screen.width * 0.30);
            int cloudHeight = (int) ((double) cloudIc.getIconHeight() / cloudIc.getIconWidth() * cloudWidth);
            cloudImage = cloudIc.getImage().getScaledInstance(cloudWidth, cloudHeight, Image.SCALE_SMOOTH);
        }

        JPanel menuBox = new JPanel();
        menuBox.setOpaque(false);
        menuBox.setLayout(new BoxLayout(menuBox, BoxLayout.Y_AXIS));

        JButton playBtn = makeImageButton(BTN_START);
        JButton menuBtn = makeImageButton(BTN_MENU);
        JButton exitBtn = makeImageButton(BTN_EXIT);
        JButton[] buttons = {playBtn, menuBtn, exitBtn};
        for (JButton button : buttons) {
            HelpersUI.addHoverSFX(button, "assets/Hover.wav");
            HelpersUI.addLightenOnHover(button, 1.25f);
        }

        playBtn.addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            parent.switchTo(GameWindow.CARD_NAMEENTRY);
            HelpersUI.fadeInComponent(parent.getScreen(GameWindow.CARD_NAMEENTRY), 18, 0.06f, null);
        });
        menuBtn.addActionListener(e -> {
            parent.switchTo(GameWindow.CARD_MENUOPTIONS);
            HelpersUI.fadeInComponent(parent.getScreen(GameWindow.CARD_MENUOPTIONS), 18, 0.06f, null);
            Sound.playSFX("assets/Clicked.wav");
        });
        exitBtn.addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            System.exit(0);
        });

        menuBox.add(playBtn);
        menuBox.add(Box.createRigidArea(new Dimension(0, 20)));
        menuBox.add(menuBtn);
        menuBox.add(Box.createRigidArea(new Dimension(0, 20)));
        menuBox.add(exitBtn);
        add(menuBox);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (!Sound.comingFromGame) return;
                Sound.comingFromGame = false;
                Sound.stopBGM();
                Sound.isMenuMusicPlaying = false;
                Sound.playBGM("assets/BgMusic.wav");
            }
        });
    }

    private JButton makeImageButton(String imagePath) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon rawIcon = new ImageIcon(utils.AssetPath.path(imagePath));
        int newWidth = (int) (screen.width * 0.20);
        int newHeight = (int) ((double) rawIcon.getIconHeight() / rawIcon.getIconWidth() * newWidth);
        Image scaledImg = rawIcon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        JButton btn = new JButton(new ImageIcon(scaledImg));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setPreferredSize(new Dimension(newWidth, newHeight));
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
        if (cloudImage != null) {
            int cloudW = cloudImage.getWidth(this);
            g.drawImage(cloudImage, (int) (getWidth() * 0.03), (int) (getHeight() * 0.05), this);
            g.drawImage(cloudImage, getWidth() - cloudW - (int) (getWidth() * 0.03), (int) (getHeight() * 0.09), this);
        }
    }
}
