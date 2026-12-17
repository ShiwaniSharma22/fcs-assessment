package com.fulfilment.application.monolith.stores;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreServiceTest {

    @Mock
    StoreRepository storeRepository;

    @Mock
    LegacyStoreManagerGateway legacyStoreManagerGateway;

    @InjectMocks
    StoreService storeService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("Given stores exist, When fetching all stores, Then return all stores")
    void shouldReturnAllStores() {
        // Given
        Store store = new Store("Store A");
        when(storeRepository.get()).thenReturn(List.of(store));

        // When
        var result = storeService.get();

        // Then
        assertEquals(1, result.size());
        assertEquals("Store A", result.get(0).name);
        verify(storeRepository).get();
        verifyNoInteractions(legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a store exists, When fetching by ID, Then return the store")
    void shouldReturnStoreById() {
        // Given
        Long id = 1L;
        Store store = new Store("Store A");
        when(storeRepository.getSingle(id)).thenReturn(store);

        // When
        Store result = storeService.getSingle(id);

        // Then
        assertEquals("Store A", result.name);
        verify(storeRepository).getSingle(id);
        verifyNoInteractions(legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a store does not exist, When fetching by ID, Then throw NOT_FOUND exception")
    void shouldThrowExceptionWhenStoreDoesNotExist() {
        // Given
        Long id = 99L;
        when(storeRepository.getSingle(id)).thenReturn(null);

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.getSingle(id)
        );

        assertEquals(StoreException.ErrorType.NOT_FOUND, exception.getErrorType());
        verify(storeRepository).getSingle(id);
        verifyNoInteractions(legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a valid store, When creating it, Then persist and synchronise with legacy system")
    void shouldCreateStoreAndSynchroniseWithLegacySystem() {
        // Given
        Store store = new Store("Store A");
        Store savedStore = new Store("Store A");
        savedStore.id = 1L;

        when(storeRepository.create(store)).thenReturn(savedStore);

        // When
        Store result = storeService.create(store);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id);
        assertEquals("Store A", result.name);

        verify(storeRepository).create(store);
        verify(legacyStoreManagerGateway).createStoreOnLegacySystem(savedStore);
    }

    @Test
    @DisplayName("Given a null store, When creating it, Then throw INVALID_REQUEST")
    void shouldRejectNullStore() {
        // Given
        Store store = null;

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.create(store)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a store with an assigned ID, When creating it, Then throw INVALID_REQUEST")
    void shouldRejectStoreWithAssignedId() {
        // Given
        Store store = new Store("Store A");
        store.id = 1L;

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.create(store)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a valid store, When updating it, Then persist and synchronise with legacy system")
    void shouldUpdateStoreAndSynchroniseWithLegacySystem() {
        // Given
        Long id = 1L;
        Store updatedStore = new Store("Updated Store");
        updatedStore.quantityProductsInStock = 100;

        Store savedStore = new Store("Updated Store");
        savedStore.id = id;
        savedStore.quantityProductsInStock = 100;

        when(storeRepository.update(id, updatedStore)).thenReturn(savedStore);

        // When
        Store result = storeService.update(id, updatedStore);

        // Then
        assertNotNull(result);
        assertEquals(id, result.id);
        assertEquals("Updated Store", result.name);
        assertEquals(100, result.quantityProductsInStock);

        verify(storeRepository).update(id, updatedStore);
        verify(legacyStoreManagerGateway).updateStoreOnLegacySystem(savedStore);
    }

    @Test
    @DisplayName("Given a store does not exist, When updating it, Then throw NOT_FOUND")
    void shouldThrowExceptionWhenUpdatingNonExistingStore() {
        // Given
        Long id = 99L;
        Store updatedStore = new Store("Updated Store");

        when(storeRepository.update(id, updatedStore)).thenReturn(null);

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.update(id, updatedStore)
        );

        assertEquals(StoreException.ErrorType.NOT_FOUND, exception.getErrorType());
        verify(storeRepository).update(id, updatedStore);
        verifyNoInteractions(legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a null store, When updating it, Then throw INVALID_REQUEST")
    void shouldRejectNullStoreDuringUpdate() {
        // Given
        Long id = 1L;

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.update(id, null)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a store with a null name, When updating it, Then throw INVALID_REQUEST")
    void shouldRejectStoreWithNullNameDuringUpdate() {
        // Given
        Long id = 1L;
        Store updatedStore = new Store();
        updatedStore.name = null;

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.update(id, updatedStore)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given valid store fields, When partially updating a store, Then persist and synchronise with legacy system")
    void shouldPatchStoreAndSynchroniseWithLegacySystem() {
        // Given
        Long id = 1L;

        JsonNode updatedFields = objectMapper.createObjectNode()
                .put("name", "Patched Store")
                .put("quantityProductsInStock", 150);

        Store savedStore = new Store("Patched Store");
        savedStore.id = id;
        savedStore.quantityProductsInStock = 150;

        when(storeRepository.patch(id, updatedFields)).thenReturn(savedStore);

        // When
        Store result = storeService.patch(id, updatedFields);

        // Then
        assertNotNull(result);
        assertEquals(id, result.id);
        assertEquals("Patched Store", result.name);
        assertEquals(150, result.quantityProductsInStock);

        verify(storeRepository).patch(id, updatedFields);
        verify(legacyStoreManagerGateway).updateStoreOnLegacySystem(savedStore);
    }

    @Test
    @DisplayName("Given a store does not exist, When partially updating it, Then throw NOT_FOUND")
    void shouldThrowExceptionWhenPatchingNonExistingStore() {
        // Given
        Long id = 99L;
        JsonNode updatedFields = objectMapper.createObjectNode()
                .put("name", "Updated Store");

        when(storeRepository.patch(id, updatedFields)).thenReturn(null);

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.patch(id, updatedFields)
        );

        assertEquals(StoreException.ErrorType.NOT_FOUND, exception.getErrorType());
        verify(storeRepository).patch(id, updatedFields);
        verifyNoInteractions(legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a null PATCH request, When partially updating a store, Then throw INVALID_REQUEST")
    void shouldRejectNullPatchRequest() {
        // Given
        Long id = 1L;

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.patch(id, null)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a non-object PATCH request, When partially updating a store, Then throw INVALID_REQUEST")
    void shouldRejectNonObjectPatchRequest() {
        // Given
        Long id = 1L;
        JsonNode updatedFields = objectMapper.valueToTree("invalid");

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.patch(id, updatedFields)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given no supported fields, When partially updating a store, Then throw INVALID_REQUEST")
    void shouldRejectPatchWithoutSupportedFields() {
        // Given
        Long id = 1L;
        JsonNode updatedFields = objectMapper.createObjectNode()
                .put("unknownField", "value");

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.patch(id, updatedFields)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a null store name, When partially updating a store, Then throw INVALID_REQUEST")
    void shouldRejectNullNameInPatchRequest() {
        // Given
        Long id = 1L;
        JsonNode updatedFields = objectMapper.createObjectNode()
                .putNull("name");

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.patch(id, updatedFields)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given an invalid stock quantity, When partially updating a store, Then throw INVALID_REQUEST")
    void shouldRejectInvalidQuantityInPatchRequest() {
        // Given
        Long id = 1L;
        JsonNode updatedFields = objectMapper.createObjectNode()
                .put("quantityProductsInStock", "invalid");

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.patch(id, updatedFields)
        );

        assertEquals(StoreException.ErrorType.INVALID_REQUEST, exception.getErrorType());
        verifyNoInteractions(storeRepository, legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a store exists, When deleting it, Then delete the store successfully")
    void shouldDeleteStoreSuccessfully() {
        // Given
        Long id = 1L;
        when(storeRepository.delete(id)).thenReturn(true);

        // When
        assertDoesNotThrow(() -> storeService.delete(id));

        // Then
        verify(storeRepository).delete(id);
        verifyNoInteractions(legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given a store does not exist, When deleting it, Then throw NOT_FOUND")
    void shouldThrowExceptionWhenDeletingNonExistingStore() {
        // Given
        Long id = 99L;
        when(storeRepository.delete(id)).thenReturn(false);

        // When & Then
        StoreException exception = assertThrows(
                StoreException.class,
                () -> storeService.delete(id)
        );

        assertEquals(StoreException.ErrorType.NOT_FOUND, exception.getErrorType());
        verify(storeRepository).delete(id);
        verifyNoInteractions(legacyStoreManagerGateway);
    }

    @Test
    @DisplayName("Given legacy synchronisation fails, When creating a store, Then propagate the failure")
    void shouldPropagateLegacyGatewayFailureDuringCreation() {
        // Given
        Store store = new Store("Store A");
        Store savedStore = new Store("Store A");
        savedStore.id = 1L;

        when(storeRepository.create(store)).thenReturn(savedStore);

        doThrow(new IllegalStateException("Legacy system unavailable"))
                .when(legacyStoreManagerGateway)
                .createStoreOnLegacySystem(savedStore);

        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> storeService.create(store)
        );

        assertEquals("Legacy system unavailable", exception.getMessage());
        verify(storeRepository).create(store);
        verify(legacyStoreManagerGateway).createStoreOnLegacySystem(savedStore);
    }

}
