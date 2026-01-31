package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.locationResolver=locationResolver;
    this.warehouseStore = warehouseStore;
  }

  @Override
  public void create(Warehouse warehouse) {
    if (warehouse == null) {
      throw new IllegalArgumentException("Warehouse cannot be null");
    }

    Warehouse dbExist = warehouseStore.findByBusinessUnitCode(
            warehouse.businessUnitCode);

    if (dbExist!=null) {
      throw new IllegalStateException(
              "Warehouse already exists with businessUnitCode: "
                      + warehouse.businessUnitCode);
    }

    if (warehouse.stock > warehouse.capacity) {
      throw new IllegalArgumentException(
              "Stock cannot exceed capacity");
    }
   Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if(location.identification.isBlank()) {
      throw new IllegalArgumentException(
              "Invaild location identifier");
    }



    // if all went well, create the warehouse
    warehouseStore.create(warehouse);
  }
}
