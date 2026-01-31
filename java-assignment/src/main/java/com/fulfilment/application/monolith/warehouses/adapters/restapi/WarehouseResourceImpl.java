package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.executable.ValidateOnExecution;

import java.time.LocalDateTime;
import java.util.List;

@ValidateOnExecution
@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject private WarehouseRepository warehouseRepository;
  @Inject private WarehouseApiMapper warehouseApiMapper;
  @Inject private ArchiveWarehouseOperation archiveWarehouseOperation;
  @Inject private CreateWarehouseOperation createWarehouseOperation;
  @Inject private ReplaceWarehouseOperation replaceWarehouseOperation;
  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    return warehouseRepository.getAll().stream().map(warehouseApiMapper::toApi).toList();
  }

    @Override
    public Warehouse createANewWarehouseUnit(
            @Valid @NotNull(message = "Warehouse payload is required")
            Warehouse data) {

     var domainData = warehouseApiMapper.toDomain(data);
     createWarehouseOperation.create(domainData);
     return warehouseApiMapper.toApi(warehouseRepository.findByBusinessUnitCode(data.getBusinessUnitCode()));
  }

    @Override
    public Warehouse getAWarehouseUnitByID(
            @NotBlank(message = "ID is required")
            @Pattern(regexp = "\\d+", message = "ID must be numeric")
            String id) {
    return warehouseApiMapper.toApi(warehouseRepository.findWareHouseById(id));
  }

  @Override
  public void archiveAWarehouseUnitByID(
          @NotBlank(message = "ID is required")
          @Pattern(regexp = "\\d+", message = "ID must be numeric")
          String id) {
    var warehouse = warehouseRepository.findWareHouseById(id);
    archiveWarehouseOperation.archive(warehouse);
  }

    @Override
    public Warehouse replaceTheCurrentActiveWarehouse(
            @NotBlank(message = "Business Unit Code is required")
            String businessUnitCode,
            @Valid @NotNull Warehouse data) {

        if (!businessUnitCode.equals(data.getBusinessUnitCode())) {
            throw new IllegalArgumentException("Path BU code must match request body");
        }

        var domainData = warehouseApiMapper.toDomain(data);
        domainData.businessUnitCode = businessUnitCode;
        replaceWarehouseOperation.replace(domainData);
        return warehouseApiMapper.toApi(warehouseRepository.findByBusinessUnitCode(data.getBusinessUnitCode()));
  }


}
