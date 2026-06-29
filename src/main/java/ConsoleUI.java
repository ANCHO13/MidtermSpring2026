import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    public static void showTurn(String upCard, String calledColor, String playerName, ArrayList<String> hand) {
        System.out.println("\nUp card: " + upCard + (calledColor.equals("") ? "" : " called " + calledColor));
        System.out.println(playerName + " hand: " + join(hand));
    }

    public static void showBadColor() {
        System.out.println("Bad color.");
    }

    public static void showGameHeader(int gameNumber) {
        System.out.println("\n=== Game " + gameNumber + " ===");
    }

    public static void showInvalidPlayerCount() {
        System.out.println("UNO needs 2 to 4 players.");
    }

    public static void showDraw(String playerName, String card) {
        System.out.println(playerName + " draws " + card);
    }

    public static void showInvalidIndex(String playerName) {
        System.out.println(playerName + " selected an invalid index and draws a penalty card.");
    }

    public static void showIllegalCard(String playerName, String card) {
        System.out.println(playerName + " tried illegal card " + card + " and draws a penalty card.");
    }

    public static void showPlay(String playerName, String card) {
        System.out.println(playerName + " plays " + card);
    }

    public static void showColorCalled(String playerName, String color) {
        System.out.println(playerName + " calls " + color);
    }

    public static void showUno(String playerName) {
        System.out.println(playerName + " says UNO!");
    }

    public static void showMissedUnoPenalty(String playerName) {
        System.out.println(playerName + " forgot to call UNO and draws two penalty cards.");
    }

    public static boolean askUnoCall(Scanner scanner) {
        System.out.print("You have one card left. Type UNO to call it: ");
        String input = scanner.nextLine().trim();
        return input.equalsIgnoreCase("uno");
    }

    public static void showTargetReached(String playerName, int score, int target) {
        System.out.println("\n" + playerName + " reaches the target score (" + score + " >= " + target + ") and wins the game!");
    }

    public static void showWin(String playerName, int points) {
        System.out.println(playerName + " wins and scores " + points);
    }

    public static void showDrawsTwo(String playerName) {
        System.out.println(playerName + " draws two.");
    }

    public static void showDrawsFour(String playerName) {
        System.out.println(playerName + " draws four.");
    }

    public static void showGameStoppedAtSafetyLimit() {
        System.out.println("Game stopped at safety limit.");
    }

    public static void showFinalScores(List<Player> players) {
        System.out.println("\nFinal scores:");
        for (Player player : players) {
            System.out.println(player.getName() + ": " + player.getScore());
        }
    }

    public static boolean promptPlayDrawnCard(Scanner scanner, String card) {
        System.out.print("Play drawn card " + card + "? y/n: ");
        String answer = scanner.nextLine();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    /**
     * Returns the chosen hand index, or -1 if the player chose to draw.
     */
    public static int askHuman(Scanner scanner, ArrayList<String> hand, String upCard, String calledColor) {
        while (true) {
            System.out.print("Choose card index/code or draw: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("DRAW")) {
                return -1;
            }
            try {
                int index = Integer.parseInt(input);
                if (index >= 0 && index < hand.size()) {
                    return index;
                }
            } catch (Exception ignored) {
            }
            for (int i = 0; i < hand.size(); i++) {
                if (hand.get(i).equals(input)) {
                    if (CardRules.isLegal(hand.get(i), upCard, calledColor)) {
                        return i;
                    }
                    System.out.println("That card is not legal.");
                }
            }
            System.out.println("Card not found.");
        }
    }

    public static String askColor(Scanner scanner) {
        while (true) {
            System.out.print("Call color R/Y/G/B: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("R")) {
                return "R";
            }
            if (input.equals("Y")) {
                return "Y";
            }
            if (input.equals("G")) {
                return "G";
            }
            if (input.equals("B")) {
                return "B";
            }
            showBadColor();
        }
    }

    public static String join(ArrayList<String> cards) {
        String out = "";
        for (int i = 0; i < cards.size(); i++) {
            out += i + ":" + cards.get(i);
            if (i < cards.size() - 1) {
                out += " ";
            }
        }
        return out;
    }
}
