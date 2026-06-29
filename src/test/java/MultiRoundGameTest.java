import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Characterizes the multi-round-to-target-score game mode (Main.playToTarget),
 * directly -- no argument parsing or console input involved.
 */
public class MultiRoundGameTest {

    private static final Logger SILENT_LOGGER = Logger.getLogger("MultiRoundGameTest");

    static {
        SILENT_LOGGER.setLevel(Level.OFF);
    }

    @Test
    void stopsOnTheRoundThatCrossesTheTargetNotEarlier() {
        List<Player> players = Arrays.asList(new Player("Bot1", false), new Player("Bot2", false), new Player("Bot3", false));
        Random random = new Random(7);
        GameState state = new GameState(players, random);
        GameEngine engine = new GameEngine(state, random, true, SILENT_LOGGER, new Scanner(new ByteArrayInputStream("".getBytes())));
        int target = 50;

        List<RoundResult> results = Main.playToTarget(engine, players, target, 50, true);

        int[] cumulativeScores = new int[players.size()];
        for (int i = 0; i < results.size(); i++) {
            RoundResult result = results.get(i);
            if (result.getWinnerIndex() >= 0) {
                cumulativeScores[result.getWinnerIndex()] += result.getPoints();
            }
            boolean someoneReachedTarget = false;
            for (int score : cumulativeScores) {
                if (score >= target) {
                    someoneReachedTarget = true;
                }
            }
            boolean isLastRound = (i == results.size() - 1);
            assertEquals(isLastRound, someoneReachedTarget,
                    "target should be reached exactly on the last round played, round " + (i + 1));
        }
    }

    @Test
    void respectsTheSafetyCapEvenIfTargetIsNeverReached() {
        List<Player> players = Arrays.asList(new Player("Bot1", false), new Player("Bot2", false));
        Random random = new Random(3);
        GameState state = new GameState(players, random);
        GameEngine engine = new GameEngine(state, random, true, SILENT_LOGGER, new Scanner(new ByteArrayInputStream("".getBytes())));

        // An unreachably high target forces the safety cap to kick in.
        List<RoundResult> results = Main.playToTarget(engine, players, 1_000_000, 5, true);

        assertEquals(5, results.size());
    }

    @Test
    void everyRoundPlayedIsReflectedInCumulativeScores() {
        List<Player> players = Arrays.asList(new Player("Bot1", false), new Player("Bot2", false), new Player("Bot3", false));
        Random random = new Random(11);
        GameState state = new GameState(players, random);
        GameEngine engine = new GameEngine(state, random, true, SILENT_LOGGER, new Scanner(new ByteArrayInputStream("".getBytes())));

        List<RoundResult> results = Main.playToTarget(engine, players, 100, 50, true);

        int[] expectedScores = new int[players.size()];
        for (RoundResult result : results) {
            if (result.getWinnerIndex() >= 0) {
                expectedScores[result.getWinnerIndex()] += result.getPoints();
            }
        }
        for (int i = 0; i < players.size(); i++) {
            assertEquals(expectedScores[i], players.get(i).getScore());
        }
    }
}
