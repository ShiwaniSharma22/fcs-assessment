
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
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReplaceWarehouseUseCaseTest {

    @Mock
    WarehouseStore warehouseStore;

    @Mock
    LocationResolver locationResolver;

    @InjectMocks
    ReplaceWarehouseUseCase replaceWarehouseUseCase;

    private Warehouse oldWarehouse;
    private Warehouse newWarehouse;
    private Location location;

    @BeforeEach
    void setUp() {
        oldWarehouse = new Warehouse();
        oldWarehouse.setBusinessUnitCode("BU001");
        oldWarehouse.setLocation("ROTTERDAM");
        oldWarehouse.setCapacity(100);
        oldWarehouse.setStock(50);

        newWarehouse = new Warehouse();
        newWarehouse.setBusinessUnitCode("BU001");
        newWarehouse.setLocation("ROTTERDAM");
        newWarehouse.setCapacity(150);
        newWarehouse.setStock(50);

        location = new Location("ROTTERDAM", 5, 500);
    }


    @Test
    @DisplayName("Given valid replacement data, When replacing warehouse, Then archive old warehouse and create new warehouse")
    void givenValidReplacement_whenReplace_thenArchiveOldAndCreateNew() {
        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);
        when(locationResolver.resolveByIdentifier("ROTTERDAM"))
                .thenReturn(location);
        when(warehouseStore.countActiveByLocation("ROTTERDAM"))
                .thenReturn(1L);

        replaceWarehouseUseCase.replace("BU001", newWarehouse);

        assertNotNull(oldWarehouse.getArchivedAt());
        assertNotNull(newWarehouse.getCreatedAt());
        assertNull(newWarehouse.getArchivedAt());

        InOrder inOrder = inOrder(warehouseStore);
        inOrder.verify(warehouseStore).update(oldWarehouse);
        inOrder.verify(warehouseStore).create(newWarehouse);
    }

    @Test
    @DisplayName("Given non-existing warehouse, When replacing warehouse, Then throw IllegalArgumentException")
    void givenNonExistingWarehouse_whenReplace_thenThrowException() {
        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
        verifyNoInteractions(locationResolver);
    }

    @Test
    @DisplayName("Given null replacement warehouse, When replacing warehouse, Then throw IllegalArgumentException")
    void givenNullReplacement_whenReplace_thenThrowException() {
        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", null)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
        verifyNoInteractions(locationResolver);
    }

    @Test
    @DisplayName("Given different business unit code, When replacing warehouse, Then throw IllegalArgumentException")
    void givenDifferentBusinessUnitCode_whenReplace_thenThrowException() {
        newWarehouse.setBusinessUnitCode("BU002");

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given mismatched stock, When replacing warehouse, Then throw IllegalArgumentException")
    void givenMismatchedStock_whenReplace_thenThrowException() {
        newWarehouse.setStock(40);

        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given insufficient replacement capacity, When replacing warehouse, Then throw IllegalArgumentException")
    void givenInsufficientCapacity_whenReplace_thenThrowException() {
        newWarehouse.setCapacity(40);

        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given an invalid location, When replacing warehouse, Then throw IllegalArgumentException")
    void givenInvalidLocation_whenReplace_thenThrowException() {
        newWarehouse.setLocation("UNKNOWN");

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given capacity above location maximum, When replacing warehouse, Then throw IllegalArgumentException")
    void givenCapacityAboveLocationMaximum_whenReplace_thenThrowException() {
        newWarehouse.setCapacity(600);

        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);
        when(locationResolver.resolveByIdentifier("ROTTERDAM"))
                .thenReturn(location);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given replacement location at maximum capacity, When replacing warehouse, Then throw IllegalArgumentException")
    void givenReplacementLocationAtMaximum_whenReplace_thenThrowException() {
        newWarehouse.setLocation("AMSTERDAM");

        Location amsterdam = new Location("AMSTERDAM", 5, 500);

        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given location at maximum warehouses, When replacing warehouse at same location, Then replacement is allowed")
    void givenLocationAtMaximum_whenReplaceAtSameLocation_thenReplacementSucceeds() {
        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);
        when(locationResolver.resolveByIdentifier("ROTTERDAM"))
                .thenReturn(location);
        when(warehouseStore.countActiveByLocation("ROTTERDAM"))
                .thenReturn(5L);

        replaceWarehouseUseCase.replace("BU001", newWarehouse);

        assertNotNull(oldWarehouse.getArchivedAt());
        assertNotNull(newWarehouse.getCreatedAt());

        verify(warehouseStore).update(oldWarehouse);
        verify(warehouseStore).create(newWarehouse);
    }

    @Test
    @DisplayName("Given existing warehouse with negative stock, When replacing warehouse, Then throw IllegalArgumentException")
    void givenExistingWarehouseWithNegativeStock_whenReplace_thenThrowException() {
        oldWarehouse.setStock(-10);

        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given non-positive replacement capacity, When replacing warehouse, Then throw IllegalArgumentException")
    void givenNonPositiveCapacity_whenReplace_thenThrowException() {
        newWarehouse.setCapacity(0);

        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    @DisplayName("Given a different replacement location, When replacing warehouse, Then throw IllegalArgumentException")
    void givenDifferentReplacementLocation_whenReplace_thenThrowException() {
        newWarehouse.setLocation("AMSTERDAM");

        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);

        assertThrows(
                IllegalArgumentException.class,
                () -> replaceWarehouseUseCase.replace("BU001", newWarehouse)
        );

        verify(warehouseStore, never()).update(any());
        verify(warehouseStore, never()).create(any());
        verifyNoInteractions(locationResolver);
    }
}
