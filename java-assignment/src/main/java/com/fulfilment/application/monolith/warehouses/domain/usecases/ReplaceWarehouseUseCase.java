package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;
import java.time.LocalDateTime;
import java.util.Objects;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private static final Logger LOG = Logger.getLogger(ReplaceWarehouseUseCase.class);

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  /**
   * Archives the active warehouse that has the same business unit code as {@code newWarehouse} and
   * creates {@code newWarehouse} in its place, keeping the business unit code.
   *
   * <p>Callers should run this in a single transaction so the archive and the create succeed or
   * fail together.
   */
  @Override
  public void replace(Warehouse newWarehouse) {
    WarehouseRules.validateRequest(newWarehouse);

    Warehouse current = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (current == null) {
      throw new WarehouseNotFoundException(
          "No active warehouse with business unit code '" + newWarehouse.businessUnitCode + "'.");
    }

    // Capacity accommodation: the new warehouse must be able to hold the stock being moved over
    if (newWarehouse.capacity < current.stock) {
      throw new WarehouseValidationException(
          "New capacity ("
              + newWarehouse.capacity
              + ") cannot accommodate the stock of the warehouse being replaced ("
              + current.stock
              + ").");
    }

    // Stock matching: the stock carries over unchanged
    if (!Objects.equals(newWarehouse.stock, current.stock)) {
      throw new WarehouseValidationException(
          "Stock of the new warehouse ("
              + newWarehouse.stock
              + ") must match the stock of the warehouse being replaced ("
              + current.stock
              + ").");
    }

    // The new warehouse must be valid at its location. The warehouse being replaced is about to be
    // archived, so it must not count against the location's limits.
    Location location = WarehouseRules.resolveLocation(locationResolver, newWarehouse.location);
    WarehouseRules.validatePlacement(
        location,
        WarehouseRules.activeAtLocation(
            warehouseStore.getAll(), newWarehouse.location, current.businessUnitCode),
        newWarehouse.capacity);

    LocalDateTime now = LocalDateTime.now();

    current.archivedAt = now;
    warehouseStore.update(current);

    newWarehouse.createdAt = now;
    newWarehouse.archivedAt = null;
    warehouseStore.create(newWarehouse);
    LOG.debugf("Warehouse replacement staged: %s", newWarehouse.businessUnitCode);
  }
}
