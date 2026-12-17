
package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(
          WarehouseStore warehouseStore,
          LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  @Transactional
  public void create(Warehouse warehouse) {

    // 1. Validate warehouse
    if (warehouse == null) {
      log.warn("Cannot create warehouse: warehouse data is missing");
      throw new IllegalArgumentException("Warehouse data is required");
    }

    // 2. Validate mandatory fields
    if (warehouse.getBusinessUnitCode() == null
            || warehouse.getBusinessUnitCode().isBlank()) {
      log.warn("Cannot create warehouse: business unit code is missing");
      throw new IllegalArgumentException("Business Unit Code is required");
    }

    String businessUnitCode = warehouse.getBusinessUnitCode();

    if (warehouse.getLocation() == null
            || warehouse.getLocation().isBlank()) {
      log.warn("Cannot create warehouse {}: location is missing", businessUnitCode);
      throw new IllegalArgumentException("Location is required");
    }

    if (warehouse.getCapacity() == null
            || warehouse.getStock() == null) {
      log.warn("Cannot create warehouse {}: capacity or stock is missing", businessUnitCode);
      throw new IllegalArgumentException("Capacity and stock are required");
    }

    log.info("Creating warehouse with business unit code: {}", businessUnitCode);

    // 3. Verify Business Unit Code uniqueness
    if (warehouseStore.findByBusinessUnitCode(businessUnitCode) != null) {
      log.warn("Cannot create warehouse: business unit code {} already exists", businessUnitCode);
      throw new IllegalArgumentException("Business Unit Code already exists");
    }

    // 4. Validate location
    Location location = locationResolver.resolveByIdentifier(warehouse.getLocation());

    // 5. Check maximum number of warehouses
    if (warehouseStore.countActiveByLocation(warehouse.getLocation())
            >= location.maxNumberOfWarehouses) {
      log.warn("Cannot create warehouse {}: maximum warehouse count reached at location {}",
              businessUnitCode, warehouse.getLocation());
      throw new IllegalArgumentException(
              "Maximum number of warehouses reached for this location");
    }

    // 6. Validate capacity
    if (warehouse.getCapacity() <= 0
            || warehouse.getCapacity() > location.maxCapacity) {
      log.warn("Cannot create warehouse {}: invalid capacity {}",
              businessUnitCode, warehouse.getCapacity());
      throw new IllegalArgumentException(
              "Warehouse capacity must be positive and cannot exceed location limits");
    }

    // 7. Validate stock
    if (warehouse.getStock() < 0
            || warehouse.getStock() > warehouse.getCapacity()) {
      log.warn("Cannot create warehouse {}: invalid stock {}",
              businessUnitCode, warehouse.getStock());
      throw new IllegalArgumentException(
              "Warehouse capacity cannot accommodate the informed stock");
    }

    // 8. Set timestamps
    warehouse.setCreatedAt(LocalDateTime.now());
    warehouse.setArchivedAt(null);

    // 9. Persist warehouse
    warehouseStore.create(warehouse);

    log.info("Successfully created warehouse: {}", businessUnitCode);
  }
}
