package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.util.List;

/** Validation rules shared by the create and replace use cases. */
final class WarehouseRules {

  private WarehouseRules() {}

  /** Basic shape checks on the data a caller sends us. */
  static void validateRequest(Warehouse warehouse) {
    if (warehouse == null) {
      throw new WarehouseValidationException("Warehouse data is required.");
    }
    if (isBlank(warehouse.businessUnitCode)) {
      throw new WarehouseValidationException("Business unit code is required.");
    }
    if (isBlank(warehouse.location)) {
      throw new WarehouseValidationException("Location is required.");
    }
    if (warehouse.capacity == null || warehouse.capacity <= 0) {
      throw new WarehouseValidationException("Capacity must be a positive number.");
    }
    if (warehouse.stock == null || warehouse.stock < 0) {
      throw new WarehouseValidationException("Stock must be zero or a positive number.");
    }
  }

  /** The location must be an existing, known location. */
  static Location resolveLocation(LocationResolver resolver, String identifier) {
    Location location = resolver.resolveByIdentifier(identifier);
    if (location == null) {
      throw new WarehouseValidationException(
          "Location '" + identifier + "' is not a valid location.");
    }
    return location;
  }

  /**
   * Checks that one more warehouse with the given capacity fits at the location.
   *
   * @param otherActive the active warehouses already at that location, not counting the one being
   *     created (or, when replacing, not counting the one being replaced)
   */
  static void validatePlacement(Location location, List<Warehouse> otherActive, int capacity) {
    if (otherActive.size() >= location.maxNumberOfWarehouses) {
      throw new WarehouseValidationException(
          "Location '"
              + location.identification
              + "' already has the maximum number of warehouses ("
              + location.maxNumberOfWarehouses
              + ").");
    }

    int alreadyUsed = otherActive.stream().mapToInt(w -> w.capacity).sum();
    if (alreadyUsed + capacity > location.maxCapacity) {
      throw new WarehouseValidationException(
          "Capacity "
              + capacity
              + " exceeds what is left at location '"
              + location.identification
              + "' (maximum "
              + location.maxCapacity
              + ", already allocated "
              + alreadyUsed
              + ").");
    }
  }

  /** Active warehouses at a location, optionally leaving one business unit out. */
  static List<Warehouse> activeAtLocation(
      List<Warehouse> all, String location, String excludedBusinessUnitCode) {
    return all.stream()
        .filter(w -> w.archivedAt == null)
        .filter(w -> location.equals(w.location))
        .filter(w -> !w.businessUnitCode.equals(excludedBusinessUnitCode))
        .toList();
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
