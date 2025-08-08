package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Language;

import java.util.List;

public interface LanguageDao {
    @SqlUpdate("INSERT INTO language (name) VALUES (:name)")
    @GetGeneratedKeys
    int insert(@Bind("name") String name);

    @SqlQuery("SELECT * FROM language WHERE language_id = :id")
    Language findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM language")
    List<Language> findAll();

    @SqlUpdate("UPDATE language SET name = :name WHERE language_id = :languageId")
    void update(@BindBean Language language);

    @SqlUpdate("DELETE FROM language WHERE language_id = :id")
    void deleteById(@Bind("id") int id);
}

