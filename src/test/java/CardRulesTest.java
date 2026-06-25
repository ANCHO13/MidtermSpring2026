import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CardRulesTest {

    @Test
    void colorParsesFirstCharacter() {
        assertEquals("R", Main.color("R5"));
    }

    @Test
    void rankDetectsDrawTwo() {
        assertEquals("DRAW_TWO", Main.rank("G+2"));
    }

    @Test
    void pointsWildDrawFour() {
        assertEquals(50, Main.points("W4"));
    }

    @Test
    void pointsNumberCard() {
        assertEquals(5, Main.points("R5"));
    }

    @Test
    void pointsSkipCard() {
        assertEquals(20, Main.points("YS"));
    }

    @Test
    void pointsDrawTwoCard() {
        assertEquals(20, Main.points("G+2"));
    }

    @Test
    void isLegalSameColor() {
        assertTrue(Main.isLegal("R2", "R9", ""));
    }

    @Test
    void isLegalSameNumber() {
        assertTrue(Main.isLegal("G9", "R9", ""));
    }

    @Test
    void isLegalCalledColor() {
        assertTrue(Main.isLegal("B3", "W", "B"));
    }

    @Test
    void isLegalIllegalMismatch() {
        assertFalse(Main.isLegal("B3", "R9", ""));
    }

    @Test
    void isLegalSameActionSkip() {
        assertTrue(Main.isLegal("YS", "RS", ""));
    }

    @Test
    void isLegalSameActionReverse() {
        assertTrue(Main.isLegal("BR", "GR", ""));
    }

    @Test
    void isLegalSameActionDrawTwo() {
        assertTrue(Main.isLegal("G+2", "R+2", ""));
    }

    @Test
    void isLegalWildDrawFour() {
        assertTrue(Main.isLegal("W4", "R9", ""));
    }

    @Test
    void chooseBotCardPicksNormalBeforeWild() {
        ArrayList<String> hand = new ArrayList<String>();
        hand.add("B3");
        hand.add("R4");
        hand.add("W");
        Main.upCard = "R9";
        Main.calledColor = "";
        assertEquals(1, Main.chooseBotCard(hand));
    }

    @Test
    void chooseBotColorPicksMajority() {
        ArrayList<String> hand = new ArrayList<String>();
        hand.add("B1");
        hand.add("B2");
        hand.add("R3");
        assertEquals("B", Main.chooseBotColor(hand));
    }
}
