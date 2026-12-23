// Stores questions by category
package core;

import Utils.FileHandler;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;


public class QuestionBank{
    private static final String QUESTION_FILE = "assets/questions.json";

    private final Map<Category, List<Question>> questionsByCategory;
    private final Set<Question> askedQuestions = new HashSet<>();
    private final Random random = new Random();

    public QuestionBank(){
        questionsByCategory = FileHandler.loadQuestionsFromFile(QUESTION_FILE);
    }

    public Question getQuestion(Category category){
        return draw(getAvailable(category));
    }

    public Question getFinalQuestion(){
        return draw(questionsByCategory.keySet().stream()
            .flatMap(category -> getAvailable(category).stream())
            .toList());
    }

    public List<Question> getAvailable(Category category){
        return questionsByCategory.get(category).stream()
            .filter(q -> !askedQuestions.contains(q))
            .toList();
    }

    public Set<Category> getCategories(){
        return questionsByCategory.keySet();
    }

    public Question draw(List<Question> questions){
        if(questions.isEmpty()){
            throw new IllegalStateException("No more questions available");
        }
        Question selected = questions.get(random.nextInt(questions.size()));
        askedQuestions.add(selected);
        return selected;
    }

    public void reset(){
        askedQuestions.clear();
    }
}
