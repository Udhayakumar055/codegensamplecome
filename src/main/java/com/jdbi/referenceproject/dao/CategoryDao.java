package com.jdbi.referenceproject.dao;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Category;

import java.util.List;

public interface CategoryDao {
    @SqlUpdate("INSERT INTO category (name) VALUES (:name)")
    @GetGeneratedKeys
    int insert(@Bind("name") String name);

    @SqlQuery("SELECT * FROM category WHERE category_id = :id")
    Category findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM category")
    List<Category> findAll();

    @SqlUpdate("UPDATE category SET name = :name WHERE category_id = :categoryId")
    void update(@BindBean Category category);

    @SqlUpdate("DELETE FROM category WHERE category_id = :id")
    void deleteById(@Bind("id") int id);
}
