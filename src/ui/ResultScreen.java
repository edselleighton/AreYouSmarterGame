// End game summary class
package ui;

import Utils.Sound;
import core.GameLogic;
import java.awt.*;
import javax.swing.*;

public class ResultScreen extends ArtPanel {

    private final GameWindow parent;
    private final GameLogic logic;

    public ResultScreen(GameWindow parent, GameLogic logic) {
        this.parent = parent;
        this.logic = logic;
    }

    public void refresh() {
        if (logic.isWon()) {
            clearScreen("assets/win_background.png");
            addPicture("assets/lettering_you_win.png", 564, 70, 792, 162);
            addCharacter("assets/classmate_cat.png", 170, 1040);
            addCharacter("assets/classmate_frog.png", 450, 1040);
            addCharacter("assets/classmate_bunny.png", 1470, 1040);
            addCharacter("assets/classmate_duck.png", 1750, 1040);
            addCharacter("assets/trophy.png", 960, 750);
        } else if (logic.hasWalkedAway()) {
            clearScreen("assets/walk_away_background.png");
            addPicture("assets/lettering_you_walked_away.png", 248, 70, 1424, 144);
            addCharacter("assets/classmate_bunny.png", 300, 1040);
            addCharacter("assets/classmate_cat.png", 1470, 1040);
        } else {
            clearScreen("assets/lose_background.png");
            addPicture("assets/lettering_game_over.png", 474, 70, 972, 162);
            addCharacter("assets/classmate_frog.png", 300, 1040);
            addCharacter("assets/classmate_panda.png", 1470, 1040);
        }

        addPicture("assets/winnings_plaque.png", 520, 290, 880, 192);
        JLabel winnings = new JLabel(String.format("Winnings: %,d", logic.getTotalWinnings()),
                SwingConstants.CENTER);
        winnings.setForeground(Color.YELLOW);
        place(winnings, 552, 306, 800, 144, 56);

        place(new ArtButton("assets/button_play_again.png", "", parent::startRun),
                725, 780, 469, 133, 40);
        place(new ArtButton("assets/button_main_menu.png", "", () -> {
            Sound.comingFromGame = true;
            parent.switchTo(GameWindow.CARD_MAINMENU);
        }), 732, 925, 455, 133, 40);
        refreshScreen();
    }
}
