package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Actor;
import com.jdbi.referenceproject.entity.Inventory;

import java.util.List;
@RegisterBeanMapper(Inventory.class)
public interface InventoryDao {
    @SqlUpdate("INSERT INTO inventory (film_id, store_id) VALUES (:filmId, :storeId)")
    @GetGeneratedKeys
    int insert(@Bind("filmId") int filmId, @Bind("storeId") int storeId);

    @SqlQuery("SELECT * FROM inventory WHERE inventory_id = :id")
    Inventory findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM inventory")
    List<Inventory> findAll();

    @SqlQuery("SELECT * FROM inventory WHERE film_id = :filmId")
    List<Inventory> findByFilmId(@Bind("filmId") int filmId);

    @SqlQuery("SELECT * FROM inventory WHERE store_id = :storeId")
    List<Inventory> findByStoreId(@Bind("storeId") int storeId);

    @SqlUpdate("UPDATE inventory SET film_id = :filmId, store_id = :storeId WHERE inventory_id = :inventoryId")
    void update(@BindBean Inventory inventory);

    @SqlUpdate("DELETE FROM inventory WHERE inventory_id = :id")
    void deleteById(@Bind("id") int id);
}

