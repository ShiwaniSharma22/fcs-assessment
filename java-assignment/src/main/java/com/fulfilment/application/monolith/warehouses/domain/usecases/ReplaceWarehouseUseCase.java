
package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(
          WarehouseStore warehouseStore,
          LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  @Transactional
  public void replace(String businessUnitCode, Warehouse newWarehouse) {

    // 1. Validate businessUnitCode
    if (businessUnitCode == null || businessUnitCode.isBlank()) {
      log.warn("Cannot replace warehouse: business unit code is missing");
      throw new IllegalArgumentException("Business Unit Code is required");
    }

    log.info("Replacing warehouse with business unit code: {}", businessUnitCode);

    // 2. Validate existing active warehouse
    Warehouse oldWarehouse =
            warehouseStore.findByBusinessUnitCode(businessUnitCode);

    if (oldWarehouse == null) {
      log.warn("Active warehouse not found for replacement: {}", businessUnitCode);
      throw new IllegalArgumentException(
              "Active warehouse not found: " + businessUnitCode);
    }

    if (oldWarehouse.getStock() == null) {
      log.warn("Cannot replace warehouse {}: existing stock is missing", businessUnitCode);
      throw new IllegalArgumentException("Existing warehouse stock is missing");
    }

    // 3. Validate the replacement warehouse
    if (newWarehouse == null) {
      log.warn("Cannot replace warehouse {}: replacement data is missing", businessUnitCode);
      throw new IllegalArgumentException("Replacement warehouse is required");
    }

    if (!businessUnitCode.equals(newWarehouse.getBusinessUnitCode())) {
      log.warn("Cannot replace warehouse {}: replacement uses a different business unit code",
              businessUnitCode);
      throw new IllegalArgumentException(
              "Replacement warehouse must use the same Business Unit Code");
    }

    if (!oldWarehouse.getLocation().equals(newWarehouse.getLocation())) {
      log.warn("Cannot replace warehouse {}: location mismatch", businessUnitCode);
      throw new IllegalArgumentException(
              "Replacement warehouse must have the same location as the existing warehouse");
    }

    // 4. Validate stock and capacity
    if (newWarehouse.getStock() == null ||
            !newWarehouse.getStock().equals(oldWarehouse.getStock())) {
      log.warn("Cannot replace warehouse {}: replacement stock does not match existing stock",
              businessUnitCode);
      throw new IllegalArgumentException(
              "Replacement warehouse stock must match the existing warehouse stock");
    }

    if (newWarehouse.getCapacity() == null ||
            newWarehouse.getCapacity() < oldWarehouse.getStock()) {
      log.warn("Cannot replace warehouse {}: replacement capacity cannot accommodate existing stock",
              businessUnitCode);
      throw new IllegalArgumentException(
              "Replacement warehouse capacity cannot accommodate existing stock");
    }

    // 5. Validate the replacement location
    Location location =
            locationResolver.resolveByIdentifier(newWarehouse.getLocation());

    if (newWarehouse.getCapacity() <= 0 ||
            newWarehouse.getCapacity() > location.maxCapacity) {
      log.warn("Cannot replace warehouse {}: invalid replacement capacity {}",
              businessUnitCode, newWarehouse.getCapacity());
      throw new IllegalArgumentException(
              "Warehouse capacity exceeds the location's permitted capacity");
    }

    if (newWarehouse.getStock() < 0 ||
            newWarehouse.getStock() > newWarehouse.getCapacity()) {
      log.warn("Cannot replace warehouse {}: invalid replacement stock {}",
              businessUnitCode, newWarehouse.getStock());
      throw new IllegalArgumentException(
              "Warehouse stock must be between zero and its capacity");
    }

    long activeWarehouses =
            warehouseStore.countActiveByLocation(newWarehouse.getLocation());

    long effectiveActiveWarehouses = activeWarehouses - 1;

    if (effectiveActiveWarehouses >= location.maxNumberOfWarehouses) {
      log.warn("Cannot replace warehouse {}: maximum warehouse count reached at location {}",
              businessUnitCode, newWarehouse.getLocation());
      throw new IllegalArgumentException(
              "Maximum number of warehouses reached at this location");
    }

    // 6. Archive the old warehouse
    oldWarehouse.setArchivedAt(LocalDateTime.now());
    warehouseStore.update(oldWarehouse);

    // 7. Create the replacement warehouse
    newWarehouse.setCreatedAt(LocalDateTime.now());
    newWarehouse.setArchivedAt(null);

    warehouseStore.create(newWarehouse);

    log.info("Successfully replaced warehouse: {}", businessUnitCode);
  }
}