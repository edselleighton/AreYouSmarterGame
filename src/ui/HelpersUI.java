package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import javax.swing.*;

public class HelpersUI {

    //function: throb effect
    public static Timer createSimpleTextThrob(JLabel label, int delayMs, float minScale, float maxScale) {
        if (label == null) return null;

        final float[] scale = {1f};
        final boolean[] shrinking = {true};

        Icon baseIcon = label.getIcon();

        Timer timer = new Timer(delayMs, ev -> {

            if (shrinking[0]) {
                scale[0] -= 0.01f;
                if (scale[0] <= minScale) shrinking[0] = false;
            } else {
                scale[0] += 0.01f;
                if (scale[0] >= maxScale) shrinking[0] = true;
            }

            if (baseIcon instanceof ImageIcon) {
                Image baseImg = ((ImageIcon) baseIcon).getImage();
                int w = Math.max(1, (int) (baseImg.getWidth(null) * scale[0]));
                int h = Math.max(1, (int) (baseImg.getHeight(null) * scale[0]));
                Image scaled = baseImg.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaled));
            } else {
                Font f = label.getFont();
                label.setFont(f.deriveFont(f.getSize2D() * scale[0]));
            }

            label.revalidate();
            label.repaint();
        });

        timer.start();
        return timer;
    }

    //function: lighten image
    public static BufferedImage lighten(BufferedImage image, float brightness) {

        BufferedImage buff = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = buff.createGraphics();
        g.drawImage(image, 0, 0, null);
        g.dispose();

        float[] brightArr = {brightness, brightness, brightness, 1f};
        float[] offsetArr = {0, 0, 0, 0};

        return new RescaleOp(brightArr, offsetArr, null).filter(buff, null);
    }

    //function: hover sfx (delayed)
    public static void addHoverSFX(JButton button, String soundPath) {

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            private Timer hoverTimer;

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {

                hoverTimer = new Timer(400, ev -> {
                    Utils.Sound.playSFX(soundPath);
                    hoverTimer.stop();
                });

                hoverTimer.setRepeats(false);
                hoverTimer.start();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {

                if (hoverTimer != null && hoverTimer.isRunning()) {
                    hoverTimer.stop();
                }
            }
        });
    }
}

