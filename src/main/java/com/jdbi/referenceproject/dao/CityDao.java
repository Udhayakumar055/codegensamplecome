package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.City;

import java.util.List;
public interface CityDao {
    @SqlUpdate("INSERT INTO city (city, country_id) VALUES (:city, :countryId)")
    @GetGeneratedKeys
    int insert(@Bind("city") String city, @Bind("countryId") int countryId);

    @SqlQuery("SELECT * FROM city WHERE city_id = :id")
    City findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM city")
    List<City> findAll();

    @SqlQuery("SELECT * FROM city WHERE country_id = :countryId")
    List<City> findByCountryId(@Bind("countryId") int countryId);

    @SqlUpdate("UPDATE city SET city = :city, country_id = :countryId WHERE city_id = :cityId")
    void update(@BindBean City city);

    @SqlUpdate("DELETE FROM city WHERE city_id = :id")
    void deleteById(@Bind("id") int id);
}


