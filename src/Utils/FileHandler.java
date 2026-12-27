package Utils;

// Reads the question file for QuestionBank
// (saving and loading high scores is still to do)

import core.Category;
import core.Question;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FileHandler {

    private static final Map<String, Category> CATEGORY_KEYS = Map.of(
            "History", Category.HISTORY,
            "GuessTheParadigm", Category.GUESS_THE_PARADIGM,
            "TrueOrFalse", Category.TRUE_OR_FALSE,
            "CodeSnippets", Category.CODE_SNIPPETS);

    private static final File GAME_FOLDER = gameFolder();

    // A game file such as "assets/title.png", wherever the game was started from
    public static File gameFile(String path) {
        return new File(GAME_FOLDER, path);
    }

    // The folder with assets in it: beside the jar, or above the compiled classes
    private static File gameFolder() {
        try {
            File folder = new File(FileHandler.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            while (folder != null) {
                if (new File(folder, "assets/questions.json").isFile()) return folder;
                folder = folder.getParentFile();
            }
        } catch (URISyntaxException | RuntimeException e) {
            e.printStackTrace();
        }
        return new File("").getAbsoluteFile(); // the folder the game was started from
    }

    public static Map<Category, List<Question>> loadQuestionsFromFile(String filePath) {
        Map<?, ?> root;
        try {
            root = (Map<?, ?>) new JsonParser(Files.readString(gameFile(filePath).toPath())).parse();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read questions from " + filePath, e);
        }

        Map<Category, List<Question>> result = new EnumMap<>(Category.class);
        CATEGORY_KEYS.forEach((key, category) -> {
            List<Question> questions = new ArrayList<>();
            for (Object entry : (List<?>) root.get(key)) {
                questions.add(toQuestion((Map<?, ?>) entry, category));
            }
            result.put(category, questions);
        });
        return result;
    }

    private static Question toQuestion(Map<?, ?> entry, Category category) {
        boolean multipleChoice = "multiple".equals(entry.get("type"));

        List<String> options = new ArrayList<>();
        if (multipleChoice) {
            for (Object choice : (List<?>) entry.get("choices")) {
                options.add((String) choice);
            }
            Collections.shuffle(options);
        } else {
            options.addAll(List.of("True", "False"));
        }

        String text = ((String) entry.get("question")).trim();
        if (entry.get("code") != null) {
            text += "\n\n" + entry.get("code");
        }

        String answer = String.valueOf(entry.get("answer"));
        if (!options.contains(answer)) {
            throw new IllegalStateException("Answer is not one of the choices: " + text);
        }
        return new Question(text, options.toArray(new String[0]), answer, category, multipleChoice);
    }

    // Small JSON reader, so the game needs no external library
    private static class JsonParser {
        private final String s;
        private int pos = 0;

        JsonParser(String s) {
            this.s = s;
        }

        Object parse() {
            char c = peek();
            if (c == '{') {
                Map<String, Object> map = new LinkedHashMap<>();
                pos++;
                while (peek() != '}') {
                    String key = parseString();
                    expect(':');
                    map.put(key, parse());
                    if (peek() != '}') expect(',');
                }
                pos++;
                return map;
            }
            if (c == '[') {
                List<Object> list = new ArrayList<>();
                pos++;
                while (peek() != ']') {
                    list.add(parse());
                    if (peek() != ']') expect(',');
                }
                pos++;
                return list;
            }
            if (c == '"') return parseString();

            // numbers, true, false, null: kept as text
            int start = pos;
            while (pos < s.length() && ",]} \t\r\n".indexOf(s.charAt(pos)) < 0) pos++;
            if (pos == start) throw error();
            return s.substring(start, pos);
        }

        private String parseString() {
            expect('"');
            StringBuilder out = new StringBuilder();
            while (pos < s.length() && s.charAt(pos) != '"') {
                char c = s.charAt(pos++);
                if (c == '\\') {
                    c = s.charAt(pos++);
                    switch (c) {
                        case 'n': c = '\n'; break;
                        case 't': c = '\t'; break;
                        case 'r': c = '\r'; break;
                        case 'u':
                            c = (char) Integer.parseInt(s.substring(pos, pos + 4), 16);
                            pos += 4;
                            break;
                        default: break; // \" \\ \/ stand for themselves
                    }
                }
                out.append(c);
            }
            expect('"');
            return out.toString();
        }

        private char peek() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
            if (pos >= s.length()) throw error();
            return s.charAt(pos);
        }

        private void expect(char c) {
            if (peek() != c) throw error();
            pos++;
        }

        private IllegalStateException error() {
            return new IllegalStateException("Bad question file near character " + pos);
        }
    }
}
