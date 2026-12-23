package ui;

import Utils.Sound;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

// Button drawn from an image, with optional text on top. ArtPanel sets its size.
public class ArtButton extends JButton {

    private Image art;
    private Image hoverArt;
    private boolean dimmed;
    private double textCenterY = 0.47; // middle of the button face, above its bottom edge

    public ArtButton(String artPath, String text, Runnable action) {
        super(text);
        setArt(artPath);
        setForeground(Color.WHITE);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        HelpersUI.addHoverSFX(this, "assets/Hover.wav");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { repaint(); }
        });
        addActionListener(e -> {
            Sound.playSFX("assets/Clicked.wav");
            action.run();
        });
    }

    public final void setArt(String artPath) {
        ImageIcon icon = new ImageIcon(artPath);
        art = icon.getImage();
        hoverArt = HelpersUI.lightenIcon(icon, 1.2f).getImage();
        repaint();
    }

    // Where the text sits, from 0 (top) to 1 (bottom)
    public void setTextCenterY(double textCenterY) {
        this.textCenterY = textCenterY;
    }

    // A used-up button: can't be clicked and looks faded
    public void setUsedUp(boolean usedUp) {
        setEnabled(!usedUp);
        dimmed = usedUp;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        ArtPanel.smooth(g2);
        if (dimmed) g2.setComposite(AlphaComposite.SrcOver.derive(0.35f));
        boolean hovered = isEnabled() && getModel().isRollover();
        g2.drawImage(hovered ? hoverArt : art, 0, 0, getWidth(), getHeight(), null);

        FontMetrics fm = g2.getFontMetrics(getFont());
        g2.setFont(getFont());
        g2.setColor(getForeground());
        g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                (int) (getHeight() * textCenterY) + (fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
