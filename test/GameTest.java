import Utils.FileHandler;
import Utils.Sound;
import core.Category;
import core.GameLogic;
import core.Question;
import core.QuestionBank;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;
import player.Player;
import ui.ArtButton;
import ui.GameScreenPanel;
import ui.QuestionPanel;

// Checks without a test library. Needs a display. From the project folder:
//   javac -encoding UTF-8 -d out -sourcepath "src;test" src/main/Game.java test/GameTest.java
//   java -Dsun.java2d.uiScale=1.5 -cp out GameTest
public class GameTest {

    private static int failures;

    public static void main(String[] args) throws Exception {
        filesAreFound();
        musicFollowsSettings();
        SwingUtilities.invokeAndWait(() -> {
            try {
                everySubjectHasEnoughQuestions();
                doubleClickPressesOnce();
                backAsksBeforeLosingWinnings();
                questionTextIsNotCutOff();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
        System.out.println(failures == 0 ? "All checks passed" : failures + " checks failed");
        System.exit(failures == 0 ? 0 : 1); // open sounds and windows would keep Java running
    }

    private static void check(boolean ok, String what) {
        System.out.println((ok ? "ok    " : "FAIL  ") + what);
        if (!ok) failures++;
    }

    private static void filesAreFound() {
        check(FileHandler.gameFile("assets/questions.json").isFile(), "game files are found");
    }

    private static void musicFollowsSettings() throws ReflectiveOperationException {
        Method gain = Sound.class.getDeclaredMethod("musicGain", String.class);
        gain.setAccessible(true);
        float before = Sound.getMusicVolume();
        Sound.setMusicVolume(-80f);
        check((float) gain.invoke(null, Sound.GAME_MUSIC) == -80f, "music that is OFF stays off in a run");
        Sound.setMusicVolume(-25f);
        float quiet = (float) gain.invoke(null, Sound.GAME_MUSIC);
        Sound.setMusicVolume(0f);
        float loud = (float) gain.invoke(null, Sound.GAME_MUSIC);
        check(quiet > -80f && quiet < loud && loud <= 6f, "music in a run follows the volume setting");
        Sound.setMusicVolume(before);
        check(before == -15f, "music starts behind the sound effects");
    }

    private static void everySubjectHasEnoughQuestions() {
        QuestionBank bank = new QuestionBank();
        for (Category category : bank.getCategories()) {
            int count = bank.getAvailable(category).size();
            check(count >= 20, category.getDisplayName() + " has " + count + " questions");
        }
    }

    private static void doubleClickPressesOnce() {
        AtomicInteger presses = new AtomicInteger();
        ArtButton button = new ArtButton("assets/button_next.png", "", presses::incrementAndGet);
        button.setSize(100, 50);
        click(button, 2);
        check(presses.get() == 0, "the second click of a double-click presses nothing");
        click(button, 1);
        check(presses.get() == 1, "a single click presses the button");
    }

    private static void click(Component button, int clickCount) {
        for (int id : new int[] {MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED}) {
            button.dispatchEvent(new MouseEvent(button, id, System.currentTimeMillis(),
                    id == MouseEvent.MOUSE_PRESSED ? InputEvent.BUTTON1_DOWN_MASK : 0,
                    20, 20, clickCount, false, MouseEvent.BUTTON1));
        }
    }

    private static void backAsksBeforeLosingWinnings() throws ReflectiveOperationException {
        GameLogic logic = newRun();
        GameScreenPanel screen = new GameScreenPanel(null, logic);
        logic.assignNewHelper(logic.getHelpers().get(0));
        logic.startQuestion(Category.HISTORY);
        logic.answer(logic.getCurrentQuestion().getCorrectIndex());
        screen.refresh();
        ArtButton back = null;
        for (Component c : screen.getComponents()) if (c instanceof ArtButton) back = (ArtButton) c;
        back.doClick(); // without a window, leaving the run would throw
        String status = ((JLabel) field(screen, "statusLabel")).getText();
        check(status.contains("Back again") && status.contains("1,000"), "Back asks first: " + status);
    }

    // Draws every question, with room to spare on the right, and looks for text past the edge
    private static void questionTextIsNotCutOff() throws ReflectiveOperationException {
        GameLogic logic = newRun();
        logic.assignNewHelper(logic.getHelpers().get(0));
        QuestionPanel panel = new QuestionPanel(null, logic);
        JTextArea text = (JTextArea) field(panel, "textArea");
        JFrame frame = new JFrame();
        frame.setUndecorated(true);
        frame.add(panel);
        for (Dimension size : List.of(new Dimension(1280, 800), new Dimension(1536, 864), new Dimension(1920, 1080))) {
            frame.setSize(size);
            frame.addNotify();
            int cutOff = 0;
            QuestionBank bank = new QuestionBank();
            for (Category category : bank.getCategories()) {
                for (Question question : bank.getAvailable(category)) {
                    set(logic, "currentQuestion", question);
                    panel.showQuestion();
                    frame.validate();
                    if (!textFits(text, frame)) cutOff++;
                }
            }
            check(cutOff == 0, cutOff + " questions cut off at " + size.width + "x" + size.height);
        }
        frame.dispose();
    }

    private static boolean textFits(JTextArea text, JFrame frame) {
        double scale = frame.getGraphicsConfiguration().getDefaultTransform().getScaleX();
        int w = text.getWidth(), h = text.getHeight(), spare = 60;
        if (text.getPreferredSize().height > h) return false;
        BufferedImage image = new BufferedImage((int) ((w + spare) * scale), (int) (h * scale),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.scale(scale, scale);
        g.setClip(0, 0, w + spare, h);
        text.paint(g);
        g.dispose();
        for (int x = (int) Math.ceil(w * scale); x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if (image.getRGB(x, y) >>> 24 > 40) return false;
            }
        }
        return true;
    }

    private static GameLogic newRun() {
        GameLogic logic = new GameLogic();
        logic.setPlayer(new Player("Test"));
        logic.reset();
        return logic;
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    private static void set(Object owner, String name, Object value) throws ReflectiveOperationException {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(owner, value);
    }
}
