package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;

import com.jdbi.referenceproject.entity.Payment;

import java.util.List;

public interface PaymentDao {
    @SqlUpdate("INSERT INTO payment (customer_id, staff_id, rental_id, amount, payment_date) " +
               "VALUES (:customerId, :staffId, :rentalId, :amount, :paymentDate)")
    @GetGeneratedKeys
    int insert(@BindBean Payment payment);

    @SqlQuery("SELECT * FROM payment WHERE payment_id = :id")
    Payment findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM payment")
    List<Payment> findAll();

    @SqlQuery("SELECT * FROM payment WHERE customer_id = :customerId")
    List<Payment> findByCustomerId(@Bind("customerId") int customerId);

    @SqlQuery("SELECT * FROM payment WHERE rental_id = :rentalId")
    List<Payment> findByRentalId(@Bind("rentalId") int rentalId);

    @SqlQuery("SELECT * FROM payment WHERE staff_id = :staffId")
    List<Payment> findByStaffId(@Bind("staffId") int staffId);

    @SqlUpdate("UPDATE payment SET customer_id = :customerId, staff_id = :staffId, rental_id = :rentalId, " +
               "amount = :amount, payment_date = :paymentDate WHERE payment_id = :paymentId")
    void update(@BindBean Payment payment);

    @SqlUpdate("DELETE FROM payment WHERE payment_id = :id")
    void deleteById(@Bind("id") int id);
}
