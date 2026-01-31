package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
      this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    if (newWarehouse == null) {
      throw new IllegalArgumentException("Warehouse cannot be null");
    }
    if (newWarehouse.businessUnitCode == null
            || newWarehouse.businessUnitCode.isBlank()) {
      throw new IllegalArgumentException("Business Unit Code is required");
    }
    Warehouse dbExist = warehouseStore.findByBusinessUnitCode(
            newWarehouse.businessUnitCode);

    if (dbExist==null) {
      throw new IllegalStateException(
              "Warehouse not found with businessUnitCode: "
                      + newWarehouse.businessUnitCode);
    }
    if (dbExist.archivedAt != null) {
      throw new IllegalStateException(
              "Cannot replace an already archived warehouse");
    }

    if (newWarehouse.capacity == null || newWarehouse.capacity <= 0) {
      throw new IllegalArgumentException("Capacity must be positive");
    }

    if (newWarehouse.stock == null || newWarehouse.stock < 0) {
      throw new IllegalArgumentException("Stock cannot be negative");
    }
    if (newWarehouse.stock > newWarehouse.capacity) {
      throw new IllegalArgumentException(
              "Stock cannot exceed capacity");
    }

    Location location = locationResolver.resolveByIdentifier(newWarehouse.location);
    if(location.identification.isBlank()) {
      throw new IllegalArgumentException(
              "Invaild location identifier");
    }

    warehouseStore.update(newWarehouse);
  }
}
