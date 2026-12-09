package com.fulfilment.application.monolith.warehouses.domain.models;

import java.time.LocalDateTime;

public class Warehouse {

  // technical (database) identifier, used by the REST API to address a single warehouse record.
  // It is null until the warehouse has been stored.
  public Long id;

  // unique identifier of the business unit; an archived warehouse and the one that replaced it
  // share the same code, but only one of them is active at any time
  public String businessUnitCode;

  public String location;

  public Integer capacity;

  public Integer stock;

  public LocalDateTime createdAt;

  public LocalDateTime archivedAt;
}
