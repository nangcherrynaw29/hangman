package be.kdg.integration1.team7.hangman;
import java.sql.*;
import java.util.Scanner;

public class DBConnectionTest {

    public static void main(String[] args) {
        try (Connection connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/ascii7",
                "postgres", "Student_1234")) {
            createLeaderboardTable(connection);

            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter player name: ");
            String playerName = scanner.nextLine();
            System.out.print("Enter player score: ");
            int score;
            while (true) {
                try {
                    score = Integer.parseInt(scanner.nextLine());
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid integer for the score.");
                }
            }

            saveHighscore(connection, playerName, System.currentTimeMillis() / 1000, score);
            showTopHighscores(connection);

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
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void showTopHighscores(Connection connection) {
        String selectQuery = "SELECT player_name, game_end_time, score FROM INT_leaderboard " +
                "ORDER BY score DESC, game_end_time ASC LIMIT 5";

        try (PreparedStatement preparedStatement = connection.prepareStatement(selectQuery);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            System.out.println("Top 5 High Scores:");
            System.out.println("                         LEADERBOARD                              ");
            System.out.println(" ================|===========================|=========");
            System.out.println(" Player          |" + "  gameEndTime              |" + "  score");
            System.out.println(" ================|===========================|=========");

            while (resultSet.next()) {
                String playerName = resultSet.getString("player_name");
                Timestamp gameEndTime = resultSet.getTimestamp("game_end_time");
                int score = resultSet.getInt("score");
                System.out.printf(" %-15s | %-25s | %7d%n", playerName, gameEndTime, score);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void filterHighscores(Connection connection, String playerName) {
        String selectQuery = "SELECT DISTINCT player_name, game_end_time, score FROM INT_leaderboard " +
                "WHERE player_name = ? ORDER BY score DESC, game_end_time DESC FETCH NEXT 5 ROWS WITH TIES";

        try (PreparedStatement preparedStatement = connection.prepareStatement(selectQuery)) {
            preparedStatement.setString(1, playerName);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                System.out.println("Top 5 High Scores for " + playerName + ":");
                System.out.println("                         LEADERBOARD                              ");
                System.out.println(" ================|===========================|=========");
                System.out.println(" Player          |" + "  gameEndTime              |" + "  score");
                System.out.println(" ================|===========================|=========");

                while (resultSet.next()) {
                    String playerNameResult = resultSet.getString("player_name");
                    Timestamp gameEndTime = resultSet.getTimestamp("game_end_time");
                    int score = resultSet.getInt("score");
                    System.out.printf(" %-15s | %-25s | %7d%n", playerNameResult, gameEndTime, score);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
