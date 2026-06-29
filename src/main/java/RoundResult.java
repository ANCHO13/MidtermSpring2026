/**
 * Outcome of a single round: which player index won (-1 if the round hit the
 * safety limit with no winner) and how many points they scored.
 */
public class RoundResult {

    private final int winnerIndex;
    private final int points;

    public RoundResult(int winnerIndex, int points) {
        this.winnerIndex = winnerIndex;
        this.points = points;
    }

    public int getWinnerIndex() {
        return winnerIndex;
    }

    public int getPoints() {
        return points;
    }
}
