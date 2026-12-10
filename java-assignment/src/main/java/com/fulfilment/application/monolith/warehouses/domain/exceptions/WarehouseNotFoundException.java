package com.fulfilment.application.monolith.warehouses.domain.exceptions;

/** Thrown when the warehouse an operation refers to does not exist (or is no longer active). */
public class WarehouseNotFoundException extends RuntimeException {

  public WarehouseNotFoundException(String message) {
    super(message);
  }
}
