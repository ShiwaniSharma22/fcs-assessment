package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject
  private WarehouseStore warehouseStore;

  @Inject
  private CreateWarehouseOperation createWarehouseOperation;

  @Inject
  private ArchiveWarehouseOperation archiveWarehouseOperation;

  @Inject
  private ReplaceWarehouseOperation replaceWarehouseOperation;

  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    log.debug("Fetching all active warehouses");
    return warehouseStore.getAll();
  }

  @Override
  @Transactional
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
    log.info("Creating warehouse with business unit code: {}", data.getBusinessUnitCode());

    createWarehouseOperation.create(data);

    log.info("Successfully created warehouse: {}", data.getBusinessUnitCode());
    return data;
  }

  @Override
  public Warehouse getAWarehouseUnitByID(String id) {
    log.debug("Fetching warehouse with business unit code: {}", id);

    Warehouse warehouse = warehouseStore.findByBusinessUnitCode(id);

    if (warehouse == null) {
      log.warn("Warehouse not found: {}", id);
      throw new IllegalArgumentException("Warehouse not found: " + id);
    }

    return warehouse;
  }

  @Override
  public void archiveAWarehouseUnitByID(String id) {
    if (id == null || id.isBlank()) {
      log.warn("Cannot archive warehouse: business unit code is missing");
      throw new IllegalArgumentException("Business Unit Code is required");
    }

    log.info("Archiving warehouse with business unit code: {}", id);

    Warehouse warehouse = new Warehouse();
    warehouse.setBusinessUnitCode(id);

    archiveWarehouseOperation.archive(warehouse);

    log.info("Successfully archived warehouse: {}", id);
  }

  @Override
  public Warehouse replaceTheCurrentActiveWarehouse(
          String businessUnitCode, @NotNull Warehouse data) {

    log.info("Replacing warehouse with business unit code: {}", businessUnitCode);

    replaceWarehouseOperation.replace(businessUnitCode, data);

    log.info("Successfully replaced warehouse: {}", businessUnitCode);
    return data;
  }
}