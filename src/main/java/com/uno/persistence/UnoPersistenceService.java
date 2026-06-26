package com.uno.persistence;

import com.uno.persistence.entity.GameEntity;
import com.uno.persistence.entity.PlayerEntity;
import com.uno.persistence.entity.RoundEntity;
import com.uno.persistence.entity.ScoreEntity;
import com.uno.persistence.repository.GameRepository;
import com.uno.persistence.repository.HighScoreView;
import com.uno.persistence.repository.PlayerRepository;
import com.uno.persistence.repository.RecentGameView;
import com.uno.persistence.repository.WinCountView;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.time.Instant;
import java.util.List;

public class UnoPersistenceService {

    private final EntityManagerFactory entityManagerFactory;
    private final PlayerRepository playerRepository = new PlayerRepository();
    private final GameRepository gameRepository = new GameRepository();

    public UnoPersistenceService() {
        this(EntityManagerFactoryProvider.getRuntimeFactory());
    }

    public UnoPersistenceService(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    public void recordGameSession(List<String> playerNames, int[] totalScores, List<Integer> roundWinnerIndexes,
            List<Integer> roundPoints, Instant startedAt, Instant endedAt) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            List<PlayerEntity> players = playerNames.stream()
                    .map(name -> playerRepository.findOrCreate(em, name))
                    .toList();

            int bestIndex = 0;
            for (int i = 1; i < totalScores.length && i < playerNames.size(); i++) {
                if (totalScores[i] > totalScores[bestIndex]) {
                    bestIndex = i;
                }
            }
            GameEntity game = new GameEntity(startedAt, endedAt, players.get(bestIndex));

            for (int r = 0; r < roundWinnerIndexes.size(); r++) {
                int winnerIndex = roundWinnerIndexes.get(r);
                int points = roundPoints.get(r);
                PlayerEntity roundWinner = winnerIndex >= 0 ? players.get(winnerIndex) : null;
                RoundEntity round = new RoundEntity(r + 1, roundWinner, endedAt);
                game.addRound(round);
                for (int p = 0; p < players.size(); p++) {
                    int awarded = (p == winnerIndex) ? points : 0;
                    round.addScore(new ScoreEntity(players.get(p), awarded));
                }
            }

            gameRepository.save(em, game);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<RecentGameView> findRecentGames(int limit) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return gameRepository.findRecentGames(em, limit);
        } finally {
            em.close();
        }
    }

    public List<WinCountView> winCountsByPlayer() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return gameRepository.winCountsByPlayer(em);
        } finally {
            em.close();
        }
    }

    public List<HighScoreView> highestScores(int limit) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            return gameRepository.highestScores(em, limit);
        } finally {
            em.close();
        }
    }
}
