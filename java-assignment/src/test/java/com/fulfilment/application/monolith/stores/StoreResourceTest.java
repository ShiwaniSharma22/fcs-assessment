
package com.fulfilment.application.monolith.stores;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

@QuarkusTest
class StoreResourceTest {

    @InjectMock
    StoreService storeService;

    @Test
    @DisplayName("Given stores exist, When requesting GET stores, Then return all stores")
    void shouldReturnAllStores() {
        // Given
        Store store = new Store("Store A");
        store.id = 1L;

        when(storeService.get()).thenReturn(List.of(store));

        // When & Then
        given()
                .when()
                .get("/store")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].name", is("Store A"));

        verify(storeService).get();
    }

    @Test
    @DisplayName("Given a store exists, When requesting GET by ID, Then return the store")
    void shouldReturnStoreById() {
        // Given
        Store store = new Store("Store A");
        store.id = 1L;

        when(storeService.getSingle(1L)).thenReturn(store);

        // When & Then
        given()
                .when()
                .get("/store/1")
                .then()
                .statusCode(200)
                .body("name", is("Store A"));

        verify(storeService).getSingle(1L);
    }

    @Test
    @DisplayName("Given a store does not exist, When requesting GET by ID, Then return an error")
    void shouldReturnErrorWhenStoreDoesNotExist() {
        // Given
        when(storeService.getSingle(99L)).thenThrow(
                new StoreException(
                        StoreException.ErrorType.NOT_FOUND,
                        "Store with id 99 does not exist."
                )
        );

        // When & Then
        given()
                .when()
                .get("/store/99")
                .then()
                .statusCode(404);

        verify(storeService).getSingle(99L);
    }

    @Test
    @DisplayName("Given a valid store, When requesting POST, Then create the store and return 201")
    void shouldCreateStore() {
        // Given
        Store request = new Store("Store A");
        Store created = new Store("Store A");
        created.id = 1L;

        when(storeService.create(any())).thenReturn(created);

        // When & Then
        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .body("name", is("Store A"));

        verify(storeService).create(any());
    }

    @Test
    @DisplayName("Given a valid store, When requesting PUT, Then update the store and return 200")
    void shouldUpdateStore() {
        // Given
        Store request = new Store("Updated Store");
        Store updated = new Store("Updated Store");
        updated.id = 1L;

        when(storeService.update(eq(1L), any())).thenReturn(updated);

        // When & Then
        given()
                .contentType("application/json")
                .body(request)
                .when()
                .put("/store/1")
                .then()
                .statusCode(200)
                .body("name", is("Updated Store"));

        verify(storeService).update(eq(1L), any());
    }

    @Test
    @DisplayName("Given valid fields, When requesting PATCH, Then partially update the store and return 200")
    void shouldPatchStore() {
        // Given
        Store updated = new Store("Patched Store");
        updated.id = 1L;

        when(storeService.patch(eq(1L), any())).thenReturn(updated);

        // When & Then
        given()
                .contentType("application/json")
                .body("{\"name\":\"Patched Store\"}")
                .when()
                .patch("/store/1")
                .then()
                .statusCode(200)
                .body("name", is("Patched Store"));

        verify(storeService).patch(eq(1L), any());
    }

    @Test
    @DisplayName("Given a store exists, When requesting DELETE, Then delete the store and return 204")
    void shouldDeleteStore() {
        // Given
        doNothing().when(storeService).delete(1L);

        // When & Then
        given()
                .when()
                .delete("/store/1")
                .then()
                .statusCode(204);

        verify(storeService).delete(1L);
    }
}
