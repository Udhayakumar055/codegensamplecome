package com.jdbi.referenceproject.dao;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Rental;

import java.util.List;


public interface RentalDao {
    @SqlUpdate("INSERT INTO rental (rental_date, inventory_id, customer_id, return_date, staff_id) " +
               "VALUES (:rentalDate, :inventoryId, :customerId, :returnDate, :staffId)")
    @GetGeneratedKeys
    int insert(@BindBean Rental rental);

    @SqlQuery("SELECT * FROM rental WHERE rental_id = :id")
    Rental findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM rental")
    List<Rental> findAll();

    @SqlQuery("SELECT * FROM rental WHERE customer_id = :customerId")
    List<Rental> findByCustomerId(@Bind("customerId") int customerId);

    @SqlQuery("SELECT * FROM rental WHERE inventory_id = :inventoryId")
    List<Rental> findByInventoryId(@Bind("inventoryId") int inventoryId);

    @SqlQuery("SELECT * FROM rental WHERE staff_id = :staffId")
    List<Rental> findByStaffId(@Bind("staffId") int staffId);

    @SqlUpdate("UPDATE rental SET rental_date = :rentalDate, inventory_id = :inventoryId, " +
               "customer_id = :customerId, return_date = :returnDate, staff_id = :staffId " +
               "WHERE rental_id = :rentalId")
    void update(@BindBean Rental rental);

    @SqlUpdate("DELETE FROM rental WHERE rental_id = :id")
    void deleteById(@Bind("id") int id);
}
