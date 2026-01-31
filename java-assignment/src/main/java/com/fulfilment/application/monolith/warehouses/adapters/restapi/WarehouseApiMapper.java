package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import jakarta.enterprise.context.ApplicationScoped;




//package com.fulfilment.application.monolith.warehouses.adapters.api;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WarehouseApiMapper {

    public com.fulfilment.application.monolith.warehouses.domain.models.Warehouse
    toDomain(com.warehouse.api.beans.Warehouse api) {

        var domain =
                new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();

        domain.businessUnitCode = api.getBusinessUnitCode();
        domain.location = api.getLocation();
        domain.capacity = api.getCapacity();
        domain.stock = api.getStock();

        return domain;
    }

    public com.warehouse.api.beans.Warehouse
    toApi(com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain) {

        var api = new com.warehouse.api.beans.Warehouse();

        api.setBusinessUnitCode(domain.businessUnitCode);
        api.setLocation(domain.location);
        api.setCapacity(domain.capacity);
        api.setStock(domain.stock);

        return api;
    }
}
