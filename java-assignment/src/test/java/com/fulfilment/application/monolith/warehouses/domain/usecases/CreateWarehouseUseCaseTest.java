
package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateWarehouseUseCaseTest {

    @Mock
    WarehouseStore warehouseStore;

    @Mock
    LocationResolver locationResolver;

    @InjectMocks
    CreateWarehouseUseCase createWarehouseUseCase;

    private Warehouse warehouse;
    private Location location;

    @BeforeEach
    void setUp() {
        warehouse = new Warehouse();
        warehouse.setBusinessUnitCode("BU001");
        warehouse.setLocation("ROTTERDAM");
        warehouse.setCapacity(100);
        warehouse.setStock(50);

        location = new Location("ROTTERDAM", 5, 500);
    }

    @Test
    @DisplayName("Given valid warehouse data, When creating warehouse, Then warehouse is persisted")
    void givenValidWarehouse_whenCreate_thenWarehouseIsPersisted() {
        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("ROTTERDAM")).thenReturn(location);
        when(warehouseStore.countActiveByLocation("ROTTERDAM")).thenReturn(2L);

        createWarehouseUseCase.create(warehouse);

        verify(warehouseStore).create(warehouse);
        assertNotNull(warehouse.getCreatedAt());
        assertNull(warehouse.getArchivedAt());
    }

    @Test
    @DisplayName("Given null warehouse, When creating warehouse, Then throw IllegalArgumentException")
    void givenNullWarehouse_whenCreate_thenThrowException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(null)
        );

        verifyNoInteractions(warehouseStore, locationResolver);
    }

    @Test
    @DisplayName("Given missing business unit code, When creating warehouse, Then throw IllegalArgumentException")
    void givenMissingBusinessUnitCode_whenCreate_thenThrowException() {
        warehouse.setBusinessUnitCode(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verifyNoInteractions(warehouseStore, locationResolver);
    }

    @Test
    @DisplayName("Given missing location, When creating warehouse, Then throw IllegalArgumentException")
    void givenMissingLocation_whenCreate_thenThrowException() {
        warehouse.setLocation(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verifyNoInteractions(warehouseStore, locationResolver);
    }

    @Test
    @DisplayName("Given existing business unit code, When creating warehouse, Then throw IllegalArgumentException")
    void givenExistingBusinessUnitCode_whenCreate_thenThrowException() {
        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(warehouse);

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verify(warehouseStore, never()).create(any());
        verifyNoInteractions(locationResolver);
    }

    @Test
    @DisplayName("Given invalid location, When creating warehouse, Then throw IllegalArgumentException")
    void givenInvalidLocation_whenCreate_thenThrowException() {
        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);

        when(locationResolver.resolveByIdentifier("ROTTERDAM"))
                .thenThrow(new IllegalArgumentException("Location not found"));

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given maximum warehouses reached, When creating warehouse, Then throw IllegalArgumentException")
    void givenMaximumWarehousesReached_whenCreate_thenThrowException() {
        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("ROTTERDAM")).thenReturn(location);
        when(warehouseStore.countActiveByLocation("ROTTERDAM")).thenReturn(5L);

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given capacity exceeds location maximum, When creating warehouse, Then throw IllegalArgumentException")
    void givenCapacityExceedsLocationMaximum_whenCreate_thenThrowException() {
        warehouse.setCapacity(600);

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("ROTTERDAM")).thenReturn(location);
        when(warehouseStore.countActiveByLocation("ROTTERDAM")).thenReturn(2L);

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given stock exceeds warehouse capacity, When creating warehouse, Then throw IllegalArgumentException")
    void givenStockExceedsCapacity_whenCreate_thenThrowException() {
        warehouse.setStock(150);

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("ROTTERDAM")).thenReturn(location);
        when(warehouseStore.countActiveByLocation("ROTTERDAM")).thenReturn(2L);

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given non-positive capacity, When creating warehouse, Then throw IllegalArgumentException")
    void givenNonPositiveCapacity_whenCreate_thenThrowException() {
        warehouse.setCapacity(0);

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("ROTTERDAM")).thenReturn(location);
        when(warehouseStore.countActiveByLocation("ROTTERDAM")).thenReturn(2L);

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given negative stock, When creating warehouse, Then throw IllegalArgumentException")
    void givenNegativeStock_whenCreate_thenThrowException() {
        warehouse.setStock(-1);

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("ROTTERDAM")).thenReturn(location);
        when(warehouseStore.countActiveByLocation("ROTTERDAM")).thenReturn(2L);

        assertThrows(
                IllegalArgumentException.class,
                () -> createWarehouseUseCase.create(warehouse)
        );

        verify(warehouseStore, never()).create(any());
    }
}
