package ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import utils.Sound;

public class HelperPanel extends JPanel{
    private static final String BACKGROUND = "assets/splash.png";
    private Image bgImage;
    private GameScreenPanel parent;
    private static final String BTN_H1 = "assets/helper1.png";
    private static final String BTN_H2 = "assets/helper2.png";
    private static final String BTN_H3 = "assets/helper3.png";
    private static final String BTN_H4 = "assets/helper4.png";
    private static final String BTN_H5 = "assets/helper5.png";
    private JButton helper1Button;
    private JButton helper2Button;
    private JButton helper3Button;
    private JButton helper4Button;
    private JButton helper5Button;

    public HelperPanel(GameScreenPanel parent){
        this.parent = parent;
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon bgIc = new ImageIcon(utils.AssetPath.path(BACKGROUND));
        if (bgIc.getIconWidth() > 0) bgImage = bgIc.getImage().getScaledInstance(screen.width, screen.height, Image.SCALE_SMOOTH);

        helper1Button = makeImageButton(BTN_H1);
        helper2Button = makeImageButton(BTN_H2);
        helper3Button = makeImageButton(BTN_H3);
        helper4Button = makeImageButton(BTN_H4);
        helper5Button = makeImageButton(BTN_H5);

        JButton[] buttons = {helper1Button, helper2Button, helper3Button, helper4Button, helper5Button};
        for (JButton button : buttons) {
            HelpersUI.addHoverSFX(button, "assets/Hover.wav");
            HelpersUI.addLightenOnHover(button, 1.25f);
        }

        JPanel btnContainer = new JPanel();
        btnContainer.setOpaque(false);
        btnContainer.add(helper1Button);
        btnContainer.add(helper2Button);
        btnContainer.add(helper3Button);
        btnContainer.add(helper4Button);
        btnContainer.add(helper5Button);
        setLayout(new BorderLayout());
        add(btnContainer, BorderLayout.SOUTH);
        initializeButtonListeners();
    }

    public void refresh(){
        int usageCounters[] = parent.getModel().getHelperUsage();
        helper1Button.setEnabled(usageCounters[0] < 2);
        helper2Button.setEnabled(usageCounters[1] < 2);
        helper3Button.setEnabled(usageCounters[2] < 2);
        helper4Button.setEnabled(usageCounters[3] < 2);
        helper5Button.setEnabled(usageCounters[4] < 2);
    }

    private void initializeButtonListeners(){
        helper1Button.addActionListener(e -> selectHelper(0));
        helper2Button.addActionListener(e -> selectHelper(1));
        helper3Button.addActionListener(e -> selectHelper(2));
        helper4Button.addActionListener(e -> selectHelper(3));
        helper5Button.addActionListener(e -> selectHelper(4));
    }

    private void selectHelper(int index) {
        Sound.playSFX("assets/Clicked.wav");
        parent.getGameLogic().selectHelper(index);
        parent.onHelperSelected();
    }

    private JButton makeImageButton(String imagePath) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon rawIcon = new ImageIcon(utils.AssetPath.path(imagePath));
        int newWidth = (int) (screen.width * 0.10);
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
    }
}
