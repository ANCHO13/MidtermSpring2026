import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameState {

    private final List<Player> players;
    private final Random random;

    private ArrayList<String> deck = new ArrayList<String>();
    private ArrayList<String> discard = new ArrayList<String>();
    private String upCard = "";
    private String calledColor = "";
    private int direction = 1;
    private int currentPlayerIndex = 0;

    public GameState(List<Player> players, Random random) {
        this.players = players;
        this.random = random;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Player currentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int index) {
        this.currentPlayerIndex = index;
    }

    public ArrayList<String> getDeck() {
        return deck;
    }

    public ArrayList<String> getDiscard() {
        return discard;
    }

    public String getUpCard() {
        return upCard;
    }

    public void setUpCard(String upCard) {
        this.upCard = upCard;
    }

    public String getCalledColor() {
        return calledColor;
    }

    public void setCalledColor(String calledColor) {
        this.calledColor = calledColor;
    }

    public int getDirection() {
        return direction;
    }

    public void reverseDirection() {
        direction = direction * -1;
    }

    /**
     * Draws the top card of the deck, reshuffling the discard pile back in when the
     * deck runs out. Returns "W" as a last-resort fallback if both piles are empty.
     */
    public String draw() {
        if (deck.size() == 0) {
            deck.addAll(discard);
            discard.clear();
            Collections.shuffle(deck, random);
        }
        if (deck.size() == 0) {
            return "W";
        }
        return deck.remove(0);
    }

    public void advanceTurn() {
        currentPlayerIndex += direction;
        if (currentPlayerIndex >= players.size()) {
            currentPlayerIndex = 0;
        }
        if (currentPlayerIndex < 0) {
            currentPlayerIndex = players.size() - 1;
        }
    }

    public boolean canPlay(String card) {
        return CardRules.isLegal(card, upCard, calledColor);
    }
}
