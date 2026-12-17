package com.fulfilment.application.monolith.relation;

        import com.fulfilment.application.monolith.products.Product;
        import com.fulfilment.application.monolith.stores.Store;
        import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
        import jakarta.persistence.Entity;
        import jakarta.persistence.FetchType;
        import jakarta.persistence.ManyToOne;
        import jakarta.persistence.JoinColumn;
        import jakarta.persistence.Table;
        import jakarta.persistence.UniqueConstraint;
        import io.quarkus.hibernate.orm.panache.PanacheEntity;

@Entity
@Table(
        name = "store_product_warehouse",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"store_id", "product_id", "warehouse_id"}
        )
)
public class StoreProductWarehouse extends PanacheEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    public Store store;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    public Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    public DbWarehouse warehouse;
}
