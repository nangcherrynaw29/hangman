package be.kdg.integration1.team7.hangman;

public class DisplayHangMan {

        private char[] wordHide;

        private char[] wordGuess;

        private String tree;

        private char correctLetter;

        private char[] incorrectLetter;

        private int tries;

        // Constructeur

        public DisplayHangMan(char[] wordHide, String tree) {

            this.wordHide = wordHide;

            this.wordGuess = new char[wordHide.length];

            this.tree = tree;

            this.correctLetter = '\0';

            this.incorrectLetter = new char[26];

            this.tries = 0;

            // Initialiser wordGuess avec des underscores

            for (int i = 0; i < wordHide.length; i++) {

                wordGuess[i] = '_';

            }

        }

        // Getter pour incorrectLetter

        public char[] getIncorrectLetter() {

            return incorrectLetter;

        }

        // Setter pour incorrectLetter

        public void setIncorrectLetter(char[] incorrectLetter) {

            this.incorrectLetter = incorrectLetter;

        }

        // Autres getters et setters pour les attributs restants...

        // Méthode pour deviner une lettre

        public void guessLetter(char letter) {

            boolean correct = false;

            // Vérifier si la lettre est correcte

            for (int i = 0; i < wordHide.length; i++) {

                if (wordHide[i] == letter) {

                    wordGuess[i] = letter;

                    correct = true;

                }

            }

            // Mettre à jour les lettres correctes ou incorrectes

            if (correct) {

                correctLetter = letter;

            } else {

                incorrectLetter[tries] = letter;

                tries++;

            }

        }

        // Méthode pour afficher l'état actuel du pendu

        public void displayHangMan() {

            System.out.println("Word: " + String.valueOf(wordGuess));

            System.out.println("Tree: " + tree);

            System.out.println("Correct Letter: " + correctLetter);

            System.out.print("Incorrect Letters: ");

            for (int i = 0; i < tries; i++) {

                System.out.print(incorrectLetter[i] + " ");

            }

            System.out.println();

        }


    }
