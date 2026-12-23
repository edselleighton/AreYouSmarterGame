package ui;

import Utils.Sound;
import java.awt.event.*;

public class MainMenuPanel extends StreetScreen {

    public MainMenuPanel(GameWindow parent) {
        super(parent, 444, 110, 12, new int[] {200, 360, 520, 1400, 1560, 1720});

        place(new ArtButton("assets/button_start.png", "", this::startGame), 768, 300, 384, 152, 40);
        place(new ArtButton("assets/button_menu.png", "",
                () -> parent.fadeTo(GameWindow.CARD_MENUOPTIONS)), 768, 476, 384, 152, 40);
        place(new ArtButton("assets/button_exit.png", "", () -> System.exit(0)), 768, 652, 384, 152, 40);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {

                if (!Sound.comingFromGame)
                    return;

                Sound.comingFromGame = false;

                Sound.stopBGM();
                Sound.isMenuMusicPlaying = false;
                Sound.playBGM("assets/BgMusic.wav");
            }
        });
    }

    private void startGame() {
        Sound.stopBGM();
        Sound.isMenuMusicPlaying = false;

        Sound.playBGM("assets/GameBg.wav");
        Sound.setBGMVolume(80);

        parent.startRun();
    }
}
