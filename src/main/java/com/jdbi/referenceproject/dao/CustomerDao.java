package com.jdbi.referenceproject.dao;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Customer;

import java.util.List;

public interface CustomerDao {
    @SqlUpdate("INSERT INTO customer (store_id, first_name, last_name, email, address_id, active, create_date) " +
               "VALUES (:storeId, :firstName, :lastName, :email, :addressId, :active, :createDate)")
    @GetGeneratedKeys
    int insert(@BindBean Customer customer);

    @SqlQuery("SELECT * FROM customer WHERE customer_id = :id")
    Customer findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM customer")
    List<Customer> findAll();

    @SqlQuery("SELECT * FROM customer WHERE store_id = :storeId")
    List<Customer> findByStoreId(@Bind("storeId") int storeId);

    @SqlUpdate("UPDATE customer SET store_id = :storeId, first_name = :firstName, last_name = :lastName, " +
               "email = :email, address_id = :addressId, active = :active, create_date = :createDate " +
               "WHERE customer_id = :customerId")
    void update(@BindBean Customer customer);

    @SqlUpdate("DELETE FROM customer WHERE customer_id = :id")
    void deleteById(@Bind("id") int id);
}
