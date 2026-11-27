
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class QuizeBook extends Frame implements ActionListener {

    CardLayout cardLayout;
    Panel mainPanel;

    Panel categoryPanel;
    Panel quizPanel;
    Panel resultPanel;

    ArrayList<Question> questions;

    Label questionLabel;
    Label feedbackLabel;
    Label progressLabel;
    Label scoreLabel;

    Button[] optionButtons;
    Button nextButton;

    int currentQuestion;
    int score;
    int correctAnswer;

    String selectedQuiz;

    // Constructor
    QuizeBook() {

        setTitle("QUIZVERSE - Interactive Quiz");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setBackground(new Color(25, 25, 40));

        cardLayout = new CardLayout();
        mainPanel = new Panel(cardLayout);

        categoryPanel = new Panel();
        quizPanel = new Panel();
        resultPanel = new Panel();

        createCategoryScreen();
        createQuizScreen();
        createResultScreen();

        mainPanel.add(categoryPanel, "CATEGORY");
        mainPanel.add(quizPanel, "QUIZ");
        mainPanel.add(resultPanel, "RESULT");

        add(mainPanel);

        cardLayout.show(mainPanel, "CATEGORY");

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setVisible(true);
    }

    // Category selection screen
    void createCategoryScreen() {

        categoryPanel.setLayout(new BorderLayout(20, 20));
        categoryPanel.setBackground(new Color(25, 25, 40));

        Label title = new Label("QUIZVERSE", Label.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        Label subtitle = new Label(
            "Select a quiz category", Label.CENTER
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setForeground(Color.LIGHT_GRAY);

        Panel heading = new Panel(new GridLayout(2, 1));
        heading.setBackground(new Color(25, 25, 40));

        heading.add(title);
        heading.add(subtitle);

        categoryPanel.add(heading, BorderLayout.NORTH);

        Panel categories = new Panel(new GridLayout(0, 2, 15, 15));
        categories.setBackground(new Color(25, 25, 40));

        File folder = new File("quizzes");

        if (!folder.exists()) {
            folder.mkdir();
        }

        File[] files = folder.listFiles();

        if (files != null) {

            for (File file : files) {

                if (file.isFile()
                    && file.getName().toLowerCase().endsWith(".txt")) {

                    String fileName = file.getName();

                    String categoryName = fileName.substring(
                        0, fileName.length() - 4
                    );

                    categoryName = categoryName.replace("_", " ");

                    Button categoryButton = new Button(categoryName);

                    categoryButton.setFont(
                        new Font("Arial", Font.BOLD, 18)
                    );

                    categoryButton.setActionCommand(
                        "CATEGORY:" + fileName
                    );

                    categoryButton.addActionListener(this);

                    categories.add(categoryButton);
                }
            }
        }

        categoryPanel.add(categories, BorderLayout.CENTER);

        Label footer = new Label(
            "Add your own quiz files inside the quizzes folder",
            Label.CENTER
        );

        footer.setForeground(Color.WHITE);

        categoryPanel.add(footer, BorderLayout.SOUTH);
    }

    // Quiz screen
    void createQuizScreen() {

        quizPanel.setLayout(new BorderLayout(20, 20));
        quizPanel.setBackground(new Color(30, 30, 45));

        progressLabel = new Label("", Label.CENTER);
        progressLabel.setFont(new Font("Arial", Font.BOLD, 16));
        progressLabel.setForeground(Color.WHITE);

        questionLabel = new Label("", Label.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 20));
        questionLabel.setForeground(Color.WHITE);

        Panel topPanel = new Panel(new GridLayout(2, 1, 10, 10));
        topPanel.setBackground(new Color(30, 30, 45));

        topPanel.add(progressLabel);
        topPanel.add(questionLabel);

        quizPanel.add(topPanel, BorderLayout.NORTH);

        Panel optionsPanel = new Panel(new GridLayout(4, 1, 10, 10));
        optionsPanel.setBackground(new Color(30, 30, 45));

        optionButtons = new Button[4];

        for (int i = 0; i < 4; i++) {

            optionButtons[i] = new Button();

            optionButtons[i].setFont(
                new Font("Arial", Font.PLAIN, 16)
            );

            optionButtons[i].setActionCommand("OPTION:" + i);

            optionButtons[i].addActionListener(this);

            optionsPanel.add(optionButtons[i]);
        }

        quizPanel.add(optionsPanel, BorderLayout.CENTER);

        Panel bottomPanel = new Panel(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBackground(new Color(30, 30, 45));

        feedbackLabel = new Label("", Label.CENTER);
        feedbackLabel.setForeground(Color.WHITE);

        nextButton = new Button("Next Question");
        nextButton.setFont(new Font("Arial", Font.BOLD, 16));
        nextButton.addActionListener(this);
        nextButton.setEnabled(false);

        bottomPanel.add(feedbackLabel);
        bottomPanel.add(nextButton);

        quizPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    // Result screen
    void createResultScreen() {

        resultPanel.setLayout(new GridLayout(3, 1, 20, 20));
        resultPanel.setBackground(new Color(25, 25, 40));

        Label resultTitle = new Label(
            "QUIZ COMPLETED!", Label.CENTER
        );

        resultTitle.setFont(new Font("Arial", Font.BOLD, 30));
        resultTitle.setForeground(Color.WHITE);

        scoreLabel = new Label("", Label.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 24));
        scoreLabel.setForeground(Color.WHITE);

        Button restartButton = new Button("Play Another Quiz");
        restartButton.setFont(new Font("Arial", Font.BOLD, 18));
        restartButton.addActionListener(this);
        restartButton.setActionCommand("RESTART");

        resultPanel.add(resultTitle);
        resultPanel.add(scoreLabel);
        resultPanel.add(restartButton);
    }

    // Load questions from selected file
    void loadQuestions(String fileName) {

        questions = new ArrayList<Question>();

        File file = new File("quizzes", fileName);

        try {

            BufferedReader reader = new BufferedReader(
                new FileReader(file)
            );

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                // Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }

                String questionText = line;

                String option1 = reader.readLine();
                String option2 = reader.readLine();
                String option3 = reader.readLine();
                String option4 = reader.readLine();
                String answerLine = reader.readLine();

                if (option1 == null || option2 == null
                    || option3 == null || option4 == null
                    || answerLine == null) {

                    break;
                }

                int answer = Integer.parseInt(answerLine.trim());

                Question q = new Question(
                    questionText,
                    option1,
                    option2,
                    option3,
                    option4,
                    answer
                );

                questions.add(q);
            }

            reader.close();

        } catch (Exception e) {

            System.out.println("Error loading quiz: " + e);
        }
    }

    // Start selected quiz
    void startQuiz(String fileName) {

        loadQuestions(fileName);

        if (questions.size() == 0) {

            questionLabel.setText("No questions found!");
            feedbackLabel.setText(
                "Check your quiz text file."
            );

            cardLayout.show(mainPanel, "QUIZ");

            return;
        }

        selectedQuiz = fileName;

        currentQuestion = 0;
        score = 0;

        showQuestion();

        cardLayout.show(mainPanel, "QUIZ");
    }

    // Display current question
    void showQuestion() {

        Question q = questions.get(currentQuestion);

        questionLabel.setText(q.question);

        progressLabel.setText(
            "Question " + (currentQuestion + 1)
            + " of " + questions.size()
        );

        optionButtons[0].setLabel(q.option1);
        optionButtons[1].setLabel(q.option2);
        optionButtons[2].setLabel(q.option3);
        optionButtons[3].setLabel(q.option4);

        correctAnswer = q.answer;

        feedbackLabel.setText("");

        nextButton.setEnabled(false);

        for (int i = 0; i < 4; i++) {
            optionButtons[i].setEnabled(true);
        }
    }

    // Check answer
    void checkAnswer(int selectedOption) {

        if (selectedOption == correctAnswer - 1) {

            score++;

            feedbackLabel.setText("Correct answer!");
        }
        else {

            feedbackLabel.setText(
                "Wrong answer! Correct option: "
                + correctAnswer
            );
        }

        // Prevent selecting another option
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setEnabled(false);
        }

        nextButton.setEnabled(true);
    }

    // Move to next question
    void nextQuestion() {

        currentQuestion++;

        if (currentQuestion < questions.size()) {

            showQuestion();
        }
        else {

            showResult();
        }
    }

    // Show final result
    void showResult() {

        scoreLabel.setText(
            "Your Score: " + score + " / " + questions.size()
        );

        cardLayout.show(mainPanel, "RESULT");
    }

    // Event handling
    public void actionPerformed(ActionEvent e) {

        String command = e.getActionCommand();

        if (command.startsWith("CATEGORY:")) {

            String fileName = command.substring(9);

            startQuiz(fileName);
        }

        else if (command.startsWith("OPTION:")) {

            int selectedOption = Integer.parseInt(
                command.substring(7)
            );

            checkAnswer(selectedOption);
        }

        else if (command.equals("Next Question")) {

            nextQuestion();
        }

        else if (command.equals("RESTART")) {

            cardLayout.show(mainPanel, "CATEGORY");
        }
    }

    // Main method
    public static void main(String[] args) {

        new QuizeBook();
    }
}

// Question class
class Question {

    String question;

    String option1;
    String option2;
    String option3;
    String option4;

    int answer;

    Question(
        String question,
        String option1,
        String option2,
        String option3,
        String option4,
        int answer
    ) {

        this.question = question;

        this.option1 = option1;
        this.option2 = option2;
        this.option3 = option3;
        this.option4 = option4;

        this.answer = answer;
    }
}
