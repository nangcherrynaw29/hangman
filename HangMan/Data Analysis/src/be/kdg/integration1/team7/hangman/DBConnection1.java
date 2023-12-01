package be.kdg.integration1.team7.hangman;

import java.sql.*;
import java.util.Scanner;

public class DBConnection1 {
    public static void main(String[] args) {
        try (Connection connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/ascii7",
                "postgres", "Student_1234")) {
            createLeaderboardTable(connection);

            Scanner scanner = new Scanner(System.in);

            // Enregistrement d'un score
            System.out.print("Enter player name: ");
            String playerName = scanner.nextLine();
            System.out.print("Enter player score: ");
            int score = readIntegerInput(scanner);

            saveHighscore(connection, playerName, System.currentTimeMillis() / 1000, score);
            System.out.println("Score saved successfully!");

            // Chargement des scores
            System.out.println("\nShowing highscores:");
            showHighscores(connection, playerName);

            // Filtrage des scores par nom de joueur
            System.out.print("\nEnter a player name to filter scores: ");
            String filterPlayerName = scanner.nextLine();
            filterHighscores(connection, filterPlayerName);

        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    private static void createLeaderboardTable(Connection connection) {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS INT_leaderboard " +
                    "(player_name VARCHAR(50), game_end_time TIMESTAMP, score INTEGER)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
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
        System.out.println("                         LEADERBOARD                              ");
        System.out.println(" ================|===========================|=========");
        System.out.println(" Player          |" + "  gameEndTime              |" + "  score");
        System.out.println(" ================|===========================|=========");

        // Affichage des 5 meilleurs scores globaux
        showTopHighscores(connection);

        // Affichage des 5 meilleurs scores pour le joueur spécifié
        if (!playerName.isEmpty()) {
            System.out.println("\nPlayer's high scores:");
            showPlayerHighscores(connection, playerName);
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

    private static void displayHighscores(ResultSet resultSet) {
        try {
            boolean found = false;

            while (resultSet.next()) {
                String player = resultSet.getString("player_name");
                Timestamp gameEndTime = resultSet.getTimestamp("game_end_time");
                int score = resultSet.getInt("score");
                System.out.printf(" %-15s | %-25s | %7d%n", player, gameEndTime, score);
                found = true;
            }

            if (!found) {
                System.out.println("No scores found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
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
}