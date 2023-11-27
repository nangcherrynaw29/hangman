package be.kdg.integration1.team7.hangman;

import java.util.Scanner;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Game game1 = new Game();
        Player player1 = new Player();

                //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~function welcome~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
                Game.displayWelcome();//Call the function to display the welcome board.
                //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~function singup~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
                Game.displaySignup();
                Game.waitForKeyPressNext();
                //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ function rules~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
                Game.displayRules();// Call the function to display the rules.
                Game.waitForKeyPressNext(); // Wait for the user to press a key to proceed.
                //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ function run game ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
                String wordToGuess = "pendu";
                StringBuilder wordHide = new StringBuilder("_ _ _ _ _");  // Mot caché avec des underscores
                ArrayList<Character> correctLetter = new ArrayList<>();
                ArrayList<Character> incorrectLetter = new ArrayList<>();
                int maxTry = 6;
                int tries = maxTry;

                Scanner scanner = new Scanner(System.in);
                Game.displayGameScreenLevel_6(wordHide, correctLetter, tries);

                while (tries > 0)
                {
                    // Read the user's letter.
                    System.out.print("Enter a letter : ");
                    char letter = scanner.next().charAt(0);

                    // check the letter
                    if (wordToGuess.contains(String.valueOf(letter)))
                    {
                        // the letter is incorrect
                        correctLetter.add(letter);

                        //Update the current word by replacing the underscores with the correct letters at the appropriate positions
                        for (int i = 0; i < wordToGuess.length(); i++)
                        {
                            if (wordToGuess.charAt(i) == letter)
                            {
                                wordHide.setCharAt(i * 2, letter);
                            }
                        }
                    }
                    else
                    {
                        //the letter is incorrecte
                        incorrectLetter.add(letter);
                        tries--;
                    }
//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ function display screen ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
                    if (tries == 6) {
                        Game.displayGameScreenLevel_6(wordHide, incorrectLetter, tries);
                    }
                    if (tries == 5) {
                        Game.displayGameScreenLevel_5(wordHide, correctLetter, tries);
                    }
                    if (tries == 4) {
                        Game.displayGameScreenLevel_4(wordHide, correctLetter, tries);
                    }
                    if (tries == 3) {
                        Game.displayGameScreenLevel_3(wordHide, correctLetter, tries);
                    }
                    if (tries == 2) {
                        Game.displayGameScreenLevel_2(wordHide, correctLetter, tries);
                    }
                    if (tries == 1) {
                        Game.displayGameScreenLevel_1(wordHide, correctLetter, tries);
                    }
//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ function end game ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

                    if (tries == 0)
                    {
                        Game.displayGameScreenLevel_0(wordHide, correctLetter, tries);
                        // print final message
                        System.out.println("you miss, the word was : " + wordToGuess);
                        Game.displayGameOver();
                    }
                    // check if the word if totally find
                    if (!wordHide.toString().contains("_"))
                    {
                        System.out.println("you find it !");
                        break;
                    }
                }
            }
        }


