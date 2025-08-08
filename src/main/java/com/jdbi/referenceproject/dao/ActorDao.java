package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.config.RegisterRowMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Actor;

import java.util.List;

@RegisterBeanMapper(Actor.class)
public interface ActorDao {
    @SqlUpdate("INSERT INTO actor (first_name, last_name) VALUES (:firstName, :lastName)")
    @GetGeneratedKeys
    int insert(@Bind("firstName") String firstName, @Bind("lastName") String lastName);

    @SqlQuery("SELECT * FROM actor WHERE actor_id = :id")
    Actor findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM actor")
    List<Actor> findAll();

    @SqlUpdate("UPDATE actor SET first_name = :firstName, last_name = :lastName WHERE actor_id = :actorId")
    void update(@BindBean Actor actor);

    @SqlUpdate("DELETE FROM actor WHERE actor_id = :id")
    void deleteById(@Bind("id") int id);
}
