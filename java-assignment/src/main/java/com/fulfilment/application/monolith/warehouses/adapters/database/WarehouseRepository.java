package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    persist(new DbWarehouse(warehouse));
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse dbWarehouse =  find("businessUnitCode", warehouse.businessUnitCode)
            .firstResultOptional()
            .orElseThrow(() ->
                    new NotFoundException(
                            "Warehouse not found with businessUnitCode: "
                                    + warehouse.businessUnitCode
                    )
            );
    dbWarehouse.updateFromWarehouse(warehouse);
  }

  @Override
  public void remove(Warehouse warehouse) {
    DbWarehouse dbWarehouse =  find("businessUnitCode", warehouse.businessUnitCode)
            .firstResultOptional()
            .orElseThrow(() ->
                    new NotFoundException(
                            "Warehouse not found with businessUnitCode: "
                                    + warehouse.businessUnitCode
                    )
            );

    dbWarehouse.archive();
  }

@Override
public Warehouse findByBusinessUnitCode(String buCode) {

  DbWarehouse dbWarehouse =  find("businessUnitCode", buCode)
          .firstResultOptional()
          .orElseThrow(() ->
                  new NotFoundException(
                          "Warehouse not found with businessUnitCode: "
                                  + buCode
                  )
          );
  return dbWarehouse.toWarehouse();
}

public  Warehouse findWareHouseById(String id) {
  DbWarehouse dbWarehouse =  find("id", id)
          .firstResultOptional()
          .orElseThrow(() ->
                  new NotFoundException(
                          "Warehouse not found with id: "
                                  + id
                  )
          );
  return dbWarehouse.toWarehouse();
  }
}
