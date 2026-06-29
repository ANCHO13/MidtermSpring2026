import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Characterizes GameEngine.buildFreshDeck() against the classic 108-card UNO
 * composition from Final_Project_UNO_rules_reference.md.
 */
public class DeckCompositionTest {

    @Test
    void freshDeckHasExactlyOneHundredAndEightCards() {
        assertEquals(108, GameEngine.buildFreshDeck().size());
    }

    @Test
    void freshDeckHasTheClassicCardCounts() {
        ArrayList<String> deck = GameEngine.buildFreshDeck();

        String[] colors = {"R", "Y", "G", "B"};
        for (String color : colors) {
            assertEquals(1, count(deck, color + "0"), color + "0 count");
            for (int n = 1; n <= 9; n++) {
                assertEquals(2, count(deck, color + n), color + n + " count");
            }
            assertEquals(2, count(deck, color + "S"), color + " Skip count");
            assertEquals(2, count(deck, color + "R"), color + " Reverse count");
            assertEquals(2, count(deck, color + "+2"), color + " Draw Two count");
        }
        assertEquals(4, count(deck, "W"), "Wild count");
        assertEquals(4, count(deck, "W4"), "Wild Draw Four count");
    }

    private int count(List<String> cards, String card) {
        int total = 0;
        for (String c : cards) {
            if (c.equals(card)) {
                total++;
            }
        }
        return total;
    }
}
