package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Country;

import java.util.List;

public interface CountryDao {
    @SqlUpdate("INSERT INTO country (country) VALUES (:country)")
    @GetGeneratedKeys
    int insert(@Bind("country") String country);

    @SqlQuery("SELECT * FROM country WHERE country_id = :id")
    Country findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM country")
    List<Country> findAll();

    @SqlUpdate("UPDATE country SET country = :country WHERE country_id = :countryId")
    void update(@BindBean Country country);

    @SqlUpdate("DELETE FROM country WHERE country_id = :id")
    void deleteById(@Bind("id") int id);
}

