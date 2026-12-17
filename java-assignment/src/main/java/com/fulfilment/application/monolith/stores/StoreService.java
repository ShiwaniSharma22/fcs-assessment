
package com.fulfilment.application.monolith.stores;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@ApplicationScoped
public class StoreService {

    @Inject
    StoreRepository storeRepository;

    @Inject
    LegacyStoreManagerGateway legacyStoreManagerGateway;

    public List<Store> get() {
        return storeRepository.get();
    }

    public Store getSingle(Long id) {
        Store store = storeRepository.getSingle(id);

        if (store == null) {
            throw new StoreException(
                    StoreException.ErrorType.NOT_FOUND,
                    "Store with id " + id + " does not exist.");
        }

        return store;
    }

    public Store create(Store store) {
        if (store == null) {
            throw new StoreException(
                    StoreException.ErrorType.INVALID_REQUEST,
                    "Store request cannot be null.");
        }

        if (store.id != null) {
            throw new StoreException(
                    StoreException.ErrorType.INVALID_REQUEST,
                    "Id was invalidly set on request.");
        }

        Store savedStore = storeRepository.create(store);

        legacyStoreManagerGateway.createStoreOnLegacySystem(savedStore);

        log.info("Store created and synchronised with legacy system. Store: {}",
                savedStore.name);

        return savedStore;
    }

    public Store update(Long id, Store updatedStore) {
        if (updatedStore == null || updatedStore.name == null) {
            throw new StoreException(
                    StoreException.ErrorType.INVALID_REQUEST,
                    "Store Name was not set on request.");
        }

        Store savedStore = storeRepository.update(id, updatedStore);

        if (savedStore == null) {
            throw new StoreException(
                    StoreException.ErrorType.NOT_FOUND,
                    "Store with id " + id + " does not exist.");
        }

        legacyStoreManagerGateway.updateStoreOnLegacySystem(savedStore);

        log.info("Store updated and synchronised with legacy system. Store ID: {}", id);

        return savedStore;
    }

    public Store patch(Long id, JsonNode updatedStore) {

        if (updatedStore == null || !updatedStore.isObject()) {
            throw new StoreException(
                    StoreException.ErrorType.INVALID_REQUEST,
                    "Store update request must be a valid JSON object.");
        }

        if (!updatedStore.has("name")
                && !updatedStore.has("quantityProductsInStock")) {
            throw new StoreException(
                    StoreException.ErrorType.INVALID_REQUEST,
                    "At least one valid Store field must be provided.");
        }

        if (updatedStore.has("name")
                && !updatedStore.get("name").isTextual()) {
            throw new StoreException(
                    StoreException.ErrorType.INVALID_REQUEST,
                    "Store name must be a non-null string.");
        }

        if (updatedStore.has("quantityProductsInStock")
                && (!updatedStore.get("quantityProductsInStock").isIntegralNumber()
                || !updatedStore.get("quantityProductsInStock").canConvertToInt())) {
            throw new StoreException(
                    StoreException.ErrorType.INVALID_REQUEST,
                    "Quantity of products in stock must be a valid integer.");
        }

        Store savedStore = storeRepository.patch(id, updatedStore);

        if (savedStore == null) {
            throw new StoreException(
                    StoreException.ErrorType.NOT_FOUND,
                    "Store with id " + id + " does not exist.");
        }

        legacyStoreManagerGateway.updateStoreOnLegacySystem(savedStore);

        log.info("Store partially updated and synchronised with legacy system. Store ID: {}", id);

        return savedStore;
    }

    public void delete(Long id) {
        boolean deleted = storeRepository.delete(id);

        if (!deleted) {
            throw new StoreException(
                    StoreException.ErrorType.NOT_FOUND,
                    "Store with id " + id + " does not exist.");
        }

        log.info("Store deleted successfully. Store ID: {}", id);
    }
}
