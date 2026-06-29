import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Logger;

/**
 * Owns deck setup, dealing, and the turn loop for a single round. Holding state in
 * a GameState object (rather than static fields) is what makes playRound() callable
 * directly from a test with a hand-built deck, no console or randomness required.
 */
public class GameEngine {

    private final GameState state;
    private final Random random;
    private final boolean quiet;
    private final Logger logger;
    private final Scanner scanner;

    public GameEngine(GameState state, Random random, boolean quiet, Logger logger, Scanner scanner) {
        this.state = state;
        this.random = random;
        this.quiet = quiet;
        this.logger = logger;
        this.scanner = scanner;
    }

    public GameState getState() {
        return state;
    }

    public RoundResult playRound() {
        logger.info("Game start");
        setUpDeckAndDeal();

        int guard = 0;
        while (guard < 3000) {
            guard++;
            RoundResult result = playOneTurn();
            if (result != null) {
                return result;
            }
        }
        if (!quiet) {
            ConsoleUI.showGameStoppedAtSafetyLimit();
        }
        return new RoundResult(-1, 0);
    }

    /**
     * Sets up a fresh shuffled deck, deals 7 cards to each player, and flips the
     * first non-wild up card.
     */
    private void setUpDeckAndDeal() {
        List<Player> players = state.getPlayers();
        ArrayList<String> deck = state.getDeck();
        deck.clear();
        String[] colors = {"R", "Y", "G", "B"};
        for (int c = 0; c < colors.length; c++) {
            deck.add(colors[c] + "0");
            for (int n = 1; n <= 9; n++) {
                deck.add(colors[c] + n);
                deck.add(colors[c] + n);
            }
            deck.add(colors[c] + "S");
            deck.add(colors[c] + "S");
            deck.add(colors[c] + "R");
            deck.add(colors[c] + "R");
            deck.add(colors[c] + "+2");
            deck.add(colors[c] + "+2");
        }
        for (int i = 0; i < 4; i++) {
            deck.add("W");
            deck.add("W4");
        }
        Collections.shuffle(deck, random);
        state.getDiscard().clear();
        for (Player player : players) {
            player.getHand().clear();
        }
        for (Player player : players) {
            for (int j = 0; j < 7; j++) {
                player.getHand().add(state.draw());
            }
        }
        state.setUpCard(state.draw());
        while (state.getUpCard().startsWith("W")) {
            state.getDiscard().add(state.getUpCard());
            state.setUpCard(state.draw());
        }
        state.setCalledColor("");
        state.setCurrentPlayerIndex(random.nextInt(players.size()));
    }

    /**
     * Plays the current player's turn. Returns a RoundResult if the round ended
     * (someone emptied their hand), or null to continue the loop. Package-visible
     * (not private) so single-turn quirks -- illegal-card penalty, a human drawing
     * despite holding a legal play, a bot auto-playing a legal drawn card -- can be
     * tested directly against a hand-built GameState, without running a full round.
     */
    RoundResult playOneTurn() {
        Player player = state.currentPlayer();
        String name = player.getName();
        ArrayList<String> hand = player.getHand();
        logger.info(name + "'s turn");

        if (!quiet) {
            ConsoleUI.showTurn(state.getUpCard(), state.getCalledColor(), name, hand);
        }

        int chosen;
        if (player.isHuman()) {
            chosen = ConsoleUI.askHuman(scanner, hand, state.getUpCard(), state.getCalledColor());
        } else {
            chosen = BotStrategy.chooseCard(hand, state.getUpCard(), state.getCalledColor());
        }

        if (chosen == -1) {
            String drawn = state.draw();
            hand.add(drawn);
            if (!quiet) {
                ConsoleUI.showDraw(name, drawn);
            }
            logger.info(name + " drew " + drawn);
            if (state.canPlay(drawn)) {
                if (!player.isHuman()) {
                    chosen = hand.size() - 1;
                } else if (ConsoleUI.promptPlayDrawnCard(scanner, drawn)) {
                    chosen = hand.size() - 1;
                }
            }
        }

        if (chosen < 0) {
            state.advanceTurn();
            return null;
        }

        if (chosen >= hand.size()) {
            if (!quiet) {
                ConsoleUI.showInvalidIndex(name);
            }
            logger.warning(name + " selected an invalid index");
            hand.add(state.draw());
            state.advanceTurn();
            return null;
        }

        String card = hand.get(chosen);
        if (!state.canPlay(card)) {
            if (!quiet) {
                ConsoleUI.showIllegalCard(name, card);
            }
            logger.warning(name + " tried illegal card " + card);
            hand.add(state.draw());
            state.advanceTurn();
            return null;
        }

        hand.remove(chosen);
        state.getDiscard().add(state.getUpCard());
        state.setUpCard(card);
        state.setCalledColor("");
        if (!quiet) {
            ConsoleUI.showPlay(name, card);
        }
        logger.info(name + " played " + card);

        if (card.equals("W") || card.equals("W4")) {
            String calledColor = player.isHuman() ? ConsoleUI.askColor(scanner) : BotStrategy.chooseColor(hand);
            state.setCalledColor(calledColor);
            if (!quiet) {
                ConsoleUI.showColorCalled(name, calledColor);
            }
        }

        if (hand.size() == 1 && !quiet) {
            ConsoleUI.showUno(name);
        }

        if (hand.size() == 0) {
            int points = scoreOpponentsHands(state.getCurrentPlayerIndex());
            player.addScore(points);
            if (!quiet) {
                ConsoleUI.showWin(name, points);
            }
            logger.info(name + " wins and scores " + points);
            return new RoundResult(state.getCurrentPlayerIndex(), points);
        }

        applyCardEffect(card);
        return null;
    }

    private int scoreOpponentsHands(int winnerIndex) {
        List<Player> players = state.getPlayers();
        int points = 0;
        for (int i = 0; i < players.size(); i++) {
            if (i != winnerIndex) {
                for (String card : players.get(i).getHand()) {
                    points += CardRules.points(card);
                }
            }
        }
        return points;
    }

    /**
     * Applies the effect of the just-played action card. Package-visible (not
     * private) so skip/reverse/draw-two/wild-draw-four behavior can be tested
     * directly against a prepared GameState, without running a full round.
     */
    void applyCardEffect(String card) {
        String rank = CardRules.rank(card);
        List<Player> players = state.getPlayers();
        if (rank.equals("SKIP")) {
            state.advanceTurn();
            state.advanceTurn();
        } else if (rank.equals("REVERSE")) {
            state.reverseDirection();
            if (players.size() == 2) {
                state.advanceTurn();
                state.advanceTurn();
            } else {
                state.advanceTurn();
            }
        } else if (rank.equals("DRAW_TWO")) {
            state.advanceTurn();
            Player target = state.currentPlayer();
            target.getHand().add(state.draw());
            target.getHand().add(state.draw());
            if (!quiet) {
                ConsoleUI.showDrawsTwo(target.getName());
            }
            state.advanceTurn();
        } else if (rank.equals("WILD_DRAW_FOUR")) {
            state.advanceTurn();
            Player target = state.currentPlayer();
            for (int i = 0; i < 4; i++) {
                target.getHand().add(state.draw());
            }
            if (!quiet) {
                ConsoleUI.showDrawsFour(target.getName());
            }
            state.advanceTurn();
        } else {
            state.advanceTurn();
        }
    }
}
