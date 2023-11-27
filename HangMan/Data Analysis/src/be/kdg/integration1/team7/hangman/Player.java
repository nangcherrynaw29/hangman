package be.kdg.integration1.team7.hangman;

import java.util.Scanner;

public class Player {
    private String playerId;
    private String name;
    private String lastName;

    public Player() {
        setPlayerId(playerId);
        setName(name);
        setLastName(lastName);
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /*static class selectfirstName {
        public static String choosefirstName() {
            Scanner keyboard = new Scanner(System.in);
            System.out.print("Please enter your firstName: ");
            return keyboard.nextLine();
        }
    }
    static class selectlastName {
        public static String chooselastName() {
            Scanner keyboard = new Scanner(System.in);
            System.out.print("Please enter your lastName: ");
            return keyboard.nextLine();
        }
    }*/
}
