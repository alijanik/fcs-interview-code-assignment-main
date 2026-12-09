package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Simple in-memory WarehouseStore with the same "active warehouse" semantics as the real one. */
class InMemoryWarehouseStore implements WarehouseStore {

  final List<Warehouse> records = new ArrayList<>();

  /** Seeds an active warehouse. */
  Warehouse add(String code, String location, int capacity, int stock) {
    Warehouse w = new Warehouse();
    w.businessUnitCode = code;
    w.location = location;
    w.capacity = capacity;
    w.stock = stock;
    w.createdAt = LocalDateTime.now().minusDays(30);
    records.add(w);
    return w;
  }

  @Override
  public List<Warehouse> getAll() {
    return records.stream().filter(w -> w.archivedAt == null).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    records.add(warehouse);
  }

  @Override
  public void update(Warehouse warehouse) {
    // records are held by reference, so changes made by the use case are already visible
    if (!records.contains(warehouse)) {
      throw new IllegalStateException("unknown warehouse");
    }
  }

  @Override
  public void remove(Warehouse warehouse) {
    records.remove(warehouse);
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    return records.stream()
        .filter(w -> w.archivedAt == null && w.businessUnitCode.equals(buCode))
        .findFirst()
        .orElse(null);
  }

  long countByCode(String code) {
    return records.stream().filter(w -> w.businessUnitCode.equals(code)).count();
  }
}
