package brouillon;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class brouillon1 {

        public static void main(String[] args) {
            // Mot secret
            char[] motSecret = {'m', 'o', 't','t','t','b'};

            // Mot proposé par le joueur
            char[] motPropose = {'m', 'o', 'i','o','k','t','t'};

            // Liste pour stocker les lettres correctement placées
            List<Character> lettresCorrectes = new ArrayList<>(Arrays.asList(new Character[motSecret.length]));
            for (int i = 0; i < lettresCorrectes.size(); i++) {
                lettresCorrectes.set(i, '_');
            }

            // Parcours chaque lettre dans le mot proposé
            for (int i = 0; i < motPropose.length; i++) {
                // Vérifie si la lettre proposée est dans le mot secret
                if (contientLettre(motSecret, motPropose[i])) {
                    // Récupère l'index de la lettre correcte dans le mot secret
                    int indexLettreSecret = indexOf(motSecret, motPropose[i]);
                    // Place la lettre correcte à la même position dans la liste lettresCorrectes
                    lettresCorrectes.set(indexLettreSecret, motPropose[i]);
                }
            }

            // Affiche les lettres correctement placées
            System.out.print("Lettres correctement placées dans le mot secret: ");
            for (char lettre : lettresCorrectes) {
                System.out.print(lettre + " ");
            }
        }

        // Méthode pour vérifier si une lettre est présente dans un tableau de caractères
        private static boolean contientLettre(char[] tableau, char lettre) {
            for (char c : tableau) {
                if (c == lettre) {
                    return true;
                }
            }
            return false;
        }

        private static int indexOf(char[] tableau, char lettre) {
            for (int i = 0; i < tableau.length; i++) {
                if (tableau[i] == lettre) {
                    return i;
                }
            }
            return -1;
        }
    }



