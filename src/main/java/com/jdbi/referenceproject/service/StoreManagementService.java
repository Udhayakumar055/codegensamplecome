package com.jdbi.referenceproject.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import org.jdbi.v3.core.Jdbi;

import com.jdbi.referenceproject.dao.AddressDao;
import com.jdbi.referenceproject.dao.CityDao;
import com.jdbi.referenceproject.dao.CountryDao;
import com.jdbi.referenceproject.dao.CustomerDao;
import com.jdbi.referenceproject.dao.InventoryDao;
import com.jdbi.referenceproject.dao.StaffDao;
import com.jdbi.referenceproject.dao.StoreDao;
import com.jdbi.referenceproject.entity.Address;
import com.jdbi.referenceproject.entity.City;
import com.jdbi.referenceproject.entity.Country;
import com.jdbi.referenceproject.entity.Customer;
import com.jdbi.referenceproject.entity.Inventory;
import com.jdbi.referenceproject.entity.Staff;
import com.jdbi.referenceproject.entity.Store;

public class StoreManagementService {
    private final Jdbi jdbi;

    public StoreManagementService(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    // CREATE - Create store with manager and addresses
    public int createStore(Store store, Address storeAddress, City city, Country country, 
                          Staff manager, Address managerAddress) {
        return jdbi.inTransaction(handle -> {
            StoreDao storeDao = handle.attach(StoreDao.class);
            StaffDao staffDao = handle.attach(StaffDao.class);
            AddressDao addressDao = handle.attach(AddressDao.class);
            CityDao cityDao = handle.attach(CityDao.class);
            CountryDao countryDao = handle.attach(CountryDao.class);

            // Create location chain
            int countryId = countryDao.insert(country.getCountry());
            int cityId = cityDao.insert(city.getCity(), countryId);
            
            // Create store address
            storeAddress.setCityId(cityId);
            int storeAddressId = addressDao.insert(storeAddress);
            
            // Create manager address
            managerAddress.setCityId(cityId);
            int managerAddressId = addressDao.insert(managerAddress);
            
            // Create manager staff first (without store_id initially)
            manager.setAddressId(managerAddressId);
            manager.setStoreId(0); // Temporary
            int managerId = staffDao.insert(manager);
            
            // Create store
            int storeId = storeDao.insert(managerId, storeAddressId);
            
            // Update manager's store_id
            manager.setStaffId(managerId);
            manager.setStoreId(storeId);
            staffDao.update(manager);
            
            return storeId;
        });
    }

    // READ - Get store with complete details
    public Map<String, Object> getStore(int storeId) {
        return jdbi.withHandle(handle -> {
            StoreDao storeDao = handle.attach(StoreDao.class);
            StaffDao staffDao = handle.attach(StaffDao.class);
            AddressDao addressDao = handle.attach(AddressDao.class);
            CityDao cityDao = handle.attach(CityDao.class);
            CountryDao countryDao = handle.attach(CountryDao.class);
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            InventoryDao inventoryDao = handle.attach(InventoryDao.class);

            Store store = storeDao.findById(storeId);
            if (store == null) return null;

            Staff manager = staffDao.findById(store.getManagerStaffId());
            Address storeAddress = addressDao.findById(store.getAddressId());
            Address managerAddress = addressDao.findById(manager.getAddressId());
            City city = cityDao.findById(storeAddress.getCityId());
            Country country = countryDao.findById(city.getCountryId());
            
            List<Staff> allStaff = staffDao.findByStoreId(storeId);
            List<Customer> customers = customerDao.findByStoreId(storeId);
            List<Inventory> inventory = inventoryDao.findByStoreId(storeId);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("storeId", store.getStoreId());
            result.put("address", Map.of(
                "street", storeAddress.getAddress(),
                "city", city.getCity(),
                "country", country.getCountry(),
                "phone", storeAddress.getPhone(),
                "postalCode", storeAddress.getPostalCode()
            ));
            result.put("manager", Map.of(
                "id", manager.getStaffId(),
                "name", manager.getFirstName() + " " + manager.getLastName(),
                "email", manager.getEmail(),
                "address", managerAddress.getAddress()
            ));
            result.put("stats", Map.of(
                "totalStaff", allStaff.size(),
                "totalCustomers", customers.size(),
                "totalInventory", inventory.size()
            ));
            
            return result;
        });
    }

    // READ - Get all stores
    public List<Map<String, Object>> getAllStores() {
        return jdbi.withHandle(handle -> {
            StoreDao storeDao = handle.attach(StoreDao.class);
            return storeDao.findAll().stream()
                .map(store -> getStore(store.getStoreId()))
                .collect(java.util.stream.Collectors.toList());
        });
    }

    // UPDATE - Update store details
    public void updateStore(int storeId, Store updatedStore) {
        jdbi.useTransaction(handle -> {
            StoreDao storeDao = handle.attach(StoreDao.class);
            
            Store existingStore = storeDao.findById(storeId);
            if (existingStore == null) {
                throw new IllegalArgumentException("Store not found");
            }
            
            updatedStore.setStoreId(storeId);
            storeDao.update(updatedStore);
        });
    }

    // UPDATE - Change store manager
    public void updateStoreManager(int storeId, int newManagerStaffId) {
        jdbi.useTransaction(handle -> {
            StoreDao storeDao = handle.attach(StoreDao.class);
            StaffDao staffDao = handle.attach(StaffDao.class);
            
            Store store = storeDao.findById(storeId);
            if (store == null) {
                throw new IllegalArgumentException("Store not found");
            }
            
            Staff newManager = staffDao.findById(newManagerStaffId);
            if (newManager == null) {
                throw new IllegalArgumentException("New manager not found");
            }
            
            if (newManager.getStoreId() != storeId) {
                throw new IllegalArgumentException("New manager must work at this store");
            }
            
            store.setManagerStaffId(newManagerStaffId);
            storeDao.update(store);
        });
    }

    // DELETE - Delete store and cascade
    public void deleteStore(int storeId) {
        jdbi.useTransaction(handle -> {
            StoreDao storeDao = handle.attach(StoreDao.class);
            StaffDao staffDao = handle.attach(StaffDao.class);
            CustomerDao customerDao = handle.attach(CustomerDao.class);
            InventoryDao inventoryDao = handle.attach(InventoryDao.class);
            
            Store store = storeDao.findById(storeId);
            if (store == null) {
                throw new IllegalArgumentException("Store not found");
            }
            
            // Check for dependencies
            List<Staff> staff = staffDao.findByStoreId(storeId);
            List<Customer> customers = customerDao.findByStoreId(storeId);
            List<Inventory> inventory = inventoryDao.findByStoreId(storeId);
            
            if (!staff.isEmpty() || !customers.isEmpty() || !inventory.isEmpty()) {
                throw new IllegalStateException("Cannot delete store with existing staff, customers, or inventory");
            }
            
            storeDao.deleteById(storeId);
        });
    }
}

