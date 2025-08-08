package com.jdbi.referenceproject.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import org.jdbi.v3.core.Jdbi;

import com.jdbi.referenceproject.dao.AddressDao;
import com.jdbi.referenceproject.dao.CityDao;
import com.jdbi.referenceproject.dao.CountryDao;
import com.jdbi.referenceproject.dao.CustomerDao;
import com.jdbi.referenceproject.dao.FilmDao;
import com.jdbi.referenceproject.dao.InventoryDao;
import com.jdbi.referenceproject.dao.PaymentDao;
import com.jdbi.referenceproject.dao.RentalDao;
import com.jdbi.referenceproject.dao.StaffDao;
import com.jdbi.referenceproject.dao.StoreDao;
import com.jdbi.referenceproject.entity.Address;
import com.jdbi.referenceproject.entity.City;
import com.jdbi.referenceproject.entity.Country;
import com.jdbi.referenceproject.entity.Customer;
import com.jdbi.referenceproject.entity.Film;
import com.jdbi.referenceproject.entity.Inventory;
import com.jdbi.referenceproject.entity.Payment;
import com.jdbi.referenceproject.entity.Rental;
import com.jdbi.referenceproject.entity.Staff;
import com.jdbi.referenceproject.entity.Store;

public class CustomerManagementService {
    private final Jdbi jdbi;

    public CustomerManagementService(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    // CREATE - Create customer with address
    public int createCustomer(Customer customer, Address address, City city, Country country, int storeId) {
        return jdbi.inTransaction(handle -> {
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            AddressDao addressDao = handle.attach(AddressDao.class);
            CityDao cityDao = handle.attach(CityDao.class);
            CountryDao countryDao = handle.attach(CountryDao.class);
            StoreDao storeDao = handle.attach(StoreDao.class);

            // Verify store exists
            if (storeDao.findById(storeId) == null) {
                throw new IllegalArgumentException("Store not found");
            }

            // Create address chain
            int countryId = countryDao.insert(country.getCountry());
            int cityId = cityDao.insert(city.getCity(), countryId);
            address.setCityId(cityId);
            int addressId = addressDao.insert(address);
            
            // Create customer
            customer.setAddressId(addressId);
            customer.setStoreId(storeId);
            return customerDao.insert(customer);
        });
    }

    // READ - Get customer with complete profile
    public Map<String, Object> getCustomer(int customerId) {
        return jdbi.withHandle(handle -> {
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            AddressDao addressDao = handle.attach(AddressDao.class);
            CityDao cityDao = handle.attach(CityDao.class);
            CountryDao countryDao = handle.attach(CountryDao.class);
            StoreDao storeDao = handle.attach(StoreDao.class);
            RentalDao rentalDao = handle.attach(RentalDao.class);
            PaymentDao paymentDao = handle.attach(PaymentDao.class);

            Customer customer = customerDao.findById(customerId);
            if (customer == null) return null;

            Address address = addressDao.findById(customer.getAddressId());
            City city = cityDao.findById(address.getCityId());
            Country country = countryDao.findById(city.getCountryId());
            Store store = storeDao.findById(customer.getStoreId());
            
            List<Rental> rentals = rentalDao.findByCustomerId(customerId);
            List<Payment> payments = paymentDao.findByCustomerId(customerId);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("customerId", customer.getCustomerId());
            result.put("name", customer.getFirstName() + " " + customer.getLastName());
            result.put("email", customer.getEmail());
            result.put("active", customer.getActive());
            result.put("createDate", customer.getCreateDate());
            result.put("store", Map.of(
                "id", store.getStoreId()
            ));
            result.put("address", Map.of(
                "street", address.getAddress(),
                "city", city.getCity(),
                "country", country.getCountry(),
                "phone", address.getPhone(),
                "postalCode", address.getPostalCode()
            ));
            result.put("stats", Map.of(
                "totalRentals", rentals.size(),
                "totalSpent", payments.stream().mapToDouble(p -> p.getAmount().doubleValue()).sum(),
                "activeRentals", rentals.stream().mapToLong(r -> r.getReturnDate() == null ? 1 : 0).sum()
            ));

            return result;
        });
    }

    // READ - Get all customers
    public List<Map<String, Object>> getAllCustomers() {
        return jdbi.withHandle(handle -> {
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            return customerDao.findAll().stream()
                .map(customer -> getCustomer(customer.getCustomerId()))
                .collect(java.util.stream.Collectors.toList());
        });
    }

    // READ - Get customers by store
    public List<Map<String, Object>> getCustomersByStore(int storeId) {
        return jdbi.withHandle(handle -> {
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            return customerDao.findByStoreId(storeId).stream()
                .map(customer -> getCustomer(customer.getCustomerId()))
                .collect(java.util.stream.Collectors.toList());
        });
    }

    // READ - Get customer rental history
    public List<Map<String, Object>> getCustomerRentalHistory(int customerId) {
        return jdbi.withHandle(handle -> {
            RentalDao rentalDao = handle.attach(RentalDao.class);
            InventoryDao inventoryDao = handle.attach(InventoryDao.class);
            FilmDao filmDao = handle.attach(FilmDao.class);
            StaffDao staffDao = handle.attach(StaffDao.class);
            PaymentDao paymentDao = handle.attach(PaymentDao.class);

            List<Rental> rentals = rentalDao.findByCustomerId(customerId);
            return rentals.stream().map(rental -> {
                Inventory inventory = inventoryDao.findById(rental.getInventoryId());
                Film film = filmDao.findById(inventory.getFilmId());
                Staff staff = staffDao.findById(rental.getStaffId());
                List<Payment> payments = paymentDao.findByRentalId(rental.getRentalId());

                Map<String, Object> rentalInfo = new LinkedHashMap<>();
                rentalInfo.put("rentalId", rental.getRentalId());
                rentalInfo.put("film", Map.of(
                    "id", film.getFilmId(),
                    "title", film.getTitle(),
                    "rating", film.getRating()
                ));
                rentalInfo.put("rentalDate", rental.getRentalDate());
                rentalInfo.put("returnDate", rental.getReturnDate());
                rentalInfo.put("staff", Map.of(
                    "id", staff.getStaffId(),
                    "name", staff.getFirstName() + " " + staff.getLastName()
                ));
                rentalInfo.put("storeId", inventory.getStoreId());
                rentalInfo.put("totalPaid", payments.stream().mapToDouble(p -> p.getAmount().doubleValue()).sum());
                rentalInfo.put("isReturned", rental.getReturnDate() != null);

                return rentalInfo;
            }).collect(java.util.stream.Collectors.toList());
        });
    }

    // UPDATE - Update customer details
    public void updateCustomer(int customerId, Customer updatedCustomer) {
        jdbi.useTransaction(handle -> {
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            
            Customer existingCustomer = customerDao.findById(customerId);
            if (existingCustomer == null) {
                throw new IllegalArgumentException("Customer not found");
            }
            
            updatedCustomer.setCustomerId(customerId);
            customerDao.update(updatedCustomer);
        });
    }

    // DELETE - Delete customer
    public void deleteCustomer(int customerId) {
        jdbi.useTransaction(handle -> {
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            RentalDao rentalDao = handle.attach(RentalDao.class);
            PaymentDao paymentDao = handle.attach(PaymentDao.class);
            
            Customer customer = customerDao.findById(customerId);
            if (customer == null) {
                throw new IllegalArgumentException("Customer not found");
            }
            
            // Check for active rentals
            List<Rental> activeRentals = rentalDao.findByCustomerId(customerId)
                .stream()
                .filter(r -> r.getReturnDate() == null)
                .collect(java.util.stream.Collectors.toList());
            
            if (!activeRentals.isEmpty()) {
                throw new IllegalStateException("Cannot delete customer with active rentals");
            }
            
            customerDao.deleteById(customerId);
        });
    }
}

