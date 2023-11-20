package be.kdg.integration1.team7.hangman;

public class ScoreBoard {
    private int points;
    private int tries;
    private int highScore;

    // Constructeur
    public ScoreBoard(int points, int tries, int highScore) {
        this.points = points;
        this.tries = tries;
        this.highScore = highScore;
    }

    // Méthode pour obtenir les points
    public int getPoints() {
        return points;
    }

    // Méthode pour obtenir le nombre d'essais
    public int getTries() {
        return tries;
    }

    // Méthode pour obtenir le meilleur score
    public int getHighScore() {
        return highScore;
    }

    // Méthode pour mettre à jour le score
    public void updateScore(int newPoints, int newTries) {
        points = newPoints;
        tries = newTries;

        // Mettre à jour le meilleur score si nécessaire
        if (points > highScore) {
            highScore = points;
        }
    }

    // Méthode pour afficher les informations du score
    public void displayScoreInfo() {
        System.out.println("Points: " + points);
        System.out.println("Tries: " + tries);
        System.out.println("High Score: " + highScore);
    }

    public static void main(String[] args) {
        // Exemple d'utilisation de la classe Score
        ScoreBoard score1 = new ScoreBoard(50, 3, 100);
        ScoreBoard score2 = new ScoreBoard(75, 2, 80);

        // Affichage des informations des scores
        score1.displayScoreInfo();
        score2.displayScoreInfo();
    }

}
