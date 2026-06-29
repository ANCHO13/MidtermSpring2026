import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CardRulesTest {

    @Test
    void colorParsesFirstCharacter() {
        assertEquals("R", CardRules.color("R5"));
    }

    @Test
    void rankDetectsDrawTwo() {
        assertEquals("DRAW_TWO", CardRules.rank("G+2"));
    }

    @Test
    void pointsWildDrawFour() {
        assertEquals(50, CardRules.points("W4"));
    }

    @Test
    void pointsNumberCard() {
        assertEquals(5, CardRules.points("R5"));
    }

    @Test
    void pointsSkipCard() {
        assertEquals(20, CardRules.points("YS"));
    }

    @Test
    void pointsDrawTwoCard() {
        assertEquals(20, CardRules.points("G+2"));
    }

    @Test
    void isLegalSameColor() {
        assertTrue(CardRules.isLegal("R2", "R9", ""));
    }

    @Test
    void isLegalSameNumber() {
        assertTrue(CardRules.isLegal("G9", "R9", ""));
    }

    @Test
    void isLegalCalledColor() {
        assertTrue(CardRules.isLegal("B3", "W", "B"));
    }

    @Test
    void isLegalIllegalMismatch() {
        assertFalse(CardRules.isLegal("B3", "R9", ""));
    }

    @Test
    void isLegalSameActionSkip() {
        assertTrue(CardRules.isLegal("YS", "RS", ""));
    }

    @Test
    void isLegalSameActionReverse() {
        assertTrue(CardRules.isLegal("BR", "GR", ""));
    }

    @Test
    void isLegalSameActionDrawTwo() {
        assertTrue(CardRules.isLegal("G+2", "R+2", ""));
    }

    @Test
    void isLegalWild() {
        assertTrue(CardRules.isLegal("W", "R9", ""));
    }

    @Test
    void isLegalWildDrawFour() {
        assertTrue(CardRules.isLegal("W4", "R9", ""));
    }
}
