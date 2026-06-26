package com.uno.persistence.repository;

import com.uno.persistence.entity.GameEntity;
import com.uno.persistence.entity.RoundEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class GameRepository {

    public void save(EntityManager em, GameEntity game) {
        em.persist(game);
    }

    public List<RecentGameView> findRecentGames(EntityManager em, int limit) {
        TypedQuery<GameEntity> query = em.createQuery(
                "select g from GameEntity g order by g.startedAt desc", GameEntity.class);
        query.setMaxResults(limit);
        List<GameEntity> games = query.getResultList();
        return games.stream()
                .map(g -> new RecentGameView(
                        g.getId(),
                        g.getStartedAt(),
                        g.getEndedAt(),
                        g.getWinner() == null ? null : g.getWinner().getName(),
                        g.getRounds().size()))
                .toList();
    }

    public List<WinCountView> winCountsByPlayer(EntityManager em) {
        TypedQuery<WinCountView> query = em.createQuery(
                "select new com.uno.persistence.repository.WinCountView(g.winner.name, count(g)) "
                        + "from GameEntity g where g.winner is not null "
                        + "group by g.winner.name order by count(g) desc",
                WinCountView.class);
        return query.getResultList();
    }

    public List<HighScoreView> highestScores(EntityManager em, int limit) {
        TypedQuery<HighScoreView> query = em.createQuery(
                "select new com.uno.persistence.repository.HighScoreView(s.player.name, s.points, s.round.endedAt) "
                        + "from ScoreEntity s order by s.points desc",
                HighScoreView.class);
        query.setMaxResults(limit);
        return query.getResultList();
    }

    public List<RoundEntity> roundsForGame(EntityManager em, Long gameId) {
        TypedQuery<RoundEntity> query = em.createQuery(
                "select r from RoundEntity r where r.game.id = :gameId order by r.roundNumber",
                RoundEntity.class);
        query.setParameter("gameId", gameId);
        return query.getResultList();
    }
}
