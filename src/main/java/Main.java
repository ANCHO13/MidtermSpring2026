import com.uno.persistence.UnoPersistenceService;
import com.uno.persistence.repository.HighScoreView;
import com.uno.persistence.repository.RecentGameView;
import com.uno.persistence.repository.WinCountView;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {
    static final Logger logger = Logger.getLogger("uno");
    static {
        logger.setUseParentHandlers(false);
        try {
            FileHandler handler = new FileHandler("uno.log", true);
            handler.setFormatter(new SimpleFormatter());
            logger.addHandler(handler);
        } catch (Exception e) {
            logger.setLevel(Level.OFF);
        }
    }

    static Scanner scanner = new Scanner(System.in);

    static final int DEFAULT_TARGET_SCORE = 500;
    static final int MAX_ROUNDS_SAFETY_CAP = 1000;

    public static void main(String[] args) {
        int bots = 3;
        int games = 1;
        int target = 0;
        boolean human = false;
        boolean quiet = false;
        long seed = System.currentTimeMillis();

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--bots") && i + 1 < args.length) {
                bots = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--games") && i + 1 < args.length) {
                games = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--target")) {
                target = (i + 1 < args.length && args[i + 1].matches("\\d+")) ? Integer.parseInt(args[++i]) : DEFAULT_TARGET_SCORE;
            } else if (args[i].equals("--human")) {
                human = true;
            } else if (args[i].equals("--quiet")) {
                quiet = true;
            } else if (args[i].equals("--seed") && i + 1 < args.length) {
                seed = Long.parseLong(args[++i]);
            } else if (args[i].equals("--self-test")) {
                selfTest();
                return;
            } else if (args[i].equals("--report") && i + 1 < args.length) {
                printReport(args[++i]);
                return;
            } else if (args[i].equals("--help")) {
                System.out.println("Usage: scripts/run.sh [--bots N] [--games N] [--target [N]] [--human] [--quiet] [--seed N] [--report recent|wins|highscores]");
                return;
            }
        }

        List<Player> players = setupPlayers(bots, human);
        if (players.size() < 2 || players.size() > 4) {
            ConsoleUI.showInvalidPlayerCount();
            return;
        }

        Random random = new Random(seed);
        GameState state = new GameState(players, random);
        GameEngine engine = new GameEngine(state, random, quiet, logger, scanner);

        Instant sessionStartedAt = Instant.now();
        List<RoundResult> results;
        if (target > 0) {
            results = playToTarget(engine, players, target, MAX_ROUNDS_SAFETY_CAP, quiet);
        } else {
            results = playFixedRounds(engine, games, quiet);
        }

        ArrayList<Integer> roundWinnerIndexes = new ArrayList<Integer>();
        ArrayList<Integer> roundPoints = new ArrayList<Integer>();
        for (RoundResult result : results) {
            roundWinnerIndexes.add(result.getWinnerIndex());
            roundPoints.add(result.getPoints());
        }

        ConsoleUI.showFinalScores(players);

        if (target > 0 && !results.isEmpty()) {
            RoundResult last = results.get(results.size() - 1);
            if (last.getWinnerIndex() >= 0 && players.get(last.getWinnerIndex()).getScore() >= target) {
                ConsoleUI.showTargetReached(players.get(last.getWinnerIndex()).getName(),
                        players.get(last.getWinnerIndex()).getScore(), target);
            }
        }

        persistSession(players, roundWinnerIndexes, roundPoints, sessionStartedAt);
    }

    static List<RoundResult> playFixedRounds(GameEngine engine, int games, boolean quiet) {
        List<RoundResult> results = new ArrayList<RoundResult>();
        for (int g = 1; g <= games; g++) {
            if (!quiet) {
                ConsoleUI.showGameHeader(g);
            }
            results.add(engine.playRound());
        }
        return results;
    }

    /**
     * Plays rounds until some player's cumulative score reaches or exceeds target,
     * or a safety cap of maxRounds is reached (guarding against a misconfigured
     * non-positive target looping forever, mirroring GameEngine's own per-round
     * turn-count safety limit). Package-visible and dependent only on its
     * parameters -- testable directly, without going through argument parsing
     * or console input.
     */
    static List<RoundResult> playToTarget(GameEngine engine, List<Player> players, int target, int maxRounds, boolean quiet) {
        List<RoundResult> results = new ArrayList<RoundResult>();
        for (int round = 1; round <= maxRounds; round++) {
            if (!quiet) {
                ConsoleUI.showGameHeader(round);
            }
            RoundResult result = engine.playRound();
            results.add(result);
            if (result.getWinnerIndex() >= 0 && players.get(result.getWinnerIndex()).getScore() >= target) {
                break;
            }
        }
        return results;
    }

    private static void persistSession(List<Player> players, ArrayList<Integer> roundWinnerIndexes,
            ArrayList<Integer> roundPoints, Instant sessionStartedAt) {
        ArrayList<String> playerNames = new ArrayList<String>();
        int[] scores = new int[players.size()];
        for (int i = 0; i < players.size(); i++) {
            playerNames.add(players.get(i).getName());
            scores[i] = players.get(i).getScore();
        }
        try {
            new UnoPersistenceService().recordGameSession(
                    playerNames, scores, roundWinnerIndexes, roundPoints, sessionStartedAt, Instant.now());
        } catch (RuntimeException e) {
            logger.warning("Failed to persist game session: " + e.getMessage());
        }
    }

    static void printReport(String mode) {
        UnoPersistenceService persistence = new UnoPersistenceService();
        if (mode.equals("recent")) {
            System.out.println("Recent games:");
            for (RecentGameView game : persistence.findRecentGames(10)) {
                System.out.println(game.gameId() + ": started " + game.startedAt()
                        + ", ended " + game.endedAt() + ", rounds " + game.roundCount()
                        + ", winner " + game.winnerName());
            }
        } else if (mode.equals("wins")) {
            System.out.println("Win counts by player:");
            for (WinCountView entry : persistence.winCountsByPlayer()) {
                System.out.println(entry.playerName() + ": " + entry.wins());
            }
        } else if (mode.equals("highscores")) {
            System.out.println("Highest round scores:");
            for (HighScoreView entry : persistence.highestScores(10)) {
                System.out.println(entry.playerName() + ": " + entry.points() + " (" + entry.roundEndedAt() + ")");
            }
        } else {
            System.out.println("Unknown report: " + mode + " (expected recent, wins, or highscores)");
        }
    }

    static List<Player> setupPlayers(int bots, boolean human) {
        List<Player> players = new ArrayList<Player>();
        if (human) {
            players.add(new Player("You", true));
        }
        for (int i = 1; i <= bots; i++) {
            players.add(new Player("Bot" + i, false));
        }
        return players;
    }

    static void selfTest() {
        int passed = 0;
        if (CardRules.color("R5").equals("R")) passed++; else fail("color R5");
        if (CardRules.rank("G+2").equals("DRAW_TWO")) passed++; else fail("rank +2");
        if (CardRules.points("W4") == 50) passed++; else fail("wild points");
        if (CardRules.points("R5") == 5) passed++; else fail("number points");
        if (CardRules.points("YS") == 20) passed++; else fail("skip points");
        if (CardRules.points("G+2") == 20) passed++; else fail("draw two points");
        if (CardRules.isLegal("R2", "R9", "")) passed++; else fail("same color");
        if (CardRules.isLegal("G9", "R9", "")) passed++; else fail("same number");
        if (CardRules.isLegal("B3", "W", "B")) passed++; else fail("called color");
        if (!CardRules.isLegal("B3", "R9", "")) passed++; else fail("illegal mismatch");
        if (CardRules.isLegal("YS", "RS", "")) passed++; else fail("same action skip");
        if (CardRules.isLegal("BR", "GR", "")) passed++; else fail("same action reverse");
        if (CardRules.isLegal("G+2", "R+2", "")) passed++; else fail("same action draw two");
        if (CardRules.isLegal("W4", "R9", "")) passed++; else fail("wild draw four legal");

        ArrayList<String> h = new ArrayList<String>();
        h.add("B3");
        h.add("R4");
        h.add("W");
        if (BotStrategy.chooseCard(h, "R9", "") == 1) passed++; else fail("bot normal before wild");

        ArrayList<String> h2 = new ArrayList<String>();
        h2.add("B1");
        h2.add("B2");
        h2.add("R3");
        if (BotStrategy.chooseColor(h2).equals("B")) passed++; else fail("bot color");

        System.out.println("Passed " + passed + " characterization checks.");
    }

    static void fail(String name) {
        throw new RuntimeException("Failed: " + name);
    }
}
