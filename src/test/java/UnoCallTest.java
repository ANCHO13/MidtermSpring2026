import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterizes the UNO call/missed-call-penalty timing rule documented in
 * docs/rules-supported.md: a player who ends a turn with exactly one card is
 * asked (or, for bots, automatically) to call UNO right then; if they don't call,
 * the penalty (draw two) lands at the start of their next turn, as long as they
 * still hold exactly one card at that point.
 */
public class UnoCallTest {

    private static final Logger SILENT_LOGGER = Logger.getLogger("UnoCallTest");

    static {
        SILENT_LOGGER.setLevel(Level.OFF);
    }

    private GameEngine engineFor(GameState state, String input) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        return new GameEngine(state, new Random(1), true, SILENT_LOGGER, scanner);
    }

    @Test
    void botAutomaticallyCallsUnoWhenReachingOneCard() {
        List<Player> players = Arrays.asList(new Player("Bot1", false), new Player("Bot2", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("R1", "R2"));
        GameEngine engine = engineFor(state, "");

        engine.playOneTurn();

        assertTrue(players.get(0).hasCalledUno());
    }

    @Test
    void humanWhoTypesUnoSuccessfullyCallsIt() {
        List<Player> players = Arrays.asList(new Player("You", true), new Player("Bot1", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("R1", "R2"));
        // Choose index 0 (R1) to play, then respond "uno" to the call prompt.
        GameEngine engine = engineFor(state, "0\nuno\n");

        engine.playOneTurn();

        assertTrue(players.get(0).hasCalledUno());
    }

    @Test
    void humanWhoDoesNotTypeUnoFailsToCallIt() {
        List<Player> players = Arrays.asList(new Player("You", true), new Player("Bot1", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("R1", "R2"));
        GameEngine engine = engineFor(state, "0\nno\n");

        engine.playOneTurn();

        assertFalse(players.get(0).hasCalledUno());
    }

    @Test
    void missedCallIsPenalizedAtTheStartOfTheNextTurn() {
        List<Player> players = Arrays.asList(new Player("You", true), new Player("Bot1", false));
        GameState state = new GameState(players, new Random(1));
        players.get(0).getHand().addAll(Arrays.asList("R1"));
        players.get(0).setUnoCalled(false); // reached 1 card earlier and never called
        state.getDeck().addAll(Arrays.asList("G7", "B8"));
        GameEngine engine = engineFor(state, "");

        engine.checkMissedUnoCall(players.get(0));

        assertEquals(Arrays.asList("R1", "G7", "B8"), players.get(0).getHand());
    }

    @Test
    void noPenaltyWhenPlayerDidCallUno() {
        List<Player> players = Arrays.asList(new Player("You", true), new Player("Bot1", false));
        GameState state = new GameState(players, new Random(1));
        players.get(0).getHand().addAll(Arrays.asList("R1"));
        players.get(0).setUnoCalled(true);
        state.getDeck().addAll(Arrays.asList("G7", "B8"));
        GameEngine engine = engineFor(state, "");

        engine.checkMissedUnoCall(players.get(0));

        assertEquals(Arrays.asList("R1"), players.get(0).getHand());
    }

    @Test
    void noPenaltyWhenPlayerHoldsMoreThanOneCard() {
        List<Player> players = Arrays.asList(new Player("You", true), new Player("Bot1", false));
        GameState state = new GameState(players, new Random(1));
        players.get(0).getHand().addAll(Arrays.asList("R1", "R2"));
        players.get(0).setUnoCalled(false);
        state.getDeck().addAll(Arrays.asList("G7", "B8"));
        GameEngine engine = engineFor(state, "");

        engine.checkMissedUnoCall(players.get(0));

        assertEquals(Arrays.asList("R1", "R2"), players.get(0).getHand());
    }
}
