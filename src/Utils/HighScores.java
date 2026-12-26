// Keeps the five best runs, saved between sessions
package Utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class HighScores {

    public static final int MAX_SCORES = 5;

    public record Score(int winnings, LocalDate date) { }

    private final Path file;
    private final List<Score> scores = new ArrayList<>(); // best first

    public HighScores() {
        this(defaultFile());
    }

    public HighScores(Path file) {
        this.file = file;
        load();
    }

    // The player's own data folder, because an installed game can't write next to itself
    private static Path defaultFile() {
        String appData = System.getenv("LOCALAPPDATA");
        Path folder = appData != null && !appData.isBlank()
                ? Path.of(appData, "AreYouSmarterGame")
                : Path.of(System.getProperty("user.home"), ".areyousmartergame");
        return folder.resolve("highscores.txt");
    }

    public List<Score> getScores() {
        return List.copyOf(scores);
    }

    // Returns the place the run took, from 1, or 0 when it didn't make the list
    public int add(int winnings) {
        if (winnings <= 0) return 0;
        int place = insert(new Score(winnings, LocalDate.now()));
        if (place > 0) save();
        return place;
    }

    // On a tie the earlier run stays ahead
    private int insert(Score score) {
        int index = 0;
        while (index < scores.size() && scores.get(index).winnings() >= score.winnings()) index++;
        if (index >= MAX_SCORES) return 0;
        scores.add(index, score);
        if (scores.size() > MAX_SCORES) scores.remove(MAX_SCORES);
        return index + 1;
    }

    // Each line is the winnings and the date, such as "50000 2026-12-26"
    private void load() {
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file)) {
                String[] parts = line.trim().split(" ");
                if (parts.length != 2) continue;
                try {
                    insert(new Score(Integer.parseInt(parts[0]), LocalDate.parse(parts[1])));
                } catch (NumberFormatException | DateTimeParseException e) {
                    // skip a damaged line and keep the rest
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read high scores: " + e);
        }
    }

    // If this fails, the scores still show until the game closes
    private void save() {
        List<String> lines = new ArrayList<>();
        for (Score score : scores) lines.add(score.winnings() + " " + score.date());
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            System.err.println("Could not save high scores: " + e);
        }
    }
}
