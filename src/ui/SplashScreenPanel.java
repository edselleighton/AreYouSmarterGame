package ui;

import Utils.Sound;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.Timer;

// Opening scene: a credit in the night sky, the camera comes down to the street, the shops
// light up, the school bus drops off the classmates and the title lands. Any key skips it.
public class SplashScreenPanel extends StreetScreen {

    private static final int AUTO_START_MS = 80000;
    private static final int FRAME_MS = 16;
    private static final String INTRO_SOUND = "assets/intro.wav";

    // When each part starts, in seconds. assets/intro.wav is made to match these.
    private static final double STAR = 0.6;
    private static final double PAN = 2.4;
    private static final double LIGHTS = 4.3;
    private static final double LIGHT_STEP = 0.2;
    private static final double BUS = 5.0;
    private static final double BUS_STOP = 6.1;
    private static final double GET_OFF = 6.25;
    private static final double BUS_LEAVE = 7.0;
    private static final double TITLE = 7.4;
    private static final double LETTER_STEP = 0.07;
    private static final double LETTER_FALL = 0.25;
    private static final double IMPACT = 8.65;
    private static final double END = 9.5;

    private static final double PAN_SECONDS = 1.9;
    private static final int SKY_HEIGHT = 1080;      // how far up the camera starts
    private static final double STAR_DEPTH = 0.6;    // stars move slower than the street
    private static final double CREDIT_DEPTH = 0.8;

    private static final int[] SHOP_EDGES = {0, 560, 900, 1264, 1440, 1920};

    private static final int FIRST_CLASSMATE = 500;
    private static final int CLASSMATE_STEP = 184;   // also the distance between bus windows
    private static final int BUS_X = 412;            // puts each window above its classmate
    private static final int BUS_Y = 656;
    private static final int BUS_W = 1272;
    private static final int BUS_H = 368;

    private static final Color NIGHT = new Color(21, 7, 86);
    private static final Color SKY = new Color(74, 15, 125);
    private static final Color PETAL = new Color(249, 118, 204);

    private final Picture pressAnyKey;
    private final BufferedImage creditName = Images.load("assets/lettering_credit_name.png");
    private final BufferedImage creditPresents = Images.load("assets/lettering_credit_presents.png");
    private final BufferedImage[] bus = {
        Images.load("assets/school_bus_1.png"), Images.load("assets/school_bus_2.png")
    };
    private final List<BufferedImage> heads = new ArrayList<>();
    private final List<BufferedImage> whiteLetters = new ArrayList<>();

    private double startedAt = Double.NaN; // not running yet
    private double now = 0; // seconds into the opening
    private boolean introDone = false;
    private boolean started = false;

    public SplashScreenPanel(GameWindow parent) {
        super(parent, 100, 170, 20, castPlaces());
        Sound.preloadSFX(INTRO_SOUND, "assets/Clicked.wav", "assets/Hover.wav",
                "assets/pick_classmate.wav", "assets/pick_subject.wav", "assets/peek.wav",
                "assets/copy.wav", "assets/correct.wav", "assets/save.wav", "assets/wrong.wav",
                "assets/final_question.wav", "assets/win.wav", "assets/walk_away.wav",
                "assets/game_over.wav", "assets/thunder.wav");

        setBackground(SKY);
        setFrameTime(FRAME_MS);
        cameraY = SKY_HEIGHT;
        pressAnyKey = addPicture("assets/lettering_press_any_key.png", 476, 424, 968, 72);
        pressAnyKey.alpha = 0;
        lights.alpha = 0;
        for (Picture classmate : cast) {
            classmate.alpha = 0;
            heads.add(classmate.image.getSubimage(0, 0, classmate.image.getWidth(), 224));
        }
        for (BufferedImage letter : letters) whiteLetters.add(whitened(letter));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                proceed();
            }
        });

        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                proceed();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                SwingUtilities.invokeLater(() -> requestFocusInWindow());
            }
        });

        Timer autoStart = new Timer(AUTO_START_MS, e -> openMenu());
        autoStart.setRepeats(false);
        autoStart.start();
    }

    private static int[] castPlaces() {
        int[] places = new int[CAST.length];
        for (int i = 0; i < places.length; i++) places[i] = FIRST_CLASSMATE + i * CLASSMATE_STEP;
        return places;
    }

    private static BufferedImage whitened(BufferedImage letter) {
        BufferedImage copy = new BufferedImage(letter.getWidth(), letter.getHeight(),
                BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = copy.createGraphics();
        g.drawImage(letter, 0, 0, null);
        g.setComposite(AlphaComposite.SrcIn);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, copy.getWidth(), copy.getHeight());
        g.dispose();
        return copy;
    }

    // The first press skips the opening, the next one opens the menu
    private void proceed() {
        if (introDone) {
            openMenu();
        } else if (!Double.isNaN(startedAt)) {
            Sound.stopSFX(INTRO_SOUND);
            startedAt -= END - now;
            animate(seconds());
            fadeIn();
        }
    }

    private void openMenu() {
        if (started) return;
        started = true;
        Sound.playSFX("assets/Clicked.wav");
        parent.fadeTo(GameWindow.CARD_MAINMENU);
    }

    @Override
    protected void animate(double t) {
        if (Double.isNaN(startedAt)) { // the clock starts when the screen is first visible
            startedAt = t;
            Sound.playSFX(INTRO_SOUND);
        }
        now = t - startedAt;
        if (!introDone && now >= END) {
            introDone = true;
            Sound.playBGM("assets/BgMusic.wav");
        }

        super.animate(Math.max(0, now - END));
        cameraY = (int) (SKY_HEIGHT * (1 - smooth((now - PAN) / PAN_SECONDS)))
                + Math.abs(shake(now - IMPACT, 32));
        if (now < LIGHTS + 5 * LIGHT_STEP) lights.alpha = 0; // paintShopLights draws them until then
        for (int i = 0; i < cast.size(); i++) {
            cast.get(i).alpha = gotOff(i) ? 1 : 0;
            if (!introDone) cast.get(i).dy = hop(now - IMPACT, 64);
        }
        pressAnyKey.alpha = !introDone ? 0f : (now - END) % 1.2 < 0.8 ? 1f : 0.2f;
    }

    private boolean gotOff(int classmate) {
        return now > GET_OFF + classmate * 0.1;
    }

    // 0 to 1 with a soft start and stop
    private static double smooth(double x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    @Override
    protected void paintSky(Graphics2D g, double t) {
        g.translate(0, cameraY * (STAR_DEPTH - 1));
        super.paintSky(g, now);
        if (now < PAN + PAN_SECONDS) paintUpperStars(g);
        if (introDone) shootingStar(g, ((now - END) % 7 - 3) / 0.7, 1500, 40, -900, 300);
    }

    // The part of the sky that only the opening shows
    private void paintUpperStars(Graphics2D g) {
        Random random = new Random(4);
        for (int i = 0; i < 110; i++) {
            int x = random.nextInt(240) * PIXEL;
            int y = -random.nextInt(82) * PIXEL;
            if ((now + i * 0.7) % 4 < 0.5) continue; // twinkle
            g.setColor(i % 4 == 0 ? PETAL : Color.WHITE);
            int size = i % 9 == 0 ? PIXEL * 2 : PIXEL;
            g.fillRect(x, y, size, size);
        }
    }

    // progress runs from 0 to 1 while it flies from x, y over dx, dy
    private static void shootingStar(Graphics2D g, double progress, int x, int y, int dx, int dy) {
        if (progress < 0 || progress > 1) return;
        for (int i = 14; i >= 0; i--) {
            double p = progress - i * 0.012;
            g.setColor(new Color(255, 255, 255, 255 - i * 17));
            int size = i < 2 ? PIXEL * 2 : PIXEL;
            g.fillRect(snap(x + dx * p), snap(y + dy * p), size, size);
        }
    }

    @Override
    protected void paintEffects(Graphics2D g, double t) {
        paintDarkness(g);
        if (now < PAN + PAN_SECONDS) paintCredit(g);
        paintShopLights(g);
        paintBus(g);
        paintPetals(g);
        paintTitle(g);

        double sinceImpact = now - IMPACT;
        if (sinceImpact < 0) return;
        if (sinceImpact < 2) Confetti.burst(g, 960, 260, sinceImpact);
        if (sinceImpact < 0.3) {
            g.setColor(new Color(1f, 1f, 1f, (float) (0.6 * (1 - sinceImpact / 0.3))));
            g.fillRect(0, -cameraY, 1920, 1080);
        }
    }

    // Night over the whole view: fades in from dark, then lifts as the shops light up
    private void paintDarkness(Graphics2D g) {
        double darkness = 0.45 * (1 - smooth((now - LIGHTS) / (5 * LIGHT_STEP)));
        darkness = Math.max(darkness, 1 - now / STAR);
        if (darkness <= 0) return;
        g.setColor(new Color(NIGHT.getRed(), NIGHT.getGreen(), NIGHT.getBlue(),
                (int) (255 * Math.min(1, darkness))));
        g.fillRect(0, -cameraY, 1920, 1080);
    }

    // A shooting star writes the name across the sky
    private void paintCredit(Graphics2D g) {
        Graphics2D sky = (Graphics2D) g.create();
        sky.translate(0, -SKY_HEIGHT * CREDIT_DEPTH + cameraY * (CREDIT_DEPTH - 1));
        double progress = (now - STAR) / 0.7;
        int nameY = 400;
        if (progress > 0) {
            Graphics2D revealed = (Graphics2D) sky.create();
            revealed.clipRect(0, nameY, snap(2120 * progress - 100), 200);
            Images.draw(revealed, creditName, 624, nameY, 672, 144);
            revealed.dispose();
        }
        shootingStar(sky, progress, -100, nameY + 72, 2120, -40);
        double presents = Math.min(1, (now - STAR - 0.8) / 0.3);
        if (presents > 0) {
            sky.setComposite(AlphaComposite.SrcOver.derive((float) presents));
            Images.draw(sky, creditPresents, 764, nameY + 172, 392, 72);
        }
        sky.dispose();
    }

    // The shops switch on one after another, each with a flicker
    private void paintShopLights(Graphics2D g) {
        if (now < LIGHTS || lights.alpha > 0) return;
        for (int i = 0; i + 1 < SHOP_EDGES.length; i++) {
            double on = now - LIGHTS - i * LIGHT_STEP;
            if (on < 0 || on > 0.05 && on < 0.11) continue;
            Graphics2D shop = (Graphics2D) g.create();
            shop.clipRect(SHOP_EDGES[i], 0, SHOP_EDGES[i + 1] - SHOP_EDGES[i], 1080);
            Images.draw(shop, lights.image, 0, 0, 1920, 1080);
            shop.dispose();
        }
    }

    private void paintBus(Graphics2D g) {
        if (now < STAR) { // draw it once out of sight, so it is ready at the right size
            for (BufferedImage image : bus) Images.draw(g, image, -BUS_W, BUS_Y, BUS_W, BUS_H);
        }
        if (now < BUS) return;
        double arriving = Math.min(1, (now - BUS) / (BUS_STOP - BUS));
        double leaving = Math.max(0, (now - BUS_LEAVE) / 1.2);
        double x = BUS_X - (BUS_X + BUS_W) * Math.pow(1 - arriving, 2)
                + (1920 - BUS_X) * leaving * leaving;
        if (x > 1920) return;
        boolean moving = arriving < 1 || leaving > 0;
        int frame = moving ? (int) (now * 12) % 2 : 0;
        Images.draw(g, bus[frame], x, BUS_Y, BUS_W, BUS_H);

        for (int i = 0; i < heads.size(); i++) {
            if (gotOff(i)) continue;
            BufferedImage head = heads.get(i);
            int w = head.getWidth() / 2;
            int middle = (int) x + FIRST_CLASSMATE - BUS_X + i * CLASSMATE_STEP;
            Graphics2D window = (Graphics2D) g.create();
            window.clipRect(middle - 72 + 8, BUS_Y + 48, 128, 128);
            Images.draw(window, head, middle - w / 2, BUS_Y + 64 + frame * PIXEL, w, 112);
            window.dispose();
        }

        // Exhaust puffs drift off behind it
        if (!moving) return;
        g.setColor(new Color(196, 187, 255, 170));
        for (int i = 0; i < 6; i++) {
            double age = (now * 2 + i / 6.0) % 1;
            int size = snap(16 + 32 * age);
            g.fillRect(snap(x - 30 - age * 200), snap(950 - age * 60 - i % 2 * 24), size, size);
        }
    }

    // Blossom from the tree on the left
    private void paintPetals(Graphics2D g) {
        if (now < LIGHTS) return;
        g.setColor(PETAL);
        Random random = new Random(9);
        for (int i = 0; i < 16; i++) {
            double period = 7 + random.nextInt(5);
            double age = (now + random.nextInt(12)) % period;
            int x = random.nextInt(260);
            int y = 540 + random.nextInt(200);
            y += (int) (age * 60);
            if (y > 1040) continue;
            g.fillRect(snap(x + age * 130 + Math.sin(age * 3 + i) * 32), snap(y), PIXEL, PIXEL);
        }
    }

    private void paintTitle(Graphics2D g) {
        double waving = Math.max(0, Math.min(1, now - END));
        for (int i = 0; i < letters.size(); i++) {
            double t = now - TITLE - i * LETTER_STEP;
            if (t < 0) continue;
            double fall = Math.min(1, t / LETTER_FALL);
            double landed = t - LETTER_FALL;
            int y = titleY - (int) ((titleY + LETTER_HEIGHT * titleSize) * (1 - fall * fall));
            y -= hop(landed, 24); // sinks in a little when it lands
            y += snap(wave(i, now) * waving);
            boolean flash = landed > 0 && landed < 0.08;
            drawLetter(g, (flash ? whiteLetters : letters).get(i), i, y);
            if (introDone) paintShine(g, i, y);
        }
    }

    // Every five seconds a slanted glint runs over the title
    private void paintShine(Graphics2D g, int letter, int y) {
        double progress = ((now - END) % 5 - 1) / 0.8;
        if (progress < 0 || progress > 1) return;
        int left = titleX + LETTERS[letter][0] * titleSize;
        int right = left + LETTERS[letter][1] * titleSize;
        for (int row = 0; row < LETTER_HEIGHT; row++) {
            int x = titleX + (int) (progress * 100) * titleSize - row * titleSize;
            if (x > right || x + 3 * titleSize < left) continue;
            Graphics2D band = (Graphics2D) g.create();
            band.clipRect(x, y + row * titleSize, 3 * titleSize, titleSize);
            band.setComposite(AlphaComposite.SrcOver.derive(0.75f));
            drawLetter(band, whiteLetters.get(letter), letter, y);
            band.dispose();
        }
    }
}
