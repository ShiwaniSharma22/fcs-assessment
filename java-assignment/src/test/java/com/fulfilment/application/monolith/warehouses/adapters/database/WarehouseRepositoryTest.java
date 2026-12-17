
package com.fulfilment.application.monolith.warehouses.adapters.database;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import jakarta.transaction.Transactional;

@QuarkusTest
class WarehouseRepositoryTest {

    @Inject
    WarehouseRepository warehouseRepository;

    @BeforeEach
    @Transactional
    void cleanDatabase() {
        warehouseRepository.deleteAll();
    }

    private Warehouse createWarehouse(String buCode, String location,
                                      int capacity, int stock) {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = buCode;
        warehouse.location = location;
        warehouse.capacity = capacity;
        warehouse.stock = stock;
        return warehouse;
    }

    @Test
    @TestTransaction
    @DisplayName("Given active warehouses exist, When retrieving all warehouses, Then return them")
    void shouldReturnAllActiveWarehouses() {
        warehouseRepository.create(
                createWarehouse("WH-001", "AMSTERDAM", 100, 50));
        warehouseRepository.create(
                createWarehouse("WH-002", "ROTTERDAM", 200, 100));

        List<Warehouse> warehouses = warehouseRepository.getAll();

        assertEquals(2, warehouses.size());
        assertTrue(warehouses.stream()
                .anyMatch(w -> "WH-001".equals(w.businessUnitCode)));
        assertTrue(warehouses.stream()
                .anyMatch(w -> "WH-002".equals(w.businessUnitCode)));
    }

    @Test
    @TestTransaction
    @DisplayName("Given a warehouse, When creating it, Then persist its details")
    void shouldCreateWarehouse() {
        warehouseRepository.create(
                createWarehouse("WH-001", "AMSTERDAM", 100, 50));

        Warehouse result =
                warehouseRepository.findByBusinessUnitCode("WH-001");

        assertNotNull(result);
        assertEquals("AMSTERDAM", result.location);
        assertEquals(100, result.capacity);
        assertEquals(50, result.stock);
    }

    @Test
    @TestTransaction
    @DisplayName("Given an active warehouse, When updating it, Then update its details")
    void shouldUpdateWarehouse() {
        warehouseRepository.create(
                createWarehouse("WH-001", "AMSTERDAM", 100, 50));

        Warehouse updated = createWarehouse(
                "WH-001", "ROTTERDAM", 200, 75);

        warehouseRepository.update(updated);

        Warehouse result =
                warehouseRepository.findByBusinessUnitCode("WH-001");

        assertNotNull(result);
        assertEquals("ROTTERDAM", result.location);
        assertEquals(200, result.capacity);
        assertEquals(75, result.stock);
    }

    @Test
    @TestTransaction
    @DisplayName("Given a warehouse does not exist, When updating it, Then throw an exception")
    void shouldThrowExceptionWhenUpdatingMissingWarehouse() {
        Warehouse warehouse =
                createWarehouse("WH-999", "AMSTERDAM", 100, 50);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> warehouseRepository.update(warehouse));

        assertEquals("Warehouse not found: WH-999", exception.getMessage());
    }

    @Test
    @TestTransaction
    @DisplayName("Given an active warehouse exists, When finding it by business unit code, Then return it")
    void shouldFindWarehouseByBusinessUnitCode() {
        warehouseRepository.create(
                createWarehouse("WH-001", "AMSTERDAM", 100, 50));

        Warehouse result =
                warehouseRepository.findByBusinessUnitCode("WH-001");

        assertNotNull(result);
        assertEquals("WH-001", result.businessUnitCode);
    }

    @Test
    @TestTransaction
    @DisplayName("Given a warehouse does not exist, When finding it by business unit code, Then return null")
    void shouldReturnNullWhenWarehouseDoesNotExist() {
        Warehouse result =
                warehouseRepository.findByBusinessUnitCode("WH-999");

        assertNull(result);
    }

    @Test
    @TestTransaction
    @DisplayName("Given warehouses exist, When counting active warehouses by location, Then return the correct count")
    void shouldCountActiveWarehousesByLocation() {
        warehouseRepository.create(
                createWarehouse("WH-001", "AMSTERDAM", 100, 50));
        warehouseRepository.create(
                createWarehouse("WH-002", "AMSTERDAM", 200, 100));
        warehouseRepository.create(
                createWarehouse("WH-003", "ROTTERDAM", 150, 75));

        assertEquals(2,
                warehouseRepository.countActiveByLocation("AMSTERDAM"));
        assertEquals(1,
                warehouseRepository.countActiveByLocation("ROTTERDAM"));
        assertEquals(0,
                warehouseRepository.countActiveByLocation("UTRECHT"));
    }

    @Test
    @TestTransaction
    @DisplayName("Given a warehouse exists, When removing it, Then delete it")
    void shouldRemoveWarehouse() {
        warehouseRepository.create(
                createWarehouse("WH-001", "AMSTERDAM", 100, 50));

        warehouseRepository.remove(
                createWarehouse("WH-001", "AMSTERDAM", 100, 50));

        assertNull(
                warehouseRepository.findByBusinessUnitCode("WH-001"));
    }

    @Test
    @TestTransaction
    @DisplayName("Given a warehouse does not exist, When removing it, Then do nothing")
    void shouldNotFailWhenRemovingMissingWarehouse() {
        assertDoesNotThrow(() ->
                warehouseRepository.remove(
                        createWarehouse("WH-999", "AMSTERDAM", 100, 50)));
    }
}
