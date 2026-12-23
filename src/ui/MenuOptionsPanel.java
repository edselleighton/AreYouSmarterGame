package ui;

public class MenuOptionsPanel extends HillsScreen {

    private final Picture charlie;
    private final Picture cat;

    public MenuOptionsPanel(GameWindow parent) {
        super(parent);

        charlie = addClassmate("charlie", 300, 1040);
        cat = addClassmate("cat", 1620, 1040);

        addOption("assets/button_how_to_play.png", GameWindow.CARD_HOWTOPLAY, 130);
        addOption("assets/button_high_scores.png", GameWindow.CARD_HIGHSCORES, 314);
        addOption("assets/button_settings.png", GameWindow.CARD_SETTINGS, 498);
        place(new ArtButton("assets/button_back.png", "",
                () -> parent.fadeTo(GameWindow.CARD_MAINMENU)), 768, 706, 384, 152, 40);
    }

    private void addOption(String art, String card, int y) {
        place(new ArtButton(art, "", () -> parent.fadeTo(card)), 616, y, 688, 152, 40);
    }

    @Override
    protected void animate(double t) {
        charlie.dy = hop(t % 5 - 1, 48);
        cat.dy = hop(t % 5 - 1.4, 48);
    }
}
