package ui;

import java.awt.*;

// The outdoor hills behind the menu options, settings, how to play and high scores
abstract class HillsScreen extends ArtPanel {

    protected final GameWindow parent;

    HillsScreen(GameWindow parent) {
        this.parent = parent;
        clearScreen("assets/hills_background.png");
    }

    protected void addBackButton(String card) {
        place(new ArtButton("assets/button_back.png", "", () -> parent.fadeTo(card)),
                32, 915, 336, 133, 40);
    }

    @Override
    protected void paintSky(Graphics2D g, double t) {
        Sky.paint(g, t);
    }
}
