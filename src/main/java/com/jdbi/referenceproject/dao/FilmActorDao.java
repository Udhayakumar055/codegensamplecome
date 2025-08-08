package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.FilmActor;

import java.util.List;

public interface FilmActorDao {
    @SqlUpdate("INSERT INTO film_actor (actor_id, film_id) VALUES (:actorId, :filmId)")
    void insert(@Bind("actorId") int actorId, @Bind("filmId") int filmId);

    @SqlQuery("SELECT * FROM film_actor WHERE actor_id = :actorId AND film_id = :filmId")
    FilmActor findByActorAndFilm(@Bind("actorId") int actorId, @Bind("filmId") int filmId);

    @SqlQuery("SELECT * FROM film_actor WHERE actor_id = :actorId")
    List<FilmActor> findByActorId(@Bind("actorId") int actorId);

    @SqlQuery("SELECT * FROM film_actor WHERE film_id = :filmId")
    List<FilmActor> findByFilmId(@Bind("filmId") int filmId);

    @SqlUpdate("DELETE FROM film_actor WHERE actor_id = :actorId AND film_id = :filmId")
    void delete(@Bind("actorId") int actorId, @Bind("filmId") int filmId);
}



