package ui;

import core.Question;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;

public class QuestionPanel extends JPanel{
    private static final String BACKGROUND = "assets/splash.png";
    private static final String YELLOW_BUTTON = "assets/questionButton.png";

    private final GameScreenPanel parent;
    private Image bgImage;
    private JButton[] choiceButtons;
    private JButton[] selectionButtons;
    private JPanel choiceButtonGrid;
    private int selectedIndex = -1;
    private JTextArea questionTextArea;
    private JLabel statusLabel;
    private Border normalBorder;
    private Border selectedBorder;
    private Border suggestionBorder;
    private int answerTextWidth;

    public QuestionPanel(GameScreenPanel parent){
        this.parent = parent;
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        answerTextWidth = Math.max(240, (int) (screen.width * 0.30));

        ImageIcon bgIc = new ImageIcon(utils.AssetPath.path(BACKGROUND));
        if (bgIc.getIconWidth() > 0) {
            bgImage = bgIc.getImage().getScaledInstance(screen.width, screen.height, Image.SCALE_SMOOTH);
        }

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(56, 76, 36, 76));

        normalBorder = BorderFactory.createLineBorder(new Color(255, 236, 96), 3);
        selectedBorder = BorderFactory.createLineBorder(Color.WHITE, 5);
        suggestionBorder = BorderFactory.createLineBorder(new Color(86, 255, 144), 5);

        choiceButtons = new JButton[4];
        for (int i = 0; i < choiceButtons.length; i++) {
            final int index = i;
            choiceButtons[i] = makeAnswerButton();
            choiceButtons[i].addActionListener(e -> selectAnswer(index));
        }

        selectionButtons = new JButton[5];
        selectionButtons[0] = makeImageButton(YELLOW_BUTTON, "Peek");
        selectionButtons[1] = makeImageButton(YELLOW_BUTTON, "Copy");
        selectionButtons[2] = makeImageButton(YELLOW_BUTTON, "Save");
        selectionButtons[3] = makeImageButton(YELLOW_BUTTON, "Lock Answer");
        selectionButtons[4] = makeImageButton(YELLOW_BUTTON, "Drop Out");

        questionTextArea = new JTextArea();
        questionTextArea.setFont(GameWindow.customFont.deriveFont(22f));
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        questionTextArea.setEditable(false);
        questionTextArea.setOpaque(false);
        questionTextArea.setForeground(Color.WHITE);
        questionTextArea.setBorder(BorderFactory.createEmptyBorder(0, 24, 8, 24));
        questionTextArea.setPreferredSize(new Dimension((int) (screen.width * 0.86), 112));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(GameWindow.customFont.deriveFont(17f));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setPreferredSize(new Dimension((int) (screen.width * 0.86), 34));

        choiceButtonGrid = new JPanel(new GridLayout(2, 2, 14, 14));
        choiceButtonGrid.setOpaque(false);
        choiceButtonGrid.setPreferredSize(new Dimension((int) (screen.width * 0.86), (int) (screen.height * 0.34)));

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        content.add(questionTextArea, gbc);
        gbc.gridy++;
        gbc.fill = GridBagConstraints.NONE;
        content.add(choiceButtonGrid, gbc);
        gbc.gridy++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        content.add(statusLabel, gbc);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bottom.setOpaque(false);
        for (JButton button : selectionButtons) {
            bottom.add(button);
        }

        add(content, BorderLayout.CENTER);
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
        choiceButtonGrid.removeAll();
        choiceButtonGrid.setLayout(new GridLayout(questionOptions.length == 2 ? 1 : 2, 2, 14, 14));

        for (JButton button : choiceButtons) {
            button.setEnabled(false);
            button.setText("");
            button.setBorder(normalBorder);
        }

        for (int i = 0; i < questionOptions.length && i < choiceButtons.length; i++) {
            choiceButtons[i].setText(toHtml(questionOptions[i]));
            choiceButtons[i].setEnabled(true);
            choiceButtonGrid.add(choiceButtons[i]);
        }

        choiceButtonGrid.revalidate();
        choiceButtonGrid.repaint();
        statusLabel.setText("Choose an answer, then lock it in.");
    }

    public void clearStatus(){
        if (statusLabel != null) {
            statusLabel.setText(" ");
        }
    }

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
        if (parent.getModel().isSaveUsed()) {
            statusLabel.setText("Save has already been used.");
        } else {
            statusLabel.setText("Save is ready and will protect one wrong locked answer automatically.");
        }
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
        if (index < 0 || index >= choiceButtons.length || !choiceButtons[index].isEnabled()) {
            return;
        }
        resetBorders();
        selectedIndex = index;
        choiceButtons[index].setBorder(selectedBorder);
        choiceButtons[index].repaint();
    }

    private void highlightSuggestion(int index) {
        if (index < 0 || index >= choiceButtons.length || !choiceButtons[index].isEnabled()) {
            return;
        }
        choiceButtons[index].setBorder(suggestionBorder);
        choiceButtons[index].repaint();
    }

    private void resetSelection() {
        selectedIndex = -1;
        resetBorders();
    }

    private void resetBorders() {
        for (JButton button : choiceButtons) {
            button.setBorder(normalBorder);
        }
    }

    private JButton makeAnswerButton() {
        JButton button = new JButton();
        button.setFont(GameWindow.customFont.deriveFont(17f));
        button.setForeground(new Color(35, 28, 54));
        button.setBackground(new Color(255, 238, 98));
        button.setBorder(normalBorder);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setMargin(new Insets(10, 18, 10, 18));
        return button;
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
        btn.setFont(GameWindow.customFont.deriveFont(15f));
        btn.setHorizontalTextPosition(JButton.CENTER);
        btn.setVerticalTextPosition(JButton.CENTER);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setPreferredSize(new Dimension(newWidth, newHeight));
        return btn;
    }

    private String toHtml(String text) {
        return "<html><div style='text-align:center;width:" + answerTextWidth + "px;'>" + escapeHtml(text) + "</div></html>";
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) {
            g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
