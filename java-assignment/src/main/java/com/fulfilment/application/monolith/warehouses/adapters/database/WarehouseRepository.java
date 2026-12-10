package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  /** Returns the active warehouses only; archived ones are kept as history but not listed. */
  @Override
  public List<Warehouse> getAll() {
    return this.list("archivedAt is null").stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  @Transactional
  public void create(Warehouse warehouse) {
    DbWarehouse entity = new DbWarehouse();
    copyInto(entity, warehouse);
    this.persist(entity);

    warehouse.id = entity.id;
  }

  /**
   * Updates the stored record of the given warehouse. The record is found by technical id when the
   * warehouse has one, otherwise by the business unit code of the active warehouse.
   */
  @Override
  @Transactional
  public void update(Warehouse warehouse) {
    DbWarehouse entity =
        warehouse.id != null ? this.findById(warehouse.id) : findActive(warehouse.businessUnitCode);

    if (entity == null) {
      throw new WarehouseNotFoundException(
          "Warehouse '" + warehouse.businessUnitCode + "' does not exist.");
    }

    // the entity is managed, so the changes are flushed when the transaction commits
    copyInto(entity, warehouse);
  }

  @Override
  @Transactional
  public void remove(Warehouse warehouse) {
    DbWarehouse entity =
        warehouse.id != null ? this.findById(warehouse.id) : findActive(warehouse.businessUnitCode);

    if (entity == null) {
      throw new WarehouseNotFoundException(
          "Warehouse '" + warehouse.businessUnitCode + "' does not exist.");
    }

    this.delete(entity);
  }

  /** Finds the <em>active</em> warehouse for the business unit code, or null if there is none. */
  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse entity = findActive(buCode);
    return entity == null ? null : entity.toWarehouse();
  }

  private DbWarehouse findActive(String buCode) {
    return this.find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResult();
  }

  private static void copyInto(DbWarehouse entity, Warehouse warehouse) {
    entity.businessUnitCode = warehouse.businessUnitCode;
    entity.location = warehouse.location;
    entity.capacity = warehouse.capacity;
    entity.stock = warehouse.stock;
    entity.createdAt = warehouse.createdAt;
    entity.archivedAt = warehouse.archivedAt;
  }
}
