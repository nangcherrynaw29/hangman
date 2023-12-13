package be.kdg.integration1.team7.hangman;

import java.sql.*;
import java.util.*;

public class HangmanGame {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random rand = new Random();

        String words = "";
        int gameState = 1;
        String input;

        do {
            try (Connection connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/ascii7",
                    "postgres", "Student_1234")) {
                initializeDatabase(connection);
                displayWelcome();
                waitForKeyPressNext();
                recordAndDisplayScores(connection, scanner);

                List<String> wordsList = getWordsFromDatabase(connection);

                StringBuilder wordHide;

                Player player1 = new Player();

                displayRules();
                waitForKeyPressNext();

                ArrayList<Character> correctLetter = new ArrayList<>();
                ArrayList<Character> incorrectLetter = new ArrayList<>();
                int maxTry = 6;
                int tries = maxTry;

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

                displayGameScreenLevel_6(wordHide, correctLetter, tries);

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
                    } else {
                        incorrectLetter.add(letter);
                        tries--;
                    }

                    switch (tries) {
                        case 6:
                            displayGameScreenLevel_6(wordHide, incorrectLetter, tries);
                            break;
                        case 5:
                            displayGameScreenLevel_5(wordHide, incorrectLetter, tries);
                            break;
                        case 4:
                            displayGameScreenLevel_4(wordHide, incorrectLetter, tries);
                            break;
                        case 3:
                            displayGameScreenLevel_3(wordHide, incorrectLetter, tries);
                            break;
                        case 2:
                            displayGameScreenLevel_2(wordHide, incorrectLetter, tries);
                            break;
                        case 1:
                            displayGameScreenLevel_1(wordHide, incorrectLetter, tries);
                            break;
                    }

                    if (tries == 0) {
                        displayGameScreenLevel_0(wordHide, correctLetter, tries);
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
                            displayGameScreenLevel_6(wordHide, correctLetter, tries);
                        }
                        if (gameState == 2) {
                            int level2 = rand.nextInt(25) + 26;
                            words = wordsList.get(level2);
                            wordHide = new StringBuilder("_ _ _ _ _ _ _ _");
                            displayGameScreenLevel_6(wordHide, correctLetter, tries);
                        }

                        if (gameState > 2) {
                            int level3 = rand.nextInt(25) + 51;
                            words = wordsList.get(level3);
                            wordHide = new StringBuilder("_ _ _ _ _ _ _ _ _ _");
                            displayGameScreenLevel_6(wordHide, correctLetter, tries);
                        }
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            System.out.println("Do you want to play again? Enter 'yes' to play again.");
            input = scanner.next();
        } while (input.equalsIgnoreCase("yes"));
        System.out.println("Thank you for playing!");
    }




    public static List<String> getWordsFromDatabase (Connection connection){
                List<String> words = new ArrayList<>();

                try (Statement statement = connection.createStatement()) {
                    ResultSet resultSet = statement.executeQuery("SELECT word FROM int_game");
                    while (resultSet.next()) {
                        String mot = resultSet.getString(1);  // Utiliser l'indice de colonne (1-based) au lieu du nom
                        words.add(mot);
                    }
                } catch (SQLException exception) {
                    exception.printStackTrace();
                }

                return words;
            }





    private static void initializeDatabase(Connection connection) {
        createLeaderboardTable(connection);
        createGameTable(connection);
        createPlayerTable(connection);
        insertWords(connection, getWordsListLevel1(), 1);
        insertWords(connection, getWordsListLevel2(), 2);
        insertWords(connection, getWordsListLevel3(), 3);
    }

    private static void recordAndDisplayScores(Connection connection, Scanner scanner) {
        recordScore(connection, scanner);
        displayHighscores(connection);
        filterScores(connection, scanner);
    }

    private static void recordScore(Connection connection, Scanner scanner) {
        displaySignup();
        waitForKeyPressNext();
        System.out.print("Enter player name: ");
        String playerName = scanner.nextLine();
        System.out.print("Enter player score: ");
        int score = readIntegerInput(scanner);
        saveHighscore(connection, playerName, System.currentTimeMillis() / 1000, score);
        System.out.println("Score saved successfully!");
    }

    private static void displayHighscores(Connection connection) {
        System.out.println("\nShowing highscores:");
        showHighscores(connection, "");
    }

    private static void filterScores(Connection connection, Scanner scanner) {
        System.out.print("\nEnter a player name to filter scores: ");
        String filterPlayerName = scanner.nextLine();
        filterHighscores(connection, filterPlayerName);
    }

    private static void createLeaderboardTable(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS INT_leaderboard " +
                    "(player_name VARCHAR(50), game_end_time TIMESTAMP, score INTEGER)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createGameTable(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS INT_game " +
                    "( display VARCHAR(250), level INTEGER, word VARCHAR(20))");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createPlayerTable(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS INT_player " +
                    "(player_id SERIAL PRIMARY KEY, last_name VARCHAR(255), first_name VARCHAR(255))");
        } catch (SQLException e) {
            e.printStackTrace();
        }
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
            e.printStackTrace();
        }
    }

    private static String generateInitialDisplay(String word) {
        return "_".repeat(word.length());
    }

    private static void saveHighscore(Connection connection, String playerName, long gameEndTime, int score) {
        String insertQuery = "INSERT INTO INT_leaderboard (player_name, game_end_time, score) VALUES (?, ?, ?)";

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

    private static void showHighscores(Connection connection, String playerName) {
        String selectQuery = "SELECT player_name, game_end_time, score FROM INT_leaderboard " +
                "ORDER BY score DESC, game_end_time ASC LIMIT 5";

        try (PreparedStatement preparedStatement = connection.prepareStatement(selectQuery);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            displayHighscores(resultSet);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void filterHighscores(Connection connection, String playerName) {
        if (!playerName.isEmpty()) {
            System.out.println("\nFiltering scores for player: " + playerName);
            showPlayerHighscores(connection, playerName);
        }
    }

    private static void showTopHighscores(Connection connection) {
        String selectQuery = "SELECT player_name, game_end_time, score FROM INT_leaderboard " +
                "ORDER BY score DESC, game_end_time ASC LIMIT 5";

        try (PreparedStatement preparedStatement = connection.prepareStatement(selectQuery);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            displayHighscores(resultSet);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void showPlayerHighscores(Connection connection, String playerName) {
        String selectQuery = "SELECT player_name, game_end_time, score FROM INT_leaderboard " +
                "WHERE player_name = ? ORDER BY score DESC, game_end_time ASC LIMIT 5";

        try (PreparedStatement preparedStatement = connection.prepareStatement(selectQuery)) {
            preparedStatement.setString(1, playerName);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                displayHighscores(resultSet);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void displayWelcome()
    {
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
                        "╠═════════════════╗                    ██  █                                     ║\n" +
                        "║   Click enter   ║       ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                             ║\n" +
                        "║       key       ║                                                              ║\n" +
                        "║    to start     ║                                                              ║\n" +
                        "╚═════════════════╩══════════════════════════════════════════════════════════════╝");
    }


    public static void displaySignup()
    {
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


    public static void waitForKeyPressNext()// wait for a toutch to start
    {
        System.out.println("Press Enter to start ...");
        new Scanner(System.in).nextLine();
    }

    public static void displayRules() // Function to display the rules of the game
    {
        System.out.println(
                "╔══════════════════════════════════════════════════════════════════════════════════════════════╗\n" +
                        "║                                                                                              ║\n" +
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
                        "╠══════════════╦════════════════╗                                                              ║\n" +
                        "║ Click enter  ║ Click \"?\"  to  ║                                                              ║\n" +
                        "║              ║                ║                                                              ║\n" +
                        "║    Key       ║ see the rules  ║                                                              ║\n" +
                        "║              ║                ║                                                              ║\n" +
                        "║ to Continue  ║during the game ║                                                              ║\n" +
                        "╚══════════════╩════════════════╩══════════════════════════════════════════════════════════════╝");
    }



    public static void displayGameScreenLevel_6(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries)
    {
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
                        "║                                               ║               ║                ║\n" +
                        "║                                               ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);

    }



    public static void displayGameScreenLevel_5(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries)

    {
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
                        "║                                               ║               ║                ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                      ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);

    }


    public static void displayGameScreenLevel_4(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries)

    {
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
                        "║       ▐ ▌         █                           ║               ╔════════════════╣\n" +
                        "║       ▐ ▌        ██                           ║               ║ Score board    ║\n" +
                        "║       ▀ ▀       ██                            ║               ╠════════════════╣\n" +
                        "║                ██                             ║               ║                ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);
    }


    public static void displayGameScreenLevel_3(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries)
    {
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
                        "║                ██  █                          ║               ║                ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);

    }


    public static void displayGameScreenLevel_2(StringBuilder wordHide,  ArrayList<Character> incorrectLetter, int tries)

    {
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
                        "║                ██  █                          ║               ║                ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);


    }


    public static void displayGameScreenLevel_1(StringBuilder wordHide, ArrayList<Character> incorrectLetter, int tries)

    {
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
                        "║                ██  █                          ║               ║                ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);

    }

    public static void displayGameScreenLevel_0(StringBuilder wordHide,  ArrayList<Character> incorrectLetter, int tries)

    {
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
                        "║                ██  █                          ║               ║                ║\n" +
                        "║     ▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀▀                    ║               ║                ║\n" +
                        "╚═══════════════════════════════════════════════╩═══════════════╩════════════════╝\n";

        System.out.println(draw);
    }

    private static void displayHighscores(ResultSet resultSet) {
        try {
            int count = 0;

            // Accumuler les informations des joueurs dans une StringBuilder
            StringBuilder highscoresBuilder = new StringBuilder();

            while (resultSet.next() && count < 5) {
                String player = resultSet.getString("player_name");
                Timestamp gameEndTime = resultSet.getTimestamp("game_end_time");
                int score = resultSet.getInt("score");

                // Ajouter les informations au StringBuilder
                highscoresBuilder.append("║                       ║  " + player + "          " + score + "           " + gameEndTime + "  ║                         ║\n");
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
                            highscoresBuilder.toString() +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ║                                                        ║                         ║\n" +
                            "║                       ╚════════════════════════════════════════════════════════╝                         ║\n" +
                            "╠════════════╦════════════╗                                                                                ║\n" +
                            "║Click enter ║ Click      ║                                                                                ║\n" +
                            "║    to      ║   to       ║                                                                                ║\n" +
                            "║  replay    ║ End game   ║                                                                                ║\n" +
                            "╚════════════╩════════════╩════════════════════════════════════════════════════════════════════════════════╝");

        }
        catch (SQLException e)
        {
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


    private static int readIntegerInput(Scanner scanner) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer for the score.");
            }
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
}