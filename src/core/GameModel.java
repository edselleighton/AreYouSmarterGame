// Handles scoring, winnings, progression
package core;

import java.util.HashMap;
import java.util.Map;
import player.Player;

public class GameModel {
    public static final int MAX_QUESTIONS = 10;
    public static final int MAX_CATEGORY_USES = 3;
    public static final int MAX_HELPER_USES = 2;

    private Player player;
    private int totalWinnings;
    private Question currentQuestion;
    private int questionNumber;
    private int questionChoiceIndex;
    private Map<Category, Integer> categoryUseCount;
    private Category currentCategory;
    private Helper[] helpers;
    private int[] helperUsage;
    private Helper currentHelper;
    private int currentHelperIndex;
    private QuestionBank questionBank;

    public GameModel(){
        this.questionBank = new QuestionBank();
        reset();
    }

    public void reset(){
        reset("Player");
    }

    public void reset(String playerName){
        String safeName = playerName == null ? "" : playerName.trim();
        if (safeName.isEmpty()) {
            safeName = "Player";
        }
        questionNumber = 1;
        totalWinnings = 0;
        player = new Player(safeName);
        player.resetLifelines();
        initializeHelpers();
        initializeCategories();
        currentHelper = null;
        currentHelperIndex = -1;
        currentQuestion = null;
        currentCategory = null;
        questionChoiceIndex = -1;
        questionBank.reset();
    }

    public void initializeCategories(){
        categoryUseCount = new HashMap<>();
        categoryUseCount.put(Category.HISTORY, 0);
        categoryUseCount.put(Category.GUESS_THE_PARADIGM, 0);
        categoryUseCount.put(Category.TRUE_OR_FALSE, 0);
        categoryUseCount.put(Category.CODE_SNIPPETS, 0);
    }

    public void initializeHelpers(){
        this.helpers = new Helper[5];
        this.helperUsage = new int[5];
        for(int i = 0; i < 5; i++){
            helpers[i] = new Helper(String.valueOf(i + 1), (i + 1) * 20);
            helperUsage[i] = 0;
        }
    }

    public int[] getHelperUsage(){ return helperUsage; }
    public Helper getCurrentHelper(){ return currentHelper; }
    public int getCurrentHelperIndex(){ return currentHelperIndex; }

    public void setHelper(int index){
        if (index < 0 || index >= helpers.length) {
            throw new IllegalArgumentException("Unknown helper: " + index);
        }
        currentHelperIndex = index;
        currentHelper = helpers[index];
    }

    public void updateHelperUsage(){
        if (currentHelperIndex >= 0) {
            helperUsage[currentHelperIndex]++;
        }
    }

    public void incrementQuestionCounters(){ questionNumber++; }

    public void incrementCategoryUse(Category category){
        if (category != null) {
            categoryUseCount.put(category, categoryUseCount.get(category) + 1);
        }
    }

    public boolean canUseCategory(Category category){
        return category != null && categoryUseCount.get(category) < MAX_CATEGORY_USES;
    }

    public boolean hasAvailableCategory(){
        for (Category category : Category.values()) {
            if (canUseCategory(category)) return true;
        }
        return false;
    }

    public boolean canUseCurrentHelper(int index){
        return index >= 0 && index < helperUsage.length && helperUsage[index] < MAX_HELPER_USES;
    }

    public boolean hasAvailableHelper(){
        for (int count : helperUsage) {
            if (count < MAX_HELPER_USES) return true;
        }
        return false;
    }

    public Category getCurrentCategory(){ return currentCategory; }

    public void setCurrentCategory(int index){
        switch (index) {
            case 0: currentCategory = Category.HISTORY; break;
            case 1: currentCategory = Category.GUESS_THE_PARADIGM; break;
            case 2: currentCategory = Category.TRUE_OR_FALSE; break;
            case 3: currentCategory = Category.CODE_SNIPPETS; break;
            default: throw new IllegalArgumentException("Unknown category: " + index);
        }
    }

    public void incrementScore(int amount){
        totalWinnings += amount;
        player.addWinnings(amount);
    }

    public Player getPlayer(){ return player; }
    public String getPlayerName(){ return player.getName(); }
    public void setPlayer(Player player){ this.player = player; }
    public Question getCurrentQuestion(){ return currentQuestion; }

    public void setCurrentQuestion(Question question){
        this.currentQuestion = question;
        this.questionChoiceIndex = -1;
    }

    public int getQuestionNumber(){ return questionNumber; }
    public int getAnsweredCount(){ return Math.max(0, questionNumber - 1); }
    public int setQuestionNumber(int number){ return questionNumber = number; }
    public int getQuestionChoiceIndex(){ return questionChoiceIndex; }
    public void setQuestionChoiceIndex(int index){ this.questionChoiceIndex = index; }
    public int getTotalWinnings(){ return totalWinnings; }
    public Map<Category, Integer> getCategoryUseCount(){ return categoryUseCount; }
    public boolean isPeekUsed(){ return player.getPeekLifeline().isUsed(); }
    public boolean isCopyUsed(){ return player.getCopyLifeline().isUsed(); }
    public boolean isSaveUsed(){ return player.getSaveLifeline().isUsed(); }
    public boolean canUseLifeline(){ return questionNumber <= MAX_QUESTIONS; }
    public void useSaveLifeline(){ player.getSaveLifeline().useLifeline(); }
    public void useCopyLifeline(){ player.getCopyLifeline().useLifeline(); }
    public void usePeekLifeline(){ player.getPeekLifeline().useLifeline(); }
    public QuestionBank getQuestionBank(){ return questionBank; }
}
