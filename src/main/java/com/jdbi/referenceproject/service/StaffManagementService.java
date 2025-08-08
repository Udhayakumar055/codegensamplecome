package com.jdbi.referenceproject.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import org.jdbi.v3.core.Jdbi;

import com.jdbi.referenceproject.dao.AddressDao;
import com.jdbi.referenceproject.dao.CityDao;
import com.jdbi.referenceproject.dao.CountryDao;
import com.jdbi.referenceproject.dao.PaymentDao;
import com.jdbi.referenceproject.dao.RentalDao;
import com.jdbi.referenceproject.dao.StaffDao;
import com.jdbi.referenceproject.dao.StoreDao;
import com.jdbi.referenceproject.entity.Address;
import com.jdbi.referenceproject.entity.City;
import com.jdbi.referenceproject.entity.Country;
import com.jdbi.referenceproject.entity.Payment;
import com.jdbi.referenceproject.entity.Rental;
import com.jdbi.referenceproject.entity.Staff;
import com.jdbi.referenceproject.entity.Store;

public class StaffManagementService {
    private final Jdbi jdbi;

    public StaffManagementService(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    // CREATE - Create staff with address
    public int createStaff(Staff staff, Address address, City city, Country country, int storeId) {
        return jdbi.inTransaction(handle -> {
            StaffDao staffDao = handle.attach(StaffDao.class);
            AddressDao addressDao = handle.attach(AddressDao.class);
            CityDao cityDao = handle.attach(CityDao.class);
            CountryDao countryDao = handle.attach(CountryDao.class);
            StoreDao storeDao = handle.attach(StoreDao.class);

            // Verify store exists
            Store store = storeDao.findById(storeId);
            if (store == null) {
                throw new IllegalArgumentException("Store not found");
            }

            // Create address chain
            int countryId = countryDao.insert(country.getCountry());
            int cityId = cityDao.insert(city.getCity(), countryId);
            address.setCityId(cityId);
            int addressId = addressDao.insert(address);
            
            // Create staff
            staff.setAddressId(addressId);
            staff.setStoreId(storeId);
            return staffDao.insert(staff);
        });
    }

    // READ - Get staff with complete details
    public Map<String, Object> getStaff(int staffId) {
        return jdbi.withHandle(handle -> {
            StaffDao staffDao = handle.attach(StaffDao.class);
            AddressDao addressDao = handle.attach(AddressDao.class);
            CityDao cityDao = handle.attach(CityDao.class);
            CountryDao countryDao = handle.attach(CountryDao.class);
            StoreDao storeDao = handle.attach(StoreDao.class);
            RentalDao rentalDao = handle.attach(RentalDao.class);
            PaymentDao paymentDao = handle.attach(PaymentDao.class);

            Staff staff = staffDao.findById(staffId);
            if (staff == null) return null;

            Address address = addressDao.findById(staff.getAddressId());
            City city = cityDao.findById(address.getCityId());
            Country country = countryDao.findById(city.getCountryId());
            Store store = storeDao.findById(staff.getStoreId());
            
            List<Rental> rentals = rentalDao.findByStaffId(staffId);
            List<Payment> payments = paymentDao.findByStaffId(staffId);

            boolean isManager = store.getManagerStaffId() == staffId;

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("staffId", staff.getStaffId());
            result.put("name", staff.getFirstName() + " " + staff.getLastName());
            result.put("email", staff.getEmail());
            result.put("username", staff.getUsername());
            result.put("active", staff.getActive());
            result.put("isStoreManager", isManager);
            result.put("store", Map.of(
                "id", store.getStoreId()
            ));
            result.put("address", Map.of(
                "street", address.getAddress(),
                "city", city.getCity(),
                "country", country.getCountry(),
                "phone", address.getPhone()
            ));
            result.put("performance", Map.of(
                "rentalsProcessed", rentals.size(),
                "paymentsProcessed", payments.size(),
                "totalRevenue", payments.stream().mapToDouble(p -> p.getAmount().doubleValue()).sum()
            ));

            return result;
        });
    }

    // READ - Get all staff
    public List<Map<String, Object>> getAllStaff() {
        return jdbi.withHandle(handle -> {
            StaffDao staffDao = handle.attach(StaffDao.class);
            return staffDao.findAll().stream()
                .map(staff -> getStaff(staff.getStaffId()))
                .collect(java.util.stream.Collectors.toList());
        });
    }

    // READ - Get staff by store
    public List<Map<String, Object>> getStaffByStore(int storeId) {
        return jdbi.withHandle(handle -> {
            StaffDao staffDao = handle.attach(StaffDao.class);
            return staffDao.findByStoreId(storeId).stream()
                .map(staff -> getStaff(staff.getStaffId()))
                .collect(java.util.stream.Collectors.toList());
        });
    }

    // UPDATE - Update staff details
    public void updateStaff(int staffId, Staff updatedStaff) {
        jdbi.useTransaction(handle -> {
            StaffDao staffDao = handle.attach(StaffDao.class);
            
            Staff existingStaff = staffDao.findById(staffId);
            if (existingStaff == null) {
                throw new IllegalArgumentException("Staff not found");
            }
            
            updatedStaff.setStaffId(staffId);
            staffDao.update(updatedStaff);
        });
    }

    // DELETE - Delete staff
    public void deleteStaff(int staffId) {
        jdbi.useTransaction(handle -> {
            StaffDao staffDao = handle.attach(StaffDao.class);
            StoreDao storeDao = handle.attach(StoreDao.class);
            RentalDao rentalDao = handle.attach(RentalDao.class);
            PaymentDao paymentDao = handle.attach(PaymentDao.class);
            
            Staff staff = staffDao.findById(staffId);
            if (staff == null) {
                throw new IllegalArgumentException("Staff not found");
            }
            
            // Check if staff is a store manager
            Store store = storeDao.findById(staff.getStoreId());
            if (store.getManagerStaffId() == staffId) {
                throw new IllegalStateException("Cannot delete staff who is a store manager");
            }
            
            // Check for existing rentals/payments
            List<Rental> rentals = rentalDao.findByStaffId(staffId);
            List<Payment> payments = paymentDao.findByStaffId(staffId);
            
            if (!rentals.isEmpty() || !payments.isEmpty()) {
                throw new IllegalStateException("Cannot delete staff with existing rentals or payments");
            }
            
            staffDao.deleteById(staffId);
        });
    }
}

