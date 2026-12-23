package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// Volume from 0 (off) to 5, drawn as growing blocks. Click, drag or use the arrow keys.
public class VolumeSlider extends JSlider {

    private static final int STEPS = 5;
    private static final Color OUTLINE = new Color(21, 7, 86);
    private static final Color EMPTY = new Color(196, 187, 255);

    private final Color fill;

    public VolumeSlider(int value, Color fill) {
        super(0, STEPS, value);
        this.fill = fill;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Replace the default mouse handling, which follows a thumb this slider doesn't have
        for (MouseListener l : getMouseListeners()) removeMouseListener(l);
        for (MouseMotionListener l : getMouseMotionListeners()) removeMouseMotionListener(l);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                pick(e.getX());
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                pick(e.getX());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    // The first of the six cells is "off"
    private void pick(int x) {
        setValue(x * (STEPS + 1) / Math.max(1, getWidth()));
    }

    @Override
    protected void paintComponent(Graphics g) {
        int cell = getWidth() / (STEPS + 1);
        int edge = Math.max(2, getHeight() / 15);
        for (int i = 0; i <= STEPS; i++) {
            int h = getHeight() * (i + 1) / (STEPS + 1);
            int x = i * cell + edge;
            int w = cell - edge * 2;
            g.setColor(OUTLINE);
            g.fillRect(x, getHeight() - h, w, h);
            g.setColor(i > 0 && i <= getValue() ? fill : EMPTY);
            g.fillRect(x + edge, getHeight() - h + edge, w - edge * 2, h - edge * 2);
        }
    }
}
