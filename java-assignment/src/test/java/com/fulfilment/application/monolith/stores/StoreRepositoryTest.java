package com.fulfilment.application.monolith.stores;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class StoreRepositoryTest {

    @Inject
    StoreRepository storeRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void cleanUp() {
        storeRepository.get().forEach(store ->
                storeRepository.delete(store.id));
    }

    @Test
    @DisplayName("Given multiple stores exist, When fetching all stores, Then return stores sorted by name")
    void shouldReturnAllStoresSortedByName() {
        // Given
        storeRepository.create(new Store("Store B"));
        storeRepository.create(new Store("Store A"));

        // When
        var result = storeRepository.get();

        // Then
        assertEquals(2, result.size());
        assertEquals("Store A", result.get(0).name);
        assertEquals("Store B", result.get(1).name);
    }

    @Test
    @DisplayName("Given a store exists, When fetching by ID, Then return the store")
    void shouldReturnStoreById() {
        // Given
        Store store = storeRepository.create(new Store("Store A"));

        // When
        Store result = storeRepository.getSingle(store.id);

        // Then
        assertNotNull(result);
        assertEquals("Store A", result.name);
    }

    @Test
    @DisplayName("Given a store does not exist, When fetching by ID, Then return null")
    void shouldReturnNullWhenStoreDoesNotExist() {
        // Given
        Long id = Long.MAX_VALUE;

        // When
        Store result = storeRepository.getSingle(id);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("Given a valid store, When creating it, Then persist the store")
    void shouldCreateStore() {
        // Given
        Store store = new Store("Store A");
        store.quantityProductsInStock = 100;

        // When
        Store result = storeRepository.create(store);

        // Then
        assertNotNull(result.id);

        Store persistedStore = storeRepository.getSingle(result.id);
        assertNotNull(persistedStore);
        assertEquals("Store A", persistedStore.name);
        assertEquals(100, persistedStore.quantityProductsInStock);
    }

    @Test
    @DisplayName("Given a store exists, When updating it, Then persist the updated fields")
    void shouldUpdateStore() {
        // Given
        Store store = new Store("Store A");
        store.quantityProductsInStock = 50;
        Store persistedStore = storeRepository.create(store);

        Store updatedStore = new Store("Updated Store");
        updatedStore.quantityProductsInStock = 100;

        // When
        Store result = storeRepository.update(persistedStore.id, updatedStore);

        // Then
        assertNotNull(result);
        assertEquals("Updated Store", result.name);
        assertEquals(100, result.quantityProductsInStock);

        Store fetchedStore = storeRepository.getSingle(persistedStore.id);
        assertEquals("Updated Store", fetchedStore.name);
        assertEquals(100, fetchedStore.quantityProductsInStock);
    }

    @Test
    @DisplayName("Given a store does not exist, When updating it, Then return null")
    void shouldReturnNullWhenUpdatingNonExistingStore() {
        // Given
        Store updatedStore = new Store("Updated Store");

        // When
        Store result = storeRepository.update(Long.MAX_VALUE, updatedStore);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("Given a store exists, When patching its name, Then update only the name")
    void shouldPatchStoreName() throws Exception {
        // Given
        Store store = new Store("Store A");
        store.quantityProductsInStock = 100;
        Store persistedStore = storeRepository.create(store);

        JsonNode patch = objectMapper.createObjectNode()
                .put("name", "Patched Store");

        // When
        Store result = storeRepository.patch(persistedStore.id, patch);

        // Then
        assertEquals("Patched Store", result.name);
        assertEquals(100, result.quantityProductsInStock);
    }

    @Test
    @DisplayName("Given a store exists, When patching its stock quantity, Then update only the quantity")
    void shouldPatchStoreQuantity() {
        // Given
        Store store = new Store("Store A");
        store.quantityProductsInStock = 100;
        Store persistedStore = storeRepository.create(store);

        JsonNode patch = objectMapper.createObjectNode()
                .put("quantityProductsInStock", 150);

        // When
        Store result = storeRepository.patch(persistedStore.id, patch);

        // Then
        assertEquals("Store A", result.name);
        assertEquals(150, result.quantityProductsInStock);
    }

    @Test
    @DisplayName("Given a store does not exist, When patching it, Then return null")
    void shouldReturnNullWhenPatchingNonExistingStore() {
        // Given
        JsonNode patch = objectMapper.createObjectNode()
                .put("name", "Patched Store");

        // When
        Store result = storeRepository.patch(Long.MAX_VALUE, patch);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("Given a store exists, When deleting it, Then remove it from the database")
    void shouldDeleteStore() {
        // Given
        Store store = storeRepository.create(new Store("Store A"));

        // When
        boolean result = storeRepository.delete(store.id);

        // Then
        assertTrue(result);
        assertNull(storeRepository.getSingle(store.id));
    }

    @Test
    @DisplayName("Given a store does not exist, When deleting it, Then return false")
    void shouldReturnFalseWhenDeletingNonExistingStore() {
        // Given
        Long id = Long.MAX_VALUE;

        // When
        boolean result = storeRepository.delete(id);

        // Then
        assertFalse(result);
    }
}

