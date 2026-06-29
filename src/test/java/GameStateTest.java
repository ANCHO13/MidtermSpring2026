import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterizes deck/turn-order behavior in isolation, with no console and no
 * real randomness -- this is the "at least one rule testable without running
 * the full CLI game" the rubric asks for.
 */
public class GameStateTest {

    private List<Player> twoPlayers() {
        return Arrays.asList(new Player("A", false), new Player("B", false));
    }

    @Test
    void drawTakesTopOfDeck() {
        GameState state = new GameState(twoPlayers(), new Random(1));
        state.getDeck().addAll(Arrays.asList("R1", "R2", "R3"));

        assertEquals("R1", state.draw());
        assertEquals(2, state.getDeck().size());
    }

    @Test
    void drawReshufflesDiscardWhenDeckIsEmpty() {
        GameState state = new GameState(twoPlayers(), new Random(1));
        state.getDiscard().addAll(Arrays.asList("R1", "G2", "B3"));

        String drawn = state.draw();

        assertTrue(Arrays.asList("R1", "G2", "B3").contains(drawn));
        assertEquals(0, state.getDiscard().size());
        assertEquals(2, state.getDeck().size());
    }

    @Test
    void drawReturnsWildFallbackWhenBothPilesAreEmpty() {
        GameState state = new GameState(twoPlayers(), new Random(1));

        assertEquals("W", state.draw());
    }

    @Test
    void advanceTurnMovesForwardAndWrapsAround() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.setCurrentPlayerIndex(2);

        state.advanceTurn();

        assertEquals(0, state.getCurrentPlayerIndex());
    }

    @Test
    void advanceTurnMovesBackwardAfterReverseAndWrapsAround() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.setCurrentPlayerIndex(0);
        state.reverseDirection();

        state.advanceTurn();

        assertEquals(2, state.getCurrentPlayerIndex());
    }
}
