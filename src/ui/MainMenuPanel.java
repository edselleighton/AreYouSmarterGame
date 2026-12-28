package ui;

import Utils.Sound;
import java.awt.event.*;

public class MainMenuPanel extends StreetScreen {

    // The cutscene starts from the same picture
    static final int TITLE_X = 444;
    static final int TITLE_Y = 110;
    static final int TITLE_SIZE = 12;
    static final int[] CAST_X = {200, 360, 520, 1400, 1560, 1720};
    static final int[] BUTTON_Y = {300, 476, 652};

    public MainMenuPanel(GameWindow parent) {
        super(parent, TITLE_X, TITLE_Y, TITLE_SIZE, CAST_X);

        place(new ArtButton("assets/button_start.png", "", this::startGame), 768, BUTTON_Y[0], 384, 152, 40);
        place(new ArtButton("assets/button_menu.png", "",
                () -> parent.fadeTo(GameWindow.CARD_MENUOPTIONS)), 768, BUTTON_Y[1], 384, 152, 40);
        place(new ArtButton("assets/button_exit.png", "", () -> System.exit(0)), 768, BUTTON_Y[2], 384, 152, 40);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {

                if (!Sound.comingFromGame)
                    return;

                Sound.comingFromGame = false;

                Sound.stopBGM();
                Sound.isMenuMusicPlaying = false;
                Sound.playBGM(Sound.MENU_MUSIC);
            }
        });
    }

    private void startGame() {
        Sound.stopBGM();
        parent.startFromMenu(seconds());
    }
}
