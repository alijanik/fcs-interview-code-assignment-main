package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import org.jboss.logging.Logger;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private static final Logger LOG = Logger.getLogger(CreateWarehouseUseCase.class);

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    WarehouseRules.validateRequest(warehouse);

    // Business unit code verification: it must not be in use by an active warehouse
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new WarehouseValidationException(
          "A warehouse with business unit code '"
              + warehouse.businessUnitCode
              + "' already exists.");
    }

    // Location validation
    Location location = WarehouseRules.resolveLocation(locationResolver, warehouse.location);

    // Creation feasibility (max number of warehouses) and capacity at the location
    WarehouseRules.validatePlacement(
        location,
        WarehouseRules.activeAtLocation(warehouseStore.getAll(), warehouse.location, null),
        warehouse.capacity);

    // Capacity and stock validation: the warehouse must be able to hold the stock informed
    if (warehouse.stock > warehouse.capacity) {
      throw new WarehouseValidationException(
          "Stock ("
              + warehouse.stock
              + ") exceeds the warehouse capacity ("
              + warehouse.capacity
              + ").");
    }

    warehouse.createdAt = LocalDateTime.now();
    warehouse.archivedAt = null;

    // if all went well, create the warehouse
    warehouseStore.create(warehouse);
    LOG.debugf("Warehouse creation staged: %s", warehouse.businessUnitCode);
  }
}
