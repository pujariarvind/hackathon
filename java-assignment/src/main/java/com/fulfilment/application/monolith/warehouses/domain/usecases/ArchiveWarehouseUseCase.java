package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;

@ApplicationScoped
public class ArchiveWarehouseUseCase implements ArchiveWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ArchiveWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
      this.locationResolver = locationResolver;
  }

  @Override
  public void archive(Warehouse warehouse) {

    if (warehouse == null) {
      throw new IllegalArgumentException("Warehouse cannot be null");
    }

    Warehouse dbExist = warehouseStore.findByBusinessUnitCode(
            warehouse.businessUnitCode);

    if (dbExist==null) {
      throw new IllegalStateException(
              "Warehouse not found with businessUnitCode: "
                      + warehouse.businessUnitCode);
    }

    if (dbExist.archivedAt != null) {
      throw new IllegalStateException(
              "Warehouse is already archived");
    }
    if (dbExist.stock != null && dbExist.stock > 0) {
      throw new IllegalStateException(
              "Cannot archive warehouse with remaining stock");
    }
    Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if(location.identification.isBlank()) {
      throw new IllegalArgumentException(
              "Invaild location identifier");
    }
    warehouse.archivedAt= LocalDateTime.now();
    warehouseStore.update(warehouse);
  }
}
