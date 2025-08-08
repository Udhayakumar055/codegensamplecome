package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.FilmCategory;

import java.util.List;
@RegisterConstructorMapper(FilmCategory.class)
public interface FilmCategoryDao {
    @SqlUpdate("INSERT INTO film_category (film_id, category_id) VALUES (:filmId, :categoryId)")
    void insert(@Bind("filmId") int filmId, @Bind("categoryId") int categoryId);

    @SqlQuery("SELECT * FROM film_category WHERE film_id = :filmId AND category_id = :categoryId")
    FilmCategory findByFilmAndCategory(@Bind("filmId") int filmId, @Bind("categoryId") int categoryId);

    @SqlQuery("SELECT * FROM film_category WHERE film_id = :filmId")
    List<FilmCategory> findByFilmId(@Bind("filmId") int filmId);

    @SqlQuery("SELECT * FROM film_category WHERE category_id = :categoryId")
    List<FilmCategory> findByCategoryId(@Bind("categoryId") int categoryId);

    @SqlUpdate("DELETE FROM film_category WHERE film_id = :filmId AND category_id = :categoryId")
    void delete(@Bind("filmId") int filmId, @Bind("categoryId") int categoryId);
}

