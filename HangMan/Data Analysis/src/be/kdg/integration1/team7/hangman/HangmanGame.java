package be.kdg.integration1.team7.hangman;

import java.sql.*;
import java.util.*;

public class HangmanGame {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        Random rand = new Random();
        //SaveGame saveGame = new SaveGame();

        ArrayList<Character> correctLetter = new ArrayList<>();
        ArrayList<Character> incorrectLetter = new ArrayList<>();

        String playerName = null;
        String words;

        StringBuilder wordHide;

        int maxTry = 6;
        int tries = maxTry;
        int gameState = 1;
        int score = 0;

        boolean playAgain = true;

        Connection connection = null;



        do {
            try {
                connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/ascii7", "postgres", "Student_1234");

                initializeDatabase(connection);
                displayWelcome();
                waitForKeyPressNext();

                List<String> wordsList = getWordsFromDatabase(connection);

                displayChoice();
                String loadChoice = getYesOrNoInput(scanner, "Do you want to load a previous game?");
                if ("yes".equals(loadChoice)) {
                    System.out.print("Enter player name to load the last saved game: ");
                    String loadPlayerName = scanner.nextLine();

                    // Check if the player name exists in the database
                    if (!isPlayerExists(connection, loadPlayerName)) {
                        System.out.println("Player not found in the database. Proceeding to the next step.");
                    } else {
                        SaveGame loadedSaveGame = loadLastSavegame(connection, loadPlayerName);

                        if (loadedSaveGame != null) {
                            System.out.println("\nLoaded last saved game:");

                            // Ask if the player wants to update the saved game
                            String updateChoice = getYesOrNoInput(scanner, "Do you want to update this saved game?");
                            if ("yes".equals(updateChoice)) {

                            }
                        }
                    }
                } else {

                    System.out.print("Enter player name: ");
                    playerName = scanner.nextLine();
                    //start time
                    saveHighscore(connection, playerName, System.currentTimeMillis() / 1000, score);
                }
                displaySignup();
                displayRules();
                waitForKeyPressNext();

                if (gameState == 1) {
                    int level1 = rand.nextInt(25) + 1;
                    words = wordsList.get(level1);
                    wordHide = new StringBuilder("_ _ _ _ _ _");
                } else if (gameState == 2) {
                    int level2 = rand.nextInt(25) + 26;
                    words = wordsList.get(level2);
                    wordHide = new StringBuilder("_ _ _ _ _ _ _ _");
                } else {
                    int level3 = rand.nextInt(25) + 51;
                    words = wordsList.get(level3);
                    wordHide = new StringBuilder("_ _ _ _ _ _ _ _ _ _");
                }

                displayGameScreenLevel_6(wordHide, incorrectLetter, tries, score);

                while (tries > 0) {
                    System.out.print("Enter a letter : ");
                    char letter = scanner.next().charAt(0);

                    if (words.contains(String.valueOf(letter))) {
                        correctLetter.add(letter);

                        for (int i = 0; i < words.length(); i++) {
                            if (words.charAt(i) == letter) {
                                wordHide.setCharAt(i * 2, letter);
                            }
                        }
                        score++;
                    } else {
                        incorrectLetter.add(letter);
                        tries--;
                    }


                    saveGameProgress(connection, playerName, incorrectLetter,      new Timestamp(System.currentTimeMillis() / 1000 * 1000), new Timestamp(System.currentTimeMillis()), score);
                    saveGuessProgress(connection, playerName, gameState, words, incorrectLetter);




                    switch (tries) {
                        case 6:
                            displayGameScreenLevel_6(wordHide, incorrectLetter, tries, score);
                            break;
                        case 5:
                            displayGameScreenLevel_5(wordHide, incorrectLetter, tries, score);
                            break;
                        case 4:
                            displayGameScreenLevel_4(wordHide, incorrectLetter, tries, score);
                            break;
                        case 3:
                            displayGameScreenLevel_3(wordHide, incorrectLetter, tries, score);
                            break;
                        case 2:
                            displayGameScreenLevel_2(wordHide, incorrectLetter, tries, score);
                            break;
                        case 1:
                            displayGameScreenLevel_1(wordHide, incorrectLetter, tries, score);
                            break;
                    }

                    if (tries == 0) {
                        displayGameScreenLevel_0(wordHide, incorrectLetter, tries, score);
                        System.out.println("You missed, the word was: " + words);
                        displayGameOver();
                    }

                    if (!wordHide.toString().contains("_")) {
                        System.out.println("You found it!");
                        gameState++;

                        if (gameState == 1) {
                            int level1 = rand.nextInt(25) + 1;
                            words = wordsList.get(level1);
                            wordHide = new StringBuilder("_ _ _ _ _ _");
                            displayGameScreenLevel_6(wordHide, incorrectLetter, tries, score);
                        }
                        if (gameState == 2) {
                            int level2 = rand.nextInt(25) + 26;
                            words = wordsList.get(level2);
                            wordHide = new StringBuilder("_ _ _ _ _ _ _ _");
                            displayGameScreenLevel_6(wordHide, incorrectLetter, tries, score);
                        }

                        if (gameState > 2) {
                            int level3 = rand.nextInt(25) + 51;
                            words = wordsList.get(level3);
                            wordHide = new StringBuilder("_ _ _ _ _ _ _ _ _ _");
                            displayGameScreenLevel_6(wordHide, incorrectLetter, tries, score);
                        }
                        if (gameState == 27) {
                            winGame();
                        }
                    }
                }

                connection.commit();
                String playAgainChoice = getYesOrNoInput(scanner, "Do you want to play again?");
                playAgain = "yes".equals(playAgainChoice);
                if (!playAgain) {
                    //showHighscores(connection);
                }

            } catch (SQLException exception) {
                exception.printStackTrace();

                // In case of error, rollback to cancel the transaction
                try {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            } finally {
                // Close the connection in the finally block to ensure it is always closed
                try {
                    if (connection != null) {
                        connection.close();
                    }
                } catch (SQLException closeException) {
                    closeException.printStackTrace();
                }
            }
        } while (playAgain);

        System.out.println("Thanks for playing! Goodbye.");
    }


    private static String getYesOrNoInput(Scanner scanner, String message) {
        while (true) {
            System.out.print(message + " (yes/no): ");
            String input = scanner.nextLine().toLowerCase();
            if ("yes".equals(input) || "no".equals(input)) {
                return input;
            } else {
                System.out.println("Please enter 'yes' or 'no'.");
            }
        }
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ load game ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static SaveGame loadLastSavegame(Connection connection, String playerName) {
        String selectQuery = "SELECT playerName, gameState, current_word, incorrectLetter, tries, game_start_time, game_end_time, duration, score FROM int_SaveGame " +
                "WHERE playerName = ? ORDER BY game_start_time DESC LIMIT 1";

        try (PreparedStatement preparedStatement = connection.prepareStatement(selectQuery)) {
            preparedStatement.setString(1, playerName);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return new SaveGame(
                            resultSet.getString("playerName"),
                            resultSet.getInt("gameState"),
                            resultSet.getString("current_word"),
                            resultSet.getString("incorrectLetter"), // Pas besoin de convertir à nouveau en String
                            resultSet.getInt("tries"),
                            resultSet.getTimestamp("game_start_time"),
                            resultSet.getTimestamp("game_end_time"),
                            resultSet.getInt("duration"),
                            resultSet.getInt("score")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }




    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ initialize DB ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static void initializeDatabase(Connection connection) {
        createLeaderboardTable(connection);
        createSaveGameTable(connection);
        createGameTable(connection);
        createSaveGuessTable(connection);
        insertWords(connection, getWordsListLevel1(), 1);
        insertWords(connection, getWordsListLevel2(), 2);
        insertWords(connection, getWordsListLevel3(), 3);
    }



    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ creat table ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static void createSaveGameTable(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS int_SaveGame " +
                    "(playerName VARCHAR(50) PRIMARY KEY, " +
                    "tries INT, " +
                    "game_start_time TIMESTAMP, " +
                    "game_end_time TIMESTAMP, " +
                    "duration INTERVAL, " +
                    "score INT)");
        } catch (SQLException e) {
            throw new RuntimeException("Error createSaveGameTable", e);
        }
    }

    private static void createSaveGuessTable(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS SaveGuess " +
                    "(playerName VARCHAR(50), " +
                    "gameState INT, " +
                    "currentWord VARCHAR(255), " +
                    "incorrectLetter VARCHAR(255), " +
                    "PRIMARY KEY (playerName))");
        } catch (SQLException e) {
            throw new RuntimeException("Error createSaveGuessTable", e);
        }
    }


    private static void createLeaderboardTable(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS INT_leaderboard " +
                    "(playerName VARCHAR(50), game_end_time TIMESTAMP, score INTEGER)");
        } catch (SQLException e) {
            throw new RuntimeException("Error createLeaderboardTable", e);
        }
    }

    private static void createGameTable(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS INT_game " +
                    "(display VARCHAR(250), level INTEGER, word VARCHAR(20))");
        } catch (SQLException e) {
            throw new RuntimeException("Error createGameTable", e);
        }
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ save game info in DB ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~


    private static void saveGameProgress(Connection connection, String playerName, ArrayList<Character> incorrectLetter, Timestamp game_start_time, Timestamp game_end_time, int score) {
        String updateQuery = "INSERT INTO int_SaveGame (playerName, tries, game_start_time, game_end_time, duration, score) VALUES (?, ?, ?, ?, make_interval(secs => ?), ?) " +
                "ON CONFLICT (playerName) DO UPDATE SET tries = EXCLUDED.tries, game_start_time = EXCLUDED.game_start_time, game_end_time = EXCLUDED.game_end_time, duration = EXCLUDED.duration, score = EXCLUDED.score";

        try (PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {
            preparedStatement.setString(1, playerName);
            preparedStatement.setInt(2, incorrectLetter.size());
            preparedStatement.setTimestamp(3, game_start_time);
            preparedStatement.setTimestamp(4, game_end_time);
            long duration = (game_end_time.getTime() - game_start_time.getTime()) / 1000;
            preparedStatement.setLong(5, duration);
            preparedStatement.setInt(6, score);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving game progress to the database", e);
        }
    }

    private static void saveGuessProgress(Connection connection, String playerName, int gameState, String words, ArrayList<Character> incorrectLetter) {
        String updateQuery = "INSERT INTO SaveGuess (playerName, gameState, currentWord, incorrectLetter) VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (playerName) DO UPDATE SET gameState = EXCLUDED.gameState, currentWord = EXCLUDED.currentWord, incorrectLetter = EXCLUDED.incorrectLetter";

        try (PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {
            preparedStatement.setString(1, playerName);
            preparedStatement.setInt(2, gameState);
            preparedStatement.setString(3, words);
            preparedStatement.setString(4, listToString(incorrectLetter));

            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving guess progress to the database", e);
        }
    }


    private static String listToString(ArrayList<Character> list) {
        StringBuilder result = new StringBuilder();
        for (char c : list) result.append(c);
        return result.toString();
    }

    private static class SaveGame {
        private final String playerName;
        private final int gameState;
        private final String currentWord;
        private final  List<Character> incorrectLetter;
        private final int tries;
        private final Timestamp gameStartTime;
        private final Timestamp gameEndTime;
        private final int duration;
        private int score;

        public SaveGame(String playerName, int gameState, String currentWord, String incorrectLetter, int tries, Timestamp gameStartTime, Timestamp gameEndTime, int duration, int score) {
            this.playerName = playerName;
            this.gameState = gameState;
            this.currentWord = currentWord;
            this.incorrectLetter = stringToArrayList(incorrectLetter);
            this.tries = tries;
            this.gameStartTime = gameStartTime;
            this.gameEndTime = gameEndTime;
            this.duration = duration;
            this.score = score;

        }

        private static List<Character> stringToArrayList(String s) {
            List<Character> result = new ArrayList<>();
            for (char c : s.toCharArray()) {
                result.add(c);
            }
            return result;
        }

        public String getPlayerName() {
            return playerName;
        }

        public int getGameState() {
            return gameState;
        }

        public String getCurrentWord() {
            return currentWord;
        }

        public String getIncorrectLetter() {
            return incorrectLetter.toString();
        }

        public int getTries() {
            return tries;
        }

        public Timestamp getGameStartTime() {
            return gameStartTime;
        }

        public Timestamp getGameEndTime() {
            return gameEndTime;
        }

        public int getDuration() {
            return duration;
        }

        public int getScore() {
            return score;
        }
    }

    private static boolean isPlayerExists(Connection connection, String playerName) {
        String selectQuery = "SELECT 1 FROM int_SaveGame WHERE playerName = ? LIMIT 1";

        try (PreparedStatement preparedStatement = connection.prepareStatement(selectQuery)) {
            preparedStatement.setString(1, playerName);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ put word in DB ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public static List<String> getWordsFromDatabase(Connection connection) {
        List<String> words = new ArrayList<>();

        try (Statement statement = connection.createStatement()) {
            ResultSet resultSet = statement.executeQuery("SELECT word FROM int_game");
            while (resultSet.next()) {
                String mot = resultSet.getString(1);  // Utiliser l'indice de colonne (1-based) au lieu du nom
                words.add(mot);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getWordsFromDatabase", e);
        }
        return words;
    }

    private static void insertWords(Connection connection, List<String> words, int level) {
        String insertQuery = "INSERT INTO INT_game (display, level, word) VALUES (?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
            for (String word : words) {
                preparedStatement.setString(1, generateInitialDisplay(word));
                preparedStatement.setInt(2, level);
                preparedStatement.setString(3, word);
                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error insertWords", e);
        }
    }

    private static List<String> getWordsListLevel1() {
        return Arrays.asList(
                "shadow", "purple", "silver", "dragon", "spirit",
                "return", "planet", "danger", "bright", "winter",
                "simple", "banana", "sunset", "castle", "turtle",
                "rocket", "sunset", "forest", "window", "circle",
                "golden", "marble", "silver", "guitar", "cookie"
        );
    }

    private static List<String> getWordsListLevel2() {
        return Arrays.asList(
                "elephant", "building", "baseball", "dinosaur", "official",
                "daughter", "hospital", "daughter", "computer", "learning",
                "triangle", "mountain", "necklace", "notebook", "language",
                "gardenia", "scissors", "cylinder", "wanderer", "football",
                "sunshine", "sequence", "festival", "musician", "symphony"
        );
    }

    private static List<String> getWordsListLevel3() {
        return Arrays.asList(
                "incredible", "university", "basketball", "watermelon", "photograph",
                "experience", "television", "vegetables", "appreciate", "appreciate",
                "innovation", "restaurant", "compassion", "leadership", "distracted",
                "technology", "government", "enthusiast", "negotiable", "complacent",
                "experience", "journalist", "university", "zoological", "unpleasant"
        );
    }


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ key sensor ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    public static void waitForKeyPressNext()// wait for a toutch to start
    {
        System.out.println("Press Enter to start ...");
        new Scanner(System.in).nextLine();
    }



    private static String generateInitialDisplay(String word) {
        return "_".repeat(word.length());
    }


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ game screen ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    public static void displayWelcome() {
        System.out.println(
                "╔════════════════════════════════════════════════════════════════════════════════╗\n" +
                        "║        ██╗  ██╗ █████╗ ███╗   ██╗ ██████╗ ███╗   ███╗ █████╗ ███╗   ██╗        ║\n" +
                        "║        ██║  ██║██╔══██╗████╗  ██║██╔════╝ ████╗ ████║██╔══██╗████╗  ██║        ║\n" +
                        "║        ███████║███████║██╔██╗ ██║██║  ███╗██╔████╔██║███████║██╔██╗ ██║        ║\n" +
                        "║        ██╔══██║██╔══██║██║╚██╗██║██║   ██║██║╚██╔╝██║██╔══██║██║╚██╗██║        ║\n" +
                        "║        ██║  ██║██║  ██║██║ ╚████║╚██████╔╝██║ ╚═╝ ██║██║  ██║██║ ╚████║        ║\n" +
                        "║        ╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═══╝ ╚═════╝ ╚═╝     ╚═╝╚═╝  ╚═╝╚═╝  ╚═══╝        ║\n" +
                        "║                           █          ██ █                                      ║\n" +
                        "║                          ███          ███                                      ║\n" +
                        "║                         █≥ ≤█          ██                                      ║\n" +
                        "║                         █ ∩ █           █                                      ║\n" +
                        "║                          ███            █                                      ║\n" +
                        "║                           █             █                                      ║\n" +
                        "║                         ▄▄█▄▄           █                                      ║\n" +
                        "║                           █             █                                      ║\n" +
                        "║                          ▌ ▌            █                                      ║\n" +
                        "║                          ▌ ▌           ██                                      ║\n" +
                        "║                          ▀ ▀          ███                                      ║\n" +
                        "║                                      ██ █                                      ║\n" +
                        "║                                     ██  █                                      ║\n" +
                        "║                         ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                             ║\n" +
                        "╚════════════════════════════════════════════════════════════════════════════════╝");
    }

    public static void displayChoice() // Function to display the rules of the game
    {
        System.out.println(
                "╔═══════════════════════════════════════════════════════════════════════════╗\n" +
                        "║                                                                           ║\n" +
                        "║                                                                           ║\n" +
                        "║                                                                           ║\n" +
                        "║                                                                           ║\n" +
                        "║                                                                           ║\n" +
                        "║           Do you want to start a new game or start a new one?             ║\n" +
                        "║                                                                           ║\n" +
                        "║                       yes      new game                                   ║\n" +
                        "║                       no       load game                                  ║\n" +
                        "║                                                                           ║\n" +
                        "║                                                                           ║\n" +
                        "║                                                                           ║\n" +
                        "║                                                                           ║\n" +
                        "║                                                                           ║\n" +
                        "╚═══════════════════════════════════════════════════════════════════════════╝");
    }

    public static void displaySignup() {
        String draw = (
                "╔═══════════════════════════════════════════════════════════════════════════════════════════════════╗\n" +
                        "║                                                                                     │\\│           ║\n" +
                        "║                       ███████╗██╗ ██████╗ ███╗   ██╗    ██╗   ██╗██████╗            │\\│           ║\n" +
                        "║                       ██╔════╝██║██╔════╝ ████╗  ██║    ██║   ██║██╔══██╗           │\\│           ║\n" +
                        "║                       ███████╗██║██║  ███╗██╔██╗ ██║    ██║   ██║██████╔╝           │\\│           ║\n" +
                        "║                       ╚════██║██║██║   ██║██║╚██╗██║    ██║   ██║██╔═══╝            │\\│           ║\n" +
                        "║                       ███████║██║╚██████╔╝██║ ╚████║    ╚██████╔╝██║                (___)         ║\n" +
                        "║                       ╚══════╝╚═╝ ╚═════╝ ╚═╝  ╚═══╝     ╚═════╝ ╚═╝                (___)         ║\n" +
                        "║                                                                                     (___)         ║\n" +
                        "║                                                                                     (___)         ║\n" +
                        "║                                                                                     // \\\\         ║\n" +
                        "║                                                                                    //   \\\\        ║\n" +
                        "║                                                                                    ││   ││          ║\n" +
                        "║                                                                                    ││   ││        ║\n" +
                        "║                                                                                    ││   ││        ║\n" +
                        "║                                                                                  \\\\   //          ║\n" +
                        "║                                                                                   \\\\_//           ║\n" +
                        "║                                                                                                   ║\n" +
                        "║                                                                                                   ║\n" +
                        "╚═══════════════════════════════════════════════════════════════════════════════════════════════════╝");

        System.out.println(draw);

    }


    public static void displayRules() // Function to display the rules of the game
    {
        System.out.println(
                "╔══════════════════════════════════════════════════════════════════════════════════════════════╗\n" +
                        "║         ██████╗ ██╗   ██╗██╗     ███████╗███████╗                                            ║\n" +
                        "║         ██╔══██╗██║   ██║██║     ██╔════╝██╔════╝                                            ║\n" +
                        "║         ██████╔╝██║   ██║██║     █████╗  ███████╗                                            ║\n" +
                        "║         ██╔══██╗██║   ██║██║     ██╔══╝  ╚════██║                                            ║\n" +
                        "║         ██║  ██║╚██████╔╝███████╗███████╗███████║                                            ║\n" +
                        "║         ╚═╝  ╚═╝ ╚═════╝ ╚══════╝╚══════╝╚══════╝                                            ║\n" +
                        "║                                                                                              ║\n" +
                        "║          1) The player can only guess one letter at a time.                                  ║\n" +
                        "║                                                                                              ║\n" +
                        "║          2) Only alphabetical letters are allowed as guesses. No numbers, symbols,           ║\n" +
                        "║             or spaces are permitted.                                                         ║\n" +
                        "║                                                                                              ║\n" +
                        "║          3) If the maximum number of incorrect guesses which is six, is reached before       ║\n" +
                        "║             the word is guessed, the game ends.                                              ║\n" +
                        "║                                                                                              ║\n" +
                        "║          4) If the word is guessed before the maximum number of incorrect guesses,           ║\n" +
                        "║             the player continues to the next level.                                          ║\n" +
                        "║                                                                                              ║\n" +
                        "║          5) 1 letter guess = 1 point                                                         ║\n" +
                        "╚══════════════════════════════════════════════════════════════════════════════════════════════╝");
    }


    public static void displayGameScreenLevel_6(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries, int score) {
        String draw =
                "╔═══════════════════════════════════════════════╦════════════════════════════════╗\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║       WRONG GUESSES            ║\n" +
                        "║                                               ║                                ║\n" +
                        "║       " + wordHide + "                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + incorrectLetter + "                              ║\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║       TRY                      ║\n" +
                        "║                                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + tries + "                               ║\n" +
                        "║       ███                                     ║                                ║\n" +
                        "║      █• •█                                    ║                                ║\n" +
                        "║      █ ─ █                                    ║                                ║\n" +
                        "║       ███                                     ║                                ║\n" +
                        "║        █                                      ║                                ║\n" +
                        "║      ▀▀█▀▀                                    ║                                ║\n" +
                        "║        █                                      ║                                ║\n" +
                        "║       ▐ ▌                                     ║               ╔════════════════╣\n" +
                        "║       ▐ ▌                                     ║               ║ Score board    ║\n" +
                        "║       ▀ ▀                                     ║               ╠════════════════╣\n" +
                        "║                                               ║               ║ " + score + "              ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);

    }


    public static void displayGameScreenLevel_5(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries, int score) {
        String draw =
                "╔═══════════════════════════════════════════════╦════════════════════════════════╗\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║       WRONG GUESSES            ║\n" +
                        "║                                               ║                                ║\n" +
                        "║       " + wordHide + "                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + incorrectLetter + "                              ║\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║       TRY                      ║\n" +
                        "║                                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + tries + "                               ║\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║                                ║\n" +
                        "║       ███                                     ║                                ║\n" +
                        "║      █• •█                                    ║                                ║\n" +
                        "║      █ ─ █                                    ║                                ║\n" +
                        "║       ███                                     ║                                ║\n" +
                        "║        █                                      ║                                ║\n" +
                        "║      ▀▀█▀▀                                    ║                                ║\n" +
                        "║        █                                      ║                                ║\n" +
                        "║       ▐ ▌                                     ║               ╔════════════════╣\n" +
                        "║       ▐ ▌                                     ║               ║ Score board    ║\n" +
                        "║       ▀ ▀                                     ║               ╠════════════════╣\n" +
                        "║                                               ║               ║ " + score + "              ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                      ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);

    }


    public static void displayGameScreenLevel_4(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries, int score) {
        String draw =
                "╔═══════════════════════════════════════════════╦════════════════════════════════╗\n" +
                        "║                                               ║       WRONG GUESSES            ║\n" +
                        "║       " + wordHide + "                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + incorrectLetter + "                              ║\n" +
                        "║                                               ║       TRY                      ║\n" +
                        "║                                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + tries + "                               ║\n" +
                        "║                                               ║                                ║\n" +
                        "║       ███                                     ║                                ║\n" +
                        "║      █• •█                                    ║                                ║\n" +
                        "║      █ ─ █                                    ║                                ║\n" +
                        "║       ███                                     ║                                ║\n" +
                        "║        █                                      ║                                ║\n" +
                        "║      ▀▀█▀▀                                    ║                                ║\n" +
                        "║        █                                      ║                                ║\n" +
                        "║       ▐ ▌         █                           ║               ╔════════════════╣\n" +
                        "║       ▐ ▌        ██                           ║               ║ Score board    ║\n" +
                        "║       ▀ ▀       ██                            ║               ╠════════════════╣\n" +
                        "║                ██                             ║               ║                ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║ " + score + "              ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);
    }


    public static void displayGameScreenLevel_3(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries, int score) {
        String draw =
                "╔═══════════════════════════════════════════════╦════════════════════════════════╗\n" +
                        "║                                               ║       WRONG GUESSES            ║\n" +
                        "║       " + wordHide + "                        ╠════════════════════════════════╣\n" +
                        "║                                               ║" + incorrectLetter + "                              ║\n" +
                        "║                                               ║       TRY                      ║\n" +
                        "║                                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + tries + "                               ║\n" +
                        "║                    █                          ║                                ║\n" +
                        "║                    █                          ║                                ║\n" +
                        "║                    █                          ║                                ║\n" +
                        "║       ███          █                          ║                                ║\n" +
                        "║      █• •█         █                          ║                                ║\n" +
                        "║      █ ─ █         █                          ║                                ║\n" +
                        "║       ███          █                          ║                                ║\n" +
                        "║        █           █                          ║                                ║\n" +
                        "║      ▀▀█▀▀         █                          ║                                ║\n" +
                        "║        █           █                          ║                                ║\n" +
                        "║       ▐ ▌         ██                          ║               ╔════════════════╣\n" +
                        "║       ▐ ▌        ███                          ║               ║ Score board    ║\n" +
                        "║       ▀ ▀       ██ █                          ║               ╠════════════════╣\n" +
                        "║                ██  █                          ║               ║ " + score + "              ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);

    }


    public static void displayGameScreenLevel_2(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries, int score) {
        String draw =
                "╔═══════════════════════════════════════════════╦════════════════════════════════╗\n" +
                        "║                                               ║       WRONG GUESSES            ║\n" +
                        "║       " + wordHide + "                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + incorrectLetter + "                              ║\n" +
                        "║                                               ║       TRY                      ║\n" +
                        "║                                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + tries + "                               ║\n" +
                        "║                    █                          ║                                ║\n" +
                        "║                ██  █                          ║                                ║\n" +
                        "║                 ██ █                          ║                                ║\n" +
                        "║       ███        ███                          ║                                ║\n" +
                        "║      █• •█        ██                          ║                                ║\n" +
                        "║      █ ─ █         █                          ║                                ║\n" +
                        "║       ███          █                          ║                                ║\n" +
                        "║        █           █                          ║                                ║\n" +
                        "║      ▀▀█▀▀         █                          ║                                ║\n" +
                        "║        █           █                          ║                                ║\n" +
                        "║       ▐ ▌         ██                          ║               ╔════════════════╣\n" +
                        "║       ▐ ▌        ███                          ║               ║ Score board    ║\n" +
                        "║       ▀ ▀       ██ █                          ║               ╠════════════════╣\n" +
                        "║                ██  █                          ║               ║ " + score + "              ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);


    }


    public static void displayGameScreenLevel_1(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries, int score) {
        String draw =
                "╔═══════════════════════════════════════════════╦════════════════════════════════╗\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║       WRONG GUESSES            ║\n" +
                        "║                                               ║                                ║\n" +
                        "║       " + wordHide + "                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + incorrectLetter + "                              ║\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║       TRY                      ║\n" +
                        "║                                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + tries + "                               ║\n" +
                        "║        ▄▄▄▄▄▄▄▄▄▄▄▄█                          ║                                ║\n" +
                        "║                ██  █                          ║                                ║\n" +
                        "║                 ██ █                          ║                                ║\n" +
                        "║       ███        ███                          ║                                ║\n" +
                        "║      █• •█        ██                          ║                                ║\n" +
                        "║      █ ─ █         █                          ║                                ║\n" +
                        "║       ███          █                          ║                                ║\n" +
                        "║        █           █                          ║                                ║\n" +
                        "║      ▀▀█▀▀         █                          ║                                ║\n" +
                        "║        █           █                          ║                                ║\n" +
                        "║       ▐ ▌         ██                          ║               ╔════════════════╣\n" +
                        "║       ▐ ▌        ███                          ║               ║ Score board    ║\n" +
                        "║       ▀ ▀       ██ █                          ║               ╠════════════════╣\n" +
                        "║                ██  █                          ║               ║ " + score + "              ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);

    }

    public static void displayGameScreenLevel_0(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries, int score) {
        String draw =
                "╔═══════════════════════════════════════════════╦════════════════════════════════╗\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║       WRONG GUESSES            ║\n" +
                        "║                                               ║                                ║\n" +
                        "║       " + wordHide + "                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + incorrectLetter + "                              ║\n" +
                        "║                                               ║                                ║\n" +
                        "║                                               ║       TRY                      ║\n" +
                        "║                                               ╠════════════════════════════════╣\n" +
                        "║                                               ║" + tries + "                               ║\n" +
                        "║        ▄▄▄▄▄▄▄▄▄▄▄▄█                          ║                                ║\n" +
                        "║        █       ██  █                          ║                                ║\n" +
                        "║        █        ██ █                          ║                                ║\n" +
                        "║       ███        ███                          ║                                ║\n" +
                        "║      █≥ ≤█        ██                          ║                                ║\n" +
                        "║      █ ∩ █         █                          ║                                ║\n" +
                        "║       ███          █                          ║                                ║\n" +
                        "║        █           █                          ║                                ║\n" +
                        "║      ▀▀█▀▀         █                          ║                                ║\n" +
                        "║        █           █                          ║                                ║\n" +
                        "║       ▐ ▌         ██                          ║               ╔════════════════╣\n" +
                        "║       ▐ ▌        ███                          ║               ║ Score board    ║\n" +
                        "║                 ██ █                          ║               ╠════════════════╣\n" +
                        "║                ██  █                          ║               ║  " + score + "              ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);
    }


    private static void disPlayerHighscores(ResultSet resultSet) {
        try {
            boolean found = false;
            StringBuilder highScoresPlayerBuilder = new StringBuilder();

            while (resultSet.next()) {
                String player = resultSet.getString("playerName");
                Timestamp gameEndTime = resultSet.getTimestamp("game_end_time");
                int score = resultSet.getInt("score");
                highScoresPlayerBuilder.append("║                       ║  " + player + "          " + score + "             " + gameEndTime + "  ║                         ║\n");

                found = true;
            }

            if (!found) {
                System.out.println("No scores found.");
            }

            // Afficher toutes les informations accumulées
            System.out.println(
                    "╔══════════════════════════════════════════════════════════════════════════════════════════════════════════╗\n" +
                            "║     ██╗     ███████╗ █████╗ ██████╗ ███████╗██████╗ ██████╗  ██████╗  █████╗ ██████╗ ██████╗             ║\n" +
                            "║     ██║     ██╔════╝██╔══██╗██╔══██╗██╔════╝██╔══██╗██╔══██╗██╔═══██╗██╔══██╗██╔══██╗██╔══██╗            ║\n" +
                            "║     ██║     █████╗  ███████║██║  ██║█████╗  ██████╔╝██████╔╝██║   ██║███████║██████╔╝██║  ██║            ║\n" +
                            "║     ██║     ██╔══╝  ██╔══██║██║  ██║██╔══╝  ██╔══██╗██╔══██╗██║   ██║██╔══██║██╔══██╗██║  ██║            ║\n" +
                            "║     ███████╗███████╗██║  ██║██████╔╝███████╗██║  ██║██████╔╝╚██████╔╝██║  ██║██║  ██║██████╔╝            ║\n" +
                            "║     ╚══════╝╚══════╝╚═╝  ╚═╝╚═════╝ ╚══════╝╚═╝  ╚═╝╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚═════╝             ║\n" +
                            "║▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▀║\n" +
                            "║                                                                                                          ║\n" +
                            "║                       ╔══════════════╦════════════════╦════════════════════════╗                         ║\n" +
                            "║                       ║ Player Name: ║ Score:         ║ Time:                  ║                         ║\n" +
                            "║                       ╠══════════════╩════════════════╩════════════════════════╣                         ║\n" +
                            highScoresPlayerBuilder.toString() +
                            "║                       ╚════════════════════════════════════════════════════════╝                         ║\n" +
                            "╚══════════════════════════════════════════════════════════════════════════════════════════════════════════╝");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private static void saveHighscore(Connection connection, String playerName, long gameEndTime, int score) {
        String insertQuery = "INSERT INTO INT_leaderboard (playerName, game_end_time, score) VALUES (?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {
            preparedStatement.setString(1, playerName);
            preparedStatement.setTimestamp(2, new Timestamp(gameEndTime * 1000));
            preparedStatement.setInt(3, score);
            preparedStatement.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }




    private static void displayHighscores(ResultSet resultSet) {
        try {
            int count = 0;

            // Accumuler les informations des joueurs dans une StringBuilder
            StringBuilder highScoresBuilder = new StringBuilder();

            while (resultSet.next() && count < 5) {
                String player = resultSet.getString("playerName");
                Timestamp gameEndTime = resultSet.getTimestamp("game_end_time");
                int score = resultSet.getInt("score");

                // Ajouter les informations au StringBuilder
                highScoresBuilder.append("║                       ║  " + player + "          " + score + "             " + gameEndTime + "  ║                         ║\n");
                count++;
            }

            // Afficher toutes les informations accumulées
            System.out.println(
                    "╔══════════════════════════════════════════════════════════════════════════════════════════════════════════╗\n" +
                            "║     ██╗     ███████╗ █████╗ ██████╗ ███████╗██████╗ ██████╗  ██████╗  █████╗ ██████╗ ██████╗             ║\n" +
                            "║     ██║     ██╔════╝██╔══██╗██╔══██╗██╔════╝██╔══██╗██╔══██╗██╔═══██╗██╔══██╗██╔══██╗██╔══██╗            ║\n" +
                            "║     ██║     █████╗  ███████║██║  ██║█████╗  ██████╔╝██████╔╝██║   ██║███████║██████╔╝██║  ██║            ║\n" +
                            "║     ██║     ██╔══╝  ██╔══██║██║  ██║██╔══╝  ██╔══██╗██╔══██╗██║   ██║██╔══██║██╔══██╗██║  ██║            ║\n" +
                            "║     ███████╗███████╗██║  ██║██████╔╝███████╗██║  ██║██████╔╝╚██████╔╝██║  ██║██║  ██║██████╔╝            ║\n" +
                            "║     ╚══════╝╚══════╝╚═╝  ╚═╝╚═════╝ ╚══════╝╚═╝  ╚═╝╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚═════╝             ║\n" +
                            "║▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▄▄▄▀▀▀▀║\n" +
                            "║                                                                                                          ║\n" +
                            "║                       ╔══════════════╦════════════════╦════════════════════════╗                         ║\n" +
                            "║                       ║ Player Name: ║ Score:         ║ Time:                  ║                         ║\n" +
                            "║                       ╠══════════════╩════════════════╩════════════════════════╣                         ║\n" +
                            highScoresBuilder.toString() +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ╚════════════════════════════════════════════════════════╝                         ║\n" +
                            "╚══════════════════════════════════════════════════════════════════════════════════════════════════════════╝");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void displayGameOver() { //Function to display an end-of-game screen
        System.out.println(
                "╔════════════════════════════════════════════════════════════════════════════════╗\n" +
                        "║                   █████████                                                    ║\n" +
                        "║                  ███░░░░░███                                                   ║\n" +
                        "║                 ███     ░░░   ██████   █████████████    ██████                 ║\n" +
                        "║                ░███          ░░░░░███ ░░███░░███░░███  ███░░███                ║\n" +
                        "║                ░███    █████  ███████  ░███ ░███ ░███ ░███████                 ║\n" +
                        "║                ░░██  ░░███   ███░░███  ░███ ░███ ░███ ░███░░░                  ║\n" +
                        "║                 ░░█████████ ░░████████ █████░███ █████░░██████                 ║\n" +
                        "║                  ░░░░░░░░░   ░░░░░░░░ ░░░░░ ░░░ ░░░░░  ░░░░░░                  ║\n" +
                        "║                                                                                ║\n" +
                        "║                    ███████                                   ███               ║\n" +
                        "║                  ███░░░░░███                                ░███               ║\n" +
                        "║                 ███     ░░███ █████ █████  ██████  ████████ ░███               ║\n" +
                        "║                ░███      ░███░░███ ░░███  ███░░███░░███░░███░███               ║\n" +
                        "║                ░███      ░███ ░███  ░███ ░███████  ░███ ░░░ ░███               ║\n" +
                        "║                ░░███     ███  ░░███ ███  ░███░░░   ░███     ░░░                ║\n" +
                        "║                 ░░░███████░    ░░█████   ░░██████  █████     ███               ║\n" +
                        "║                   ░░░░░░░       ░░░░░     ░░░░░░  ░░░░░     ░░░                ║\n" +
                        "╚════════════════════════════════════════════════════════════════════════════════╝");
    }

    public static void winGame() {
        System.out.println(
                "╔═════════════════════════════════════════════════════════════════════════════════════════════════════════╗\n" +
                        "║                                                                                                         ║\n" +
                        "║  ░██╗░░░░░░░██╗██╗░░██╗░█████╗░░█████╗░░█████╗░██╗██╗                                                   ║\n" +
                        "║  ░██║░░██╗░░██║██║░░██║██╔══██╗██╔══██╗██╔══██╗██║██║                                                   ║\n" +
                        "║  ░╚██╗████╗██╔╝███████║██║░░██║███████║███████║██║██║                                                   ║\n" +
                        "║  ░░████╔═████║░██╔══██║██║░░██║██╔══██║██╔══██║╚═╝╚═╝                                                   ║\n" +
                        "║  ░░╚██╔╝░╚██╔╝░██║░░██║╚█████╔╝██║░░██║██║░░██║██╗██╗                                                   ║\n" +
                        "║  ░░░╚═╝░░░╚═╝░░╚═╝░░╚═╝░╚════╝░╚═╝░░╚═╝╚═╝░░╚═╝╚═╝╚═╝                                                   ║\n" +
                        "║                                                                                                         ║\n" +
                        "║                                                                                                         ║\n" +
                        "║  ██╗░░░██╗░█████╗░██╗░░░██   █████╗░░█████╗░███████╗██████╗░   ██╗░░░░░██╗██╗░░██╗███████╗   ░█████╗░   ║\n" +
                        "║  ╚██╗░██╔╝██╔══██╗██║░░░██   █╔══██╗██╔══██╗██╔════╝██╔══██╗   ██║░░░░░██║██║░██╔╝██╔════╝   ██╔══██╗   ║\n" +
                        "║  ░╚████╔╝░██║░░██║██║░░░██   ██████║██║░░╚═╝█████╗░░██║░░██║   ██║░░░░░██║█████═╝░█████╗░░   ███████║   ║\n" +
                        "║  ░░╚██╔╝░░██║░░██║██║░░░██   █╔══██║██║░░██╗██╔══╝░░██║░░██║   ██║░░░░░██║██╔═██╗░██╔══╝░░   ██╔══██║   ║\n" +
                        "║  ░░░██║░░░╚█████╔╝╚██████╔   █║░░██║╚█████╔╝███████╗██████╔╝   ███████╗██║██║░╚██╗███████╗   ██║░░██║   ║\n" +
                        "║  ░░░╚═╝░░░░╚════╝░░╚═════╝   ═╝░░╚═╝░╚════╝░╚══════╝╚═════╝░   ╚══════╝╚═╝╚═╝░░╚═╝╚══════╝   ╚═╝░░╚═╝   ║\n" +
                        "║                                                                                                         ║\n" +
                        "║  ██████╗░░█████╗░░██████╗░██████╗░░░                                                                    ║\n" +
                        "║  ██╔══██╗██╔══██╗██╔════╝██╔════╝░░░                                                                    ║\n" +
                        "║  ██████╦╝██║░░██║╚█████╗░╚█████╗░░░░                                                                    ║\n" +
                        "║  ██╔══██╗██║░░██║░╚═══██╗░╚═══██╗░░░                                                                    ║\n" +
                        "║  ██████╦╝╚█████╔╝██████╔╝██████╔╝██╗                                                                    ║\n" +
                        "║  ╚═════╝░░╚════╝░╚═════╝░╚═════╝░╚═╝                                                                    ║\n" +
                        "╚═════════════════════════════════════════════════════════════════════════════════════════════════════════╝");
    }


}