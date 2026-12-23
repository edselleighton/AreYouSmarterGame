// End game summary class
package ui;

import Utils.Sound;
import core.GameLogic;
import java.awt.*;
import javax.swing.*;

public class ResultScreen extends JPanel {

    private final GameLogic logic;
    private final JLabel title = new JLabel();
    private final JLabel winnings = new JLabel();

    public ResultScreen(GameWindow parent, GameLogic logic) {
        this.logic = logic;

        setBackground(new Color(72, 14, 125));
        setLayout(new GridBagLayout());

        title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 48));
        title.setForeground(Color.WHITE);
        winnings.setFont(new Font(Font.MONOSPACED, Font.BOLD, 32));
        winnings.setForeground(Color.YELLOW);

        JButton againBtn = makeButton("PLAY AGAIN");
        againBtn.addActionListener(e -> parent.startRun());

        JButton menuBtn = makeButton("MAIN MENU");
        menuBtn.addActionListener(e -> {
            Sound.comingFromGame = true;
            parent.switchTo(GameWindow.CARD_MAINMENU);
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttons.setOpaque(false);
        buttons.add(againBtn);
        buttons.add(menuBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(20, 20, 20, 20);
        add(title, gbc);
        add(winnings, gbc);
        add(buttons, gbc);
    }

    public void refresh() {
        title.setText(logic.isWon() ? "YOU WIN!"
                : logic.hasWalkedAway() ? "YOU WALKED AWAY" : "GAME OVER");
        winnings.setText(String.format("Winnings: %,d", logic.getTotalWinnings()));
    }

    private static JButton makeButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> Sound.playSFX("assets/Clicked.wav"));
        return btn;
    }
}
