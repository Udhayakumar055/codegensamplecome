package com.jdbi.referenceproject.dao;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.*;
import com.jdbi.referenceproject.entity.Address;

import java.util.List;
public interface AddressDao {
    @SqlUpdate("INSERT INTO address (address, address2, district, city_id, postal_code, phone) " +
               "VALUES (:address, :address2, :district, :cityId, :postalCode, :phone)")
    @GetGeneratedKeys
    int insert(@BindBean Address address);

    @SqlQuery("SELECT * FROM address WHERE address_id = :id")
    Address findById(@Bind("id") int id);

    @SqlQuery("SELECT * FROM address")
    List<Address> findAll();

    @SqlUpdate("UPDATE address SET address = :address, address2 = :address2, district = :district, " +
               "city_id = :cityId, postal_code = :postalCode, phone = :phone WHERE address_id = :addressId")
    void update(@BindBean Address address);

    @SqlUpdate("DELETE FROM address WHERE address_id = :id")
    void deleteById(@Bind("id") int id);
}