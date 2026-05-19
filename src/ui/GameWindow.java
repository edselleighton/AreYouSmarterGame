package ui;

import core.GameModel;
import core.HighScoreRepository;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import utils.Sound;

// Fullscreen borderless game window with CardLayout.
public class GameWindow extends JFrame {
    private CardLayout layout;
    private JPanel mainPanel;
    private final Map<String, JComponent> screens = new HashMap<>();
    public static Font customFont;
    private HighScoreRepository highScoreRepository;

    public static final String CARD_SPLASH = "splash";
    public static final String CARD_MAINMENU = "mainMenu";
    public static final String CARD_NAMEENTRY = "nameEntry";
    public static final String CARD_GAME = "gameScreen";
    public static final String CARD_RESULT = "result";
    public static final String CARD_MENUOPTIONS = "menuOptions";
    public static final String CARD_HOWTOPLAY = "howToPlay";
    public static final String CARD_SETTINGS = "settings";
    public static final String CARD_HIGHSCORES = "highScores";

    public GameWindow() {
        super("Are You Smarter Than a 5th Grader?");
        setUndecorated(true);
        setResizable(false);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        loadCustomFont();

        layout = new CardLayout();
        mainPanel = new JPanel(layout);
        highScoreRepository = new HighScoreRepository();

        addCard(CARD_SPLASH, new SplashScreenPanel(this));
        addCard(CARD_MAINMENU, new MainMenuPanel(this));
        addCard(CARD_NAMEENTRY, new NameEntryPanel(this));
        addCard(CARD_GAME, new GameScreenPanel(this));
        addCard(CARD_RESULT, new ResultScreen(this));
        addCard(CARD_MENUOPTIONS, new MenuOptionsPanel(this));
        addCard(CARD_HOWTOPLAY, new HowToPlayPanel(this));
        addCard(CARD_SETTINGS, new SettingPanel(this));
        addCard(CARD_HIGHSCORES, new HighScorePanel(this));

        getContentPane().add(mainPanel);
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
        if (CARD_HIGHSCORES.equals(name)) {
            ((HighScorePanel) getScreen(CARD_HIGHSCORES)).refreshScores();
        }

        if (CARD_GAME.equals(name)) {
            Sound.playGameBGM();
            Sound.setBGMVolume(80);
        } else {
            Sound.playMenuBGM();
        }

        layout.show(mainPanel, name);
    }

    public void switchTo(String name) { showCard(name); }

    public void startGameWithPlayer(String playerName) {
        GameScreenPanel game = (GameScreenPanel) getScreen(CARD_GAME);
        game.startNewGame(playerName);
        switchTo(CARD_GAME);
        HelpersUI.fadeInComponent(game, 18, 0.06f, null);
    }

    public void showGameResult(GameModel model, String outcome) {
        highScoreRepository.addHighScore(model.getPlayer());
        ResultScreen result = (ResultScreen) getScreen(CARD_RESULT);
        result.showResult(model, outcome);
        switchTo(CARD_RESULT);
    }

    public JComponent getScreen(String name) { return screens.get(name); }
    public HighScoreRepository getHighScoreRepository(){ return highScoreRepository; }

    private void loadCustomFont() {
        try {
            customFont = Font.createFont(Font.TRUETYPE_FONT, utils.AssetPath.file("assets/Pixelette Regular.ttf"))
                    .deriveFont(12f);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(customFont);
        } catch (Exception e) {
            customFont = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        }
    }
}
