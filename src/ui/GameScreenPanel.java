package ui;

import utils.Sound;
import core.GameLogic;
import core.GameModel;
import core.NextStep;
import java.awt.*;
import javax.swing.*;

public class GameScreenPanel extends JPanel {
    private final GameWindow parent;
    private static final String BACKGROUND = "assets/ChooseSub_BG.png";
    private Image bgImage;
    private CategoryPanel categoryPanel;
    private HelperPanel helperPanel;
    private QuestionPanel questionPanel;
    private GameLogic gameLogic;
    private GameModel gameModel;
    private CardLayout layout;

    public GameScreenPanel(GameWindow parent) {
        this.parent = parent;
        this.categoryPanel = new CategoryPanel(this);
        this.helperPanel = new HelperPanel(this);
        this.questionPanel = new QuestionPanel(this);
        this.gameModel = new GameModel();
        this.gameLogic = new GameLogic(gameModel);
        this.layout = new CardLayout();
        setOpaque(false);
        setLayout(layout);
        add(helperPanel, "helper");
        add(categoryPanel, "category");
        add(questionPanel, "question");

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon bgIc = new ImageIcon(utils.AssetPath.path(BACKGROUND));
        if (bgIc.getIconWidth() > 0) bgImage = bgIc.getImage().getScaledInstance(screen.width, screen.height, Image.SCALE_SMOOTH);
    }

    public void startNewGame(String playerName) {
        gameLogic.startGame(playerName);
        helperPanel.refresh();
        categoryPanel.refresh();
        questionPanel.clearStatus();
        showCard("helper");
    }

    public void backToMenu(){
        Sound.comingFromGame = true;
        parent.switchTo(GameWindow.CARD_MAINMENU);
    }

    public void showCard(String name) { layout.show(this, name); }
    public void switchTo(String name) { showCard(name); }
    public GameLogic getGameLogic(){ return gameLogic; }
    public GameModel getModel(){ return gameModel; }

    public void onDropOut(){
        gameLogic.onDropOut();
        showResult("You dropped out.");
    }

    public void onLockAnswer(){ handleNext(gameLogic.lockAnswer()); }
    public void onCategorySelected(){ handleNext(NextStep.NEXT_QUESTION); }
    public void onHelperSelected(){ handleNext(NextStep.PICK_CATEGORY); }

    public void handleNext(NextStep step){
        switch (step){
            case NEXT_QUESTION:
                gameLogic.loadQuestion();
                questionPanel.initializeQuestion();
                showCard("question");
                break;
            case PICK_CATEGORY:
                categoryPanel.refresh();
                showCard("category");
                break;
            case PICK_HELPER:
                helperPanel.refresh();
                showCard("helper");
                break;
            case LAST_QUESTION:
                showResult("You completed the quiz.");
                break;
            case GAME_OVER:
                showResult("Game over.");
                break;
        }
    }

    private void showResult(String outcome) {
        Sound.comingFromGame = true;
        parent.showGameResult(gameModel, outcome);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
    }
}
