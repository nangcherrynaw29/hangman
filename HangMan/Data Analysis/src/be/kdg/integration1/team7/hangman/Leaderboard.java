package be.kdg.integration1.team7.hangman;

public class Leaderboard {
    private int score;
    private GameSession gameSession;

    public Leaderboard(int score, GameSession gameSession) {
        setScore(score);
        this.gameSession = new GameSession();
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public GameSession getGameSession() {
        return gameSession;
    }

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
    }
}
