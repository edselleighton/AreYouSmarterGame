// Handles scoring, winnings, progression
package core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import player.Player;

public class GameLogic {

    public enum Outcome { CORRECT, SAVED, WRONG }

    // Winnings after each correct answer; the last one is the final question
    private static final int[] PRIZES = {
        1_000, 2_000, 5_000, 10_000, 25_000, 50_000,
        100_000, 175_000, 300_000, 500_000, 1_000_000
    };
    public static final int TOTAL_QUESTIONS = PRIZES.length;
    private static final int MAX_CATEGORY_USES = 2;
    private static final int QUESTIONS_PER_HELPER = 2;

    private Player player;
    private Question currentQuestion;
    private int questionNumber;
    private boolean lost;
    private boolean walkedAway;

    private final Map<Category, Integer> categoryUseCount = new EnumMap<>(Category.class);
    private final QuestionBank questionBank = new QuestionBank();

    private Helper currentHelper;
    private List<Helper> helpers = new ArrayList<>();
    private int questionsWithCurrentHelper; //0-2 counter
    private int helperSuggestionIndex; // -1 until the helper has answered this question

    public void reset(){
        questionNumber = 1;
        lost = false;
        walkedAway = false;
        player.setWinnings(0);
        player.resetLifelines();
        helpers = initializeHelpers();
        currentHelper = null;
        questionsWithCurrentHelper = 0;
        helperSuggestionIndex = -1;
        currentQuestion = null;
        categoryUseCount.clear();
        questionBank.reset();
    }

    private List<Helper> initializeHelpers(){
        // Accuracy is shuffled each run, so the player can't learn who is best
        List<Integer> accuracies = new ArrayList<>(List.of(20, 40, 60, 80, 100));
        Collections.shuffle(accuracies);
        List<Helper> result = new ArrayList<>();
        for (int i = 0; i < accuracies.size(); i++) {
            result.add(new Helper(String.valueOf((char) ('A' + i)), accuracies.get(i)));
        }
        return result;
    }

    // --- Progress ---

    public boolean isFinalQuestion(){
        return questionNumber == TOTAL_QUESTIONS;
    }
    public boolean isWon(){
        return questionNumber > TOTAL_QUESTIONS;
    }
    public boolean isOver(){
        return lost || walkedAway || isWon();
    }
    public boolean hasWalkedAway(){
        return walkedAway;
    }
    // Ends the run and keeps the winnings so far
    public void walkAway(){
        walkedAway = true;
    }
    public int getQuestionNumber(){
        return questionNumber;
    }
    public int getTotalWinnings(){
        return player == null ? 0 : player.getWinnings();
    }
    public int getCurrentPrize(){
        return PRIZES[questionNumber - 1];
    }
    public void setPlayer(Player player){
        this.player = player;
    }

    // --- Helpers ---

    public boolean needsNewHelper(){
        return !isFinalQuestion() &&
                (currentHelper == null || questionsWithCurrentHelper >= QUESTIONS_PER_HELPER);
    }
    public void assignNewHelper(Helper helper){
        currentHelper = helper;
        helpers.remove(helper);
        questionsWithCurrentHelper = 0;
    }
    public Helper getCurrentHelper(){
        return currentHelper;
    }
    public List<Helper> getHelpers(){
        return helpers;
    }

    // --- Questions ---

    public boolean canUseCategory(Category category){
        return remainingUses(category) > 0;
    }
    private int remainingUses(Category category){
        return MAX_CATEGORY_USES - categoryUseCount.getOrDefault(category, 0);
    }

    public void startQuestion(Category category){
        categoryUseCount.merge(category, 1, Integer::sum);
        currentQuestion = category == Category.RANDOM_CHOICE
                ? drawRandomChoice()
                : questionBank.getQuestion(category);
        helperSuggestionIndex = -1;
    }
    public void startFinalQuestion(){
        currentQuestion = questionBank.getFinalQuestion();
        helperSuggestionIndex = -1;
    }
    // Leaves each category enough questions for the uses it still has
    private Question drawRandomChoice(){
        List<Question> pool = new ArrayList<>();
        for (Category category : questionBank.getCategories()) {
            List<Question> available = questionBank.getAvailable(category);
            if (available.size() > remainingUses(category)) pool.addAll(available);
        }
        return questionBank.draw(pool);
    }
    public Question getCurrentQuestion(){
        return currentQuestion;
    }

    // A wrong answer ends the run with nothing, unless Save is still unused
    public Outcome answer(int index){
        Outcome outcome = Outcome.CORRECT;
        if (!currentQuestion.isCorrect(index)) {
            if (!canUse(player.getSaveLifeline())) {
                lost = true;
                player.setWinnings(0);
                return Outcome.WRONG;
            }
            player.getSaveLifeline().useLifeline();
            outcome = Outcome.SAVED;
        }
        player.setWinnings(getCurrentPrize());
        questionNumber++;
        questionsWithCurrentHelper++;
        return outcome;
    }

    // --- Lifelines (not available on the final question) ---

    private boolean canUse(Lifeline lifeline){
        return !isFinalQuestion() && !lifeline.isUsed();
    }
    public boolean canPeek(){
        return canUse(player.getPeekLifeline());
    }
    public boolean canCopy(){
        return canUse(player.getCopyLifeline());
    }
    public boolean canSave(){
        return canUse(player.getSaveLifeline());
    }

    // See the helper's answer, then choose freely
    public int peek(){
        player.getPeekLifeline().useLifeline();
        return getHelperSuggestion();
    }
    // Lock in the helper's answer
    public int copy(){
        player.getCopyLifeline().useLifeline();
        return getHelperSuggestion();
    }
    private int getHelperSuggestion(){
        if (helperSuggestionIndex < 0) {
            helperSuggestionIndex = currentHelper.suggestAnswerIndex(
                    currentQuestion.getOptions(), currentQuestion.getCorrectIndex());
        }
        return helperSuggestionIndex;
    }
}
