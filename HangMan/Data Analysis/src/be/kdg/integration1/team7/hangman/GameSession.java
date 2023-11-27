package be.kdg.integration1.team7.hangman;

public class GameSession {
    private String date;
    private String time;
    private Player player;
    private Game game;

    public GameSession(String date, String time, Player player, Game game) {
        setDate(date);
        setTime(time);
        this.player = new Player();
        this.game = new Game();
    }

    public GameSession() {

    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }
}
