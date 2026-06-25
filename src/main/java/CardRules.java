public class CardRules {

    public static boolean isLegal(String card, String up, String call) {
        if (card.startsWith("W")) {
            return true;
        }
        if (Main.color(card).equals(Main.color(up))) {
            return true;
        }
        if (!call.equals("") && Main.color(card).equals(call)) {
            return true;
        }
        if (Main.rank(card).equals(Main.rank(up))
                && !Main.rank(card).equals("NUMBER")) {
            return true;
        }
        if (Main.rank(card).equals("NUMBER")
                && Main.rank(up).equals("NUMBER")
                && Main.number(card) == Main.number(up)) {
            return true;
        }
        return false;
    }
}