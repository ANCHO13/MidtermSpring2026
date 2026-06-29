import java.util.ArrayList;

public class Player {

    private final String name;
    private final boolean human;
    private final ArrayList<String> hand = new ArrayList<String>();
    private int score = 0;
    private boolean unoCalled = false;

    public Player(String name, boolean human) {
        this.name = name;
        this.human = human;
    }

    public String getName() {
        return name;
    }

    public boolean isHuman() {
        return human;
    }

    public ArrayList<String> getHand() {
        return hand;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        score += points;
    }

    public boolean hasCalledUno() {
        return unoCalled;
    }

    public void setUnoCalled(boolean unoCalled) {
        this.unoCalled = unoCalled;
    }
}
