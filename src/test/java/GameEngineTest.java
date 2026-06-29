import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterization tests for actual game-flow behavior (turn resolution and card
 * effects), not just isolated rule helpers. Each test builds a GameState by hand
 * (explicit hands, deck, up card) and drives GameEngine directly -- no console
 * input is read except where a quirk specifically depends on it.
 */
public class GameEngineTest {

    private static final Logger SILENT_LOGGER = Logger.getLogger("GameEngineTest");

    static {
        SILENT_LOGGER.setLevel(Level.OFF);
    }

    private GameEngine engineFor(GameState state) {
        return engineFor(state, "");
    }

    private GameEngine engineFor(GameState state, String input) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        return new GameEngine(state, new Random(1), true, SILENT_LOGGER, scanner);
    }

    // --- applyCardEffect: card-effect behavior in isolation ---

    @Test
    void skipMovesTurnPastTheNextPlayer() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.setCurrentPlayerIndex(0);
        GameEngine engine = engineFor(state);

        engine.applyCardEffect("RS");

        assertEquals(2, state.getCurrentPlayerIndex());
    }

    @Test
    void reverseWithThreeOrMorePlayersOnlyFlipsDirection() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.setCurrentPlayerIndex(0);
        GameEngine engine = engineFor(state);

        engine.applyCardEffect("RR");

        assertEquals(-1, state.getDirection());
        assertEquals(2, state.getCurrentPlayerIndex());
    }

    @Test
    void reverseWithTwoPlayersActsLikeSkip() {
        // Documented quirk (docs/rules.html): with exactly 2 players, reversing
        // direction and then advancing one step lands back on the same player,
        // so the other player effectively loses their turn just like a skip.
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false));
        GameState state = new GameState(players, new Random(1));
        state.setCurrentPlayerIndex(0);
        GameEngine engine = engineFor(state);

        engine.applyCardEffect("RR");

        assertEquals(-1, state.getDirection());
        assertEquals(0, state.getCurrentPlayerIndex());
    }

    @Test
    void drawTwoForcesNextPlayerToDrawTwoCardsAndLoseTheirTurn() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.getDeck().addAll(Arrays.asList("Y1", "Y2"));
        state.setCurrentPlayerIndex(0);
        GameEngine engine = engineFor(state);

        engine.applyCardEffect("R+2");

        assertEquals(Arrays.asList("Y1", "Y2"), players.get(1).getHand());
        assertEquals(2, state.getCurrentPlayerIndex());
    }

    @Test
    void wildDrawFourForcesNextPlayerToDrawFourCardsAndLoseTheirTurn() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.getDeck().addAll(Arrays.asList("Y1", "Y2", "Y3", "Y4"));
        state.setCurrentPlayerIndex(0);
        GameEngine engine = engineFor(state);

        engine.applyCardEffect("W4");

        assertEquals(4, players.get(1).getHand().size());
        assertEquals(2, state.getCurrentPlayerIndex());
    }

    // --- single-turn quirks, characterizing this implementation exactly ---

    @Test
    void typingAnIndexForAnIllegalCardCausesAPenaltyAndTurnLoss() {
        // docs/rules.html: "If you type an index for an illegal card, the game
        // treats it as a bad move: you draw a penalty card and lose your turn."
        List<Player> players = Arrays.asList(new Player("You", true), new Player("Bot1", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("B2"));
        players.get(0).setUnoCalled(true); // not testing the UNO call here
        state.getDeck().addAll(Arrays.asList("G7"));
        GameEngine engine = engineFor(state, "0\n");

        engine.playOneTurn();

        assertEquals(Arrays.asList("B2", "G7"), players.get(0).getHand());
        assertEquals("R5", state.getUpCard());
        assertEquals(1, state.getCurrentPlayerIndex());
    }

    @Test
    void humanCanDrawEvenWhileHoldingALegalCard() {
        // docs/rules.html: "You may type draw on any human turn, even if you have
        // a card you could legally play. The game does not enforce a must-play rule."
        ArrayList<String> hand = new ArrayList<String>(Arrays.asList("R9"));

        int chosen = ConsoleUI.askHuman(new Scanner(new ByteArrayInputStream("draw\n".getBytes())), hand, "R5", "");

        assertEquals(-1, chosen);
    }

    @Test
    void botAutomaticallyPlaysADrawnCardWhenItIsLegal() {
        // docs/rules.html: "Bot players always play a drawn card automatically when it is legal."
        List<Player> players = Arrays.asList(new Player("Bot1", false), new Player("Bot2", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        // No legal card in hand, forcing a draw.
        players.get(0).getHand().addAll(Arrays.asList("B2", "G7"));
        state.getDeck().addAll(Arrays.asList("R9"));
        GameEngine engine = engineFor(state);

        engine.playOneTurn();

        assertEquals("R9", state.getUpCard());
        assertEquals(2, players.get(0).getHand().size());
    }

    @Test
    void drawnUnplayableCardIsKeptAndTurnPasses() {
        List<Player> players = Arrays.asList(new Player("Bot1", false), new Player("Bot2", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("B2"));
        players.get(0).setUnoCalled(true); // not testing the UNO call here
        state.getDeck().addAll(Arrays.asList("G7"));
        GameEngine engine = engineFor(state);

        engine.playOneTurn();

        assertEquals(Arrays.asList("B2", "G7"), players.get(0).getHand());
        assertEquals("R5", state.getUpCard());
        assertEquals(1, state.getCurrentPlayerIndex());
    }

    @Test
    void winningPlayerScoresExactlyTheSumOfOpponentsRemainingHandPoints() {
        // docs/rules.html worked example: R5 + B9 + GS + W = 5 + 9 + 20 + 50 = 84.
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("R9"));
        players.get(0).setUnoCalled(true); // not testing the UNO call here
        players.get(1).getHand().addAll(Arrays.asList("R5", "B9", "GS", "W"));
        GameEngine engine = engineFor(state);

        RoundResult result = engine.playOneTurn();

        assertEquals(0, result.getWinnerIndex());
        assertEquals(84, result.getPoints());
        assertEquals(84, players.get(0).getScore());
    }

    @Test
    void fullRoundEndsWithWinnerScoringExactlyTheOpponentsRemainingPoints() {
        List<Player> players = Arrays.asList(new Player("Bot1", false), new Player("Bot2", false), new Player("Bot3", false));
        Random random = new Random(42);
        GameState state = new GameState(players, random);
        GameEngine engine = new GameEngine(state, random, true, SILENT_LOGGER, new Scanner(new ByteArrayInputStream("".getBytes())));

        RoundResult result = engine.playRound();

        assertTrue(result.getWinnerIndex() >= 0);
        int expectedPoints = 0;
        for (int i = 0; i < players.size(); i++) {
            if (i != result.getWinnerIndex()) {
                for (String card : players.get(i).getHand()) {
                    expectedPoints += CardRules.points(card);
                }
            }
        }
        assertEquals(expectedPoints, result.getPoints());
        assertEquals(expectedPoints, players.get(result.getWinnerIndex()).getScore());
        assertTrue(players.get(result.getWinnerIndex()).getHand().isEmpty());
    }

    // --- integration-level checks: a real playOneTurn(), not just applyCardEffect() in isolation ---

    @Test
    void playingASkipCardSkipsTheNextPlayerInAFullTurn() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("RS", "B3"));
        GameEngine engine = engineFor(state);

        engine.playOneTurn();

        assertEquals("RS", state.getUpCard());
        assertEquals(2, state.getCurrentPlayerIndex());
    }

    @Test
    void playingAWildAndChoosingAColorAffectsSubsequentLegality() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("W", "B3"));
        GameEngine engine = engineFor(state);

        engine.playOneTurn();

        assertEquals("B", state.getCalledColor());
        // upCard is now "W" itself (colorless), but the called color makes any
        // blue card legal -- exactly the rule this is meant to characterize.
        assertTrue(state.canPlay("B7"));
    }

    @Test
    void playingADrawTwoFromHandForcesNextPlayerToDrawTwoAndLoseTurn() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("R+2", "B3"));
        state.getDeck().addAll(Arrays.asList("Y1", "Y2"));
        GameEngine engine = engineFor(state);

        engine.playOneTurn();

        assertEquals("R+2", state.getUpCard());
        assertEquals(2, players.get(1).getHand().size());
        assertEquals(2, state.getCurrentPlayerIndex());
    }

    @Test
    void playingAWildDrawFourFromHandChoosesColorAndForcesNextPlayerToDrawFour() {
        List<Player> players = Arrays.asList(new Player("A", false), new Player("B", false), new Player("C", false));
        GameState state = new GameState(players, new Random(1));
        state.setUpCard("R5");
        state.setCalledColor("");
        state.setCurrentPlayerIndex(0);
        players.get(0).getHand().addAll(Arrays.asList("W4", "B3"));
        state.getDeck().addAll(Arrays.asList("Y1", "Y2", "Y3", "Y4"));
        GameEngine engine = engineFor(state);

        engine.playOneTurn();

        assertEquals("W4", state.getUpCard());
        assertEquals("B", state.getCalledColor());
        assertEquals(4, players.get(1).getHand().size());
        assertEquals(2, state.getCurrentPlayerIndex());
    }
}
