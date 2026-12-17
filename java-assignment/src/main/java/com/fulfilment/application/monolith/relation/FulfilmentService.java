
package com.fulfilment.application.monolith.relation;


import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class FulfilmentService {

    @Inject
    StoreProductWarehouseRepository repository;

    @Transactional
    public void assign(Store store, Product product, DbWarehouse warehouse) {

        if (store == null || product == null || warehouse == null) {
            throw new IllegalArgumentException(
                    "Store, product and warehouse are required.");
        }

        if (warehouse.archivedAt != null) {
            throw new IllegalArgumentException(
                    "An archived warehouse cannot fulfil products.");
        }

        boolean alreadyAssigned = repository.count(
                "store.id = ?1 and product.id = ?2 and warehouse.id = ?3",
                store.id, product.id, warehouse.id) > 0;

        if (alreadyAssigned) {
            return;
        }

        if (repository.countWarehousesForStoreAndProduct(
                store.id, product.id) >= 2) {
            throw new IllegalArgumentException(
                    "A product can be fulfilled by a maximum of 2 warehouses per store.");
        }

        if (repository.countWarehousesForStore(store.id) >= 3) {
            throw new IllegalArgumentException(
                    "A store can be fulfilled by a maximum of 3 warehouses.");
        }

        if (repository.countProductsForWarehouse(warehouse.id) >= 5) {
            throw new IllegalArgumentException(
                    "A warehouse can store a maximum of 5 different products.");
        }

        StoreProductWarehouse assignment = new StoreProductWarehouse();
        assignment.store = store;
        assignment.product = product;
        assignment.warehouse = warehouse;

        repository.persist(assignment);
    }
}
