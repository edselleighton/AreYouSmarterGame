package ui;

import Utils.FileHandler;
import java.awt.DisplayMode;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.ImageIcon;

// Loads each image file once and keeps copies at the size they are drawn on screen,
// because reading and scaling images is too slow to repeat on every click or frame
class Images {

    private static final Map<String, BufferedImage> loaded = new ConcurrentHashMap<>();
    private static final Map<String, BufferedImage> lightened = new ConcurrentHashMap<>();
    private static final Map<Map.Entry<BufferedImage, Dimension>, BufferedImage> scaled = new ConcurrentHashMap<>();

    static BufferedImage load(String path) {
        return loaded.computeIfAbsent(path, p -> {
            Image image = new ImageIcon(FileHandler.gameFile(p).getPath()).getImage();
            BufferedImage copy = new BufferedImage(Math.max(1, image.getWidth(null)),
                    Math.max(1, image.getHeight(null)), BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D g2 = copy.createGraphics();
            g2.drawImage(image, 0, 0, null);
            g2.dispose();
            return copy;
        });
    }

    // Prepares images on a separate thread, so the first visit to a screen is quick too.
    // Backgrounds are also scaled to the display, because the game runs fullscreen.
    static void preload(List<String> backgrounds, List<String> buttons, List<String> pictures) {
        DisplayMode display = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDisplayMode();
        Thread thread = new Thread(() -> {
            for (String path : backgrounds) atSize(load(path), display.getWidth(), display.getHeight());
            buttons.forEach(Images::loadLightened);
            pictures.forEach(Images::load);
        }, "images");
        thread.setDaemon(true);
        thread.start();
    }

    // A lighter copy, for buttons under the mouse
    static BufferedImage loadLightened(String path) {
        return lightened.computeIfAbsent(path, p -> HelpersUI.lighten(load(p), 1.2f));
    }

    // Draws the image to fill the given area. Works in real screen pixels, so it is also
    // sharp and fast when Windows display scaling is above 100%.
    static void draw(Graphics2D g2, BufferedImage image, double x, double y, double w, double h) {
        AffineTransform old = g2.getTransform();
        int screenW = (int) Math.max(1, Math.round(w * old.getScaleX()));
        int screenH = (int) Math.max(1, Math.round(h * old.getScaleY()));
        int screenX = (int) Math.round(x * old.getScaleX() + old.getTranslateX());
        int screenY = (int) Math.round(y * old.getScaleY() + old.getTranslateY());

        g2.setTransform(new AffineTransform());
        g2.drawImage(atSize(image, screenW, screenH), screenX, screenY, null);
        g2.setTransform(old);
    }

    private static BufferedImage atSize(BufferedImage image, int w, int h) {
        return scaled.computeIfAbsent(Map.entry(image, new Dimension(w, h)), key -> {
            BufferedImage copy = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D g2 = copy.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(image, 0, 0, w, h, null);
            g2.dispose();
            return copy;
        });
    }
}
