package com.jdbi.referenceproject.dao;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Staff;

import java.util.List;

public interface StaffDao {
    @SqlUpdate("INSERT INTO staff (first_name, last_name, address_id, picture, email, store_id, active, username, password) " +
               "VALUES (:firstName, :lastName, :addressId, :picture, :email, :storeId, :active, :username, :password)")
    @GetGeneratedKeys
    int insert(@BindBean Staff staff);

    @SqlQuery("SELECT * FROM staff WHERE staff_id = :id")
    Staff findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM staff")
    List<Staff> findAll();

    @SqlQuery("SELECT * FROM staff WHERE store_id = :storeId")
    List<Staff> findByStoreId(@Bind("storeId") int storeId);

    @SqlUpdate("UPDATE staff SET first_name = :firstName, last_name = :lastName, address_id = :addressId, " +
               "picture = :picture, email = :email, store_id = :storeId, active = :active, " +
               "username = :username, password = :password WHERE staff_id = :staffId")
    void update(@BindBean Staff staff);

    @SqlUpdate("DELETE FROM staff WHERE staff_id = :id")
    void deleteById(@Bind("id") int id);
}

