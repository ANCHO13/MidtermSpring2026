import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BotStrategyTest {

    @Test
    void choosesNormalCardBeforeWild() {
        ArrayList<String> hand = new ArrayList<String>();
        hand.add("B3");
        hand.add("R4");
        hand.add("W");

        assertEquals(1, BotStrategy.chooseCard(hand, "R9", ""));
    }

    @Test
    void prefersDrawTwoOverPlainNumberWhenBothLegal() {
        ArrayList<String> hand = new ArrayList<String>();
        hand.add("R5");
        hand.add("R+2");

        assertEquals(1, BotStrategy.chooseCard(hand, "R9", ""));
    }

    @Test
    void prefersSkipOverPlainNumberWhenBothLegal() {
        ArrayList<String> hand = new ArrayList<String>();
        hand.add("R5");
        hand.add("RS");

        assertEquals(1, BotStrategy.chooseCard(hand, "R9", ""));
    }

    @Test
    void prefersReverseOverPlainNumberWhenBothLegal() {
        ArrayList<String> hand = new ArrayList<String>();
        hand.add("R5");
        hand.add("RR");

        assertEquals(1, BotStrategy.chooseCard(hand, "R9", ""));
    }

    @Test
    void fallsBackToWildWhenNothingElseIsLegal() {
        ArrayList<String> hand = new ArrayList<String>();
        hand.add("B3");
        hand.add("W4");

        assertEquals(1, BotStrategy.chooseCard(hand, "R9", ""));
    }

    @Test
    void choosesColorByMajority() {
        ArrayList<String> hand = new ArrayList<String>();
        hand.add("B1");
        hand.add("B2");
        hand.add("R3");

        assertEquals("B", BotStrategy.chooseColor(hand));
    }
}
