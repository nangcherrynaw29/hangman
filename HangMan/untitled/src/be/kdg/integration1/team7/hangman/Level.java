package be.kdg.integration1.team7.hangman;

public class Level {
    private int length;
    private char incorrectLetter;
    private char correctLetter;
    private int points;

    // Constructeur
    public Level(int length, char incorrectLetter, char correctLetter, int points) {
        this.length = length;
        this.incorrectLetter = incorrectLetter;
        this.correctLetter = correctLetter;
        this.points = points;
    }

    // Méthode pour obtenir la longueur du mot
    public int getLength() {
        return length;
    }

    // Méthode pour obtenir la lettre incorrecte
    public char getIncorrectLetter() {
        return incorrectLetter;
    }

    // Méthode pour obtenir la lettre correcte
    public char getCorrectLetter() {
        return correctLetter;
    }

    // Méthode pour obtenir les points du niveau
    public int getPoints() {
        return points;
    }

    // Méthode pour afficher les informations du niveau
    public void displayLevelInfo() {
        System.out.println("Length: " + length);
        System.out.println("Incorrect Letter: " + incorrectLetter);
        System.out.println("Correct Letter: " + correctLetter);
        System.out.println("Points: " + points);
    }
}
