package core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import player.Player;

public class HighScoreRepository {
    private static final String FILE_NAME = "assets/highscores.json";
    private static final int MAX_SCORES = 10;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private List<ScoreEntry> highscores;

    public HighScoreRepository(){
        this.highscores = new ArrayList<>();
        loadHighScores();
    }

    public void loadHighScores(){ highscores = readHighscores(); }

    public void addHighScore(Player player){
        if (player == null) return;
        highscores.add(new ScoreEntry(player));
        sortAndTrim();
        saveHighScores();
    }

    public void saveHighScores(){
        Path path = utils.AssetPath.asPath(FILE_NAME);
        try {
            Path parent = path.getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.write(path, gson.toJson(highscores).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException("Could not save high scores", e);
        }
    }

    public List<ScoreEntry> getHighscores(){
        loadHighScores();
        return new ArrayList<>(highscores);
    }

    private List<ScoreEntry> readHighscores(){
        Path path = utils.AssetPath.asPath(FILE_NAME);
        try {
            if (!Files.exists(path)){
                Path parent = path.getParent();
                if (parent != null) Files.createDirectories(parent);
                Files.write(path, "[]".getBytes(StandardCharsets.UTF_8));
            }
            String json = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            Type type = new TypeToken<List<ScoreEntry>>() {}.getType();
            List<ScoreEntry> loaded = gson.fromJson(json, type);
            if (loaded == null) loaded = new ArrayList<>();
            highscores = loaded;
            sortAndTrim();
            return new ArrayList<>(highscores);
        } catch (IOException e) {
            throw new RuntimeException("Could not load high scores", e);
        }
    }

    private void sortAndTrim(){
        highscores.sort(Comparator.comparingInt(ScoreEntry::getScore).reversed());
        if (highscores.size() > MAX_SCORES) {
            highscores = new ArrayList<>(highscores.subList(0, MAX_SCORES));
        }
    }
}
