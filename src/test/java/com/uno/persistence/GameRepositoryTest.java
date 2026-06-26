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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameRepositoryTest {

    private EntityManagerFactory entityManagerFactory;
    private final PlayerRepository playerRepository = new PlayerRepository();
    private final GameRepository gameRepository = new GameRepository();

    @BeforeEach
    void setUp() {
        entityManagerFactory = EntityManagerFactoryProvider.createTestFactory();
    }

    @AfterEach
    void tearDown() {
        entityManagerFactory.close();
    }

    private void inTransaction(java.util.function.Consumer<EntityManager> work) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            work.accept(em);
            tx.commit();
        } finally {
            em.close();
        }
    }

    private void seedGame(String winnerName, List<String> playerNames, int[] roundPoints, int winnerIndex) {
        inTransaction(em -> {
            List<PlayerEntity> players = playerNames.stream()
                    .map(name -> playerRepository.findOrCreate(em, name))
                    .toList();
            GameEntity game = new GameEntity(Instant.now(), Instant.now(), players.get(winnerIndex));
            RoundEntity round = new RoundEntity(1, players.get(winnerIndex), Instant.now());
            game.addRound(round);
            for (int i = 0; i < players.size(); i++) {
                round.addScore(new ScoreEntity(players.get(i), roundPoints[i]));
            }
            gameRepository.save(em, game);
        });
    }

    @Test
    void findOrCreateReturnsSameRowForRepeatedName() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            PlayerEntity first = playerRepository.findOrCreate(em, "Bot1");
            PlayerEntity second = playerRepository.findOrCreate(em, "Bot1");
            assertEquals(first.getId(), second.getId());
        } finally {
            em.close();
        }
    }

    @Test
    void savedGamePersistsRoundsAndScores() {
        seedGame("Bot1", List.of("Bot1", "Bot2"), new int[] {42, 0}, 0);

        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            List<GameEntity> games = em.createQuery("select g from GameEntity g", GameEntity.class).getResultList();
            assertEquals(1, games.size());
            GameEntity game = games.get(0);
            assertEquals("Bot1", game.getWinner().getName());
            assertEquals(1, game.getRounds().size());
            assertEquals(2, game.getRounds().get(0).getScores().size());
        } finally {
            em.close();
        }
    }

    @Test
    void findRecentGamesOrdersByStartTimeDescending() {
        seedGame("Bot1", List.of("Bot1", "Bot2"), new int[] {10, 0}, 0);
        seedGame("Bot2", List.of("Bot1", "Bot2"), new int[] {0, 20}, 1);

        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            List<RecentGameView> recent = gameRepository.findRecentGames(em, 10);
            assertEquals(2, recent.size());
            assertEquals("Bot2", recent.get(0).winnerName());
        } finally {
            em.close();
        }
    }

    @Test
    void winCountsByPlayerCountsGameWins() {
        seedGame("Bot1", List.of("Bot1", "Bot2"), new int[] {10, 0}, 0);
        seedGame("Bot1", List.of("Bot1", "Bot2"), new int[] {15, 0}, 0);
        seedGame("Bot2", List.of("Bot1", "Bot2"), new int[] {0, 5}, 1);

        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            List<WinCountView> counts = gameRepository.winCountsByPlayer(em);
            assertEquals(2, counts.size());
            assertEquals("Bot1", counts.get(0).playerName());
            assertEquals(2, counts.get(0).wins());
        } finally {
            em.close();
        }
    }

    @Test
    void highestScoresOrdersByPointsDescending() {
        seedGame("Bot1", List.of("Bot1", "Bot2"), new int[] {10, 0}, 0);
        seedGame("Bot2", List.of("Bot1", "Bot2"), new int[] {0, 90}, 1);

        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            List<HighScoreView> scores = gameRepository.highestScores(em, 10);
            assertTrue(scores.get(0).points() >= scores.get(scores.size() - 1).points());
            assertEquals(90, scores.get(0).points());
            assertEquals("Bot2", scores.get(0).playerName());
        } finally {
            em.close();
        }
    }

    @Test
    void recordGameSessionPersistsFullSessionGraph() {
        UnoPersistenceService service = new UnoPersistenceService(entityManagerFactory);
        List<String> players = List.of("Bot1", "Bot2", "Bot3");
        int[] totalScores = {30, 87, 0};

        service.recordGameSession(
                players,
                totalScores,
                List.of(0, 1),
                List.of(30, 87),
                Instant.now(),
                Instant.now());

        List<RecentGameView> recent = service.findRecentGames(10);
        assertEquals(1, recent.size());
        assertEquals("Bot2", recent.get(0).winnerName());
        assertEquals(2, recent.get(0).roundCount());

        List<WinCountView> wins = service.winCountsByPlayer();
        assertEquals(1, wins.size());
        assertEquals("Bot2", wins.get(0).playerName());

        List<HighScoreView> highScores = service.highestScores(10);
        assertEquals(87, highScores.get(0).points());
    }
}
