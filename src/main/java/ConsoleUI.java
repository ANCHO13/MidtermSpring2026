import java.util.ArrayList;

public class ConsoleUI {
    public static void showTurn(String upCard, String calledColor, String playerName, ArrayList<String> hand) {
        System.out.println("\nUp card: " + upCard + (calledColor.equals("") ? "" : " called " + calledColor));
        System.out.println(playerName + " hand: " + Main.join(hand));
    }

    public static void showBadColor() {
        System.out.println("Bad color.");
    }

}