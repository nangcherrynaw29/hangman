package be.kdg.integration1.team7.hangman.prototype;

import java.util.Scanner;

public class Name {
    public static String choosefirstName() {
        Scanner keyboard = new Scanner(System.in);
        System.out.print("Please enter your firstName: ");
        return keyboard.nextLine();
    }
    public static String chooselastName() {
        Scanner keyboard = new Scanner(System.in);
        System.out.print("Please enter your lastName: ");
        return keyboard.nextLine();
    }
}
