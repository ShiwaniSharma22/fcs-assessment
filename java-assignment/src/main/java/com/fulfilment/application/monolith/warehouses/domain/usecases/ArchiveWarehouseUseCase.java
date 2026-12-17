
package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
@ApplicationScoped
public class ArchiveWarehouseUseCase implements ArchiveWarehouseOperation {

  private final WarehouseStore warehouseStore;

  public ArchiveWarehouseUseCase(WarehouseStore warehouseStore) {
    this.warehouseStore = warehouseStore;
  }

  @Override
  @Transactional
  public void archive(Warehouse warehouse) {

    // 1. Validate warehouse and its business unit code
    if (warehouse == null
            || warehouse.getBusinessUnitCode() == null
            || warehouse.getBusinessUnitCode().isBlank()) {
      log.warn("Cannot archive warehouse: business unit code is missing");
      throw new IllegalArgumentException("Business Unit Code is required");
    }

    String businessUnitCode = warehouse.getBusinessUnitCode();
    log.info("Archiving warehouse with business unit code: {}", businessUnitCode);

    // 2. Verify warehouse exists
    Warehouse existingWarehouse =
            warehouseStore.findByBusinessUnitCode(businessUnitCode);

    if (existingWarehouse == null) {
      log.warn("Warehouse not found for archiving: {}", businessUnitCode);
      throw new IllegalArgumentException(
              "Warehouse not found: " + businessUnitCode);
    }

    // 3. Archive warehouse
    existingWarehouse.setArchivedAt(LocalDateTime.now());

    // 4. Persist changes
    warehouseStore.update(existingWarehouse);

    log.info("Successfully archived warehouse: {}", businessUnitCode);
  }
}