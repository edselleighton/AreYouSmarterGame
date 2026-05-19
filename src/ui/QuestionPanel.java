package ui;

import core.Question;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;

public class QuestionPanel extends JPanel{
    private static final String BACKGROUND = "assets/splash.png";
    private static final String YELLOW_BUTTON = "assets/questionButton.png";
    private GameScreenPanel parent;
    private Image bgImage;
    private JButton[] choiceButtons;
    private JButton[] selectionButtons;
    private int selectedIndex = -1;
    private JTextArea questionTextArea;
    private JLabel statusLabel;
    private Border originalBorder;

    public QuestionPanel(GameScreenPanel parent){
        this.parent = parent;
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon bgIc = new ImageIcon(utils.AssetPath.path(BACKGROUND));
        if (bgIc.getIconWidth() > 0) bgImage = bgIc.getImage().getScaledInstance(screen.width, screen.height, Image.SCALE_SMOOTH);
        setLayout(new BorderLayout(20, 20));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        choiceButtons = new JButton[4];
        for (int i = 0; i < choiceButtons.length; i++) {
            final int index = i;
            choiceButtons[i] = new JButton();
            choiceButtons[i].setFont(GameWindow.customFont.deriveFont(18f));
            choiceButtons[i].addActionListener(e -> selectAnswer(index));
        }
        originalBorder = choiceButtons[0].getBorder();

        selectionButtons = new JButton[5];
        selectionButtons[0] = makeImageButton(YELLOW_BUTTON, "Peek");
        selectionButtons[1] = makeImageButton(YELLOW_BUTTON, "Copy");
        selectionButtons[2] = makeImageButton(YELLOW_BUTTON, "Save");
        selectionButtons[3] = makeImageButton(YELLOW_BUTTON, "Lock Answer");
        selectionButtons[4] = makeImageButton(YELLOW_BUTTON, "Drop Out");

        questionTextArea = new JTextArea();
        questionTextArea.setFont(GameWindow.customFont.deriveFont(24f));
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        questionTextArea.setEditable(false);
        questionTextArea.setOpaque(false);
        questionTextArea.setForeground(Color.WHITE);
        questionTextArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(GameWindow.customFont.deriveFont(18f));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel choiceButtonGrid = new JPanel(new GridLayout(2, 2, 12, 12));
        choiceButtonGrid.setOpaque(false);
        for (JButton button : choiceButtons) choiceButtonGrid.add(button);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);
        center.add(questionTextArea, BorderLayout.NORTH);
        center.add(choiceButtonGrid, BorderLayout.CENTER);
        center.add(statusLabel, BorderLayout.SOUTH);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        for (JButton button : selectionButtons) bottom.add(button);

        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        initializeButtonListeners();
    }

    public void initializeQuestion(){
        resetSelection();
        initializeSelectionButtons();
        Question questionDetails = parent.getGameLogic().showQuestion();
        if (questionDetails == null) {
            questionTextArea.setText("No question loaded.");
            return;
        }
        questionTextArea.setText("Question " + parent.getModel().getQuestionNumber() + ": " + questionDetails.getQuestionText());
        String[] questionOptions = questionDetails.getOptions();
        for (JButton button : choiceButtons) {
            button.setVisible(false);
            button.setEnabled(false);
            button.setText("");
        }
        for (int i = 0; i < questionOptions.length && i < choiceButtons.length; i++) {
            choiceButtons[i].setText(questionOptions[i]);
            choiceButtons[i].setVisible(true);
            choiceButtons[i].setEnabled(true);
        }
        statusLabel.setText("Choose an answer, then lock it in.");
    }

    public void clearStatus(){ if (statusLabel != null) statusLabel.setText(" "); }

    private void initializeSelectionButtons(){
        boolean lifelinesAllowed = parent.getModel().canUseLifeline();
        selectionButtons[0].setEnabled(lifelinesAllowed && !parent.getModel().isPeekUsed());
        selectionButtons[1].setEnabled(lifelinesAllowed && !parent.getModel().isCopyUsed());
        selectionButtons[2].setEnabled(lifelinesAllowed && !parent.getModel().isSaveUsed());
    }

    private void initializeButtonListeners(){
        selectionButtons[0].addActionListener(e -> usePeek());
        selectionButtons[1].addActionListener(e -> useCopy());
        selectionButtons[2].addActionListener(e -> showSaveStatus());
        selectionButtons[3].addActionListener(e -> lockAnswer());
        selectionButtons[4].addActionListener(e -> parent.onDropOut());
    }

    private void usePeek() {
        Question question = parent.getModel().getCurrentQuestion();
        if (question == null || parent.getModel().getCurrentHelper() == null) {
            statusLabel.setText("Pick a helper before using Peek.");
            return;
        }
        parent.getModel().usePeekLifeline();
        int suggestion = parent.getModel().getCurrentHelper().suggestAnswerIndex(question.getOptions(), question.getCorrectIndex());
        highlightSuggestion(suggestion);
        statusLabel.setText("Helper " + parent.getModel().getCurrentHelper().getName() + " suggests: " + question.getOptions()[suggestion]);
        initializeSelectionButtons();
    }

    private void useCopy() {
        Question question = parent.getModel().getCurrentQuestion();
        if (question == null || parent.getModel().getCurrentHelper() == null) {
            statusLabel.setText("Pick a helper before using Copy.");
            return;
        }
        parent.getModel().useCopyLifeline();
        int suggestion = parent.getModel().getCurrentHelper().suggestAnswerIndex(question.getOptions(), question.getCorrectIndex());
        selectAnswer(suggestion);
        statusLabel.setText("Copied helper " + parent.getModel().getCurrentHelper().getName() + "'s answer: " + question.getOptions()[suggestion]);
        initializeSelectionButtons();
    }

    private void showSaveStatus() {
        if (parent.getModel().isSaveUsed()) statusLabel.setText("Save has already been used.");
        else statusLabel.setText("Save is ready and will protect one wrong locked answer automatically.");
    }

    private void lockAnswer() {
        if (selectedIndex == -1) {
            statusLabel.setText("Select an answer before locking it in.");
            return;
        }
        parent.getModel().setQuestionChoiceIndex(selectedIndex);
        parent.onLockAnswer();
    }

    private void selectAnswer(int index) {
        if (index < 0 || index >= choiceButtons.length || !choiceButtons[index].isVisible()) return;
        resetBorders();
        selectedIndex = index;
        choiceButtons[index].setBorder(BorderFactory.createLineBorder(Color.YELLOW, 4));
        choiceButtons[index].repaint();
    }

    private void highlightSuggestion(int index) {
        if (index < 0 || index >= choiceButtons.length || !choiceButtons[index].isVisible()) return;
        choiceButtons[index].setBorder(BorderFactory.createLineBorder(Color.GREEN, 4));
        choiceButtons[index].repaint();
    }

    private void resetSelection() {
        selectedIndex = -1;
        resetBorders();
    }

    private void resetBorders() {
        for (JButton button : choiceButtons) button.setBorder(originalBorder);
    }

    private JButton makeImageButton(String imagePath, String name) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        ImageIcon rawIcon = new ImageIcon(utils.AssetPath.path(imagePath));
        int newWidth = (int) (screen.width * 0.10);
        int newHeight = (int) ((double) rawIcon.getIconHeight() / rawIcon.getIconWidth() * newWidth);
        Image scaledImg = rawIcon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        JButton btn = new JButton(name, new ImageIcon(scaledImg));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setFont((GameWindow.customFont).deriveFont(15f));
        btn.setHorizontalTextPosition(JButton.CENTER);
        btn.setVerticalTextPosition(JButton.CENTER);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setPreferredSize(new Dimension(newWidth, newHeight));
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
    }
}
