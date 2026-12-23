package ui;

import Utils.Sound;
import java.awt.event.*;
import javax.swing.*;

public class SplashScreenPanel extends StreetScreen {

    private static final int AUTO_START_MS = 80000;

    private final Picture pressAnyKey;
    private boolean started = false;

    public SplashScreenPanel(GameWindow parent) {
        super(parent, 100, 170, 20, new int[] {460, 660, 860, 1060, 1260, 1460});
        Sound.preloadSFX("assets/Clicked.wav", "assets/Hover.wav",
                "assets/pick_classmate.wav", "assets/pick_subject.wav", "assets/peek.wav",
                "assets/copy.wav", "assets/correct.wav", "assets/save.wav", "assets/wrong.wav",
                "assets/final_question.wav", "assets/win.wav", "assets/walk_away.wav",
                "assets/game_over.wav", "assets/thunder.wav");
        Sound.playBGM("assets/BgMusic.wav");

        pressAnyKey = addPicture("assets/lettering_press_any_key.png", 476, 424, 968, 72);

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

        Timer autoStart = new Timer(AUTO_START_MS, e -> proceed());
        autoStart.setRepeats(false);
        autoStart.start();
    }

    private void proceed() {
        if (started) return;
        started = true;
        Sound.playSFX("assets/Clicked.wav");
        parent.fadeTo(GameWindow.CARD_MAINMENU);
    }

    @Override
    protected void animate(double t) {
        super.animate(t);
        pressAnyKey.alpha = t % 1.2 < 0.8 ? 1f : 0.2f;
    }
}
