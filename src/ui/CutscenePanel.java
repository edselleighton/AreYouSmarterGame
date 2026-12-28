package ui;

import Utils.Sound;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

// Plays between the main menu and the first question: the school bell rings, the classmates
// run to class and Charlie is late. It starts from the menu as it was and ends on the
// "pick a classmate" screen. Any key or click skips it.
public class CutscenePanel extends StreetScreen {

    private static final int FRAME_MS = 16;
    private static final String SOUND = "assets/cutscene.wav";

    // When each part starts, in seconds after the click on Start.
    // assets/cutscene.wav is made to match these.
    private static final double MENU_LEAVES = 0.15;
    private static final double BELL = 0.55;
    private static final double SKIP_FROM = 0.5;
    private static final double SHOW_SKIP = 1.35;
    private static final double CAMERA = 1.7;
    private static final double CAMERA_SECONDS = 2;
    private static final double WAKE = 1.95;
    private static final double DOORS = 4.6;
    private static final double DOORS_SECONDS = 0.35;
    private static final double HALLWAY = 5.3;
    private static final double SKID = 8.57;
    private static final double CLASSROOM = 9.4;
    private static final double CHALK_WORDS = 10.0;
    private static final double CHALK_PRIZE = 10.95;
    private static final double PRIZE_DONE = 11.55;
    private static final double SIT = 11.8;
    private static final double WINDOW = 12.0;
    private static final double LANDS = 12.2; // on the first beat of the game music
    private static final double BUTTONS = 12.54;
    private static final double BUTTON_STEP = 0.086;
    private static final double END = 13.1;

    private static final double CIRCLE_SECONDS = 0.3; // to close or open between scenes
    private static final double STEP_INSIDE = 0.24;   // from the doorway to out of sight

    private static final int STREET_FLOOR = 1008;
    private static final int HALLWAY_FLOOR = 984;
    private static final int CLASS_FLOOR = 940;
    private static final int FRONT_ROW_FLOOR = 1150;
    private static final Rectangle SCHOOL_DOORWAY = new Rectangle(824, 664, 272, 288);

    // Somebody running from one place to another
    private record Run(String name, double start, double from, double to, double speed) {
        double end() {
            return start + Math.abs(to - from) / speed;
        }

        double x(double t) {
            return from + (to - from) * Math.max(0, Math.min(1, (t - start) / (end() - start)));
        }

        boolean isOn(double t) {
            return t >= start && t < end();
        }
    }

    // In the order of CAST, so each one starts from their own place in the menu
    private static final double[] STREET_STARTS = {1.72, 1.64, 1.56, 3.48, 1.48, 1.40};
    private static final int SCHOOL_DOOR = 2880;
    private static final int CHARLIE = 3;

    private static final int HALLWAY_DOOR = 1768;
    private static final List<Run> HALLWAY_RUNS = List.of(
            new Run("duck", 5.42, -160, HALLWAY_DOOR, 1720),
            new Run("panda", 5.64, -160, HALLWAY_DOOR, 1720),
            new Run("bunny", 5.86, -160, HALLWAY_DOOR, 1720),
            new Run("frog", 6.08, -160, HALLWAY_DOOR, 1720),
            new Run("cat", 6.30, -160, HALLWAY_DOOR, 1720));
    private static final Run PAST_THE_DOOR = new Run("charlie", 7.15, -160, 2280, 1720);
    private static final Run BACK_AGAIN = new Run("charlie", 8.85, 2280, HALLWAY_DOOR, 1720);

    // From left to right, in the same places as on the "pick a classmate" screen
    private static final List<Run> CLASS_RUNS = List.of(
            new Run("cat", 10.12, -160, 320, 2080),
            new Run("frog", 9.99, -160, 640, 2080),
            new Run("bunny", 9.86, -160, 960, 2080),
            new Run("panda", 9.73, -160, 1280, 2080),
            new Run("duck", 9.60, -160, 1600, 2080));
    private static final Run TO_FRONT_ROW = new Run("charlie", 10.9, -160, 800, 2080);
    private static final Rectangle PICK_WINDOW = new Rectangle(160, 72, 1600, 272);

    private static final Color NAVY = new Color(21, 7, 86);
    private static final Color DARK = new Color(30, 9, 54);
    private static final Color DUST = new Color(196, 187, 255);

    // Frames in each classmate's running strip. Only Charlie's goes on after the first three.
    private static final int[] STEPS = {0, 1, 2, 1};
    private static final int RUN_LEFT = 3;
    private static final int LOOK_LEFT = 6;
    private static final int LOOK_RIGHT = 7;
    private static final int RUN_FRAME_W = 336;

    private final List<Run> streetRuns = new ArrayList<>();
    private final List<Picture> inClass = new ArrayList<>();
    private final Map<String, BufferedImage[]> runFrames = new HashMap<>();
    private final Map<BufferedImage, BufferedImage[]> shaded = new HashMap<>();
    private final BufferedImage[] flag = new BufferedImage[6];

    private final BufferedImage street = Images.load("assets/street_background.png");
    private final BufferedImage schoolBackground = Images.load("assets/school_background.png");
    private final BufferedImage school = Images.load("assets/school.png");
    private final BufferedImage doors = Images.load("assets/school_doors.png");
    private final BufferedImage hallway = Images.load("assets/hallway_open_door.png");
    private final BufferedImage classroom = Images.load("assets/classroom_background.png");
    private final BufferedImage chalkWords = Images.load("assets/chalk_big_quiz.png");
    private final BufferedImage chalkPrize = Images.load("assets/chalk_million.png");
    private final BufferedImage alert = Images.load("assets/bubble_alert.png");
    private final BufferedImage sleep = Images.load("assets/bubble_sleep.png");
    private final BufferedImage skip = Images.load("assets/lettering_press_any_key_to_skip.png");
    private final BufferedImage[] menuButtons = {
        Images.load("assets/button_start.png"), Images.load("assets/button_menu.png"),
        Images.load("assets/button_exit.png")
    };

    private double menuTime;        // where the menu's own clock was at the click
    private double now;             // seconds since the click
    private boolean musicStarted;
    private boolean done = true;
    private BufferedImage nextScreen; // the "pick a classmate" screen, ready to drop in

    public CutscenePanel(GameWindow parent) {
        super(parent, MainMenuPanel.TITLE_X, MainMenuPanel.TITLE_Y, MainMenuPanel.TITLE_SIZE, MainMenuPanel.CAST_X);
        Sound.preloadSFX(SOUND);
        setFrameTime(FRAME_MS);

        for (int i = 0; i < CAST.length; i++) {
            streetRuns.add(new Run(CAST[i], STREET_STARTS[i], MainMenuPanel.CAST_X[i], SCHOOL_DOOR, 1160));
            BufferedImage strip = Images.load("assets/classmate_" + CAST[i] + "_run.png");
            BufferedImage[] frames = new BufferedImage[strip.getWidth() / RUN_FRAME_W];
            for (int f = 0; f < frames.length; f++) {
                frames[f] = strip.getSubimage(f * RUN_FRAME_W, 0, RUN_FRAME_W, strip.getHeight());
            }
            runFrames.put(CAST[i], frames);
        }
        for (Run run : CLASS_RUNS) inClass.add(addClassmate(run.name(), (int) run.to(), CLASS_FLOOR));
        BufferedImage flags = Images.load("assets/school_flag.png");
        int w = flags.getWidth() / flag.length;
        for (int i = 0; i < flag.length; i++) flag[i] = flags.getSubimage(i * w, 0, w, flags.getHeight());

        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                skip();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                skip();
            }
        });
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                SwingUtilities.invokeLater(() -> requestFocusInWindow());
            }
        });
    }

    // menuTime keeps the clouds, the title and the classmates moving from where they were
    void play(double menuTime) {
        this.menuTime = menuTime;
        now = 0;
        musicStarted = false;
        done = false;
        nextScreen = null;
        restartClock();
        animate(seconds());
        Sound.playSFX(SOUND);
    }

    @Override
    protected double seconds() {
        return menuTime + super.seconds();
    }

    private void skip() {
        if (done || now < SKIP_FROM) return;
        Sound.stopSFX(SOUND);
        finish();
    }

    private void finish() {
        done = true;
        startMusic();
        nextScreen = null;
        parent.nextStep();
    }

    private void startMusic() {
        if (musicStarted) return;
        musicStarted = true;
        Sound.playBGM(Sound.GAME_MUSIC);
    }

    // ---------- the menu's pictures and the classmates who stand still

    @Override
    protected void animate(double t) {
        if (done) return;
        now = t - menuTime;
        if (now >= LANDS) startMusic();
        if (now >= END) {
            finish();
            return;
        }

        super.animate(t);
        boolean outside = now < HALLWAY;
        if (!outside) lights.alpha = 0;
        lights.dx = -camera();
        for (int i = 0; i < cast.size(); i++) {
            Picture classmate = cast.get(i);
            boolean waiting = outside && now < STREET_STARTS[i] && !looksAround(i);
            classmate.alpha = waiting ? 1 : 0;
            classmate.dx = -camera();
            if (now > BELL) classmate.dy = hop(now - noticed(i), 40);
        }
        for (int i = 0; i < inClass.size(); i++) {
            double arrived = CLASS_RUNS.get(i).end();
            inClass.get(i).alpha = now >= arrived ? 1 : 0;
            inClass.get(i).dy = hop(now - arrived, 48) + hop(now - PRIZE_DONE - i * 0.05, 64);
        }
    }

    private int camera() {
        return snap(ease((now - CAMERA) / CAMERA_SECONDS) * 1920);
    }

    // When they hear the bell, from left to right. Charlie sleeps through it.
    private static double noticed(int classmate) {
        return classmate == CHARLIE ? WAKE : BELL + 0.1 + classmate * 0.06;
    }

    // After waking up, Charlie looks left and right for the others
    private boolean looksAround(int classmate) {
        return classmate == CHARLIE && now > WAKE + 0.5;
    }

    // ---------- places

    @Override
    protected void paintSky(Graphics2D g, double t) {
        if (now < HALLWAY) {
            paintOutside(g, t);
        } else if (now < CLASSROOM) {
            Images.draw(g, hallway, 0, 0, 1920, 1080);
        } else {
            Images.draw(g, classroom, 0, 0, 1920, 1080);
            writeChalk(g, chalkWords, CHALK_WORDS, 0.8, 120, 1);
            writeChalk(g, chalkPrize, CHALK_PRIZE, PRIZE_DONE - CHALK_PRIZE, 216, 2);
        }
    }

    private void paintOutside(Graphics2D g, double t) {
        int camera = camera();
        if (camera < 1920) Images.draw(g, street, -camera, 0, 1920, 1080);
        if (camera > 0) Images.draw(g, schoolBackground, 1920 - camera, 0, 1920, 1080);
        super.paintSky(g, t);
        if (camera == 0) return;
        Images.draw(g, school, 1920 - camera, 0, 1920, 1080);
        BufferedImage cloth = flag[(int) (now * 7) % flag.length];
        Images.draw(g, cloth, 1920 - camera + 968, 152, cloth.getWidth(), cloth.getHeight());
    }

    // The two doors slide out of the walls and meet in the middle
    private void paintSchoolDoors(Graphics2D g) {
        int half = SCHOOL_DOORWAY.width / 2;
        int out = snap(half * Math.max(0, Math.min(1, (now - DOORS) / DOORS_SECONDS)));
        if (out == 0) return;
        Rectangle way = new Rectangle(SCHOOL_DOORWAY);
        way.translate(1920, 0);
        for (int side = 0; side < 2; side++) {
            Graphics2D door = (Graphics2D) g.create();
            door.clipRect(side == 0 ? way.x : way.x + way.width - out, way.y, out, way.height);
            Images.draw(door, doors, way.x + (side == 0 ? out - half : half - out), way.y, way.width, way.height);
            door.dispose();
        }
    }

    // Shows the words from left to right behind a moving piece of chalk
    private void writeChalk(Graphics2D g, BufferedImage words, double start, double seconds, int y, int size) {
        double progress = (now - start) / seconds;
        if (progress <= 0) return;
        int w = words.getWidth() * size;
        int h = words.getHeight() * size;
        int x = snap(960 - w / 2.0);
        int written = snap(w * Math.min(1, progress));
        Graphics2D board = (Graphics2D) g.create();
        board.clipRect(x, y, written, h);
        Images.draw(board, words, x, y, w, h);
        board.dispose();
        if (progress >= 1) return;
        int chalkY = y + h / 2 + snap(Math.sin(now * 55) * 24 * size);
        g.setColor(Color.WHITE);
        g.fillRect(x + written, chalkY, PIXEL * 2, PIXEL * 4);
        g.setColor(DUST);
        for (int i = 0; i < 3; i++) g.fillRect(x + written - i * 24, chalkY + 48 + i * 16, PIXEL, PIXEL);
    }

    // ---------- everything that moves in front

    @Override
    protected void paintEffects(Graphics2D g, double t) {
        if (now < HALLWAY) {
            paintStreetRun(g);
            paintMenuLeaving(g, t);
        } else if (now < CLASSROOM) {
            paintHallwayRun(g);
        } else {
            paintClassRun(g);
            paintNextScreen(g);
        }
        paintCircle(g, HALLWAY, 960, 800, 240, 720);
        paintCircle(g, CLASSROOM, HALLWAY_DOOR, 640, 240, 720);
        if (now > SHOW_SKIP && now < WINDOW - 0.3) {
            int w = skip.getWidth() / 2;
            int h = skip.getHeight() / 2;
            Images.draw(g, skip, 1888 - w, 1064 - h, w, h);
        }
    }

    private void paintStreetRun(Graphics2D g) {
        Graphics2D scene = (Graphics2D) g.create();
        scene.translate(-camera(), 0);
        for (Run run : streetRuns) stepInside(scene, run, STREET_FLOOR, 56, 0.5);
        paintSchoolDoors(scene);
        for (Run run : streetRuns) run(scene, run, STREET_FLOOR, 0.5);
        for (int i = 0; i < streetRuns.size(); i++) {
            int x = (int) streetRuns.get(i).from();
            double awake = now - noticed(i);
            if (looksAround(i) && now < STREET_STARTS[i]) {
                int look = (int) ((now - WAKE) / 0.22) % 2 == 0 ? LOOK_LEFT : LOOK_RIGHT;
                figure(scene, runFrames.get("charlie")[look], x, STREET_FLOOR, 0.5);
            }
            if (awake > 0 && awake < 0.75) {
                Images.draw(scene, alert, x - 36, 604 + (awake < 0.08 ? PIXEL : 0), 72, 96);
            }
        }
        if (now > BELL - 0.2 && now < WAKE) paintSleep(scene);
        scene.dispose();
    }

    private void paintSleep(Graphics2D g) {
        for (int i = 0; i < 2; i++) {
            double p = (now * 0.9 + i * 0.5) % 1;
            int size = p > 0.4 ? 8 : 4;
            Images.draw(g, sleep, streetRuns.get(CHARLIE).from() + 50 + snap(p * 50), 730 - snap(p * 110),
                    5 * size, 7 * size);
        }
    }

    // The title flies up and the buttons drop out of view
    private void paintMenuLeaving(Graphics2D g, double t) {
        double leaving = Math.max(0, now - MENU_LEAVES);
        if (leaving > 0.7) return;
        for (int i = 0; i < letters.size(); i++) {
            double up = Math.max(0, leaving - i * 0.012);
            drawLetter(g, letters.get(i), i, titleY + wave(i, t) - snap(up * up * 1800));
        }
        for (int i = 0; i < menuButtons.length; i++) {
            double late = Math.max(0, leaving - (2 - i) * 0.06);
            int y = MainMenuPanel.BUTTON_Y[i] + snap(4200 * late * late - 500 * late);
            Images.draw(g, menuButtons[i], 768, y, 384, 152);
        }
    }

    private void paintHallwayRun(Graphics2D g) {
        for (Run run : HALLWAY_RUNS) stepInside(g, run, HALLWAY_FLOOR, 72, 1);
        stepInside(g, BACK_AGAIN, HALLWAY_FLOOR, 72, 1);
        for (Run run : HALLWAY_RUNS) run(g, run, HALLWAY_FLOOR, 1);
        run(g, PAST_THE_DOOR, HALLWAY_FLOOR, 1);
        run(g, BACK_AGAIN, HALLWAY_FLOOR, 1);

        // Dust from Charlie's brakes, just out of view
        double p = (now - SKID + 0.08) / 0.4;
        if (p < 0 || p > 1) return;
        for (int i = 0; i < 5; i++) {
            int size = p < 0.5 ? PIXEL * 4 : PIXEL * 2;
            g.setColor(i % 2 == 0 ? Color.WHITE : DUST);
            g.fillRect(snap(1870 - i * 34 * p - i * 10), snap(960 - i % 3 * 40 * p), size, size);
        }
    }

    private void paintClassRun(Graphics2D g) {
        for (Run run : CLASS_RUNS) run(g, run, CLASS_FLOOR, 1);
        // Charlie takes the seat in the front row: from here on you are playing him
        run(g, TO_FRONT_ROW, FRONT_ROW_FLOOR, 1);
        double arrived = now - TO_FRONT_ROW.end();
        if (arrived >= 0 && now < SIT + 0.3) {
            BufferedImage charlie = Images.load("assets/classmate_charlie.png");
            int y = FRONT_ROW_FLOOR + hop(arrived, 64) + snap(Math.max(0, now - SIT) * 2200);
            figure(g, charlie, TO_FRONT_ROW.to(), y, 1);
        }
    }

    // ---------- running

    private void run(Graphics2D g, Run run, int floor, double size) {
        if (!run.isOn(now)) return;
        paintDust(g, run, floor, size);
        figure(g, stepOf(run), run.x(now), floor, size);
    }

    private BufferedImage stepOf(Run run) {
        int step = STEPS[(int) ((now - run.start()) * 13) % STEPS.length];
        return runFrames.get(run.name())[run.to() < run.from() ? RUN_LEFT + step : step];
    }

    // x is the middle, floor is where the feet are
    private static void figure(Graphics2D g, BufferedImage image, double x, int floor, double size) {
        double w = image.getWidth() * size;
        double h = image.getHeight() * size;
        Images.draw(g, image, snap(x - w / 2), floor - h, w, h);
    }

    // Goes up into the doorway and turns dark against the light inside
    private void stepInside(Graphics2D g, Run run, int floor, int rise, double size) {
        double p = (now - run.end()) / STEP_INSIDE;
        if (p < 0 || p >= 1) return;
        BufferedImage[] shades = shaded.computeIfAbsent(stepOf(run), CutscenePanel::shades);
        figure(g, shades[(int) (p * shades.length)], run.to(), floor - snap(p * rise), size);
    }

    private static BufferedImage[] shades(BufferedImage image) {
        BufferedImage[] shades = new BufferedImage[3];
        for (int i = 0; i < shades.length; i++) {
            shades[i] = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D g = shades[i].createGraphics();
            g.drawImage(image, 0, 0, null);
            g.setComposite(AlphaComposite.SrcAtop.derive((i + 1) / 4f));
            g.setColor(NAVY);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
            g.dispose();
        }
        return shades;
    }

    // Two puffs behind the feet, each gone after a moment
    private void paintDust(Graphics2D g, Run run, int floor, double size) {
        int pixel = (int) (PIXEL * 2 * size);
        int back = run.to() > run.from() ? -1 : 1;
        int latest = (int) ((now - run.start()) / 0.14);
        for (int puff = Math.max(1, latest - 1); puff <= latest; puff++) {
            double born = run.start() + puff * 0.14;
            double age = (now - born) / 0.28;
            if (age >= 1) continue;
            int s = age < 0.5 ? pixel * 2 : pixel;
            int x = snap(run.x(born)) + back * pixel * 5;
            int y = floor - s - (int) (age * 3) * pixel;
            g.setColor(Color.WHITE);
            g.fillRect(x, y, s, s);
            g.setColor(DUST);
            g.fillRect(x + back * 2 * pixel, y - pixel, s, s);
            g.fillRect(x - back * pixel, y - 2 * pixel, s, s);
        }
    }

    // ---------- between scenes

    // A circle closes on one place before the moment and opens from another after it
    private void paintCircle(Graphics2D g, double moment, int outX, int outY, int inX, int inY) {
        double away = Math.abs(now - moment) / CIRCLE_SECONDS;
        if (away >= 1) return;
        int x = now < moment ? outX : inX;
        int y = now < moment ? outY : inY;
        double radius = away * 2000;
        g.setColor(DARK);
        for (int row = 0; row < 1080; row += PIXEL) {
            double dy = row + PIXEL / 2.0 - y;
            int half = Math.abs(dy) < radius ? snap(Math.sqrt(radius * radius - dy * dy)) : 0;
            int left = Math.max(0, x - half);
            int right = Math.min(1920, x + half);
            g.fillRect(0, row, left, PIXEL);
            g.fillRect(right, row, 1920 - right, PIXEL);
        }
    }

    // The window and then the buttons of the real next screen drop into place
    private void paintNextScreen(Graphics2D g) {
        // Taken while the circle is closed, because it takes a moment
        if (nextScreen == null) nextScreen = parent.pictureOfNextStep();
        double t = now - WINDOW;
        if (t < 0) return;
        int dy = -snap(Math.max(0, 1 - t / (LANDS - WINDOW)) * 380) + hop((now - LANDS) * 2.5, 24);
        paintPiece(g, PICK_WINDOW, dy);
        for (int i = 0; i < CLASS_RUNS.size(); i++) {
            double popped = (now - BUTTONS - i * BUTTON_STEP) / 0.12;
            if (popped < 0) continue;
            Rectangle button = new Rectangle((int) CLASS_RUNS.get(i).to() - 120, 950, 240, 104);
            paintPiece(g, button, snap(Math.max(0, 1 - popped) * 130));
        }
    }

    private void paintPiece(Graphics2D g, Rectangle area, int dy) {
        Graphics2D piece = (Graphics2D) g.create();
        piece.translate(0, dy);
        piece.clip(area);
        Images.draw(piece, nextScreen, 0, 0, 1920, 1080);
        piece.dispose();
    }

    // 0 to 1 with a soft start and stop
    private static double ease(double x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }
}
