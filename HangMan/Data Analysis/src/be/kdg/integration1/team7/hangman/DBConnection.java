package be.kdg.integration1.team7.hangman;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class DBConnection {

    public static void main(String[] args) {


        try {
            Connection connection = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/ascii7",
                    "postgres", "Student_1234");


            Statement statement = connection.createStatement();

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS INT_leaderboard"
                    + " (player_name VARCHAR(10), game_end_time TIMESTAMP, score INTEGER)");

            ResultSet resultSet = statement.executeQuery("SELECT INT_leaderboard, top_score FROM players"
                    + " WHERE top_score > 9000 ORDER BY top_score DESC");
            while (resultSet.next()) {
                String playerName = resultSet.getString(1);
                int topScore = resultSet.getInt(2);
                System.out.printf("%-10s %5d%n", playerName, topScore);
            }
            statement.close();
            connection.close();
            System.out.println("Connection closed!");

        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }
}
