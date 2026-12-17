package com.fulfilment.application.monolith.relation;

import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FulfilmentServiceTest {

    @Mock
    StoreProductWarehouseRepository repository;

    @InjectMocks
    FulfilmentService fulfilmentService;

    Store store;
    Product product;
    DbWarehouse warehouse;

    @BeforeEach
    void setUp() {
        store = new Store("Store A");
        store.id = 1L;

        product = new Product("Product A");
        product.id = 1L;

        warehouse = new DbWarehouse();
        warehouse.id = 1L;
    }

    @Test
    @DisplayName("Given valid entities When assigning fulfilment Then assignment is persisted")
    void shouldAssignFulfilment() {
        when(repository.count(anyString(), any(), any(), any())).thenReturn(0L);
        when(repository.countWarehousesForStoreAndProduct(1L, 1L)).thenReturn(0L);
        when(repository.countWarehousesForStore(1L)).thenReturn(0L);
        when(repository.countProductsForWarehouse(1L)).thenReturn(0L);

        assertDoesNotThrow(() ->
                fulfilmentService.assign(store, product, warehouse));

        verify(repository).persist(any(StoreProductWarehouse.class));
    }

    @Test
    @DisplayName("Given a missing entity When assigning fulfilment Then reject the request")
    void shouldRejectMissingEntities() {
        assertThrows(IllegalArgumentException.class,
                () -> fulfilmentService.assign(null, product, warehouse));

        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Given an archived warehouse When assigning fulfilment Then reject the request")
    void shouldRejectArchivedWarehouse() {
        warehouse.archivedAt = java.time.LocalDateTime.now();

        assertThrows(IllegalArgumentException.class,
                () -> fulfilmentService.assign(store, product, warehouse));

        verify(repository, never()).persist((StoreProductWarehouse) any());
    }

    @Test
    @DisplayName("Given an existing assignment When assigning again Then do not create a duplicate")
    void shouldIgnoreDuplicateAssignment() {
        when(repository.count(anyString(), any(), any(), any())).thenReturn(1L);

        assertDoesNotThrow(() ->
                fulfilmentService.assign(store, product, warehouse));

        verify(repository, never()).persist((StoreProductWarehouse) any());
    }

    @Test
    @DisplayName("Given a product already assigned to two warehouses When assigning another Then reject the request")
    void shouldEnforceProductWarehouseLimit() {
        when(repository.count(anyString(), any(), any(), any())).thenReturn(0L);
        when(repository.countWarehousesForStoreAndProduct(1L, 1L)).thenReturn(2L);

        assertThrows(IllegalArgumentException.class,
                () -> fulfilmentService.assign(store, product, warehouse));

        verify(repository, never()).persist((StoreProductWarehouse) any());
    }

    @Test
    @DisplayName("Given a store already assigned to three warehouses When assigning another Then reject the request")
    void shouldEnforceStoreWarehouseLimit() {
        when(repository.count(anyString(), any(), any(), any())).thenReturn(0L);
        when(repository.countWarehousesForStoreAndProduct(1L, 1L)).thenReturn(1L);
        when(repository.countWarehousesForStore(1L)).thenReturn(3L);

        assertThrows(IllegalArgumentException.class,
                () -> fulfilmentService.assign(store, product, warehouse));

        verify(repository, never()).persist((StoreProductWarehouse) any());
    }

    @Test
    @DisplayName("Given a warehouse storing five products When assigning another Then reject the request")
    void shouldEnforceWarehouseProductLimit() {
        when(repository.count(anyString(), any(), any(), any())).thenReturn(0L);
        when(repository.countWarehousesForStoreAndProduct(1L, 1L)).thenReturn(1L);
        when(repository.countWarehousesForStore(1L)).thenReturn(2L);
        when(repository.countProductsForWarehouse(1L)).thenReturn(5L);

        assertThrows(IllegalArgumentException.class,
                () -> fulfilmentService.assign(store, product, warehouse));

        verify(repository, never()).persist((StoreProductWarehouse) any());
    }
}
