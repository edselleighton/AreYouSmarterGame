package core;

import player.Player;

public class ScoreEntry {
    private String name;
    private int score;

    public ScoreEntry(){
        this("Player", 0);
    }

    public ScoreEntry(Player player){
        this(player.getName(), player.getWinnings());
    }

    public ScoreEntry(String name, int score){
        String safeName = name == null ? "" : name.trim();
        this.name = safeName.isEmpty() ? "Player" : safeName;
        this.score = score;
    }

    public String getName(){ return name; }
    public int getScore(){ return score; }
}
