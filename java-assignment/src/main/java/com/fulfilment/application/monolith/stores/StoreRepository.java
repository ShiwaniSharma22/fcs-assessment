
package com.fulfilment.application.monolith.stores;

import com.fasterxml.jackson.databind.JsonNode;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@ApplicationScoped
public class StoreRepository implements PanacheRepository<Store> {

    public List<Store> get() {
        log.debug("Fetching all stores");
        return listAll(Sort.by("name"));
    }

    public Store getSingle(Long id) {
        log.debug("Fetching store with id: {}", id);
        return findById(id);
    }

    @Transactional
    public Store create(Store store) {
        persist(store);
        log.debug("Persisted store: {}", store.name);
        return store;
    }

    @Transactional
    public Store update(Long id, Store updatedStore) {
        Store entity = findById(id);

        if (entity == null) {
            return null;
        }

        entity.name = updatedStore.name;
        entity.quantityProductsInStock =
                updatedStore.quantityProductsInStock;

        log.debug("Updated store with id: {}", id);
        return entity;
    }

    @Transactional
    public Store patch(Long id, JsonNode updatedStore) {
        Store entity = findById(id);

        if (entity == null) {
            return null;
        }

        if (updatedStore.has("name")
                && !updatedStore.get("name").isNull()) {
            entity.name = updatedStore.get("name").asText();
        }

        if (updatedStore.has("quantityProductsInStock")
                && updatedStore.get("quantityProductsInStock").isIntegralNumber()
                && updatedStore.get("quantityProductsInStock").canConvertToInt()) {
            entity.quantityProductsInStock =
                    updatedStore.get("quantityProductsInStock").asInt();
        }

        log.debug("Partially updated store with id: {}", id);
        return entity;
    }

    @Transactional
    public boolean delete(Long id) {
        Store entity = findById(id);

        if (entity == null) {
            return false;
        }

        delete(entity);
        log.debug("Deleted store with id: {}", id);
        return true;
    }
}
