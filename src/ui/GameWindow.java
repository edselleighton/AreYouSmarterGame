package ui;

import Utils.HighScores;
import Utils.Sound;
import core.GameLogic;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import player.Player;

//Fullscreen borderless Game Window with CardLayout.
public class GameWindow extends JFrame {

    private CardLayout layout;
    private JPanel mainPanel;
    private final Map<String, JComponent> screens = new HashMap<>();

    private final GameLogic logic = new GameLogic();
    private final HighScores highScores = new HighScores();
    private GameScreenPanel subjectScreen;
    private QuestionPanel questionScreen;
    private ResultScreen resultScreen;
    private CutscenePanel cutscene;
    private boolean cutsceneShown = false;
    private HighScorePanel highScoreScreen;

    public static final String CARD_SPLASH = "splash";
    public static final String CARD_MAINMENU = "mainMenu";
    public static final String CARD_CUTSCENE = "cutscene";
    public static final String CARD_GAME = "gameScreen";
    public static final String CARD_MENUOPTIONS = "menuOptions";
    public static final String CARD_HOWTOPLAY = "howToPlay";
    public static final String CARD_SETTINGS = "settings";
    public static final String CARD_HIGHSCORES = "highScores";
    public static final String CARD_QUESTION = "question";
    public static final String CARD_RESULT = "result";


    public GameWindow() {
        super("A Million-Bytes");

        // === FULLSCREEN MODE (Safe Borderless Fullscreen) ===
        setUndecorated(true);           // remove title bar
        setResizable(false);            // keep fixed
        setExtendedState(JFrame.MAXIMIZED_BOTH); // fullscreen on display

        layout = new CardLayout();
        mainPanel = new JPanel(layout);
        

        // create and register screens
        addCard(CARD_SPLASH, new SplashScreenPanel(this));
        addCard(CARD_MAINMENU, new MainMenuPanel(this));
        cutscene = new CutscenePanel(this);
        addCard(CARD_CUTSCENE, cutscene);
        subjectScreen = new GameScreenPanel(this, logic);
        questionScreen = new QuestionPanel(this, logic);
        resultScreen = new ResultScreen(this, logic);
        addCard(CARD_GAME, subjectScreen);
        addCard(CARD_QUESTION, questionScreen);
        addCard(CARD_RESULT, resultScreen);
        addCard(CARD_MENUOPTIONS, new MenuOptionsPanel(this));
        addCard(CARD_HOWTOPLAY, new HowToPlayPanel(this));
        addCard(CARD_SETTINGS, new SettingPanel(this));
        highScoreScreen = new HighScorePanel(this, highScores);
        addCard(CARD_HIGHSCORES, highScoreScreen);

        getContentPane().add(mainPanel);

        // ESC closes game (optional)
        getRootPane().registerKeyboardAction(
                e -> System.exit(0),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        preloadImages();
        setVisible(true);

        showCard(CARD_SPLASH);
    }

    // The menu screens load their own images above; these are first needed during a run
    private static void preloadImages() {
        Images.preload(
                List.of("assets/street_background.png", "assets/street_lights.png",
                        "assets/hills_background.png", "assets/classroom_background.png",
                        "assets/hallway_background.png", "assets/storm_background.png",
                        "assets/school_background.png", "assets/school.png",
                        "assets/hallway_open_door.png"),
                List.of("assets/button_small.png", "assets/button_peek.png", "assets/button_copy.png",
                        "assets/button_walk_away_amount.png", "assets/button_next.png",
                        "assets/answer_normal.png", "assets/answer_correct.png", "assets/answer_wrong.png",
                        "assets/button_play_again.png", "assets/button_main_menu.png"),
                List.of("assets/pick_window.png", "assets/question_window.png",
                        "assets/winnings_plaque.png", "assets/lettering_you_win.png",
                        "assets/storm_cloud_big.png", "assets/storm_cloud_small.png",
                        "assets/lettering_you_walked_away.png", "assets/lettering_game_over.png"));
    }

    private void addCard(String name, JComponent comp) {
        screens.put(name, comp);
        mainPanel.add(comp, name);
    }

    public void showCard(String name) {
        layout.show(mainPanel, name);
    }

    public void fadeTo(String name) {
        showCard(name);
        ((ArtPanel) getScreen(name)).fadeIn();
    }

    public void switchTo(String name) {
        showCard(name);
    }

    public void startRun() {
        newRun();
        nextStep();
    }

    // The first run after opening the game starts with the cutscene. menuTime is the menu's clock.
    void startFromMenu(double menuTime) {
        newRun();
        if (cutsceneShown) {
            Sound.playBGM(Sound.GAME_MUSIC);
            nextStep();
            return;
        }
        cutsceneShown = true;
        Sound.prepareBGM(Sound.GAME_MUSIC);
        cutscene.play(menuTime);
        showCard(CARD_CUTSCENE);
    }

    private void newRun() {
        logic.setPlayer(new Player("Player"));
        logic.reset();
    }

    // The first screen of a run as it will look, so the cutscene can bring it in
    BufferedImage pictureOfNextStep() {
        questionScreen.showHelperPick();
        questionScreen.doLayout();
        AffineTransform toScreen = getGraphicsConfiguration().getDefaultTransform();
        BufferedImage picture = new BufferedImage(
                (int) Math.round(questionScreen.getWidth() * toScreen.getScaleX()),
                (int) Math.round(questionScreen.getHeight() * toScreen.getScaleY()),
                BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = picture.createGraphics();
        g.transform(toScreen);
        questionScreen.paint(g);
        g.dispose();
        return picture;
    }

    // Shows whichever screen the run needs next
    public void nextStep() {
        if (logic.isOver()) {
            int place = highScores.add(logic.getTotalWinnings());
            highScoreScreen.refresh();
            resultScreen.refresh(place);
            showCard(CARD_RESULT);
        } else if (logic.needsNewHelper()) {
            questionScreen.showHelperPick();
            showCard(CARD_QUESTION);
        } else if (logic.isFinalQuestion()) {
            logic.startFinalQuestion();
            showQuestion();
        } else {
            subjectScreen.refresh();
            showCard(CARD_GAME);
        }
    }

    public void showQuestion() {
        questionScreen.showQuestion();
        showCard(CARD_QUESTION);
    }

    public JComponent getScreen(String name) {
        return screens.get(name);
    }
}
