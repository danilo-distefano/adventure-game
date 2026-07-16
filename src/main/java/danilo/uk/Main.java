package danilo.uk;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Insert path to a map file, or enter for default");
        Scanner scannerConsole =  new Scanner(System.in);
        String filePath = scannerConsole.nextLine();
        AdventureGame game = new AdventureGame(filePath);
        game.play("road");

        while(true) {
            String moveTo = scannerConsole.nextLine().trim().toUpperCase();
            if (moveTo.equals("Q")) break;
            game.move(moveTo);
        }

        scannerConsole.close();
//        game.setCurrentPlace("road");
//        game.move();
    }
}
