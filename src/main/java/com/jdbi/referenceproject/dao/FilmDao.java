package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Film;

import java.util.List;

public interface FilmDao {
    @SqlUpdate("INSERT INTO film (title, description, release_year, language_id, original_language_id, " +
               "rental_duration, rental_rate, length, replacement_cost, rating, special_features) " +
               "VALUES (:title, :description, :releaseYear, :languageId, :originalLanguageId, " +
               ":rentalDuration, :rentalRate, :length, :replacementCost, :rating, :specialFeatures)")
    @GetGeneratedKeys
    int insert(@BindBean Film film);

    @SqlQuery("SELECT * FROM film WHERE film_id = :id")
    Film findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM film")
    List<Film> findAll();

    @SqlQuery("SELECT * FROM film WHERE language_id = :languageId")
    List<Film> findByLanguageId(@Bind("languageId") int languageId);

    @SqlUpdate("UPDATE film SET title = :title, description = :description, release_year = :releaseYear, " +
               "language_id = :languageId, original_language_id = :originalLanguageId, " +
               "rental_duration = :rentalDuration, rental_rate = :rentalRate, length = :length, " +
               "replacement_cost = :replacementCost, rating = :rating, special_features = :specialFeatures " +
               "WHERE film_id = :filmId")
    void update(@BindBean Film film);

    @SqlUpdate("DELETE FROM film WHERE film_id = :id")
    void deleteById(@Bind("id") int id);
}