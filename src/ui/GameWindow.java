package ui;

import core.GameLogic;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import player.Player;

//Fullscreen borderless Game Window with CardLayout.
public class GameWindow extends JFrame {

    private CardLayout layout;
    private JPanel mainPanel;
    private final Map<String, JComponent> screens = new HashMap<>();

    private final GameLogic logic = new GameLogic();
    private GameScreenPanel subjectScreen;
    private QuestionPanel questionScreen;
    private ResultScreen resultScreen;

    public static final String CARD_SPLASH = "splash";
    public static final String CARD_MAINMENU = "mainMenu";
    public static final String CARD_GAME = "gameScreen";
    public static final String CARD_MENUOPTIONS = "menuOptions";
    public static final String CARD_HOWTOPLAY = "howToPlay";
    public static final String CARD_SETTINGS = "settings";
    public static final String CARD_HIGHSCORES = "highScores";
    public static final String CARD_QUESTION = "question";
    public static final String CARD_RESULT = "result";


    public GameWindow() {
        super("Are You Smarter Than a 5th Grader?");

        // === FULLSCREEN MODE (Safe Borderless Fullscreen) ===
        setUndecorated(true);           // remove title bar
        setResizable(false);            // keep fixed
        setExtendedState(JFrame.MAXIMIZED_BOTH); // fullscreen on display

        layout = new CardLayout();
        mainPanel = new JPanel(layout);
        

        // create and register screens
        addCard(CARD_SPLASH, new SplashScreenPanel(this));
        addCard(CARD_MAINMENU, new MainMenuPanel(this));
        subjectScreen = new GameScreenPanel(this, logic);
        questionScreen = new QuestionPanel(this, logic);
        resultScreen = new ResultScreen(this, logic);
        addCard(CARD_GAME, subjectScreen);
        addCard(CARD_QUESTION, questionScreen);
        addCard(CARD_RESULT, resultScreen);
        addCard(CARD_MENUOPTIONS, new MenuOptionsPanel(this));
        addCard(CARD_HOWTOPLAY, new HowToPlayPanel(this));
        addCard(CARD_SETTINGS, new SettingPanel(this));
        addCard(CARD_HIGHSCORES, new HighScorePanel(this));

        getContentPane().add(mainPanel);

        // ESC closes game (optional)
        getRootPane().registerKeyboardAction(
                e -> System.exit(0),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        setVisible(true);

        showCard(CARD_SPLASH);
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
        HelpersUI.fadeInComponent(getScreen(name), 18, 0.06f, null);
    }

    public void switchTo(String name) {
        showCard(name);
    }

    public void startRun() {
        logic.setPlayer(new Player("Player"));
        logic.reset();
        nextStep();
    }

    // Shows whichever screen the run needs next
    public void nextStep() {
        if (logic.isOver()) {
            resultScreen.refresh();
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
