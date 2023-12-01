package be.kdg.integration1.team7.hangman.prototype;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~function welcome~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
        Display.displayWelcome();//Call the function to display the welcome board.
        Display.waitForKeyPressNext();
        //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~function singup~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
        Display.displaySignup();
        Display.waitForKeyPressNext();
        //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ function rules~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
        Display.displayRules();// Call the function to display the rules.
        Display.waitForKeyPressNext(); // Wait for the user to press a key to proceed.
        //~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ function run game ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

        int maxTry = 6;
        int tries = maxTry;

        Scanner scanner = new Scanner(System.in);
        Display.displayGameScreenLevel_6( );

        while (tries >0) {
            tries--;
//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ function display screen ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
            if (tries == 6) {
                Display.displayGameScreenLevel_6( );
            }
            if (tries == 5) {
                Display.displayGameScreenLevel_5( );
            }
            if (tries == 4) {
                Display.displayGameScreenLevel_4( );
            }
            if (tries == 3) {
                Display.displayGameScreenLevel_3( );
            }
            if (tries == 2) {
                Display.displayGameScreenLevel_2( );
            }
            if (tries == 1) {
                Display.displayGameScreenLevel_1( );
            }
        }

//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ function end game ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

        if (tries == 0)
        {
            Display.displayGameScreenLevel_0( );
            // print final message
            Display.displayLeaderBoard();
            Display.waitForKeyPressNext();
            Display.displayGameOver();
        }

    }
}
