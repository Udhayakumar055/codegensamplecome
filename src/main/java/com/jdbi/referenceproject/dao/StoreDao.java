package com.jdbi.referenceproject.dao;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Store;

import java.util.List;

public interface StoreDao {
    @SqlUpdate("INSERT INTO store (manager_staff_id, address_id) VALUES (:managerStaffId, :addressId)")
    @GetGeneratedKeys
    int insert(@Bind("managerStaffId") int managerStaffId, @Bind("addressId") int addressId);

    @SqlQuery("SELECT * FROM store WHERE store_id = :id")
    Store findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM store")
    List<Store> findAll();

    @SqlUpdate("UPDATE store SET manager_staff_id = :managerStaffId, address_id = :addressId WHERE store_id = :storeId")
    void update(@BindBean Store store);

    @SqlUpdate("DELETE FROM store WHERE store_id = :id")
    void deleteById(@Bind("id") int id);
}
