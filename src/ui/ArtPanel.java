package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

// Screen laid out on a 1920x1080 canvas and scaled to whatever size the window has
public class ArtPanel extends JPanel {

    private static final int CANVAS_W = 1920;
    private static final int CANVAS_H = 1080;
    private static final int MIN_FONT = 8;

    private static class Placed {
        final Rectangle area;
        final int fontSize;

        Placed(Rectangle area, int fontSize) {
            this.area = area;
            this.fontSize = fontSize;
        }
    }

    protected static class Picture {
        final Image image;
        final Rectangle area;
        float alpha = 1f;

        Picture(Image image, Rectangle area) {
            this.image = image;
            this.area = area;
        }
    }

    private Image background;
    private final List<Picture> pictures = new ArrayList<>();
    private final Map<Component, Placed> placed = new HashMap<>();

    public ArtPanel() {
        setLayout(null);
    }

    protected void clearScreen(String backgroundPath) {
        background = new ImageIcon(backgroundPath).getImage();
        pictures.clear();
        placed.clear();
        removeAll();
    }

    protected Picture addPicture(String path, int x, int y, int w, int h) {
        Picture picture = new Picture(new ImageIcon(path).getImage(), new Rectangle(x, y, w, h));
        pictures.add(picture);
        return picture;
    }

    // Characters keep their own size; x is their middle and y is the floor
    protected Picture addCharacter(String path, int x, int y) {
        Image image = new ImageIcon(path).getImage();
        int w = image.getWidth(null);
        int h = image.getHeight(null);
        return addPicture(path, x - w / 2, y - h, w, h);
    }

    // Text shrinks below fontSize when it doesn't fit
    protected void place(JComponent comp, int x, int y, int w, int h, int fontSize) {
        placed.put(comp, new Placed(new Rectangle(x, y, w, h), fontSize));
        add(comp);
    }

    protected void removePlaced(Component comp) {
        placed.remove(comp);
        remove(comp);
    }

    protected void refreshScreen() {
        revalidate();
        repaint();
    }

    private Rectangle scale(Rectangle r) {
        double sx = getWidth() / (double) CANVAS_W;
        double sy = getHeight() / (double) CANVAS_H;
        int x = (int) Math.round(r.x * sx);
        int y = (int) Math.round(r.y * sy);
        return new Rectangle(x, y,
                (int) Math.round((r.x + r.width) * sx) - x,
                (int) Math.round((r.y + r.height) * sy) - y);
    }

    @Override
    public void doLayout() {
        if (getWidth() == 0 || getHeight() == 0) return;
        double fontScale = Math.min(getWidth() / (double) CANVAS_W, getHeight() / (double) CANVAS_H);
        placed.forEach((comp, p) -> {
            comp.setBounds(scale(p.area));
            int size = Math.max(MIN_FONT, (int) (p.fontSize * fontScale));
            comp.setFont(font(size));
            while (size > MIN_FONT && !textFits(comp)) comp.setFont(font(--size));
        });
    }

    private static boolean textFits(Component comp) {
        if (comp instanceof JTextArea) {
            return comp.getPreferredSize().height <= comp.getHeight();
        }
        String text = comp instanceof JLabel ? ((JLabel) comp).getText() : ((AbstractButton) comp).getText();
        double usable = comp instanceof JLabel ? 1.0 : 0.88; // keep off the button's rounded ends
        return comp.getFontMetrics(comp.getFont()).stringWidth(text) <= comp.getWidth() * usable;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        smooth(g2);
        g2.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        for (Picture p : pictures) {
            Rectangle r = scale(p.area);
            g2.setComposite(AlphaComposite.SrcOver.derive(p.alpha));
            g2.drawImage(p.image, r.x, r.y, r.width, r.height, null);
        }
        g2.dispose();
    }

    static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    static Font font(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }
}
