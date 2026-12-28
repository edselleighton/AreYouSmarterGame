package ui;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

// Screen laid out on a 1920x1080 canvas and scaled to whatever size the window has.
// While it is showing it redraws about 25 times a second, so subclasses can animate.
public class ArtPanel extends JPanel {

    private static final int CANVAS_W = 1920;
    private static final int CANVAS_H = 1080;
    private static final int MIN_FONT = 8;
    private static final int FRAME_MS = 40;
    private static final int FADE_MS = 160;
    protected static final int PIXEL = 8; // one pixel of the background art

    private static class Placed {
        final Rectangle area;
        final int fontSize;

        Placed(Rectangle area, int fontSize) {
            this.area = area;
            this.fontSize = fontSize;
        }
    }

    protected static class Picture {
        final BufferedImage image;
        final Rectangle area;
        float alpha = 1f;
        int dx, dy; // how far an animation has moved it

        Picture(BufferedImage image, Rectangle area) {
            this.image = image;
            this.area = area;
        }
    }

    // A classmate that breathes and blinks. Each one has its own rhythm.
    protected static class Classmate extends Picture {
        private final BufferedImage blinkImage;
        private final double offset;

        Classmate(BufferedImage image, BufferedImage blinkImage, Rectangle area) {
            super(image, area);
            this.blinkImage = blinkImage;
            this.offset = area.x * 0.0037;
        }
    }

    protected int cameraY; // how far the whole scene is moved down; the sky fills the gap

    private final Timer ticker;
    private BufferedImage background;
    private long startedAt;
    private long fadeStartedAt;
    private final List<Picture> pictures = new ArrayList<>();
    private final Map<Component, Placed> placed = new HashMap<>();

    public ArtPanel() {
        setLayout(null);
        ticker = new Timer(FRAME_MS, e -> {
            animate(seconds());
            repaint();
        });
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) == 0) return;
            if (isShowing()) ticker.start();
            else ticker.stop();
        });
    }

    // For screens with fast movement, which looks choppy at the usual speed
    protected void setFrameTime(int ms) {
        ticker.setInitialDelay(0);
        ticker.setDelay(ms);
    }

    protected void clearScreen(String backgroundPath) {
        background = Images.load(backgroundPath);
        startedAt = System.nanoTime();
        pictures.clear();
        placed.clear();
        removeAll();
    }

    protected Picture addPicture(String path, int x, int y, int w, int h) {
        Picture picture = new Picture(Images.load(path), new Rectangle(x, y, w, h));
        pictures.add(picture);
        return picture;
    }

    // name is the middle of the file name, such as "cat". Classmates keep their own size;
    // x is their middle and y is the floor.
    protected Classmate addClassmate(String name, int x, int y) {
        return addClassmate(name, x, y, 1);
    }

    protected Classmate addClassmate(String name, int x, int y, double size) {
        BufferedImage image = Images.load("assets/classmate_" + name + ".png");
        BufferedImage blink = Images.load("assets/classmate_" + name + "_blink.png");
        int w = (int) (image.getWidth() * size);
        int h = (int) (image.getHeight() * size);
        Classmate classmate = new Classmate(image, blink, new Rectangle(x - w / 2, y - h, w, h));
        pictures.add(classmate);
        return classmate;
    }

    protected void restartClock() {
        startedAt = System.nanoTime();
    }

    // Seconds since this screen was set up
    protected double seconds() {
        return (System.nanoTime() - startedAt) / 1e9;
    }

    // Fades this screen in. Buttons work from the first moment.
    void fadeIn() {
        fadeStartedAt = System.nanoTime();
        repaint();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        double left = 1 - (System.nanoTime() - fadeStartedAt) / (FADE_MS * 1e6);
        if (fadeStartedAt == 0 || left <= 0) return;
        g.setColor(new Color(0.18f, 0.05f, 0.31f, (float) Math.min(1, left)));
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    // Moves pictures for this moment
    protected void animate(double t) {
    }

    // Draws clouds and stars behind the pictures, in canvas coordinates
    protected void paintSky(Graphics2D g, double t) {
    }

    // Draws particles over the pictures and under the buttons, in canvas coordinates
    protected void paintEffects(Graphics2D g, double t) {
    }

    // Height of a hop that starts at t = 0 and takes half a second
    protected static int hop(double t, int height) {
        return t < 0 || t > 0.5 ? 0 : -snap(Math.sin(t / 0.5 * Math.PI) * height);
    }

    // Side to side shake that fades out within half a second
    protected static int shake(double t, int width) {
        return t < 0 || t > 0.5 ? 0 : snap(Math.sin(t * 28) * width * (1 - t / 0.5));
    }

    protected static int snap(double value) {
        return (int) Math.round(value / PIXEL) * PIXEL;
    }

    // Moves a button or label away from its place, for animation
    protected void nudge(Component comp, int dx) {
        Placed p = placed.get(comp);
        if (p == null) return;
        Rectangle r = new Rectangle(p.area);
        r.translate(dx, 0);
        comp.setLocation(scale(r).getLocation());
    }

    // Text shrinks below fontSize when it doesn't fit
    protected void place(JComponent comp, int x, int y, int w, int h, int fontSize) {
        placed.put(comp, new Placed(new Rectangle(x, y, w, h), fontSize));
        add(comp);
    }

    // For components without text
    protected void placePlain(JComponent comp, int x, int y, int w, int h) {
        place(comp, x, y, w, h, 0);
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
            if (p.fontSize == 0) return;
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
        g2.translate(0, cameraY * getHeight() / (double) CANVAS_H);
        Images.draw(g2, background, 0, 0, getWidth(), getHeight());
        double t = seconds();
        Graphics2D sky = canvasGraphics(g2);
        paintSky(sky, t);
        sky.dispose();
        for (Picture p : pictures) {
            Rectangle moved = new Rectangle(p.area);
            moved.translate(p.dx, p.dy);
            g2.setComposite(AlphaComposite.SrcOver.derive(p.alpha));
            if (p instanceof Classmate) paintClassmate(g2, (Classmate) p, moved, t);
            else draw(g2, p.image, moved);
        }
        g2.setComposite(AlphaComposite.SrcOver);
        Graphics2D effects = canvasGraphics(g2);
        paintEffects(effects, t);
        effects.dispose();
        g2.dispose();
    }

    private Graphics2D canvasGraphics(Graphics2D g2) {
        Graphics2D scaled = (Graphics2D) g2.create();
        scaled.scale(getWidth() / (double) CANVAS_W, getHeight() / (double) CANVAS_H);
        return scaled;
    }

    private void draw(Graphics2D g2, BufferedImage image, Rectangle area) {
        double sx = getWidth() / (double) CANVAS_W;
        double sy = getHeight() / (double) CANVAS_H;
        Images.draw(g2, image, area.x * sx, area.y * sy, area.width * sx, area.height * sy);
    }

    private void paintClassmate(Graphics2D g2, Classmate c, Rectangle area, double t) {
        double phase = t + c.offset;
        BufferedImage image = phase % 3.4 > 3.25 ? c.blinkImage : c.image;
        if (phase % 1.4 <= 0.7) {
            draw(g2, image, area);
            return;
        }

        // Breathing: every other moment the head and chest sit one pixel lower
        Rectangle lowered = new Rectangle(area);
        lowered.translate(0, PIXEL);
        int chest = area.height / 2 + PIXEL;
        Shape clip = g2.getClip();
        g2.clip(scale(new Rectangle(area.x, area.y, area.width, chest)));
        draw(g2, image, lowered);
        g2.setClip(clip);
        g2.clip(scale(new Rectangle(area.x, area.y + chest, area.width, area.height - chest)));
        draw(g2, image, area);
        g2.setClip(clip);
    }

    static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    static Font font(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }
}
