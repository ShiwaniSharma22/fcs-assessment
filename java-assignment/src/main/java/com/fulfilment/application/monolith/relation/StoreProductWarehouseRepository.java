
package com.fulfilment.application.monolith.relation;

import jakarta.enterprise.context.ApplicationScoped;
import io.quarkus.hibernate.orm.panache.PanacheRepository;

@ApplicationScoped
public class StoreProductWarehouseRepository
        implements PanacheRepository<StoreProductWarehouse> {

    public long countWarehousesForStoreAndProduct(Long storeId, Long productId) {
        return getEntityManager()
                .createQuery("""
                    SELECT COUNT(DISTINCT allocation.warehouse.id)
                    FROM StoreProductWarehouse allocation
                    WHERE allocation.store.id = :storeId
                      AND allocation.product.id = :productId
                      AND allocation.warehouse.archivedAt IS NULL
                    """, Long.class)
                .setParameter("storeId", storeId)
                .setParameter("productId", productId)
                .getSingleResult();
    }

    public long countWarehousesForStore(Long storeId) {
        return getEntityManager()
                .createQuery("""
                    SELECT COUNT(DISTINCT allocation.warehouse.id)
                    FROM StoreProductWarehouse allocation
                    WHERE allocation.store.id = :storeId
                      AND allocation.warehouse.archivedAt IS NULL
                    """, Long.class)
                .setParameter("storeId", storeId)
                .getSingleResult();
    }

    public long countProductsForWarehouse(Long warehouseId) {
        return getEntityManager()
                .createQuery("""
                    SELECT COUNT(DISTINCT allocation.product.id)
                    FROM StoreProductWarehouse allocation
                    WHERE allocation.warehouse.id = :warehouseId
                      AND allocation.warehouse.archivedAt IS NULL
                    """, Long.class)
                .setParameter("warehouseId", warehouseId)
                .getSingleResult();
    }
}
