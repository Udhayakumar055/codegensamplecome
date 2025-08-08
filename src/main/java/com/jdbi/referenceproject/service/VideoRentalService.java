package com.jdbi.referenceproject.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import org.jdbi.v3.core.Jdbi;

import com.jdbi.referenceproject.dao.AddressDao;
import com.jdbi.referenceproject.dao.CustomerDao;
import com.jdbi.referenceproject.dao.FilmDao;
import com.jdbi.referenceproject.dao.InventoryDao;
import com.jdbi.referenceproject.dao.PaymentDao;
import com.jdbi.referenceproject.dao.RentalDao;
import com.jdbi.referenceproject.dao.StaffDao;
import com.jdbi.referenceproject.dao.StoreDao;
import com.jdbi.referenceproject.entity.Address;
import com.jdbi.referenceproject.entity.Customer;
import com.jdbi.referenceproject.entity.Film;
import com.jdbi.referenceproject.entity.Inventory;
import com.jdbi.referenceproject.entity.Payment;
import com.jdbi.referenceproject.entity.Rental;
import com.jdbi.referenceproject.entity.Staff;
import com.jdbi.referenceproject.entity.Store;

import java.sql.Timestamp;

public class VideoRentalService {
    private final Jdbi jdbi;

    public VideoRentalService(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

  
    public int createRental(Rental rental, Payment payment) {
        return jdbi.inTransaction(handle -> {
            RentalDao rentalDao = handle.attach(RentalDao.class);
            PaymentDao paymentDao = handle.attach(PaymentDao.class);
            InventoryDao inventoryDao = handle.attach(InventoryDao.class);
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            StaffDao staffDao = handle.attach(StaffDao.class);


            Inventory inventory = inventoryDao.findById(rental.getInventoryId());
            if (inventory == null) {
                throw new IllegalArgumentException("Inventory not found");
            }

            Customer customer = customerDao.findById(rental.getCustomerId());
            if (customer == null) {
                throw new IllegalArgumentException("Customer not found");
            }

            Staff staff = staffDao.findById(rental.getStaffId());
            if (staff == null) {
                throw new IllegalArgumentException("Staff not found");
            }


            if (customer.getStoreId() != inventory.getStoreId()) {
                throw new IllegalArgumentException("Customer and inventory must belong to same store");
            }

            if (staff.getStoreId() != inventory.getStoreId()) {
                throw new IllegalArgumentException("Staff and inventory must belong to same store");
            }


            int rentalId = rentalDao.insert(rental);
            
 
            payment.setRentalId(rentalId);
            paymentDao.insert(payment);
            
            return rentalId;
        });
    }

    // READ - Get complete rental details
    public Map<String, Object> getRental(int rentalId) {
        return jdbi.withHandle(handle -> {
            RentalDao rentalDao = handle.attach(RentalDao.class);
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            InventoryDao inventoryDao = handle.attach(InventoryDao.class);
            FilmDao filmDao = handle.attach(FilmDao.class);
            StaffDao staffDao = handle.attach(StaffDao.class);
            StoreDao storeDao = handle.attach(StoreDao.class);
            PaymentDao paymentDao = handle.attach(PaymentDao.class);
            AddressDao addressDao = handle.attach(AddressDao.class);

            Rental rental = rentalDao.findById(rentalId);
            if (rental == null) return null;

            Customer customer = customerDao.findById(rental.getCustomerId());
            Inventory inventory = inventoryDao.findById(rental.getInventoryId());
            Film film = filmDao.findById(inventory.getFilmId());
            Staff staff = staffDao.findById(rental.getStaffId());
            Store store = storeDao.findById(inventory.getStoreId());
            Address storeAddress = addressDao.findById(store.getAddressId());
            List<Payment> payments = paymentDao.findByRentalId(rentalId);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("rentalId", rental.getRentalId());
            result.put("rentalDate", rental.getRentalDate());
            result.put("returnDate", rental.getReturnDate());
            result.put("customer", Map.of(
                "id", customer.getCustomerId(),
                "name", customer.getFirstName() + " " + customer.getLastName(),
                "email", customer.getEmail()
            ));
            result.put("film", Map.of(
                "id", film.getFilmId(),
                "title", film.getTitle(),
                "rating", film.getRating(),
                "rentalRate", film.getRentalRate()
            ));
            result.put("staff", Map.of(
                "id", staff.getStaffId(),
                "name", staff.getFirstName() + " " + staff.getLastName(),
                "username", staff.getUsername()
            ));
            result.put("store", Map.of(
                "id", store.getStoreId(),
                "address", storeAddress.getAddress()
            ));
            result.put("payments", payments);
            result.put("totalAmount", payments.stream().mapToDouble(p -> p.getAmount().doubleValue()).sum());
            
            return result;
        });
    }

    // READ - Get all rentals
    public List<Map<String, Object>> getAllRentals() {
        return jdbi.withHandle(handle -> {
            RentalDao rentalDao = handle.attach(RentalDao.class);
            return rentalDao.findAll().stream()
                .map(rental -> getRental(rental.getRentalId()))
                .collect(java.util.stream.Collectors.toList());
        });
    }

    // UPDATE - Return rental
    public void updateRentalReturn(int rentalId, Timestamp returnDate) {
        jdbi.useTransaction(handle -> {
            RentalDao rentalDao = handle.attach(RentalDao.class);
            
            Rental rental = rentalDao.findById(rentalId);
            if (rental == null) {
                throw new IllegalArgumentException("Rental not found");
            }
            
            rental.setReturnDate(returnDate);
            rentalDao.update(rental);
        });
    }

    // UPDATE - Update rental details
    public void updateRental(int rentalId, Rental updatedRental) {
        jdbi.useTransaction(handle -> {
            RentalDao rentalDao = handle.attach(RentalDao.class);
            
            Rental existingRental = rentalDao.findById(rentalId);
            if (existingRental == null) {
                throw new IllegalArgumentException("Rental not found");
            }
            
            updatedRental.setRentalId(rentalId);
            rentalDao.update(updatedRental);
        });
    }

    // DELETE - Delete rental and associated payments
    public void deleteRental(int rentalId) {
        jdbi.useTransaction(handle -> {
            RentalDao rentalDao = handle.attach(RentalDao.class);
            PaymentDao paymentDao = handle.attach(PaymentDao.class);
            
            Rental rental = rentalDao.findById(rentalId);
            if (rental == null) {
                throw new IllegalArgumentException("Rental not found");
            }
            
            // Delete associated payments first
            List<Payment> payments = paymentDao.findByRentalId(rentalId);
            for (Payment payment : payments) {
                paymentDao.deleteById(payment.getPaymentId());
            }
            
            // Delete rental
            rentalDao.deleteById(rentalId);
        });
    }
}


