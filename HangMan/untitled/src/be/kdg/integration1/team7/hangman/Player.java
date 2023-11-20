package be.kdg.integration1.team7.hangman;


public class Player {
    private String name;
    private String nickname;
    private int points;

    // Constructeur
    public Player(String name, String nickname) {
        this.name = name;
        this.nickname = nickname;
        this.points = 0;
    }

    // Méthode pour obtenir le nom du joueur
    public String getName() {
        return name;
    }

    // Méthode pour obtenir le surnom du joueur
    public String getNickname() {
        return nickname;
    }

    // Méthode pour obtenir les points du joueur
    public int getPoints() {
        return points;
    }

    // Méthode pour ajouter des points au joueur
    public void addPoints(int points) {
        this.points += points;
    }

    // Méthode pour afficher les informations du joueur
    public void displayPlayerInfo() {
        System.out.println("Player: " + name + " (" + nickname + ")");
        System.out.println("Points: " + points);
    }

}
