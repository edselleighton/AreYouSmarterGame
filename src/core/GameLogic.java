// Handles scoring, winnings, progression
package core;

public class GameLogic {
    private GameModel model;
    private boolean isOver;
    private boolean lastAnswerSaved;

    public GameLogic(GameModel model){
        this.model = model;
        this.isOver = false;
        this.lastAnswerSaved = false;
    }

    public NextStep lockAnswer(){
        lastAnswerSaved = false;
        if (model.getCurrentQuestion() == null || model.getQuestionChoiceIndex() < 0) {
            return NextStep.NEXT_QUESTION;
        }

        boolean correct = model.getCurrentQuestion().isCorrect(model.getQuestionChoiceIndex());
        if (!correct) {
            if (model.canUseLifeline() && !model.isSaveUsed()) {
                model.useSaveLifeline();
                lastAnswerSaved = true;
            } else {
                isOver = true;
                return NextStep.GAME_OVER;
            }
        }

        model.incrementScore(100);
        model.incrementQuestionCounters();
        model.incrementCategoryUse(model.getCurrentCategory());
        model.updateHelperUsage();

        if (model.getQuestionNumber() > GameModel.MAX_QUESTIONS) {
            isOver = true;
            return NextStep.LAST_QUESTION;
        }
        if (!model.canUseCurrentHelper(model.getCurrentHelperIndex())) {
            return model.hasAvailableHelper() ? NextStep.PICK_HELPER : NextStep.LAST_QUESTION;
        }
        if (!model.canUseCategory(model.getCurrentCategory())) {
            return model.hasAvailableCategory() ? NextStep.PICK_CATEGORY : NextStep.LAST_QUESTION;
        }
        return NextStep.NEXT_QUESTION;
    }

    public void startGame(){ startGame("Player"); }

    public void startGame(String playerName){
        model.reset(playerName);
        isOver = false;
        lastAnswerSaved = false;
    }

    public boolean wasLastAnswerSaved(){ return lastAnswerSaved; }
    public boolean isOver(){ return isOver; }
    public void onDropOut(){ isOver = true; }
    public void selectHelper(int index){ model.setHelper(index); }
    public void selectCategory(int index){ model.setCurrentCategory(index); }

    public void loadQuestion(){
        if (model.getCurrentCategory() != null && model.canUseCategory(model.getCurrentCategory())){
            model.setCurrentQuestion(model.getQuestionBank().getQuestion(model.getCurrentCategory()));
        }
    }

    public Question showQuestion(){ return model.getCurrentQuestion(); }
}
