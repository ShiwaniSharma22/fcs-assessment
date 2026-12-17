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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ArchiveWarehouseUseCaseTest {
    @Mock
    WarehouseStore warehouseStore;

    @Mock
    LocationResolver locationResolver;

    @InjectMocks
    ArchiveWarehouseUseCase archiveWarehouseUseCase;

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

        location = new Location("ROTTERDAM", 5, 500);
    }

    @Test
    @DisplayName("Given an active warehouse, When archiving warehouse, Then warehouse is marked as archived")
    void givenActiveWarehouse_whenArchive_thenWarehouseIsMarkedAsArchived() {
        Warehouse warehouseToArchive = new Warehouse();
        warehouseToArchive.setBusinessUnitCode("BU001");

        when(warehouseStore.findByBusinessUnitCode("BU001"))
                .thenReturn(oldWarehouse);

        archiveWarehouseUseCase.archive(warehouseToArchive);

        assertNotNull(oldWarehouse.getArchivedAt());

        verify(warehouseStore).update(oldWarehouse);
    }

    @Test
    @DisplayName("Given a non-existing warehouse, When archiving warehouse, Then throw IllegalArgumentException")
    void givenNonExistingWarehouse_whenArchive_thenThrowException() {
        Warehouse warehouseToArchive = new Warehouse();
        warehouseToArchive.setBusinessUnitCode("BU999");

        when(warehouseStore.findByBusinessUnitCode("BU999"))
                .thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> archiveWarehouseUseCase.archive(warehouseToArchive)
        );

        verify(warehouseStore, never()).update(any());
    }

    @Test
    @DisplayName("Given null warehouse, When archiving warehouse, Then throw IllegalArgumentException")
    void givenNullWarehouse_whenArchive_thenThrowException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> archiveWarehouseUseCase.archive(null)
        );

        verifyNoInteractions(warehouseStore);
    }

    @Test
    @DisplayName("Given missing business unit code, When archiving warehouse, Then throw IllegalArgumentException")
    void givenMissingBusinessUnitCode_whenArchive_thenThrowException() {
        Warehouse warehouseToArchive = new Warehouse();

        assertThrows(
                IllegalArgumentException.class,
                () -> archiveWarehouseUseCase.archive(warehouseToArchive)
        );

        verifyNoInteractions(warehouseStore);
    }
}
