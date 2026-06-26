package com.uno.persistence.repository;

import com.uno.persistence.entity.PlayerEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

public class PlayerRepository {

    public PlayerEntity findOrCreate(EntityManager em, String name) {
        TypedQuery<PlayerEntity> query = em.createQuery(
                "select p from PlayerEntity p where p.name = :name", PlayerEntity.class);
        query.setParameter("name", name);
        try {
            return query.getSingleResult();
        } catch (NoResultException e) {
            PlayerEntity player = new PlayerEntity(name);
            em.persist(player);
            return player;
        }
    }
}
