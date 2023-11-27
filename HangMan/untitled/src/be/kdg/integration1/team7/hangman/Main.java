package be.kdg.integration1.team7.hangman;

// Classe Main
public class Main {

    public static void main(String[] args) {
        // Appels des différentes fonctions d'affichage

        Afficheur.afficherWelcome();
        waitForKeyPress(); // Attend que l'utilisateur appuie sur une touche pour commencer le jeu

        //test gitlab
        Afficheur.afficherSignup();
        Afficheur.afficherRules();
        Afficheur.afficherGames();
        Afficheur.afficherGameOver();
        Afficheur.afficherScore(100);
        Afficheur.afficherReplay();
    }

    public static void waitForKeyPress()// wait for a toutch to start
    {
        try {
            System.in.read();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
