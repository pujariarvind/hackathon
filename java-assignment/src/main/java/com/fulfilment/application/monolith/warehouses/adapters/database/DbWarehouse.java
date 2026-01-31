package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse")
@Cacheable
public class DbWarehouse {

  @Id @GeneratedValue public Long id;

  @Column(nullable = false,unique = true)
  public String businessUnitCode;

  @Column(nullable = false, length = 100)
  public String location;

  @Column(nullable = false)
  public Integer capacity;

  @Column(nullable = false)
  public Integer stock;

  @Column(nullable = false, updatable = false)
  public LocalDateTime createdAt;

  @Column(nullable = true)
  public LocalDateTime archivedAt;

  public DbWarehouse() {}
  public DbWarehouse(Warehouse warehouse) {
    this.businessUnitCode = warehouse.businessUnitCode;
    this.location = warehouse.location;
    this.capacity = warehouse.capacity;
    this.stock = warehouse.stock;
    this.createdAt = LocalDateTime.now();
    this.archivedAt = warehouse.archivedAt;
  }
  public Warehouse toWarehouse() {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = this.businessUnitCode;
    warehouse.location = this.location;
    warehouse.capacity = this.capacity;
    warehouse.stock = this.stock;
    warehouse.createdAt = this.createdAt;
    warehouse.archivedAt = this.archivedAt;
    return warehouse;
  }

  public void updateFromWarehouse(Warehouse warehouse) {
    this.businessUnitCode = warehouse.businessUnitCode;
    this.location = warehouse.location;
    this.capacity = warehouse.capacity;
    this.stock = warehouse.stock;
    this.archivedAt = warehouse.archivedAt;
  }

  public void archive() {
    this.archivedAt = LocalDateTime.now();
  }
}
